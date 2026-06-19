// repository/OrderRepository.kt
package com.materialsouk.meetmyshow.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.materialsouk.meetmyshow.models.OrderItem
import java.util.UUID

class OrderRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Lấy danh sách vé của user (giống OrderListFragment cũ)
    fun getUserOrders(
        onSuccess: (List<OrderItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("User_Tickets")
            .document(uid)
            .collection("Users")
            .get()
            .addOnSuccessListener { snapshot ->
                val orders = snapshot.map { doc ->
                    OrderItem(
                        doc["id"].toString(),
                        doc["banner_image_url"].toString(),
                        doc["movie_name"].toString(),
                        doc["cinema_name"].toString(),
                        doc["cinema_location"].toString(),
                        doc["quantity"].toString(),
                        doc["price"].toString(),
                        doc["total_price"].toString(),
                        doc["date"].toString(),
                        doc["time"].toString(),
                        doc["seating_no"].toString()
                    )
                }
                onSuccess(orders)
            }
            .addOnFailureListener { onError(it.message ?: "Error") }
    }

    // Kiểm tra ghế đã đặt (giống SeatingActivity.check() cũ)
    fun getBookedSeats(
        movieName: String,
        date: String,
        time: String,
        cinemaName: String,
        onSuccess: (List<String>) -> Unit
    ) {
        firestore.collection("Tickets")
            .document(movieName).collection("Users").get()
            .addOnSuccessListener { snapshots ->
                val bookedSeats = mutableListOf<String>()
                for (doc in snapshots.documents) {
                    if (date == doc.get("date").toString() &&
                        time == doc.get("time").toString() &&
                        cinemaName == doc.get("cinema_name").toString()
                    ) {
                        val seats = doc.get("seating_no").toString()
                            .split(",").map { it.trim() }
                        bookedSeats.addAll(seats)
                    }
                }
                onSuccess(bookedSeats)
            }
    }

    // Lưu vé sau thanh toán (giống SeatingActivity.onPaymentSuccess() cũ)
    fun saveTicket(
        data: HashMap<String, Any>,
        movieName: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val id = data["id"].toString()
        val uid = auth.currentUser?.uid ?: return

        firestore.collection("Tickets").document(movieName)
            .collection("Users").document(id).set(data)
            .addOnCompleteListener { task1 ->
                if (task1.isSuccessful) {
                    firestore.collection("User_Tickets")
                        .document(uid)
                        .collection("Users").document(id).set(data)
                        .addOnCompleteListener { task2 ->
                            if (task2.isSuccessful) onSuccess()
                            else onError(task2.exception?.message ?: "Error")
                        }
                } else {
                    onError(task1.exception?.message ?: "Error")
                }
            }
    }
}