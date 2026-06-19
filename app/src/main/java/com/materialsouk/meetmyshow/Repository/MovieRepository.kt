// repository/MovieRepository.kt
package com.materialsouk.meetmyshow.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.materialsouk.meetmyshow.models.MoviesItem

class MovieRepository {
    private val database = FirebaseDatabase.getInstance()

    // Lấy danh sách phim từ Realtime Database (giống HomeFragment cũ)
    fun getMovies(
        onSuccess: (List<MoviesItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        database.getReference("Movie").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val movieList = mutableListOf<MoviesItem>()
                var count = 0
                for (i in snapshot.children) {
                    count += 1
                    val started = (i.child("started").value as? Boolean) ?: false
                    movieList.add(
                        MoviesItem(
                            count.toString(),
                            i.child("about_movie").value.toString(),
                            i.child("banner_image_url").value.toString(),
                            i.child("cover_image_url").value.toString(),
                            i.child("languages").value.toString(),
                            i.child("movie_duration").value.toString(),
                            i.child("movie_name").value.toString(),
                            i.child("rating/no_of_ratings").value.toString(),
                            i.child("release_date").value.toString(),
                            started
                        )
                    )
                }
                onSuccess(movieList)
            }

            override fun onCancelled(error: DatabaseError) {
                onError("Something Wrong!!")
            }
        })
    }
}