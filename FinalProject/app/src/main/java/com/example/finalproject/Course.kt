package com.example.finalproject



import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import com.google.firebase.firestore.DocumentId

@Parcelize
data class Course(
//    val id: String = System.currentTimeMillis().toString(),

    // 讓 Firestore 自動填入 Document ID
    @DocumentId
    val id: String = "",
    val userId: String = "", // 追蹤課程屬於哪個用戶 (未來多用戶功能需要)
    val courseName: String = "",
    val classroom: String = "",
    val teacher: String = "",
    val dayOfWeek: Int = 0,        // 1-5 代表周一到周五
    val startPeriod: Int = 0,      // 1-14
    val endPeriod: Int = 0,        // 1-14
    val color: String = "#BBDEFB"
) : Parcelable {
    // 必需提供一個無參數的建構子給 Firestore 使用
    constructor() : this("")
}



