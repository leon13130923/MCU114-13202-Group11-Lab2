package com.example.finalproject

import androidx.lifecycle.ViewModel
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration



class TaskViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    private val _tasks = MutableLiveData<List<Task>>()
    val tasks: LiveData<List<Task>> = _tasks

    // 任務統計 (用於 TaskDisplayActivity 的 statsCard)
    private val _pendingCount = MutableLiveData(0)
    val pendingCount: LiveData<Int> = _pendingCount

    private val _completedCount = MutableLiveData(0)
    val completedCount: LiveData<Int> = _completedCount

    private var taskRegistration: ListenerRegistration? = null

    init {
        if (userId != null) {
            listenForTasks()
        }
    }

    // 監聽 users/{UID}/tasks 集合中的所有任務
    private fun listenForTasks() {
        if (userId == null) return

        val tasksRef = db.collection("users").document(userId).collection("tasks")

        taskRegistration = tasksRef
            .addSnapshotListener { taskSnapshot, e ->
                if (e != null) {
                    Log.e("TaskViewModel", "Listen failed.", e)
                    return@addSnapshotListener
                }

                taskSnapshot?.let { snapshot ->
                    val loadedTasks = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Task::class.java)?.copy(taskId = doc.id)
                    }

                    // 排序邏輯：未完成的優先顯示，然後按截止日期排序
                    val sortedTasks = loadedTasks.sortedWith(
                        compareBy<Task> { it.completed } // false (未完成) < true (已完成)
                            // nullsLast() 確保沒有截止日的任務排在最後
                            .thenBy { it.deadline?.toDate() }
                    )

                    _tasks.value = sortedTasks



                    // 更新統計數據
                    _pendingCount.value = loadedTasks.count { !it.completed }
                    _completedCount.value = loadedTasks.count { it.completed }
                }
            }
    }

    // 切換任務完成狀態 (已新增錯誤捕獲)
    fun toggleTaskCompletion(task: Task) {
        val newStatus = !task.completed

        // --- (1) 進入函數日誌 ---
        Log.d("TASK_DEBUG", "Attempting to toggle task: ${task.taskName} to $newStatus")

        // 確保用戶已登入且任務 ID 存在
        if (userId == null || task.taskId == null) {
            // --- (2) 錯誤日誌：ID 為空 ---
            Log.e("TASK_DEBUG", "Error: userId ($userId) or taskId (${task.taskId}) is null. Cannot update.")
            return
        }

        val taskRef = db.collection("users").document(userId)
            .collection("tasks").document(task.taskId)

        taskRef.update("completed", newStatus)
            // *** 修正點：使用 addOnCompleteListener 完整捕獲成功/失敗 ***
            .addOnCompleteListener { result ->
                if (result.isSuccessful) {

                    // --- (3) 成功日誌 ---
                    Log.d("TASK_DEBUG", "Task update SUCCESS: ${task.taskId} -> $newStatus")
                } else {
                    // --- (4) 失敗日誌 (包含異常訊息) ---
                    Log.e("TASK_DEBUG", "TASK_UPDATE_ERROR: Failed to update ${task.taskId}", result.exception)
                }
            }
    }



    // 刪除任務
    fun deleteTask(task: Task) {
        task.taskId ?: return

        val taskRef = db.collection("users").document(userId!!)
            .collection("tasks").document(task.taskId)

        taskRef.delete()
            .addOnFailureListener { e ->
                Log.e("TaskViewModel", "Error deleting task: ", e)
            }
    }

    // 清除監聽器
    override fun onCleared() {
        super.onCleared()
        taskRegistration?.remove()
    }
}



// 切換任務完成狀態
//    fun toggleTaskCompletion(task: Task) {
//        val newStatus = !task.isCompleted
//        task.taskId ?: return
//
//        val taskRef = db.collection("users").document(userId!!)
//            .collection("tasks").document(task.taskId)
//
//        taskRef.update("isCompleted", newStatus)
//            .addOnFailureListener { e ->
//                Log.e("TaskViewModel", "Error updating task completion: ", e)
//            }
//    }