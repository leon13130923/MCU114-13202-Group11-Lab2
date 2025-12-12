package com.example.finalproject

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Log
import android.widget.*
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.finalproject.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [AddTaskFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class AddTaskFragment : Fragment() {

    private lateinit var courseViewModel: CourseSelectionViewModel
    private val db = FirebaseFirestore.getInstance()
    private val userId = FirebaseAuth.getInstance().currentUser?.uid

    // View References
    private lateinit var spinnerCourse: Spinner
    private lateinit var etTaskName: EditText
    private lateinit var etDeadline: EditText
    private lateinit var btnTaskConfirm: Button
    private lateinit var btnTaskCancel: Button

    private var selectedDeadline: Calendar? = null
    private var courseList: List<Course> = emptyList()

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
        return inflater.inflate(R.layout.fragment_add_task, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        spinnerCourse = view.findViewById(R.id.spinnerCourse)
        etTaskName = view.findViewById(R.id.etTaskName)
        etDeadline = view.findViewById(R.id.etDeadline)
        btnTaskConfirm = view.findViewById(R.id.btnTaskConfirm)
        btnTaskCancel = view.findViewById(R.id.btnTaskCancel)

        // *** 修正點 1: 確保 CourseSelectionViewModel 被正確引入和使用 ***
        courseViewModel = ViewModelProvider(this).get(CourseSelectionViewModel::class.java)
        courseViewModel.courses.observe(viewLifecycleOwner) { courses ->
            courseList = courses
            setupCourseSpinner()
        }

        etDeadline.setOnClickListener { showDateTimePicker() }
        btnTaskConfirm.setOnClickListener { saveTask() }
        btnTaskCancel.setOnClickListener { activity?.onBackPressed() }
    }

    private fun setupCourseSpinner() {
        // *** 修正點 2: 使用 courseName 欄位 (您 Course 類別中的定義) ***
        val courseNames = courseList.map { it.courseName }.toMutableList()

        if (courseNames.isEmpty()) {
            courseNames.add("無可用課程 (請先新增課程)")
            spinnerCourse.isEnabled = false
        } else {
            spinnerCourse.isEnabled = true
        }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            courseNames
        )
        spinnerCourse.adapter = adapter
    }

    private fun showDateTimePicker() {
        val c = selectedDeadline ?: Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        // 1. 選擇日期
        val datePicker = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                c.set(selectedYear, selectedMonth, selectedDay)

                // 2. 選擇時間
                val hour = c.get(Calendar.HOUR_OF_DAY)
                val minute = c.get(Calendar.MINUTE)

                TimePickerDialog(
                    requireContext(),
                    { _, selectedHour, selectedMinute ->
                        c.set(Calendar.HOUR_OF_DAY, selectedHour)
                        c.set(Calendar.MINUTE, selectedMinute)
                        selectedDeadline = c
                        updateDeadlineEditText()
                    },
                    hour,
                    minute,
                    true
                ).show()

            },
            year,
            month,
            day
        )
        datePicker.show()
    }

    private fun updateDeadlineEditText() {
        selectedDeadline?.let {
            val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
            etDeadline.setText(sdf.format(it.time))
        }
    }


    private fun saveTask() {
        if (userId == null) return

        val taskName = etTaskName.text.toString().trim()
        val selectedIndex = spinnerCourse.selectedItemPosition

        // 驗證輸入 (省略部分驗證邏輯以簡化)

        if (taskName.isEmpty()) {
            Toast.makeText(context, "請輸入任務名稱", Toast.LENGTH_SHORT).show()
            return
        }
        if (courseList.isEmpty() || selectedIndex == AdapterView.INVALID_POSITION) {
            Toast.makeText(context, "請先新增課程才能新增任務", Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedDeadline == null) {
            Toast.makeText(context, "請選擇截止日期與時間", Toast.LENGTH_SHORT).show()
            return
        }

        // 獲取選定的課程 ID 和名稱
        val selectedCourse = courseList[selectedIndex]
        // *** 修正點：從 Course 中取得 id 欄位，並將其賦值給 Task 的 courseId ***
        val courseId = selectedCourse.id
        val courseName = selectedCourse.courseName

        // 建立 Task 物件
        val newTask = Task(
            taskName = taskName,
            deadline = selectedDeadline?.time?.let { Timestamp(it) },
            courseName = courseName,
            courseId = courseId, // 確保這裡使用 Course.id
            completed = false
        )

        // 儲存到 Firestore (users/{UID}/tasks)
        db.collection("users").document(userId)
            .collection("tasks")
            .add(newTask)
            .addOnSuccessListener {
                Toast.makeText(context, "任務 [${taskName}] 新增成功！", Toast.LENGTH_SHORT).show()
                activity?.onBackPressed()
            }
            .addOnFailureListener { e ->
                Log.e("AddTask", "Error saving task", e)
                Toast.makeText(context, "新增任務失敗", Toast.LENGTH_LONG).show()
            }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment AddTaskFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            AddTaskFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}