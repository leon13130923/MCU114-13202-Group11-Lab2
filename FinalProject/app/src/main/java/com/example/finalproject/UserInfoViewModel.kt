package com.example.finalproject

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.launch

data class UserDetail(
    val name: String = "尚未設定姓名",
    val school: String = "尚未設定學校",
    val number: String = "尚未設定學號"
)


class UserInfoViewModel : ViewModel() {

    // LiveData for UI observation
    private val _name = MutableLiveData<String>()
    val name: LiveData<String> = _name

    private val _school = MutableLiveData<String>()
    val school: LiveData<String> = _school

    private val _number = MutableLiveData<String>()
    val number: LiveData<String> = _number

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val userId: String? = auth.currentUser?.uid

    // 🌟 關鍵：定義子集合文件 (info) 的路徑
    private fun getUserDetailDocument() = db
        .collection("users")
        .document(userId!!) // 確保 userId 不為空
        .collection("UserDetail") // 子集合名稱
        .document("info") // 子集合內的文件 ID (您可以自訂，這裡使用 "info")

    // 初始化時，立即從 Firestore 讀取資料
    init {
        loadUserInfoFromFirestore()
    }

    private fun loadUserInfoFromFirestore() {
        // 確保用戶已登入
        if (userId == null) {
            // 可以設置預設值或顯示錯誤訊息
            _name.value = "請先登入"
            _school.value = "請先登入"
            _number.value = "請先登入"
            return
        }

        // 🌟 修改：從 UserDetail 子集合的文件讀取
        getUserDetailDocument()
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    // 使用 document.toObject() 直接映射到 UserDetail data class
                    val user = document.toObject(UserDetail::class.java)
                    if (user != null) {
                        _name.value = user.name
                        _school.value = user.school
                        _number.value = user.number
                    }
                } else {
                    // 2. 子文件不存在，從主文件 (users/{uid}) 讀取註冊時的 username
                    db.collection("users").document(userId)
                        .get()
                        .addOnSuccessListener { mainDoc ->
                            val registeredName = mainDoc.getString("username") ?: "尚未設定姓名"

                            // 設置預設值，但姓名使用註冊時的 username
                            _name.value = registeredName
                            _school.value = "尚未設定學校"
                            _number.value = "尚未設定學號"
                        }
                        .addOnFailureListener { e ->
                            // 讀取主文件失敗
                            _name.value = "讀取失敗: ${e.message}"
                            _school.value = "尚未設定學校"
                            _number.value = "尚未設定學號"
                        }
                }
                    // 子文件不存在 (可能是新註冊用戶)，設置預設值
//                    _name.value = "尚未設定姓名"
//                    _school.value = "尚未設定學校"
//                    _number.value = "尚未設定學號"

            }
            .addOnFailureListener { e ->
                // 讀取失敗，處理錯誤
                _name.value = "讀取失敗: ${e.message}"
            }

//        db.collection("users")
//            .document(userId)
//            .get()
//            .addOnSuccessListener { document ->
//                if (document != null && document.exists()) {
//                    val user = document.toObject(UserDetail::class.java)
//                    if (user != null) {
//                        _name.value = user.name
//                        _school.value = user.school
//                        _number.value = user.number
//                    }
//                } else {
//                    // 文件不存在，設置預設值
//                    _name.value = "尚未設定姓名"
//                    _school.value = "尚未設定學校"
//                    _number.value = "尚未設定學號"
//                }
//            }
//            .addOnFailureListener { e ->
//                // 讀取失敗，處理錯誤
//                _name.value = "讀取失敗: ${e.message}"
//            }
    }

    fun saveUserInfoToFirestore(newName: String, newSchool: String, newNumber: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        if (userId == null) {
            onFailure(Exception("User not authenticated."))
            return
        }

        val userUpdates = UserDetail(newName, newSchool, newNumber)

        // 🌟 修改：寫入到 UserDetail 子集合的文件
        // 使用 SetOptions.merge() 可以確保只更新子集合文件中的這些欄位，而不會影響其他潛在欄位
        getUserDetailDocument()
            .set(userUpdates, SetOptions.merge())
            .addOnSuccessListener {
                // 更新 LiveData
                _name.value = newName
                _school.value = newSchool
                _number.value = newNumber
                onSuccess()
            }
            .addOnFailureListener { e ->
                onFailure(e)
            }
    }


}