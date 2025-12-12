package com.example.finalproject

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class CourseViewModel : ViewModel(){
    private val repository = CourseRepository()

    // 公開課程列表,讓 Activity/Fragment 觀察
    val courses = repository.courses

    init {
        // ViewModel 啟動時即開始監聽 Firestore 數據
        repository.startListeningForCourses()
    }

    /**
     * 將課程新增到 Firestore
     */
    fun addCourse(course: Course) = viewModelScope.launch {
        repository.addCourse(course)
    }

    /**
     * 從 Firestore 刪除課程
     */
    fun deleteCourse(courseId: String) = viewModelScope.launch {
        repository.deleteCourse(courseId)
    }

    override fun onCleared() {
        super.onCleared()
        // ViewModel 銷毀時停止監聽
        repository.stopListeningForCourses()
    }
}