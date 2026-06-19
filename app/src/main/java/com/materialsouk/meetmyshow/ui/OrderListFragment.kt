package com.materialsouk.meetmyshow.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.materialsouk.meetmyshow.adapters.OrderAdapter
import com.materialsouk.meetmyshow.databinding.FragmentOrderListBinding
import com.materialsouk.meetmyshow.viewmodel.OrderListViewModel

class OrderListFragment : Fragment() {

    private var _binding: FragmentOrderListBinding? = null
    private val binding get() = _binding!!

    // ✅ THÊM: Khai báo OrderListViewModel
    private val viewModel: OrderListViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOrderListBinding.inflate(inflater, container, false)

        // ✅ THÊM: Đăng ký lắng nghe state từ ViewModel
        observeViewModel()
        viewModel.loadOrders()

        return binding.root
    }

    private fun observeViewModel() {
        // ✅ SỬA: Đồng bộ trạng thái theo file md mục 6.4
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.orders.observe(viewLifecycleOwner) { orders ->
            val adapter = OrderAdapter(requireContext(), ArrayList(orders))
            binding.orderRecyclerView.adapter = adapter
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}