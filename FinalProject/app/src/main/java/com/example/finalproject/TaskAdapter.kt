package com.example.finalproject


import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

// 輔助函數：將 Timestamp 格式化成日期字串
fun formatTimestamp(timestamp: Timestamp): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    return "截止: ${sdf.format(timestamp.toDate())}"
}

// TaskAdapter.kt
class TaskAdapter(
    private val taskList: MutableList<Task>,
    private val toggleCompletion: (Task) -> Unit,
    private val deleteTask: (Task) -> Unit ,
    // *** 新增回調：處理 CheckBox 點擊事件，需要知道任務和新的狀態 ***
    private val onCheckboxClicked: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    fun updateList(newList: List<Task>) {
        taskList.clear()
        taskList.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(taskList[position])
    }

    override fun getItemCount() = taskList.size

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // *** 匹配您的 item_task.xml ID ***
        private val taskName: TextView = itemView.findViewById(R.id.tvTaskName)
        private val courseName: TextView = itemView.findViewById(R.id.tvCourseName)
        private val deadline: TextView = itemView.findViewById(R.id.tvDeadline)
        private val isCompleted: CheckBox = itemView.findViewById(R.id.checkBoxComplete)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.btnDelete)
        private val tvUrgent: TextView = itemView.findViewById(R.id.tvUrgent)

        fun bind(task: Task) {
            taskName.text = task.taskName
            courseName.text = task.courseName

            if (task.deadline != null) {
                // 格式化日期並只取日期時間部分
                val formattedDate = formatTimestamp(task.deadline)
                deadline.text = formattedDate.substringAfter(": ") // 移除 "截止: "

                // 處理緊急標籤：截止日期在未來 72 小時內且未完成
                val timeDiff = task.deadline.toDate().time - System.currentTimeMillis()
                val isUrgent = timeDiff > 0 && timeDiff < 72 * 60 * 60 * 1000L && !task.completed
                tvUrgent.visibility = if (isUrgent) View.VISIBLE else View.GONE
            } else {
                deadline.text = "無截止日"
                tvUrgent.visibility = View.GONE
            }



            // 設置完成狀態
            isCompleted.setOnCheckedChangeListener(null) // 確保在綁定時，不會觸發舊的監聽器
            isCompleted.isChecked = task.completed
            applyCompletionStyle(task.completed)

            // *** 關鍵修正：簡化 setOnClickListener 邏輯 ***
            isCompleted.setOnClickListener {
                // 1. 呼叫 Activity 彈出對話框
                onCheckboxClicked(task, isCompleted.isChecked)

                // 2. 立即將 CheckBox 恢復到原狀態 (這是關鍵！)
                isCompleted.isChecked = !isCompleted.isChecked
            }

            // 重新設置 Listener
//            isCompleted.setOnCheckedChangeListener { _, _ ->
//                toggleCompletion(task)
//            }

            deleteButton.setOnClickListener {
                deleteTask(task)
            }
        }

        private fun applyCompletionStyle(isCompleted: Boolean) {
            if (isCompleted) {
                // 增加刪除線效果並降低透明度
                taskName.paintFlags = taskName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                taskName.alpha = 0.5f
            } else {
                // 移除刪除線效果並恢復透明度
                taskName.paintFlags = taskName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                taskName.alpha = 1.0f
            }
        }
    }
}


/*
// 重新設置 Listener
            isCompleted.setOnCheckedChangeListener { _, isChecked ->
                // *** 關鍵修改：不直接調用 toggleCompletion(task) ***
                // 而是調用一個新的回調，傳遞任務和用戶想要的新狀態
                onCheckboxClicked(task, isChecked)

                // 重要：立即將 CheckBox 恢復到原狀態
                // 這樣在使用者點擊 "取消" 之前，畫面不會有錯誤的視覺變化
                isCompleted.isChecked = !isChecked
            }

// 設置完成狀態
            isCompleted.setOnCheckedChangeListener(null) // 避免在綁定時觸發事件
            isCompleted.isChecked = task.isCompleted
            applyCompletionStyle(task.isCompleted)

            // 設置完成狀態，但先移除 Listener，避免在綁定時觸發事件
//            isCompleted.setOnCheckedChangeListener(null)
//            isCompleted.isChecked = task.isCompleted
//            applyCompletionStyle(task.isCompleted)




            // *** 關鍵修正：改用 setOnClickListener 處理點擊 ***
            isCompleted.setOnClickListener {
                // 獲取用戶想要切換的狀態 (點擊後 CheckBox 狀態已經改變)
                val isCheckedAfterClick = isCompleted.isChecked

                // 1. 呼叫 Activity 彈出對話框
                onCheckboxClicked(task, isCheckedAfterClick)

                // 2. 立即將 CheckBox 恢復到原狀態
                // 必須暫時移除監聽器，防止 setChecked 再次觸發 setOnCheckedChangeListener
                isCompleted.setOnCheckedChangeListener(null)
                isCompleted.isChecked = !isCheckedAfterClick
                isCompleted.setOnCheckedChangeListener { _, _ -> /* 之後會被 setOnClickListener 替代 */ } // 重設為空或其他

            }



* */