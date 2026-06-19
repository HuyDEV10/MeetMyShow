package com.materialsouk.meetmyshow.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.materialsouk.meetmyshow.adapters.MovieAdapter
import com.materialsouk.meetmyshow.databinding.FragmentHomeBinding
import com.materialsouk.meetmyshow.models.MoviesItem
import com.materialsouk.meetmyshow.viewmodel.HomeViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var movieAdapter: MovieAdapter
    private var movieList: ArrayList<MoviesItem> = arrayListOf()

    // ✅ THÊM: Khai báo HomeViewModel
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        setHasOptionsMenu(true)

        // ✅ THÊM: Đăng ký observe và yêu cầu load data phim
        observeViewModel()
        viewModel.loadMovies()

        return binding.root
    }

    private fun observeViewModel() {
        // ✅ SỬA: Đồng bộ trạng thái ẩn/hiện progressBar theo file md mục 6.3
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.movies.observe(viewLifecycleOwner) { movies ->
            movieList = ArrayList(movies)
            movieAdapter = MovieAdapter(requireContext(), movieList)
            binding.movieRecyclerView.adapter = movieAdapter
            movieAdapter.notifyDataSetChanged()
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            msg?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}