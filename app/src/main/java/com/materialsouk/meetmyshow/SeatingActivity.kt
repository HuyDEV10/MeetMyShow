package com.materialsouk.meetmyshow

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import androidx.activity.result.contract.ActivityResultContracts
import com.google.firebase.auth.FirebaseAuth
import com.materialsouk.meetmyshow.databinding.ActivitySeatingBinding
import com.materialsouk.meetmyshow.viewmodel.SeatingViewModel
import java.util.UUID

class SeatingActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeatingBinding
    private lateinit var loadingDialog: Dialog

    // Mảng lưu TextView của các hàng ghế từ Project gốc của bạn
    private var col_text_view_array_1 = ArrayList<TextView?>()
    private var col_text_view_array_2 = ArrayList<TextView?>()
    private var col_text_view_array_3 = ArrayList<TextView?>()
    private var col_text_view_array_4 = ArrayList<TextView?>()
    private var col_text_view_array_5 = ArrayList<TextView?>()

    private var dateString: String = ""
    private var rbString: String = ""

    // ✅ THÊM: Khai báo SeatingViewModel thay thế các hàm check() thủ công
    private val viewModel: SeatingViewModel by viewModels()

    // ✅ THÊM: Launcher để nhận kết quả từ PayPalWebActivity
    private val paypalLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            onPaymentSuccess()
        } else {
            Toast.makeText(this, "Payment Cancelled or Failed", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_seating)

        dateString = intent.getStringExtra("date").orEmpty()
        rbString = intent.getStringExtra("time").orEmpty()
        pricePerSeat = intent.getIntExtra("price", 100)

        setupLoadingDialog()
        initializeSeatArrays() // Hàm ánh xạ ID nút ghế cũ của bạn
        observeViewModel()

        setupDateAndTimePickers()

        binding.buyBtn.setOnClickListener {
            if (selectedSeatsList.isEmpty()) {
                Toast.makeText(this, "Please select at least one seat", Toast.LENGTH_SHORT).show()
            } else {
                startPayPalPayment()
            }
        }

        // ✅ SỬA: Gọi qua ViewModel kiểm tra ghế trống
        checkSeats()
    }

    private fun setupDateAndTimePickers() {
        binding.pickDateBtn.setOnClickListener {
            val datePicker = com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
                .setTitleText("Chọn ngày")
                .setSelection(com.google.android.material.datepicker.MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val formatter = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                dateString = formatter.format(java.util.Date(selection))
                binding.pickDateBtn.text = dateString
                resetSelectionAndCheckSeats()
            }
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }

        binding.radioGroup.setOnCheckedChangeListener { group, checkedId ->
            val radioButton = group.findViewById<android.widget.RadioButton>(checkedId)
            rbString = radioButton.text.toString()
            resetSelectionAndCheckSeats()
        }

        // Initialize with default values if empty
        if (dateString.isEmpty()) {
            val formatter = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            dateString = formatter.format(java.util.Date())
            binding.pickDateBtn.text = dateString
        } else {
            binding.pickDateBtn.text = dateString
        }

        if (rbString.isEmpty()) {
            val checkedId = binding.radioGroup.checkedRadioButtonId
            if (checkedId != -1) {
                val radioButton = binding.radioGroup.findViewById<android.widget.RadioButton>(checkedId)
                rbString = radioButton.text.toString()
            }
        }
    }

    private fun resetSelectionAndCheckSeats() {
        selectedSeatsList.clear()
        updateBookingSummary()
        // Reset seat backgrounds to default
        val allSeatArrays = listOf(
            col_text_view_array_1,
            col_text_view_array_2,
            col_text_view_array_3,
            col_text_view_array_4,
            col_text_view_array_5
        )
        allSeatArrays.forEach { row ->
            row.forEach { textView ->
                textView?.isEnabled = true
                textView?.background = ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
            }
        }
        checkSeats()
    }

    private fun setupLoadingDialog() {
        loadingDialog = Dialog(this).apply {
            setContentView(R.layout.loading_layout)
            setCancelable(false)
        }
    }

    private fun initializeSeatArrays() {
        // Map Row A
        binding.rowLayoutA.apply {
            col_text_view_array_1.add(columnText1)
            col_text_view_array_1.add(columnText2)
            col_text_view_array_1.add(columnText3)
            col_text_view_array_1.add(columnText4)
            col_text_view_array_1.add(columnText5)
            col_text_view_array_1.add(columnText6)
            col_text_view_array_1.add(columnText7)
            col_text_view_array_1.add(columnText8)
        }
        // Map Row B
        binding.rowLayoutB.apply {
            col_text_view_array_2.add(columnText1)
            col_text_view_array_2.add(columnText2)
            col_text_view_array_2.add(columnText3)
            col_text_view_array_2.add(columnText4)
            col_text_view_array_2.add(columnText5)
            col_text_view_array_2.add(columnText6)
            col_text_view_array_2.add(columnText7)
            col_text_view_array_2.add(columnText8)
        }
        // Map Row C
        binding.rowLayoutC.apply {
            col_text_view_array_3.add(columnText1)
            col_text_view_array_3.add(columnText2)
            col_text_view_array_3.add(columnText3)
            col_text_view_array_3.add(columnText4)
            col_text_view_array_3.add(columnText5)
            col_text_view_array_3.add(columnText6)
            col_text_view_array_3.add(columnText7)
            col_text_view_array_3.add(columnText8)
        }
        // Map Row D
        binding.rowLayoutD.apply {
            col_text_view_array_4.add(columnText1)
            col_text_view_array_4.add(columnText2)
            col_text_view_array_4.add(columnText3)
            col_text_view_array_4.add(columnText4)
            col_text_view_array_4.add(columnText5)
            col_text_view_array_4.add(columnText6)
            col_text_view_array_4.add(columnText7)
            col_text_view_array_4.add(columnText8)
        }
        // Map Row E
        binding.rowLayoutE.apply {
            col_text_view_array_5.add(columnText1)
            col_text_view_array_5.add(columnText2)
            col_text_view_array_5.add(columnText3)
            col_text_view_array_5.add(columnText4)
            col_text_view_array_5.add(columnText5)
            col_text_view_array_5.add(columnText6)
            col_text_view_array_5.add(columnText7)
            col_text_view_array_5.add(columnText8)
        }

        setupSeatClickListeners()
    }

    private fun setupSeatClickListeners() {
        val allRows = listOf(
            col_text_view_array_1 to "A",
            col_text_view_array_2 to "B",
            col_text_view_array_3 to "C",
            col_text_view_array_4 to "D",
            col_text_view_array_5 to "E"
        )

        allRows.forEach { (row, prefix) ->
            row.forEachIndexed { index, textView ->
                textView?.setOnClickListener {
                    toggleSeatSelection(textView, "$prefix$index")
                }
            }
        }
    }

    private val selectedSeatsList = mutableListOf<String>()
    private var pricePerSeat = 100 // Giả sử mặc định là 100

    private fun toggleSeatSelection(textView: TextView, seatId: String) {
        if (selectedSeatsList.contains(seatId)) {
            selectedSeatsList.remove(seatId)
            textView.background = ResourcesCompat.getDrawable(resources, R.drawable.button_outline, null)
        } else {
            selectedSeatsList.add(seatId)
            textView.background = ResourcesCompat.getDrawable(resources, R.drawable.button_light_set_dialog_outline, null)
        }
        updateBookingSummary()
    }

    private fun updateBookingSummary() {
        val count = selectedSeatsList.size
        binding.txtQuality.text = count.toString()
        val total = count * pricePerSeat
        binding.txtTotalPrice.text = "Rs. $total"
        binding.txtPrice.text = "Rs. $pricePerSeat"
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { if (it) loadingDialog.show() else loadingDialog.dismiss() }

        // ✅ Đổi màu & Khóa ghế đã bán dựa theo phản hồi LiveData
        viewModel.bookedSeats.observe(this) { seats ->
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
                        if (col in 0 until it.size) {
                            it[col]?.isEnabled = false
                            it[col]?.background = ResourcesCompat.getDrawable(
                                resources,
                                R.drawable.button_default_set_dialog_outline,
                                null
                            )
                        }
                    }
                }
            }
        }

        // ✅ Nhận tín hiệu lưu vé thành công, dọn dẹp Stack và về MainActivity
        viewModel.ticketSaved.observe(this) { saved ->
            if (saved == true) {
                Toast.makeText(this, "Ticket Booked Successfully!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                })
                finish()
            }
        }

        viewModel.errorMessage.observe(this) { msg ->
            msg?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }
    }

    private fun checkSeats() {
        val movieName = intent.getStringExtra("movie_name") ?: return
        val cinemaName = intent.getStringExtra("cinema_name") ?: return
        // ✅ SỬA: gọi qua ViewModel
        viewModel.checkBookedSeats(movieName, dateString, rbString, cinemaName)
    }

    private fun startPayPalPayment() {
        val totalAmount = (selectedSeatsList.size * pricePerSeat).toDouble()
        // Chuyển đổi từ Rs sang USD (giả định 1 USD = 80 Rs) vì PayPal Sandbox thường dùng USD
        val amountInUsd = String.format("%.2f", totalAmount / 80.0)

        val intent = Intent(this, PayPalWebActivity::class.java).apply {
            putExtra(PayPalWebActivity.EXTRA_AMOUNT, amountInUsd)
        }
        paypalLauncher.launch(intent)
    }

    // ✅ SỬA: Hàm kích hoạt sau khi cổng thanh toán phản hồi thành công
    private fun onPaymentSuccess() {
        Toast.makeText(this, "Payment Successful!", Toast.LENGTH_LONG).show()

        val seatingStr = buildSeatingString() // Hàm duyệt UI lấy chuỗi ghế đang chọn của bạn
        val movieName = intent.getStringExtra("movie_name").orEmpty()
        val id = UUID.randomUUID().toString()
        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        val data: HashMap<String, Any> = hashMapOf(
            "id" to id,
            "movie_name" to movieName,
            "cinema_name" to intent.getStringExtra("cinema_name").orEmpty(),
            "cinema_location" to intent.getStringExtra("cinema_location").orEmpty(),
            "quantity" to selectedSeatsList.size.toString(),
            "price" to pricePerSeat.toString(),
            "total_price" to (selectedSeatsList.size * pricePerSeat).toString(),
            "date" to dateString,
            "time" to rbString,
            "seating_no" to seatingStr,
            "banner_image_url" to intent.getStringExtra("banner_image_url").orEmpty(),
            "user_id" to uid
        )

        // ✅ SỬA: Gửi sang ViewModel lưu trữ, không gọi Firestore trực tiếp tại View nữa
        viewModel.saveTicket(data, movieName)
    }

    private fun buildSeatingString(): String {
        return selectedSeatsList.joinToString(", ")
    }
}