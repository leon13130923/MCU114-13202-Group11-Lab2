package com.example.finalproject

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName

data class Task(
    // Firestore 自動產生的文件 ID
    @DocumentId
    val taskId: String? = null,
    // 任務名稱
    val taskName: String = "",
    // 任務截止日期 (使用 Timestamp 儲存)
    val deadline: Timestamp? = null,
    // 任務所屬的課堂名稱 (用於顯示在列表)
    val courseName: String = "",
    // *** 修正點：使用 courseId 儲存課程 Document ID (即 Course.id) ***
    val courseId: String = "",
    // 是否完成
    @get:PropertyName("completed") // <--- 確保讀取時使用 "completed"
    var completed: Boolean = false, // <--- 屬性名稱也要統一
    // 任務建立時間
    val createdAt: Timestamp? = Timestamp.now()
)
