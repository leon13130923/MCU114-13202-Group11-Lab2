package com.example.finalproject



import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.finalproject.Course // *** 修正點：直接引用您已有的 Course 類別 ***

// CourseSelectionViewModel.kt
class CourseSelectionViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    private val _courses = MutableLiveData<List<Course>>()
    val courses: LiveData<List<Course>> = _courses

    init {
        fetchCourses()
    }

    private fun fetchCourses() {
        if (userId == null) return
        db.collection("users").document(userId).collection("courses")
            .get()
            .addOnSuccessListener { snapshot ->
                // *** 修正點：直接使用 doc.toObject(Course::class.java) ***
                // 由於您的 Course 類別已經有了 @DocumentId val id，Firestore 會自動填充它
                val courseList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Course::class.java)
                }
                _courses.value = courseList
            }
            .addOnFailureListener { e ->
                Log.e("CourseVM", "Error fetching courses", e)
            }
    }
}