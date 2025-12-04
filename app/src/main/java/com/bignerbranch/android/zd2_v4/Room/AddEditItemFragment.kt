package com.bignerbranch.android.zd2_v4.Room

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Observer
import androidx.room.util.splitToIntList
import com.bignerbranch.android.zd2_v4.R
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date

class AddEditItemFragment : Fragment() {

    private lateinit var etTitle: EditText
    private lateinit var etStatus: EditText
    private lateinit var etType: Spinner
    private lateinit var etDate: DatePicker
    private lateinit var btnSave: Button
    private lateinit var btnCancel: Button
    private lateinit var viewModel: ItemViewModel
    private var itemId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        itemId = arguments?.getLong("ITEM_ID", 0) ?: 0


    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_add_edit_item, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        etTitle = view.findViewById(R.id.etTitle)
        etStatus = view.findViewById(R.id.etStatus)
        etType = view.findViewById(R.id.etType)
        etDate=view.findViewById(R.id.etDate)
        etDate=view.findViewById(R.id.etDate)


        val items = mutableListOf("работа","учёба","дом")

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            items
        )
        etType.adapter=adapter

        btnSave = view.findViewById(R.id.btnSave)
        btnCancel = view.findViewById(R.id.btnCancel)


        val dao = AppDatabase.getDatabase(requireContext()).itemDao()
        val repository = ItemRepository(dao)
        val viewModelFactory = ItemViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory)[ItemViewModel::class.java]

        if (itemId > 0) {
            loadItemData()
        }
        btnSave.setOnClickListener {
            saveItem()
        }
        btnCancel.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }

    private fun loadItemData() {
        viewModel.getItemById(itemId).observe(viewLifecycleOwner, Observer { item ->
            item?.let { currentItem ->
                etTitle.setText(currentItem.title)
                etStatus.setText(currentItem.status)
            } ?: run {
                Toast.makeText(
                    requireContext(),
                    "Элемент не найден",
                    Toast.LENGTH_SHORT
                ).show()
                requireActivity().supportFragmentManager.popBackStack()
            }
        })
    }

    private fun saveItem() {
        val title = etTitle.text.toString().trim()
        val status = etStatus.text.toString().trim()
        val type = etType.selectedItem.toString().trim()
        val date = etDate.dayOfMonth
        val mouth = etDate.month+1
        val year = etDate.year
        var fdate = LocalDate.of(year,mouth,date)
        if(fdate<LocalDate.now()){
            fdate = LocalDate.now()
        }

        if (title.isEmpty()) {
            etTitle.error = "Введите название"
            return
        }

        if (title.isEmpty()) {
            etTitle.error = "Введите название"
            return
        }

        if (status.isEmpty()) {
            etStatus.error = "Введите статус"
            return
        }

        val item = Item(
            id = itemId,
            title = title,
            status = status,
            date = fdate.toString(),
            type = type
        )

        if (itemId > 0) {
            viewModel.update(item)
            Toast.makeText(requireContext(), "Элемент обновлен", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.insert(item)
            Toast.makeText(requireContext(), "Элемент создан", Toast.LENGTH_SHORT).show()
        }
        requireActivity().supportFragmentManager.popBackStack()
    }
}