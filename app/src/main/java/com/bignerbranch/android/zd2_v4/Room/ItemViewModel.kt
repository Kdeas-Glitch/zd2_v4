package com.bignerbranch.android.zd2_v4.Room

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ItemViewModel(private val repository: ItemRepository) : ViewModel() {
    val allItems: LiveData<List<Item>> = repository.allItems


    private val _currentItem = MutableLiveData<Item?>()
    val currentItem: LiveData<Item?> = _currentItem


    fun getItemById(id: Long): LiveData<Item?> {
        viewModelScope.launch {
            val item = repository.getItemById(id)
            _currentItem.value = item
        }
        return _currentItem
    }

    fun insert(item: Item) = viewModelScope.launch {
        repository.insert(item)
    }

    fun update(item: Item) = viewModelScope.launch {
        repository.update(item)
    }

    fun delete(item: Item) = viewModelScope.launch {
        repository.delete(item)
    }
}