package com.example.finalproject

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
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
        val neme = view.findViewById<EditText>(R.id.editUserName)
        val school = view.findViewById<EditText>(R.id.editUserSchool)
        val number = view.findViewById<EditText>(R.id.editUserNumber)

        btnEditSave.setOnClickListener {
            val b = Bundle()
            b.putString("name", neme.text.toString())
            b.putString("school", school.text.toString())
            b.putString("number", number.text.toString())

            // Handle save button click
            findNavController().navigate(
                R.id.action_editInformationFragment_to_displayInformationFragment , b
            )
        }


        btnEditCancel.setOnClickListener {
            // Handle cancel button click
            findNavController().navigate(
                R.id.action_editInformationFragment_to_displayInformationFragment
            )
        }

    }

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