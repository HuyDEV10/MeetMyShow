package com.materialsouk.meetmyshow

import android.app.Activity
import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.materialsouk.meetmyshow.databinding.ActivitySeatingBinding
import com.paypal.android.sdk.payments.*
import org.json.JSONException
import java.math.BigDecimal
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


class SeatingActivity : AppCompatActivity() {
    // PayPal request code
    private val PAYPAL_REQUEST_CODE = 123
    private lateinit var config: PayPalConfiguration

    lateinit var row_view_1: View
    lateinit var row_view_3: View
    lateinit var row_view_2: View
    lateinit var row_view_4: View
    lateinit var row_view_5: View
    var textIdList = arrayOf(
        R.id.column_text_1,
        R.id.column_text_2,
        R.id.column_text_3,
        R.id.column_text_4,
        R.id.column_text_5,
        R.id.column_text_6,
        R.id.column_text_7,
        R.id.column_text_8,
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
        row_view_4 = findViewById(R.id.row_layout_D)
        row_view_5 = findViewById(R.id.row_layout_E)

        // Configure PayPal
        config = PayPalConfiguration()
            .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
            .clientId("AeZuIcrHhumWJ3EeQ0XD8LgJoVnaCI7cNgHNjTSuO_Rov20UogaBtwJZbo4nw0hI9Duf3nnezyObIZxF") // Replace with your PayPal client ID

        // Start PayPal service
        val intent = Intent(this, PayPalService::class.java)
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, config)
        startService(intent)

        col_text_view_array_1 = arrayOfNulls(textViewCount)
        col_text_view_array_2 = arrayOfNulls(textViewCount)
        col_text_view_array_3 = arrayOfNulls(textViewCount)
        col_text_view_array_4 = arrayOfNulls(textViewCount)
        col_text_view_array_5 = arrayOfNulls(textViewCount)
        for (i in 0 until textViewCount) {
            col_text_view_array_1!![i] = row_view_1.findViewById<View>(textIdList[i]) as TextView
            col_text_view_array_1!![i]!!.setOnClickListener { v ->
                col_text_view_array_1!![i]!!.isSelected = !col_text_view_array_1!![i]!!.isSelected
                quantityCount = if (col_text_view_array_1!![i]!!.isSelected) {
                    quantityCount + 1
                } else {
                    if (quantityCount == 0) {
                        0
                    } else {
                        quantityCount - 1
                    }
                }
                setBackgroundTextView(col_text_view_array_1, i)
                quantityCheck()
            }
            col_text_view_array_2!![i] = row_view_2.findViewById<View>(textIdList[i]) as TextView
            col_text_view_array_2!![i]!!.setOnClickListener { v ->
                col_text_view_array_2!![i]!!.isSelected =
                    !col_text_view_array_2!![i]!!.isSelected
                quantityCount = if (col_text_view_array_2!![i]!!.isSelected) {
                    quantityCount + 1
                } else {
                    if (quantityCount == 0) {
                        0
                    } else {
                        quantityCount - 1
                    }
                }
                setBackgroundTextView(col_text_view_array_2, i)
                quantityCheck()
            }

            col_text_view_array_3!![i] = row_view_3.findViewById<View>(textIdList[i]) as TextView
            col_text_view_array_3!![i]!!.setOnClickListener { v ->
                col_text_view_array_3!![i]!!.isSelected =
                    !col_text_view_array_3!![i]!!.isSelected
                quantityCount = if (col_text_view_array_3!![i]!!.isSelected) {
                    quantityCount + 1
                } else {
                    if (quantityCount == 0) {
                        0
                    } else {
                        quantityCount - 1
                    }
                }
                setBackgroundTextView(col_text_view_array_3, i)
                quantityCheck()
            }

            col_text_view_array_4!![i] = row_view_4.findViewById<View>(textIdList[i]) as TextView
            col_text_view_array_4!![i]!!.setOnClickListener { v ->
                col_text_view_array_4!![i]!!.isSelected =
                    !col_text_view_array_4!![i]!!.isSelected
                quantityCount = if (col_text_view_array_4!![i]!!.isSelected) {
                    quantityCount + 1
                } else {
                    if (quantityCount == 0) {
                        0
                    } else {
                        quantityCount - 1
                    }
                }
                setBackgroundTextView(col_text_view_array_4, i)
                quantityCheck()
            }

            col_text_view_array_5!![i] = row_view_5.findViewById<View>(textIdList[i]) as TextView
            col_text_view_array_5!![i]!!.setOnClickListener { v ->
                col_text_view_array_5!![i]!!.isSelected =
                    !col_text_view_array_5!![i]!!.isSelected
                quantityCount = if (col_text_view_array_5!![i]!!.isSelected) {
                    quantityCount + 1
                } else {
                    if (quantityCount == 0) {
                        0
                    } else {
                        quantityCount - 1
                    }
                }
                setBackgroundTextView(col_text_view_array_5, i)
                quantityCheck()
            }

        }

        val pickDateBtn = findViewById<Button>(R.id.pickDateBtn)


        val calendar = Calendar.getInstance()
        loadingDialog = Dialog(this)
        loadingDialog.setContentView(R.layout.loading_layout)
        loadingDialog.window!!.setLayout(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        loadingDialog.setCancelable(false)
        val day = calendar.get(Calendar.DAY_OF_MONTH);
        val year = calendar.get(Calendar.YEAR);
        val month = calendar.get(Calendar.MONTH);
        dateString = day.toString() + "/" + (month + 1) + "/" + year
        pickDateBtn.text = dateString
        var datePicker: DatePickerDialog
        pickDateBtn.setOnClickListener {
            datePicker = DatePickerDialog(
                this,
                { view, year, month, dayOfMonth -> // adding the selected date in the edittext
                    pickDateBtn.setText(dayOfMonth.toString() + "/" + (month + 1) + "/" + year)
                    dateString = dayOfMonth.toString() + "/" + (month + 1) + "/" + year
                    for (i in 0 until textViewCount) {
                        col_text_view_array_1!![i]!!.isEnabled = true
                        col_text_view_array_2!![i]!!.isEnabled = true
                        col_text_view_array_3!![i]!!.isEnabled = true
                        col_text_view_array_4!![i]!!.isEnabled = true
                        col_text_view_array_5!![i]!!.isEnabled = true

                        col_text_view_array_1!![i]!!.background =
                            ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                        col_text_view_array_2!![i]!!.background =
                            ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                        col_text_view_array_3!![i]!!.background =
                            ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                        col_text_view_array_4!![i]!!.background =
                            ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                        col_text_view_array_5!![i]!!.background =
                            ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                    }
                    quantityCount = 0
                    binding.txtQuality.text = "0"
                    binding.txtTotalPrice.text = "Rs.0"
                    check(moviename!!, loadingDialog, dateString, rbString, cinema_name!!)
                }, year, month, day
            )

            // set maximum date to be selected as today
            datePicker.datePicker.minDate = calendar.timeInMillis
            val string_date = "15-April-2022"

            val f = SimpleDateFormat("dd-MMM-yyyy")
            try {
                val d: Date = f.parse(string_date)
                val milliseconds = d.time
                datePicker.datePicker.maxDate = milliseconds
                datePicker.show()
            } catch (e: ParseException) {
                e.printStackTrace()
            }

        }
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroup)

        binding.buyBtn.setOnClickListener {
            if (pickDateBtn.text.toString() != "Pick date") {
                if (quantityCount > 0) {
                    // Create product object for PayPal
                    val totalPrice = (price * quantityCount).toDouble()
                    val product = ProductObj(
                        "${moviename} Tickets",
                        totalPrice,
                        "USD"
                    )
                    onBuyPressed(product)
                } else {
                    Toast.makeText(this, "Please Select at least 1 seat", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Please Select Date", Toast.LENGTH_LONG).show()
            }
        }
        radioGroup.setOnCheckedChangeListener { group, checkedId -> // checkedId is the RadioButton selected
            val rb = findViewById<View>(checkedId) as RadioButton
            for (i in 0 until textViewCount) {
                col_text_view_array_1!![i]!!.isEnabled = true
                col_text_view_array_2!![i]!!.isEnabled = true
                col_text_view_array_3!![i]!!.isEnabled = true
                col_text_view_array_4!![i]!!.isEnabled = true
                col_text_view_array_5!![i]!!.isEnabled = true

                col_text_view_array_1!![i]!!.background =
                    ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                col_text_view_array_2!![i]!!.background =
                    ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                col_text_view_array_3!![i]!!.background =
                    ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                col_text_view_array_4!![i]!!.background =
                    ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
                col_text_view_array_5!![i]!!.background =
                    ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)

            }
            rbString = rb.text.toString()
            check(moviename!!, loadingDialog, dateString, rb.text.toString(), cinema_name!!)

        }
        check(moviename!!, loadingDialog, dateString, "10:00 am to 12:00 am", cinema_name!!)

    }

    // PayPal integration methods
    fun onBuyPressed(obj: ProductObj) {
        // Sửa currencyCode thành USD
        val usdPrice = convertToUSD(obj.price) // Cần viết hàm chuyển đổi

        val payment = PayPalPayment(
            BigDecimal.valueOf(usdPrice), // Sửa ở đây
            "USD", // Sửa ở đây - bắt buộc
            obj.name,
            PayPalPayment.PAYMENT_INTENT_SALE
        )

        val intent = Intent(this, PaymentActivity::class.java)
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, config)
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, payment)
        startActivityForResult(intent, PAYPAL_REQUEST_CODE)
    }
    private fun convertToUSD(inrPrice: Double): Double {
        // Tỷ giá hối đoái thực tế, ví dụ 1 USD = 82 INR
        val exchangeRate = 82.0
        return inrPrice / exchangeRate
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PAYPAL_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                val confirm: PaymentConfirmation? =
                    data?.getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION)
                if (confirm != null) {
                    try {
                        Log.d("paymentExample", confirm.toJSONObject().toString(4))
                        // Payment successful, save ticket
                        saveTicket()
                    } catch (e: JSONException) {
                        Log.d("paymentExample", "an extremely unlikely failure occurred: ", e)
                    }
                }
            } else if (resultCode == Activity.RESULT_CANCELED) {
                Log.d("paymentExample", "The user canceled.")
                Toast.makeText(this, "Payment Canceled", Toast.LENGTH_SHORT).show()
            } else if (resultCode == PaymentActivity.RESULT_EXTRAS_INVALID) {
                Log.d(
                    "paymentExample",
                    "An invalid Payment or PayPalConfiguration was submitted. Please see the docs."
                )
                Toast.makeText(this, "Invalid Payment Configuration", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveTicket() {
        val selectedId = binding.radioGroup.checkedRadioButtonId
        val radioButton = findViewById<View>(selectedId) as RadioButton

        val SeatingStr = StringBuilder()
        SeatingStr.append(textResult("A", col_text_view_array_1!!))
        SeatingStr.append(textResult("B", col_text_view_array_2!!))
        SeatingStr.append(textResult("C", col_text_view_array_3!!))
        SeatingStr.append(textResult("D", col_text_view_array_4!!))
        SeatingStr.append(textResult("E", col_text_view_array_5!!))

        SeatingStr.deleteCharAt(SeatingStr.length - 1)

        loadingDialog.show()
        val moviename = intent.getStringExtra("movie_name")
        val cinema_name = intent.getStringExtra("cinema_name")
        val registerHM: HashMap<String, Any> = HashMap()
        val id = UUID.randomUUID().toString()
        registerHM["movie_name"] = moviename!!
        registerHM["movie_id"] = intent.getStringExtra("movieId")!!
        registerHM["banner_image_url"] = intent.getStringExtra("banner_image_url")!!
        registerHM["user_id"] = FirebaseAuth.getInstance().currentUser!!.uid
        registerHM["id"] = id
        registerHM["seating_no"] = SeatingStr.toString()
        registerHM["date"] = binding.pickDateBtn.text
        registerHM["time"] = radioButton.text
        val totalPrice = price * quantityCount
        registerHM["total_price"] = totalPrice
        registerHM["price"] = price
        registerHM["quantity"] = quantityCount
        registerHM["cinema_name"] = cinema_name!!
        registerHM["cinema_location"] = intent.getStringExtra("cinema_location")!!
        FirebaseFirestore.getInstance().collection("Tickets").document(moviename)
            .collection("Users").document(id).set(registerHM)
            .addOnCompleteListener { task1 ->
                if (task1.isSuccessful) {
                    FirebaseFirestore.getInstance().collection("User_Tickets")
                        .document(FirebaseAuth.getInstance().currentUser!!.uid)
                        .collection("Users").document(id).set(registerHM)
                        .addOnCompleteListener { task2 ->
                            if (task2.isSuccessful) {
                                Toast.makeText(
                                    this,
                                    "Ticket Booked Successfully",
                                    Toast.LENGTH_LONG
                                )
                                    .show()
                                loadingDialog.dismiss()
                                val intent = Intent(this, MainActivity::class.java)
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                startActivity(intent)
                                finish()
                            } else {
                                loadingDialog.dismiss()
                                Toast.makeText(
                                    this,
                                    task2.exception?.toString() ?: "Error",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                } else {
                    loadingDialog.dismiss()
                    Toast.makeText(
                        this,
                        task1.exception?.toString() ?: "Error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
    }

    override fun onDestroy() {
        stopService(Intent(this, PayPalService::class.java))
        super.onDestroy()
    }

    // Rest of your existing code remains the same...
    private fun quantityCheck() {
        binding.txtQuality.text = quantityCount.toString()
        if (quantityCount > 0) {
            binding.txtTotalPrice.text = "Rs." + (price * quantityCount).toString()
        } else {
            Toast.makeText(this, "Please Select at least 1 seat", Toast.LENGTH_LONG).show()
        }
    }

    private fun check(
        moviename: String,
        loadingDialog: Dialog,
        dateString: String,
        radioStr: String,
        cinema_name: String
    ) {
        loadingDialog.show()
        FirebaseFirestore.getInstance().collection("Tickets")
            .document(moviename)
            .collection("Users")
            .get().addOnSuccessListener { queryDocumentSnapshots ->
                if (!queryDocumentSnapshots.isEmpty) {
                    val list = queryDocumentSnapshots.documents
                    for (documentList in list) {
                        if (dateString == documentList.get("date").toString() &&
                            radioStr == documentList.get("time").toString() &&
                            cinema_name == documentList.get("cinema_name").toString()
                        ) {
                            val resultSeating = documentList.get("seating_no").toString()
                            val lstValues: List<String> = resultSeating.split(",").map { it.trim() }
                            Log.d("lst", lstValues.toString())
                            lstValues.forEach {
                                when {
                                    "A" == it[0].toString() -> {
                                        val result: Int = it[1].toString().toInt()
                                        col_text_view_array_1!![result]!!.isEnabled = false
                                        col_text_view_array_1!![result]!!.background =
                                            ResourcesCompat.getDrawable(
                                                resources,
                                                R.drawable.button_default_set_dialog_outline,
                                                null
                                            )
                                    }
                                    "B" == it[0].toString() -> {
                                        val result: Int = it[1].toString().toInt()
                                        col_text_view_array_2!![result]!!.isEnabled = false
                                        col_text_view_array_2!![result]!!.background =
                                            ResourcesCompat.getDrawable(
                                                resources,
                                                R.drawable.button_default_set_dialog_outline,
                                                null
                                            )
                                    }
                                    "C" == it[0].toString() -> {
                                        val result: Int = it[1].toString().toInt()
                                        col_text_view_array_3!![result]!!.isEnabled = false
                                        col_text_view_array_3!![result]!!.background =
                                            ResourcesCompat.getDrawable(
                                                resources,
                                                R.drawable.button_default_set_dialog_outline,
                                                null
                                            )
                                    }
                                    "D" == it[0].toString() -> {
                                        val result: Int = it[1].toString().toInt()
                                        col_text_view_array_4!![result]!!.isEnabled = false
                                        col_text_view_array_4!![result]!!.background =
                                            ResourcesCompat.getDrawable(
                                                resources,
                                                R.drawable.button_default_set_dialog_outline,
                                                null
                                            )
                                    }
                                    "E" == it[0].toString() -> {
                                        val result: Int = it[1].toString().toInt()
                                        col_text_view_array_5!![result]!!.isEnabled = false
                                        col_text_view_array_5!![result]!!.background =
                                            ResourcesCompat.getDrawable(
                                                resources,
                                                R.drawable.button_default_set_dialog_outline,
                                                null
                                            )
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

    private fun textResult(
        rowName: String,
        col_text_view_array: Array<TextView?>
    ): java.lang.StringBuilder {
        val row_result = StringBuilder()
        for (i in 0 until textViewCount) {
            if (col_text_view_array[i]!!.isSelected) {
                row_result.append("$rowName$i,")
            }
        }
        return row_result
    }

    private fun setBackgroundTextView(textViewArray: Array<TextView?>?, i: Int) {
        if (textViewArray!![i]!!.isSelected) {
            textViewArray[i]!!.background = ResourcesCompat.getDrawable(
                resources,
                R.drawable.button_light_set_dialog_outline,
                null
            )

        } else {
            textViewArray[i]!!.background =
                ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)

        }
    }
}

// Add this class in the same file or separate file
data class ProductObj(
    val name: String,
    val price: Double,
    val price_type: String
)