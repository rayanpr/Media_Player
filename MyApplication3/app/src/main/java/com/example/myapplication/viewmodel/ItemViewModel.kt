package com.example.myapplication.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.Item

class ItemViewModel : ViewModel() {

    private val _items = MutableLiveData<List<Item>>(emptyList())
    val items = _items

    private var nextId = 1

    fun addItem(title: String, description: String) {
        val newItem = Item(
            id = nextId++,
            title = title,
            description = description
        )
        _items.value = _items.value?.plus(newItem) ?: listOf(newItem)
    }

    fun deleteItem(item: Item) {
        _items.value = _items.value?.filter { it.id != item.id }
    }
}