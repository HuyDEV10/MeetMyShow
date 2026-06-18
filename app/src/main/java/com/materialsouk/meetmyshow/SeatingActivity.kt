package com.materialsouk.meetmyshow

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.materialsouk.meetmyshow.databinding.ActivitySeatingBinding
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class SeatingActivity : AppCompatActivity() {

    lateinit var row_view_1: View
    lateinit var row_view_2: View
    lateinit var row_view_3: View
    lateinit var row_view_4: View
    lateinit var row_view_5: View

    var textIdList = arrayOf(
        R.id.column_text_1, R.id.column_text_2, R.id.column_text_3, R.id.column_text_4,
        R.id.column_text_5, R.id.column_text_6, R.id.column_text_7, R.id.column_text_8,
    )
    var textViewCount = 8

    private var col_text_view_array_1: Array<TextView?>? = null
    private var col_text_view_array_2: Array<TextView?>? = null
    private var col_text_view_array_3: Array<TextView?>? = null
    private var col_text_view_array_4: Array<TextView?>? = null
    private var col_text_view_array_5: Array<TextView?>? = null

    private lateinit var binding: ActivitySeatingBinding
    var quantityCount = 0
    var price = 100
    var rbString = "10:00 am to 12:00 am"
    private lateinit var dateString: String
    private lateinit var loadingDialog: Dialog

    // ✅ Launcher nhận kết quả từ PayPalWebActivity
    private val payPalLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == PayPalWebActivity.RESULT_SUCCESS) {
            onPaymentSuccess()
        } else {
            Toast.makeText(this, "Payment cancelled or failed", Toast.LENGTH_SHORT).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_seating)

        val moviename = intent.getStringExtra("movie_name")
        val cinema_name = intent.getStringExtra("cinema_name")
        price = intent.getIntExtra("price", 100)
        binding.txtPrice.text = "Rs.$price"

        row_view_1 = findViewById(R.id.row_layout_A)
        row_view_2 = findViewById(R.id.row_layout_B)
        row_view_3 = findViewById(R.id.row_layout_C)
        row_view_4 = findViewById(R.id.row_layout_D)
        row_view_5 = findViewById(R.id.row_layout_E)

        col_text_view_array_1 = arrayOfNulls(textViewCount)
        col_text_view_array_2 = arrayOfNulls(textViewCount)
        col_text_view_array_3 = arrayOfNulls(textViewCount)
        col_text_view_array_4 = arrayOfNulls(textViewCount)
        col_text_view_array_5 = arrayOfNulls(textViewCount)

        for (i in 0 until textViewCount) {
            setupSeatClick(col_text_view_array_1!!, row_view_1, i)
            setupSeatClick(col_text_view_array_2!!, row_view_2, i)
            setupSeatClick(col_text_view_array_3!!, row_view_3, i)
            setupSeatClick(col_text_view_array_4!!, row_view_4, i)
            setupSeatClick(col_text_view_array_5!!, row_view_5, i)
        }

        loadingDialog = Dialog(this).apply {
            setContentView(R.layout.loading_layout)
            window!!.setLayout(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            setCancelable(false)
        }

        val calendar = Calendar.getInstance()
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        dateString = "$day/${month + 1}/$year"

        val pickDateBtn = findViewById<Button>(R.id.pickDateBtn)
        pickDateBtn.text = dateString

        pickDateBtn.setOnClickListener {
            val datePicker = DatePickerDialog(
                this,
                { _, y, m, d ->
                    pickDateBtn.text = "$d/${m + 1}/$y"
                    dateString = "$d/${m + 1}/$y"
                    resetAllSeats()
                    check(moviename!!, loadingDialog, dateString, rbString, cinema_name!!)
                },
                year, month, day
            )
            datePicker.datePicker.minDate = calendar.timeInMillis
            try {
                val f = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault())
                datePicker.datePicker.maxDate = f.parse("15-April-2022")!!.time
            } catch (e: ParseException) { e.printStackTrace() }
            datePicker.show()
        }

        val radioGroup = findViewById<RadioGroup>(R.id.radioGroup)
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            val rb = findViewById<View>(checkedId) as RadioButton
            resetAllSeats()
            rbString = rb.text.toString()
            check(moviename!!, loadingDialog, dateString, rb.text.toString(), cinema_name!!)
        }

        // ✅ Nút Buy → mở PayPalWebActivity
        binding.buyBtn.setOnClickListener {
            if (binding.pickDateBtn.text.toString() != "Pick date") {
                if (quantityCount > 0) {
                    startPayPalCheckout()
                } else {
                    Toast.makeText(this, "Please select at least 1 seat", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Please select a date", Toast.LENGTH_LONG).show()
            }
        }

        check(moviename!!, loadingDialog, dateString, "10:00 am to 12:00 am", cinema_name!!)
    }

    // ===================== Khởi động PayPal WebView =====================
    private fun startPayPalCheckout() {
        val totalAmount = String.format("%.2f", (price * quantityCount).toDouble())
        val intent = Intent(this, PayPalWebActivity::class.java).apply {
            putExtra(PayPalWebActivity.EXTRA_AMOUNT, totalAmount)
        }
        payPalLauncher.launch(intent)
    }

    // ===================== Lưu vé sau thanh toán thành công =====================
    private fun onPaymentSuccess() {
        Toast.makeText(this, "Payment Successful!", Toast.LENGTH_LONG).show()

        val selectedId = binding.radioGroup.checkedRadioButtonId
        val radioButton = findViewById<View>(selectedId) as RadioButton

        val seatingStr = StringBuilder()
        seatingStr.append(textResult("A", col_text_view_array_1!!))
        seatingStr.append(textResult("B", col_text_view_array_2!!))
        seatingStr.append(textResult("C", col_text_view_array_3!!))
        seatingStr.append(textResult("D", col_text_view_array_4!!))
        seatingStr.append(textResult("E", col_text_view_array_5!!))
        if (seatingStr.isNotEmpty() && seatingStr.last() == ',') {
            seatingStr.deleteCharAt(seatingStr.length - 1)
        }

        loadingDialog.show()

        val moviename = intent.getStringExtra("movie_name")
        val cinema_name = intent.getStringExtra("cinema_name")
        val id = UUID.randomUUID().toString()

        val data: HashMap<String, Any> = hashMapOf(
            "movie_name" to moviename!!,
            "movie_id" to intent.getStringExtra("movieId")!!,
            "banner_image_url" to intent.getStringExtra("banner_image_url")!!,
            "user_id" to FirebaseAuth.getInstance().currentUser!!.uid,
            "id" to id,
            "seating_no" to seatingStr.toString(),
            "date" to binding.pickDateBtn.text,
            "time" to radioButton.text,
            "total_price" to (price * quantityCount),
            "price" to price,
            "quantity" to quantityCount,
            "cinema_name" to cinema_name!!,
            "cinema_location" to intent.getStringExtra("cinema_location")!!
        )

        FirebaseFirestore.getInstance()
            .collection("Tickets").document(moviename)
            .collection("Users").document(id).set(data)
            .addOnCompleteListener { task1 ->
                if (task1.isSuccessful) {
                    FirebaseFirestore.getInstance()
                        .collection("User_Tickets")
                        .document(FirebaseAuth.getInstance().currentUser!!.uid)
                        .collection("Users").document(id).set(data)
                        .addOnCompleteListener { task2 ->
                            loadingDialog.dismiss()
                            if (task2.isSuccessful) {
                                Toast.makeText(this, "Ticket Booked Successfully!", Toast.LENGTH_LONG).show()
                                val intent = Intent(this, MainActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                                finish()
                            } else {
                                Toast.makeText(this, task2.exception?.message ?: "Error", Toast.LENGTH_SHORT).show()
                            }
                        }
                } else {
                    loadingDialog.dismiss()
                    Toast.makeText(this, task1.exception?.message ?: "Error", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // ===================== Seat Helpers =====================
    private fun setupSeatClick(array: Array<TextView?>, rowView: View, i: Int) {
        array[i] = rowView.findViewById<View>(textIdList[i]) as TextView
        array[i]!!.setOnClickListener {
            array[i]!!.isSelected = !array[i]!!.isSelected
            quantityCount = if (array[i]!!.isSelected) quantityCount + 1
            else if (quantityCount == 0) 0 else quantityCount - 1
            setBackgroundTextView(array, i)
            quantityCheck()
        }
    }

    private fun quantityCheck() {
        binding.txtQuality.text = quantityCount.toString()
        if (quantityCount > 0) {
            binding.txtTotalPrice.text = "Rs.${price * quantityCount}"
        } else {
            Toast.makeText(this, "Please select at least 1 seat", Toast.LENGTH_LONG).show()
        }
    }

    private fun resetAllSeats() {
        for (i in 0 until textViewCount) {
            listOf(col_text_view_array_1, col_text_view_array_2, col_text_view_array_3,
                col_text_view_array_4, col_text_view_array_5).forEach { arr ->
                arr!![i]!!.isEnabled = true
                arr[i]!!.isSelected = false
                arr[i]!!.background = ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
            }
        }
        quantityCount = 0
        binding.txtQuality.text = "0"
        binding.txtTotalPrice.text = "Rs.0"
    }

    private fun check(moviename: String, loadingDialog: Dialog, dateString: String, radioStr: String, cinema_name: String) {
        loadingDialog.show()
        FirebaseFirestore.getInstance().collection("Tickets")
            .document(moviename).collection("Users").get()
            .addOnSuccessListener { snapshots ->
                if (!snapshots.isEmpty) {
                    for (doc in snapshots.documents) {
                        if (dateString == doc.get("date").toString() &&
                            radioStr == doc.get("time").toString() &&
                            cinema_name == doc.get("cinema_name").toString()) {
                            val seats = doc.get("seating_no").toString().split(",").map { it.trim() }
                            seats.forEach { seat ->
                                if (seat.length >= 2) {
                                    val col = seat[1].toString().toIntOrNull() ?: return@forEach
                                    val arr = when (seat[0].toString()) {
                                        "A" -> col_text_view_array_1
                                        "B" -> col_text_view_array_2
                                        "C" -> col_text_view_array_3
                                        "D" -> col_text_view_array_4
                                        "E" -> col_text_view_array_5
                                        else -> null
                                    }
                                    arr?.let {
                                        it[col]!!.isEnabled = false
                                        it[col]!!.background = ResourcesCompat.getDrawable(
                                            resources, R.drawable.button_default_set_dialog_outline, null)
                                    }
                                }
                            }
                            quantityCount = 0
                            binding.txtQuality.text = "0"
                            binding.txtTotalPrice.text = "Rs.0"
                        }
                    }
                    loadingDialog.dismiss()
                } else {
                    loadingDialog.dismiss()
                    Toast.makeText(this, "No Data Found", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun textResult(rowName: String, array: Array<TextView?>): StringBuilder {
        val sb = StringBuilder()
        for (i in 0 until textViewCount) {
            if (array[i]!!.isSelected) sb.append("$rowName$i,")
        }
        return sb
    }

    private fun setBackgroundTextView(array: Array<TextView?>?, i: Int) {
        array!![i]!!.background = if (array[i]!!.isSelected)
            ResourcesCompat.getDrawable(resources, R.drawable.button_light_set_dialog_outline, null)
        else
            ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
    }
}