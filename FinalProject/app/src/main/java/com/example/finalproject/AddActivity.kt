package com.example.finalproject

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.finalproject.databinding.ActivityAddBinding
import com.example.finalproject.databinding.ActivityMainBinding
import com.google.android.material.tabs.TabLayout
import androidx.activity.viewModels // 新增

class AddActivity : AppCompatActivity() , AddCourseFragment.OnCourseAddedListener{   // 保持介面實作



    private lateinit var binding: ActivityAddBinding

    // 引入 ViewModel (新增)
    private val courseViewModel: CourseViewModel by viewModels()

    private lateinit var imgButton: ImageButton  // 返回按鈕

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAddBinding.inflate(layoutInflater)
        setContentView(binding.root)

//        setContentView(R.layout.activity_add)    ,   findViewById(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        binding.imageAddButton.setOnClickListener {
//            startActivity(Intent(this, Class::class.java))
            finish()  // 結束當前 Activity，自動回到上一頁
        }




        // 預設顯示登入頁面
        if (savedInstanceState == null) {
            loadFragment(AddCourseFragment())  // ← 初始載入登入頁面
        }

        // 👇 這裡就是 TabLayout 的點擊事件！
        binding.tabAddLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadFragment(AddCourseFragment())      // ← 點擊「登入」Tab
                    1 -> loadFragment(AddTaskFragment())   // ← 點擊「註冊」Tab
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })


    }

    // 👇 切換 Fragment 的方法
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.addFragmentContainer.id, fragment)
            .commit()
    }

    // 實作 AddCourseFragment.OnCourseAddedListener 介面
    override fun onCourseAdded(course: Course) {

        // 這裡不再回傳課程，而是將儲存邏輯交給 ViewModel/Repository

        // 1. 將課程儲存到 Firestore (可以選擇在這裡調用 ViewModel)
        // courseViewModel.addCourse(course) // 也可以在 Fragment 裡調用

        // 2. 課程儲存成功後，設置 RESULT_OK
        setResult(RESULT_OK) // 不再需要傳遞 Intent data
        finish() // 關閉 AddActivity,返回 ClassActivity



    }
}




//        imgButton = findViewById<ImageButton>(R.id.imageAddButton);
//        imgButton.setOnClickListener {
//            startActivity(Intent(this, Class::class.java))
//        }


/*
// 將課程資料透過 Intent 返回給 ClassActivity
        val resultIntent = Intent().apply {
            putExtra("course", course) // 因為 Course 實作了 Parcelable,可以直接傳遞
        }

        setResult(RESULT_OK, resultIntent)
        finish() // 關閉 AddActivity,返回 ClassActivity
* */