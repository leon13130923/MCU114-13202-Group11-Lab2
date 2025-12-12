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
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [LoginFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class LoginFragment : Fragment() {

    private lateinit var auth: FirebaseAuth    // Firebase 身份驗證
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
//    private lateinit var messageText: TextView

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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 綁定 Views (請替換為您佈局中實際的 ID)
        emailEditText = view.findViewById(R.id.etLoginAccount)
        passwordEditText = view.findViewById(R.id.etLoginPassword)
        loginButton = view.findViewById(R.id.btnLoginSubmit)
//        messageText = view.findViewById(R.id.tvMessage)

        // 初始化 Firebase Auth 實例
        auth = FirebaseAuth.getInstance()

        // 2. 設定按鈕點擊事件
        loginButton.setOnClickListener {
//            signInUser()
            performLogin()
        }

    }

    /**
     * 處理 Firebase 使用者登入的方法
     */

    private fun performLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        // 基本防呆檢查
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "請輸入信箱和密碼", Toast.LENGTH_LONG).show()
            return
        }

        // 呼叫 Firebase 登入
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    // ✅ 登入成功
                    val user = auth.currentUser
                    Log.d("LoginFragment", "登入成功: ${user?.uid}")

                    // 1. 準備跳轉到課表 Activity (請確認您的課表 Activity 類別名稱)
                    val intent = Intent(requireContext(), Class::class.java)

                    // 2. 啟動 Activity
                    startActivity(intent)

                    // 3. 關閉當前的 MainActivity，避免按返回鍵回到登入頁
                    requireActivity().finish()

                } else {
                    // 登入失敗：顯示錯誤訊息
                    Log.w("LoginFragment", "登入失敗", task.exception)

                    // ❌ 登入失敗
                    val errorMsg = task.exception?.message ?: "登入失敗"
                    Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun signInUser() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        // 基礎輸入驗證
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "請輸入電子郵件和密碼", Toast.LENGTH_LONG).show()
            return
        }

        // 呼叫 Firebase Auth 登入
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()) { task ->
                if (task.isSuccessful) {
                    // 登入成功：
                    val user = auth.currentUser
                    Log.d("LoginFragment", "登入成功: ${user?.uid}")

                    // 導航到課表頁：將 Fragment 的 Activity 轉換為 MainActivity 實例，並呼叫其導航方法
                    startActivity(Intent(requireActivity(), Class::class.java))
//                    if (activity is MainActivity) {
//                        (activity as MainActivity).navigateToScheduleFragment()
//                    }

                } else {
                    // 登入失敗：顯示錯誤訊息
                    Log.w("LoginFragment", "登入失敗", task.exception)
                    // 顯示給使用者的錯誤訊息
                    val errorMessage = task.exception?.message ?: "登入失敗，請檢查您的網路連線或憑證"
                    Toast.makeText(
                        requireContext(),
                        "登入失敗: $errorMessage",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment LoginFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic fun newInstance(param1: String, param2: String) =
                LoginFragment().apply {
                    arguments = Bundle().apply {
                        putString(ARG_PARAM1, param1)
                        putString(ARG_PARAM2, param2)
                    }
                }
    }
}