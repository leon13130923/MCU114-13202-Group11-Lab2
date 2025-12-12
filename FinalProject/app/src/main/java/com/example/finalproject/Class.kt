package com.example.finalproject

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
//import android.widget.Toolbar
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope

import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class Class : AppCompatActivity() {


    // 引入 UserInfoViewModel 來獲取用戶資料
    private val userInfoViewModel: UserInfoViewModel by viewModels()

    // 引入 CourseViewModel 來處理課程資料 (新增)
    private val courseViewModel: CourseViewModel by viewModels()


    // 使用 ActivityResultLauncher

    // 專門用來接收 AddActivity 返回的課程資料
    private val addCourseLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // 取得返回的課程資料
            val course = result.data?.getParcelableExtra<Course>("course")

            if (course != null) {
                // 顯示在課表上
                displayCourseOnTimetable(course)
                Toast.makeText(this, "課程「${course.courseName}」已新增", Toast.LENGTH_SHORT).show()
            }
        }
    }




    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_class)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. 找到 Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)

        // 2. 設定為 ActionBar
        setSupportActionBar(toolbar)

        // 3. 設置 UserInfoViewModel 觀察者
        setupUserInfoObserver()

        // 4. 設置課程數據觀察者 (新增)
        setupCourseObserver()
    }

    /**
     * 設置課程數據觀察者 (新增)
     */
    private fun setupCourseObserver() {
        // 使用 lifecycleScope 協程觀察 courses flow
        lifecycleScope.launch {
            courseViewModel.courses.collectLatest { courses ->
                // 每當 Firestore 數據變化時，重新繪製整個課表
                clearTimetable() // 必須先清空舊的課程
                courses.forEach { course ->
                    displayCourseOnTimetable(course)
                }
            }
        }
    }

    /**
     * 清空課表 (新增)
     */
    private fun clearTimetable() {
        // 清空所有可能包含課程的 TextView
        // 假設你的課表範圍是 1-5 節, 周一(1)到周五(5)
        for (period in 1..10) { // 假設最多有 10 節課
            for (day in 1..5) {
                val cellId = resources.getIdentifier(
                    "cell_${period}_${day}",
                    "id",
                    packageName
                )
                findViewById<TextView>(cellId)?.apply {
                    text = ""
                    setBackgroundColor(Color.TRANSPARENT) // 或者你預設的背景色，通常是透明或白色
                    setOnClickListener(null)
                }
            }
        }
    }

    //    將課程顯示在課表的對應位置
    private fun displayCourseOnTimetable(course: Course) {
        // 在對應的節次範圍內顯示課程
        for (period in course.startPeriod..course.endPeriod) {
            // ... (略, 保持 cellId 取得邏輯)
            val cellId = resources.getIdentifier(
                "cell_${period}_${course.dayOfWeek}",
                "id",
                packageName
            )

            findViewById<TextView>(cellId)?.apply {
                // ... (略, 保持文字和顏色設置)
                text = course.courseName

                // 設置背景顏色
                setBackgroundColor(Color.parseColor(course.color))

                // 設置文字大小和顏色
                textSize = 12f
                setTextColor(Color.BLACK)

                // 設置點擊事件,顯示課程詳細資訊
                setOnClickListener {
                    showCourseDetails(course)
                }
            }
        }
    }

    // 顯示課程詳細資訊的對話框 (修改: 刪除時使用 ViewModel)
    private fun showCourseDetails(course: Course) {
        // ... (略, 保持 message 構建邏輯)
        val message = """
            課程名稱: ${course.courseName}
            授課老師: ${course.teacher}
            上課教室: ${course.classroom}
            上課時間: 周${getDayName(course.dayOfWeek)} 第${course.startPeriod}-${course.endPeriod}節
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("課程資訊")
            .setMessage(message)
            .setPositiveButton("確定", null)
            .setNegativeButton("刪除") { _, _ ->
                // 調用新的刪除方法
                deleteCourse(course)
            }
            .show()
    }

    /**
     * 刪除課程 (從 Firestore 移除, UI 透過觀察者自動更新)
     */
    private fun deleteCourse(course: Course) {
        // 使用 ViewModel 刪除 Firestore 中的課程
        courseViewModel.deleteCourse(course.id) // 透過 ID 刪除

        // UI 會因為 Firestore 數據更新 -> ViewModel 更新 -> Observer 觸發 -> clearTimetable -> 重新繪製, 自動處理
        Toast.makeText(this, "正在刪除課程「${course.courseName}」...", Toast.LENGTH_SHORT).show()
    }

    /**
     * 設置 ViewModel 觀察者，用於顯示用戶姓名
     */
    private fun setupUserInfoObserver() {
        userInfoViewModel.name.observe(this) { name ->
            // 當 ViewModel 中的 'name' 更新時，這裡會自動執行
            //tvUserGreeting.text = "歡迎, $name" // 顯示歡迎訊息
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.timetable_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_add_course -> {
                // 使用 ActivityResultLauncher 啟動 AddActivity (需要接收課程資料)
                val intent = Intent(this, AddActivity::class.java)
                addCourseLauncher.launch(intent)
            }
            R.id.action_friends -> {
                // 使用 ActivityResultLauncher 啟動 Activity
                startActivity(Intent(this, TaskDisplayActivity::class.java))
            }
            R.id.action_setting -> {
                // 直接啟動 SettingActivity
                // 數據更新交由 ViewModel/Firestore 處理
                startActivity(Intent(this, SettingActivity::class.java))


            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

//    將課程顯示在課表的對應位置
//    private fun displayCourseOnTimetable(course: Course) {
//        // 在對應的節次範圍內顯示課程
//        for (period in course.startPeriod..course.endPeriod) {
//            // 動態取得對應的 TextView ID (格式: cell_節次_星期)
//            val cellId = resources.getIdentifier(
//                "cell_${period}_${course.dayOfWeek}",
//                "id",
//                packageName
//            )
//
//            findViewById<TextView>(cellId)?.apply {
//                // 顯示課程名稱
//                text = course.courseName
//
//                // 如果想顯示更多資訊,可以這樣:
//                // text = "${course.courseName}\n${course.teacher}\n${course.classroom}"
//
//                // 設置背景顏色
//                setBackgroundColor(Color.parseColor(course.color))
//
//                // 設置文字大小和顏色
//                textSize = 12f
//                setTextColor(Color.BLACK)
//
//                // 設置點擊事件,顯示課程詳細資訊
//                setOnClickListener {
//                    showCourseDetails(course)
//                }
//            }
//        }
//    }


    // 顯示課程詳細資訊的對話框
//    private fun showCourseDetails(course: Course) {
//        val message = """
//            課程名稱: ${course.courseName}
//            授課老師: ${course.teacher}
//            上課教室: ${course.classroom}
//            上課時間: 周${getDayName(course.dayOfWeek)} 第${course.startPeriod}-${course.endPeriod}節
//        """.trimIndent()
//
//        AlertDialog.Builder(this)
//            .setTitle("課程資訊")
//            .setMessage(message)
//            .setPositiveButton("確定", null)
//            .setNegativeButton("刪除") { _, _ ->
//                deleteCourse(course)
//            }
//            .show()
//    }

    /**
     * 刪除課程 (從課表移除)
     */
//    private fun deleteCourse(course: Course) {
//        for (period in course.startPeriod..course.endPeriod) {
//            val cellId = resources.getIdentifier(
//                "cell_${period}_${course.dayOfWeek}",
//                "id",
//                packageName
//            )
//
//            findViewById<TextView>(cellId)?.apply {
//                text = ""
//                setBackgroundColor(Color.WHITE)
//                setOnClickListener(null)
//            }
//        }
//
//        Toast.makeText(this, "已刪除課程「${course.courseName}」", Toast.LENGTH_SHORT).show()
//    }

    /**
     * 將數字轉換為星期名稱
     */
    private fun getDayName(day: Int): String {
        return when (day) {
            1 -> "一"
            2 -> "二"
            3 -> "三"
            4 -> "四"
            5 -> "五"
            else -> "?"
        }
    }

}


// 3. 啟動 Fragment
//        supportFragmentManager.beginTransaction()
//            .replace(R.id.fragmentContainer, TimetableFragment())
//            .commit()
