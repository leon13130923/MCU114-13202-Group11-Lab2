package com.example.finalproject

import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.finalproject.databinding.ActivityAddBinding
import com.example.finalproject.databinding.ActivitySettingBinding

class SettingActivity : AppCompatActivity() {

    // 建議啟用 ViewBinding 以便於存取視圖
    private lateinit var binding: ActivitySettingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        // 啟用 ViewBinding
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        setContentView(R.layout.activity_setting)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        // 使用 Binding 存取按鈕，實現返回功能
        binding.imageSettingButton.setOnClickListener {
            finish() // 結束當前 Activity，返回到 ClassActivity
        }

    }
}