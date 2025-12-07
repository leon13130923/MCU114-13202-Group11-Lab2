package com.example.finalproject



import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Course(
    val id: String = System.currentTimeMillis().toString(),
    val courseName: String,
    val classroom: String,
    val teacher: String,
    val dayOfWeek: Int,        // 1-5 代表周一到周五
    val startPeriod: Int,      // 1-14
    val endPeriod: Int,        // 1-14
    val color: String = "#BBDEFB"
) : Parcelable


/*

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-parcelize")  // 添加這行
}
```

### 3. **確認資料傳遞流程**

**AddCourseFragment** → 按下「加入課堂」→ **傳遞 Course 物件** → **TimetableFragment** 接收並顯示

### 4. **測試流程**

1. 在 AddCourseFragment 填寫:
   - 課程名稱: 微積分
   - 教室: A101
   - 老師: 王老師
   - 星期: 周一
   - 開始節次: 第2節
   - 結束節次: 第3節

2. 點擊「加入課堂」

3. TimetableFragment 會在對應位置顯示課程資訊

## 完整程式碼結構
```
com.example.finalproject/
├── Course.kt                    // 課程資料類別 (需新增)
├── AddCourseFragment.kt         // 新增課程頁面 (已更新)
└── TimetableFragment.kt         // 課表顯示頁面 (已更新)


* */