package com.bignerbranch.android.zd2_v4.Room

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bignerbranch.android.zd2_v4.R
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ItemListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var adapter: ItemAdapter
    private lateinit var viewModel: ItemViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_item_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        fabAdd = view.findViewById(R.id.fabAdd)

        // Инициализация ViewModel
        val dao = AppDatabase.getDatabase(requireContext()).itemDao()
        val repository = ItemRepository(dao)
        val viewModelFactory = ItemViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory)[ItemViewModel::class.java]


        adapter = ItemAdapter(
            emptyList(),
            onItemClick = { item ->

                openAddEditFragment(item.id)
            },
            onItemLongClick = { item ->

                viewModel.delete(item)
                true
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter


        viewModel.allItems.observe(viewLifecycleOwner) { items ->
            adapter.updateItems(items)
        }


        fabAdd.setOnClickListener {
            openAddEditFragment(0)
        }
    }

    private fun openAddEditFragment(itemId: Long) {

        val addEditFragment = AddEditItemFragment().apply {
            arguments = Bundle().apply {
                putLong("ITEM_ID", itemId)
            }
        }


        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, addEditFragment)
            .addToBackStack(null)
            .commit()
    }
}