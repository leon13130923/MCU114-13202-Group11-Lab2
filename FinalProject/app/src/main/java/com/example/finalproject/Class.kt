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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.appcompat.widget.Toolbar

import com.google.android.material.appbar.MaterialToolbar

class Class : AppCompatActivity() {

    // 使用 ActivityResultLauncher 取代 startActivityForResult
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
                // 直接跳轉,不需要返回資料
                startActivity(Intent(this, FriendsActivity::class.java))
            }
            R.id.action_setting -> {
                // 直接跳轉,不需要返回資料
                startActivity(Intent(this, SettingActivity::class.java))
            }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

//    將課程顯示在課表的對應位置
    private fun displayCourseOnTimetable(course: Course) {
        // 在對應的節次範圍內顯示課程
        for (period in course.startPeriod..course.endPeriod) {
            // 動態取得對應的 TextView ID (格式: cell_節次_星期)
            val cellId = resources.getIdentifier(
                "cell_${period}_${course.dayOfWeek}",
                "id",
                packageName
            )

            findViewById<TextView>(cellId)?.apply {
                // 顯示課程名稱
                text = course.courseName

                // 如果想顯示更多資訊,可以這樣:
                // text = "${course.courseName}\n${course.teacher}\n${course.classroom}"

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


    // 顯示課程詳細資訊的對話框
    private fun showCourseDetails(course: Course) {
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
                deleteCourse(course)
            }
            .show()
    }

    /**
     * 刪除課程 (從課表移除)
     */
    private fun deleteCourse(course: Course) {
        for (period in course.startPeriod..course.endPeriod) {
            val cellId = resources.getIdentifier(
                "cell_${period}_${course.dayOfWeek}",
                "id",
                packageName
            )

            findViewById<TextView>(cellId)?.apply {
                text = ""
                setBackgroundColor(Color.WHITE)
                setOnClickListener(null)
            }
        }

        Toast.makeText(this, "已刪除課程「${course.courseName}」", Toast.LENGTH_SHORT).show()
    }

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
