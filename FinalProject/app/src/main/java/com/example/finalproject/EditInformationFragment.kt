package com.example.finalproject

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [EditInformationFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class EditInformationFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private val viewModel: UserInfoViewModel by activityViewModels()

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
        return inflater.inflate(R.layout.fragment_edit_information, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val btnEditSave = view.findViewById<Button>(R.id.btnEditSave)
        val btnEditCancel = view.findViewById<Button>(R.id.btnEditCancel)
        val name = view.findViewById<EditText>(R.id.editUserName)
        val school = view.findViewById<EditText>(R.id.editUserSchool)
        val number = view.findViewById<EditText>(R.id.editUserNumber)


        // 1. 載入現有資料到 EditTexts
        // 使用 ViewModel.value 確保在進入編輯頁面時顯示的是當前資料
        name.setText(viewModel.name.value)
        school.setText(viewModel.school.value)
        number.setText(viewModel.number.value)

        btnEditSave.setOnClickListener {
//            val b = Bundle()
//            b.putString("name", neme.text.toString())
//            b.putString("school", school.text.toString())
//            b.putString("number", number.text.toString())

            val newName = name.text.toString()
            val newSchool = school.text.toString()
            val newNumber = number.text.toString()

//            viewModel.name.value = neme.text.toString()
//            viewModel.school.value = school.text.toString()
//            viewModel.number.value = number.text.toString()
            // 呼叫 ViewModel 方法，將資料儲存到 Firestore
            viewModel.saveUserInfoToFirestore(
                newName,
                newSchool,
                newNumber,
                onSuccess = {
                    Toast.makeText(context, "資料儲存成功！", Toast.LENGTH_SHORT).show()
                    // 儲存成功後返回顯示頁面
                    findNavController().navigate(
                        R.id.action_editInformationFragment_to_displayInformationFragment
                    )
                },
                onFailure = { e ->
                    Toast.makeText(context, "儲存失敗: ${e.message}", Toast.LENGTH_LONG).show()
                }
            )
        }


        btnEditCancel.setOnClickListener {
            // 直接返回顯示頁面，不儲存
            findNavController().navigate(
                R.id.action_editInformationFragment_to_displayInformationFragment
            )
        }

    }

//    private fun saveUserInfo(name: String, school: String, number: String) {
//        // 1. 更新 ViewModel (讓 DisplayInformationFragment 即使不離開 Activity 也能即時更新)
//        viewModel.setUserInfo(name, school, number)
//
//        // 2. 儲存到 SharedPreferences (跨 Activity 持久化)
//        val sharedPref = requireActivity().getSharedPreferences(
//            "UserSettings", // 需與讀取時的名稱一致
//            Context.MODE_PRIVATE
//        )
//
//        with (sharedPref.edit()) {
//            putString("USER_NAME", name)
//            putString("USER_SCHOOL", school)
//            putString("USER_ID", number)
//            apply() // 使用 apply() 異步儲存
//        }
//    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment EditInformationFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            EditInformationFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}