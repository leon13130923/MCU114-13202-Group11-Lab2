package com.example.finalproject

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [RegisterFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class RegisterFragment : Fragment() {

    // --- UI 變數 (請替換為您的實際 ID) ---
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var usernameInput: EditText
    private lateinit var registerButton: Button
    private lateinit var messageText: TextView // 用於顯示訊息
    private lateinit var progressBar: ProgressBar // 用於顯示進度

    // --- Firebase 實例變數 ---
    private lateinit var auth: FirebaseAuth // Firebase 身份驗證
    private lateinit var db: FirebaseFirestore // Cloud Firestore

    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 1. 初始化 UI 元件
        emailInput = view.findViewById(R.id.etRegAccount)
        passwordInput = view.findViewById(R.id.etRegPassword)
        usernameInput = view.findViewById(R.id.etRegName)
        registerButton = view.findViewById(R.id.btnRegisterSubmit)
        messageText = view.findViewById(R.id.tvMessage)
        progressBar = view.findViewById(R.id.progressRagBar)
        progressBar.visibility = View.GONE

        // 2. 初始化 Firebase 實例
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // 3. 設定按鈕點擊事件
        registerButton.setOnClickListener {
            performRegistration()
        }
    }


    private fun performRegistration() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val username = usernameInput.text.toString().trim()

        // 1. 基礎輸入驗證
        if (email.isEmpty() || password.isEmpty() || username.isEmpty()) {
            messageText.text = "所有欄位皆為必填。"
            return
        }
        if (password.length < 6) {
            messageText.text = "密碼長度必須至少為 6 個字元。"
            return
        }

        // 顯示進度條並隱藏訊息
        progressBar.visibility = View.VISIBLE
        messageText.text = ""

        // 2. 執行 Firebase 身份驗證 (Authentication) 註冊
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    // 註冊成功，下一步是將使用者名稱存入 Firestore
                    val firebaseUser = auth.currentUser
                    if (firebaseUser != null) {
                        saveUserDataToFirestore(firebaseUser.uid, username)
                    }
                } else {
                    // 註冊失敗
//                    progressBar.visibility = View.GONE
                    messageText.text = "註冊失敗：${task.exception?.localizedMessage}"

                    // 🚨 新增 Logcat 輸出，查看原始錯誤資訊
                    val errorMessage = task.exception?.message ?: "未知錯誤"
                    val localizedMessage = task.exception?.localizedMessage ?: "請檢查連線"

                    Log.e("FirebaseRegister", "原始錯誤訊息: $errorMessage")
                    Log.e("FirebaseRegister", "本地化錯誤訊息: $localizedMessage")

                    messageText.text = "註冊失敗：$localizedMessage"
                }
            }
    }


    private fun saveUserDataToFirestore(uid: String, username: String) {
        // 創建一個 Map 或 Data Class 來存放要存入的資料
        val userMap = hashMapOf(
            "username" to username,
            "email" to auth.currentUser?.email // 再次確認電子郵件
            // 您可以在這裡添加其他資料，例如： "profileImageUrl"
        )

        // 將資料寫入 'users' 集合，文件 ID 使用 UID
        db.collection("users").document(uid)
            .set(userMap)
            .addOnSuccessListener {
                // 資料寫入成功
                progressBar.visibility = View.GONE
                messageText.text = "✅ 帳號創建成功！歡迎 $username！"


                // TODO: 導航到登入畫面 (LoginFragment) 或主畫面 (MainActivity)  (您可能需要透過 Activity 實現 Fragment 之間的切換)
                startActivity(Intent(requireActivity(), Class::class.java))
            }
            .addOnFailureListener { e ->
                // 資料寫入失敗
                progressBar.visibility = View.GONE
                messageText.text = "資料儲存失敗，請重試：${e.localizedMessage}"

                // 注意：這裡應該刪除剛才創建的 Firebase Auth 使用者，以保持一致性。
                 auth.currentUser?.delete()
            }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment RegisterFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            RegisterFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}




