package com.example.finalproject

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

class CourseRepository {
    private val db = FirebaseFirestore.getInstance()
    // 注意: 在實際應用中，您可能需要從 FirebaseAuth 取得當前用戶 ID
    private val userId: String = FirebaseAuth.getInstance().currentUser?.uid ?: "test_user_id"
    private val coursesCollection = db.collection("users").document(userId).collection("courses")

    // 使用 StateFlow 讓 ViewModel 觀察課程列表的變化
    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses

    private var courseListener: ListenerRegistration? = null

    /**
     * 啟動 Firestore 實時監聽器
     */
    fun startListeningForCourses() {
        // 確保只啟動一次
        if (courseListener != null) return

        courseListener = coursesCollection
            .orderBy("dayOfWeek") // 根據星期排序
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    // 處理錯誤
                    _courses.value = emptyList()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val courseList = snapshot.toObjects(Course::class.java)
                    _courses.value = courseList // 更新 StateFlow
                }
            }
    }

    /**
     * 停止 Firestore 監聽器 (在 ViewModel onCleared 時調用)
     */
    fun stopListeningForCourses() {
        courseListener?.remove()
        courseListener = null
    }

    /**
     * 新增或更新課程到 Firestore
     */
    suspend fun addCourse(course: Course) {
        // Firestore 會自動生成 Document ID
        coursesCollection.add(course).await()
    }

    /**
     * 從 Firestore 刪除課程
     */
    suspend fun deleteCourse(courseId: String) {
        coursesCollection.document(courseId).delete().await()
    }
}