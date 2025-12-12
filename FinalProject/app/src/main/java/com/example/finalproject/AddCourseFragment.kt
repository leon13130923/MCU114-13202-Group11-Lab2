package com.example.finalproject

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast



import android.widget.*
import androidx.fragment.app.activityViewModels

import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.findNavController

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [AddCourseFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class AddCourseFragment : Fragment() {

    // 取得與宿主 Activity 共用的 CourseViewModel
    private val courseViewModel: CourseViewModel by activityViewModels() // 使用 activityViewModels()

    // 定義介面,用於通知 Activity 課程已新增並關閉 (不再需要傳遞 Course 物件)
    interface OnCourseAddedListener {
        fun onCourseAdded(course: Course) // 保持簽名以符合 AddActivity
    }

    private var listener: OnCourseAddedListener? = null

    private lateinit var etCourseName: EditText
    private lateinit var etClassroom: EditText
    private lateinit var etTeacher: EditText
    private lateinit var spWeek: Spinner
    private lateinit var spStartPeriod: Spinner
    private lateinit var spEndPeriod: Spinner
    private lateinit var btnAddCourse: Button
    private lateinit var btnCancel: Button

    override fun onAttach(context: Context) {
        super.onAttach(context)
        // 確保宿主 Activity 實作了介面
        if (context is OnCourseAddedListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnCourseAddedListener")
        }
    }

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
        return inflater.inflate(R.layout.fragment_add_course, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupSpinners()
        setupButtons()

    }

    private fun initViews(view: View) {
        etCourseName = view.findViewById(R.id.etCourseName)
        etClassroom = view.findViewById(R.id.etClassroom)
        etTeacher = view.findViewById(R.id.etTeacher)
        spWeek = view.findViewById(R.id.spiWeek)
        spStartPeriod = view.findViewById(R.id.spStartPeriod)
        spEndPeriod = view.findViewById(R.id.spEndPeriod)
        btnAddCourse = view.findViewById(R.id.btnCourseConfirm)
        btnCancel = view.findViewById(R.id.btnCourseCancel)
    }

    private fun setupSpinners() {
        // 星期 Spinner
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.weeks,
            android.R.layout.simple_spinner_dropdown_item
        ).also { adapter ->
            spWeek.adapter = adapter
        }

        // 開始節次 & 結束節次 都使用 periods
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.periods,
            android.R.layout.simple_spinner_dropdown_item
        ).also { adapter ->
            spStartPeriod.adapter = adapter
            spEndPeriod.adapter = adapter
        }
    }



    private fun setupButtons() {
        btnAddCourse.setOnClickListener {
            if (validateInput()) {
                addCourse()
            }
        }

        btnCancel.setOnClickListener {
            // 使用 requireActivity().onBackPressed() 或 findNavController().navigateUp()
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun validateInput(): Boolean {
        val courseName = etCourseName.text.toString().trim()
        val classroom = etClassroom.text.toString().trim()
        val teacher = etTeacher.text.toString().trim()
        val startPeriod = spStartPeriod.selectedItemPosition + 1
        val endPeriod = spEndPeriod.selectedItemPosition + 1

        when {
            courseName.isEmpty() -> {
                etCourseName.error = "請輸入課程名稱"
                Toast.makeText(requireContext(), "請輸入課程名稱", Toast.LENGTH_SHORT).show()
                return false
            }
            classroom.isEmpty() -> {
                etClassroom.error = "請輸入教室"
                Toast.makeText(requireContext(), "請輸入教室", Toast.LENGTH_SHORT).show()
                return false
            }
            teacher.isEmpty() -> {
                etTeacher.error = "請輸入老師姓名"
                Toast.makeText(requireContext(), "請輸入老師姓名", Toast.LENGTH_SHORT).show()
                return false
            }
            startPeriod > endPeriod -> {
                Toast.makeText(requireContext(), "開始節次不能大於結束節次", Toast.LENGTH_SHORT).show()
                return false
            }
        }
        return true
    }

//    private fun addCourse() {
//        val course = Course(
//            courseName = etCourseName.text.toString().trim(),
//            classroom = etClassroom.text.toString().trim(),
//            teacher = etTeacher.text.toString().trim(),
//            dayOfWeek = spWeek.selectedItemPosition + 1, // 1-5 代表周一到周五
//            startPeriod = spStartPeriod.selectedItemPosition + 1,
//            endPeriod = spEndPeriod.selectedItemPosition + 1,
//            color = getRandomColor()
//        )
//
//        // 透過介面傳遞給 AddActivity
//        listener?.onCourseAdded(course)
//
//        // 顯示成功訊息
//        Toast.makeText(requireContext(), "課程「${course.courseName}」已新增", Toast.LENGTH_LONG).show()
//    }

    private fun addCourse() {
        val newCourse = Course(
            // id 留空，讓 Firestore 自動生成
            courseName = etCourseName.text.toString().trim(),
            classroom = etClassroom.text.toString().trim(),
            teacher = etTeacher.text.toString().trim(),
            dayOfWeek = spWeek.selectedItemPosition + 1, // 1-5 代表周一到周五
            startPeriod = spStartPeriod.selectedItemPosition + 1,
            endPeriod = spEndPeriod.selectedItemPosition + 1,
            color = getRandomColor()
            // userId 留空，將在 Repository 中自動填寫
        )

        // 1. 使用 ViewModel 將課程儲存到 Firestore
        courseViewModel.addCourse(newCourse)

        // 2. 透過介面通知 AddActivity 儲存已完成，可以關閉
        listener?.onCourseAdded(newCourse)

        // 儲存邏輯在 ViewModel 異步執行，UI 依賴 ClassActivity 的觀察者更新
         Toast.makeText(requireContext(), "課程「${newCourse.courseName}」已新增", Toast.LENGTH_LONG).show() // 移除 Toast, 交給 ClassActivity 顯示
    }



    private fun getRandomColor(): String {
        val colors = listOf(
            "#BBDEFB", "#C8E6C9", "#FFCDD2",
            "#D1C4E9", "#B2DFDB", "#FFE0B2",
            "#F8BBD0", "#DCEDC8", "#FFCCBC"
        )
        return colors.random()
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment AddCourseFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            AddCourseFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}


/*
// 星期 Spinner
//        ArrayAdapter.createFromResource(
//            requireContext(),
//            R.array.weeks,
//            android.R.layout.simple_spinner_dropdown_item
//        ).also { adapter ->
//            spWeek.adapter = adapter
//        }
//
//        // 開始節次 & 結束節次 都使用 periods
//        ArrayAdapter.createFromResource(
//            requireContext(),
//            R.array.periods,
//            android.R.layout.simple_spinner_dropdown_item
//        ).also { adapter ->
//            spStart.adapter = adapter
//            spEnd.adapter = adapter
//        }



//    private fun addCourse() {
//        val course = Course(
//            courseName = etCourseName.text.toString().trim(),
//            classroom = etClassroom.text.toString().trim(),
//            teacher = etTeacher.text.toString().trim(),
//            dayOfWeek = spWeek.selectedItemPosition + 1, // 1-5 代表周一到周五
//            startPeriod = spStartPeriod.selectedItemPosition + 1,
//            endPeriod = spEndPeriod.selectedItemPosition + 1,
//            color = getRandomColor()
//        )
//
//        // 使用 Fragment Result API 傳遞資料回 TimetableFragment
//        val bundle = Bundle().apply {
//            putParcelable("new_course", course)
//        }
//        setFragmentResult("add_course_request", bundle)
//
//        // 顯示成功訊息
//        Toast.makeText(requireContext(), "課程「${course.courseName}」已新增", Toast.LENGTH_SHORT).show()
//
//        // 返回上一頁
//        requireActivity().onBackPressedDispatcher.onBackPressed()
//    }
* */