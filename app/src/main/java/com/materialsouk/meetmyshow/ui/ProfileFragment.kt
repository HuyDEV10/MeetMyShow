package com.materialsouk.meetmyshow.ui

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.materialsouk.meetmyshow.R
import com.materialsouk.meetmyshow.databinding.FragmentProfileBinding
import com.materialsouk.meetmyshow.viewmodel.ProfileViewModel

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var loadingDialog: Dialog

    // ✅ THÊM: Khai báo ProfileViewModel
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)

        setupLoadingDialog()
        observeViewModel()
        viewModel.loadProfile()

        return binding.root
    }

    private fun setupLoadingDialog() {
        loadingDialog = Dialog(requireContext()).apply {
            setContentView(R.layout.loading_layout)
            setCancelable(false)
        }
    }

    private fun observeViewModel() {
        // ✅ SỬA: Điều khiển hiển thị loadingDialog dựa theo trạng thái ViewModel từ file md mục 6.5
        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) loadingDialog.show() else loadingDialog.dismiss() }

        viewModel.userData.observe(viewLifecycleOwner) { data ->
            data?.let {
                binding.edUserName.setText(it["username"]?.toString().orEmpty())
                binding.edEmailId.setText(it["email_id"]?.toString().orEmpty())
                binding.edPhoneNum.setText(it["phone_no"]?.toString().orEmpty())
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { msg -> msg?.let { showToast(it) } }
        viewModel.notLoggedIn.observe(viewLifecycleOwner) { if (it == true) handleUserNotLoggedIn() }
    }

    private fun handleUserNotLoggedIn() {
        showToast("User not logged in!")
        // Thực hiện logic chuyển hướng sang LoginActivity nếu cần thiết
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}