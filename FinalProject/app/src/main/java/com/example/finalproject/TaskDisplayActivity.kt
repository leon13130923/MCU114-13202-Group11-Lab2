package com.example.finalproject

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent

import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class TaskDisplayActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var taskAdapter: TaskAdapter

    // View References (匹配您的 activity_task_display.xml ID)
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvPendingTasks: TextView
    private lateinit var tvCompletedTasks: TextView
    private lateinit var emptyState: LinearLayout
    private lateinit var fabAddTask: FloatingActionButton
    private lateinit var backButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_task_display)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. 初始化 ViewModel
        viewModel = ViewModelProvider(this).get(TaskViewModel::class.java)

        // 2. 綁定 View
        recyclerView = findViewById(R.id.recyclerViewTasks)
        tvPendingTasks = findViewById(R.id.tvPendingTasks)
        tvCompletedTasks = findViewById(R.id.tvCompletedTasks)
        emptyState = findViewById(R.id.emptyState)
        fabAddTask = findViewById(R.id.fabAddTask)
        backButton = findViewById(R.id.imageTaskButton) // 頂部欄的返回按鈕

        // 3. 設定 Adapter 和 RecyclerView
        taskAdapter = TaskAdapter(
            taskList = mutableListOf(),
            toggleCompletion = { task -> viewModel.toggleTaskCompletion(task) },
            deleteTask = { task -> viewModel.deleteTask(task) } ,
            // *** 關鍵修改：設置新的點擊處理函數 ***
            onCheckboxClicked = { task, isChecked ->
                showCompletionConfirmationDialog(task, isChecked)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@TaskDisplayActivity)
            adapter = taskAdapter
        }

        // 4. 觀察 LiveData
        observeViewModel()

        // 5. 設置點擊事件
        fabAddTask.setOnClickListener {
            // 導航到 AddActivity，並指定要顯示 AddTaskFragment
            val intent = Intent(this, AddActivity::class.java) // 假設您的 Activity 名稱是 AddActivity
            intent.putExtra("SHOW_FRAGMENT", "TASK")
            startActivity(intent)
        }

        backButton.setOnClickListener {
            onBackPressed() // 返回到 ClassActivity
        }


    }

    // 處理彈出對話框邏輯
    private fun showCompletionConfirmationDialog(task: Task, targetState: Boolean) {
        val message = if (targetState) {
            "確定要將任務 [${task.taskName}] 標記為『已完成』嗎？"
        } else {
            "確定要將任務 [${task.taskName}] 標記為『待完成』嗎？"
        }

        AlertDialog.Builder(this)
            .setTitle("確認任務狀態變更")
            .setMessage(message)
            .setPositiveButton("確定") { dialog, _ ->
                // 執行真正的狀態切換
                viewModel.toggleTaskCompletion(task)

                // 提示用戶完成狀態變更
                val statusText = if (targetState) "完成" else "待完成"
                Toast.makeText(this, "[${task.taskName}] 已更新為 $statusText", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("取消") { dialog, _ ->
                // 用戶取消操作，不做任何事情
                dialog.cancel()
            }
            .show()
    }

    private fun observeViewModel() {
        // 觀察任務列表並更新 Adapter
        viewModel.tasks.observe(this) { tasks ->
            taskAdapter.updateList(tasks)
            // 顯示或隱藏空狀態
            if (tasks.isEmpty()) {
                emptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }

        // 觀察統計數據並更新卡片
        viewModel.pendingCount.observe(this) { count ->
            tvPendingTasks.text = count.toString()
        }
        viewModel.completedCount.observe(this) { count ->
            tvCompletedTasks.text = count.toString()
        }

    }
}