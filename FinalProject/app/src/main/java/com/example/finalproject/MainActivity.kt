package com.example.finalproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.finalproject.databinding.ActivityMainBinding
import com.example.finalproject.databinding.ActivityTestBinding
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

//        setContentView(R.layout.activity_main)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. 初始化 Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 2.【關鍵修改】檢查使用者是否已登入
//        if (auth.currentUser != null) {
//            Log.d("MainActivity", "使用者已登入，直接跳轉課表")
//            navigateToScheduleActivity()
//            return // ⚠️ 重要：直接結束 onCreate，不執行下面的 UI 初始化
//        }

        // --- 以下是「未登入」才會執行的程式碼 (原本的 UI 設定) ---

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // 預設顯示登入頁面
        if (savedInstanceState == null) {
            loadFragment(LoginFragment())  // ← 初始載入登入頁面
        }

        // 👇 這裡就是 TabLayout 的點擊事件！
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadFragment(LoginFragment())      // ← 點擊「登入」Tab
                    1 -> loadFragment(RegisterFragment())   // ← 點擊「註冊」Tab
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

    }

    // 👇 新增：跳轉到課表 Activity 的方法
    private fun navigateToScheduleActivity() {
        // 假設你的課表頁面叫做 ScheduleActivity (請依實際名稱修改)
        val intent = Intent(this, Class::class.java)
        startActivity(intent)
        finish() // 關閉 MainActivity，這樣按返回鍵就不會回到登入/註冊頁
    }

    // 👇 切換 Fragment 的方法
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }
}


//        binding = ActivityMainBinding.inflate(layoutInflater)
//        setContentView(binding.root)