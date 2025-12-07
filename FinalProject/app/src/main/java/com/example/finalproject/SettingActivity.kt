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

    private lateinit var binding: ActivitySettingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

//        binding = ActivitySettingBinding.inflate(layoutInflater)
//        setContentView(binding.root)

        setContentView(R.layout.activity_setting)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


//        binding.imageSettingButton.setOnClickListener {
//           startActivity(Intent(this, Class::class.java))
//            finish()  // 結束當前 Activity，自動回到上一頁
//        }
        val imageButton = findViewById<ImageButton>(R.id.imageSettingButton)

        imageButton.setOnClickListener {
            finish()
        }
    }
}