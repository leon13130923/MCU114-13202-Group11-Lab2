package com.example.finalproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController

// 導入 Firebase 認證所需的套件
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore






// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [DisplayInformationFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class DisplayInformationFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private val viewModel: UserInfoViewModel by activityViewModels()

    // 聲明 FirebaseAuth 實例
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // **【第一步：初始化 FirebaseAuth】**
        auth = FirebaseAuth.getInstance()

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
        return inflater.inflate(R.layout.fragment_display_information, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // **【第二步：找到登出按鈕】**
        val signOutButton = view.findViewById<Button>(R.id.SignOutButton)
        val editButton = view.findViewById<Button>(R.id.EditButton)
        val name = view.findViewById<TextView>(R.id.tvUserDisplayName)
        val school = view.findViewById<TextView>(R.id.tvUserDisplaySchool)
        val number = view.findViewById<TextView>(R.id.tvUserDisplayNumber)




        // 監聽 ViewModel 的資料，這些資料由 ViewModel 負責從 Firestore 讀取
        viewModel.name.observe(viewLifecycleOwner) { name.text = it }
        viewModel.school.observe(viewLifecycleOwner) { school.text = it }
        viewModel.number.observe(viewLifecycleOwner) { number.text = it }


        editButton.setOnClickListener {
            findNavController().navigate(
                R.id.action_displayInformationFragment_to_editInformationFragment
            )
        }

        // **【第三步：實作登出邏輯】**
        signOutButton.setOnClickListener {
            // 執行 Firebase 登出
            auth.signOut()

            // 導航回 MainActivity 並清除 Activity 堆疊
            val intent = Intent(activity, MainActivity::class.java).apply {
                // 這兩個 Flag 確保 MainActivity 成為新的任務根，並且清除堆疊中所有之前的 Activity
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)

            // 結束 Hosting Activity (SettingActivity)
            activity?.finish()
        }
    }



    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment DisplayInformationFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DisplayInformationFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}


// 1. 在此處，從 SharedPreferences 讀取持久化資料並更新 ViewModel
//        loadUserInfoFromPreferences()

//    private fun loadUserInfoFromPreferences() {
//        // 獲取 SharedPreferences 實例
//        val sharedPref = requireActivity().getSharedPreferences(
//            "UserSettings", // 定義一個儲存名稱
//            Context.MODE_PRIVATE
//        )
//
//        // 從 SharedPreferences 讀取儲存的值
//        val savedName = sharedPref.getString("USER_NAME", "尚未設定姓名") // 提供預設值
//        val savedSchool = sharedPref.getString("USER_SCHOOL", "尚未設定學校")
//        val savedNumber = sharedPref.getString("USER_ID", "尚未設定學號")
//
//        // 透過 ViewModel 的方法 (需在 ViewModel 中實作) 更新 ViewModel 的 LiveData
//        // 這樣 ViewModel 的 LiveData 才會是持久化的值，而不是初始值
//        if (savedName != null && savedSchool != null && savedNumber != null) {
//            viewModel.setUserInfo(savedName, savedSchool, savedNumber)
//        }
//    }


//        val args = arguments
//        name.text = args?.getString("name")
//        school.text = args?.getString("school")
//        number.text = args?.getString("number")