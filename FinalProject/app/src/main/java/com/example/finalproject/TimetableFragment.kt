package com.example.finalproject

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

import android.graphics.Color
import android.util.Log

import android.widget.GridLayout
import android.widget.TextView

import androidx.fragment.app.setFragmentResultListener

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [TimetableFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class TimetableFragment : Fragment() {

    private lateinit var timetableGrid: GridLayout
    private val courseList = mutableListOf<Course>() // 儲存所有課程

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
        return inflater.inflate(R.layout.fragment_timetable, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        timetableGrid = view.findViewById(R.id.TimetableGrid)

        // 設置 Fragment Result Listener 接收新增的課程
        setupFragmentResultListene()
    }

    private fun setupFragmentResultListene() {
        setFragmentResultListener("add_course_request") { _, bundle ->
            val newCourse = bundle.getParcelable<Course>("new_course")
            newCourse?.let {
                android.util.Log.d("TimetableFragment", "收到課程: ${it.courseName}, 星期${it.dayOfWeek}, 第${it.startPeriod}-${it.endPeriod}節")
                courseList.add(it)
                updateTimetableDisplay(it)
            } ?: run {
                android.util.Log.e("TimetableFragment", "接收課程資料失敗")
            }
        }
    }


    private fun updateTimetableDisplay(course: Course) {
        android.util.Log.d("TimetableFragment", "開始更新課表顯示")
        android.util.Log.d("TimetableFragment", "GridLayout 子視圖數量: ${timetableGrid.childCount}")

        // 先印出整個 GridLayout 的資訊，方便確認 childCount 與類型
        android.util.Log.d("TimetableFragment", "childCount=${timetableGrid.childCount}")
        for (i in 0 until timetableGrid.childCount) {
            android.util.Log.d("TimetableFragment", "child $i = ${timetableGrid.getChildAt(i).javaClass.simpleName}")
        }

        // 計算課程應該顯示的位置範圍
        val columnIndex = course.dayOfWeek // 1-5 對應周一到周五
        val startRow = course.startPeriod // 開始節次
        val endRow = course.endPeriod // 結束節次

        android.util.Log.d("TimetableFragment", "課程範圍: 第${startRow}-${endRow}節, 星期${columnIndex}")

        // 更新課表格子
        for (period in startRow..endRow) {
            var cellIndex = getCellIndex(period, columnIndex)
            android.util.Log.d("TimetableFragment", "嘗試更新索引 $cellIndex (第${period}節, 星期${columnIndex})")

            if (cellIndex < timetableGrid.childCount) {
                val cell = timetableGrid.getChildAt(cellIndex) as? TextView
                if (cell != null) {
                    // 設置課程資訊
                    cell.text = if (period == startRow) {
                        // 第一格顯示完整資訊
                        "${course.courseName}\n${course.classroom}\n${course.teacher}"
                    } else {
                        // 其他格子只顯示課程名稱
                        course.courseName
                    }

                    // 設置背景顏色
                    cell.setBackgroundColor(Color.parseColor(course.color))

                    // 設置文字大小和樣式
//                    cell.textSize = 12f
//                    cell.setPadding(8, 8, 8, 8)

                    // 添加點擊事件查看課程詳情
                    cell.setOnClickListener {
                        showCourseDetails(course)
                    }

                    android.util.Log.d("TimetableFragment", "成功更新索引 $cellIndex")
                } else {
                    android.util.Log.e("TimetableFragment", "索引 $cellIndex 不是 TextView")
                }
            } else {
                Log.e("TimetableFragment", "索引 $cellIndex 超出範圍 (總數: ${timetableGrid.childCount})")
            }
        }

        android.util.Log.d("TimetableFragment", "課表更新完成")
    }



    /**
     * 計算 GridLayout 中格子的索引
     * @param period 節次 (1-14)
     * @param dayOfWeek 星期幾 (1-5)
     * @return 在 GridLayout 中的子視圖索引
     */
    private fun getCellIndex(period: Int, dayOfWeek: Int): Int {
        // GridLayout 結構: 6列(時間+5天) × 15行(標題+14節)
        // 第0行是標題,第1-14行是課程
        // 第0列是時間,第1-5列是周一到周五
        // 索引 = (period行 * 6列) + dayOfWeek列
        return period * 6 + dayOfWeek
    }


    private fun showCourseDetails(course: Course) {
        // 顯示課程詳情對話框
        val message = """
            課程名稱: ${course.courseName}
            教室: ${course.classroom}
            老師: ${course.teacher}
            時間: 周${convertDayToText(course.dayOfWeek)} 第${course.startPeriod}-${course.endPeriod}節
        """.trimIndent()

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("課程詳情")
            .setMessage(message)
            .setPositiveButton("確定", null)
            .setNegativeButton("刪除") { _, _ ->
                deleteCourse(course)
            }
            .show()
    }

    private fun deleteCourse(course: Course) {
        courseList.remove(course)

        // 清除課表上的顯示
        for (period in course.startPeriod..course.endPeriod) {
            val cellIndex = getCellIndex(period, course.dayOfWeek)
            if (cellIndex < timetableGrid.childCount) {
                val cell = timetableGrid.getChildAt(cellIndex) as? TextView
                cell?.apply {
                    text = ""
                    setBackgroundColor(Color.WHITE)
                    setOnClickListener(null)
                }
            }
        }

        android.widget.Toast.makeText(requireContext(), "課程已刪除", android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun convertDayToText(day: Int): String {
        return when (day) {
            1 -> "一"
            2 -> "二"
            3 -> "三"
            4 -> "四"
            5 -> "五"
            else -> ""
        }
    }


    /**
     * 保存課程資料到本地存儲 (可選)
     */
    private fun saveCourses() {
        // 可以使用 SharedPreferences 或 Room Database 來持久化儲存
        // 這裡先預留方法
    }

    /**
     * 載入已保存的課程資料 (可選)
     */
    private fun loadCourses() {
        // 從本地存儲載入課程資料
        // 這裡先預留方法
    }



    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment TimetableFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            TimetableFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}

/*


//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        recyclerView = view.findViewById(R.id.timetableRecyclerView)
//
//        // 設定 Grid: Mon~Fri (5欄)
//        recyclerView.layoutManager = GridLayoutManager(requireContext(), 5)
//
//        // 40 格：5天 × 8節
//        val emptyData = List(40) { "" }
//
//        adapter = TimetableAdapter(emptyData)
//        recyclerView.adapter = adapter
//    }

/ 上方星期列的水平滑動區域
private lateinit var headerScroll: HorizontalScrollView


    // 課表內容（RecyclerView 外層）的水平滑動區域
    private lateinit var contentScroll: HorizontalScrollView


    // 整個課表的垂直滑動區域
    private lateinit var verticalScroll: ScrollView


    // 課表 RecyclerView（用 5 欄 Grid 來排星期一～五）
    private lateinit var recyclerView: RecyclerView


override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


    // 綁定 XML 元件（此時 View 已完全建立，適合綁定）
        headerScroll = view.findViewById(R.id.headerScroll)
        contentScroll = view.findViewById(R.id.contentScroll)
        verticalScroll = view.findViewById(R.id.verticalScroll)
        recyclerView = view.findViewById(R.id.scheduleRecyclerView)


    // 設定 RecyclerView（課表格子）
        setupRecyclerView()


    // 設定「星期列」與「內容」的水平滑動同步
        syncScroll()
    }

private fun setupRecyclerView() {
    // GridLayoutManager 的 spanCount = 5 → 星期一到星期五
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 5)


    // 5 天 × 14 節課 = 70 格
        val totalCells = 5 * 14


    // 將 70 格丟給 Adapter，之後可放課程資料
        recyclerView.adapter = TimetableAdapter(totalCells)
    }

    private fun syncScroll() {
    // 當 headerScroll（星期列）移動時，讓 contentScroll 也跟著移動
        headerScroll.viewTreeObserver.addOnScrollChangedListener {
            contentScroll.scrollTo(headerScroll.scrollX, 0)
        }


    // 當內容滑動時，讓上面的星期列跟著同步
        contentScroll.viewTreeObserver.addOnScrollChangedListener {
            headerScroll.scrollTo(contentScroll.scrollX, 0)
        }
    }

* */