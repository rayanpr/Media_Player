package com.example.myapplication.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ItemViewModel : ViewModel() {

    private val _items = MutableLiveData<List<com.example.myapplication.model.Item>>(emptyList())
    val items: LiveData<List<com.example.myapplication.model.Item>> = _items

    private val _selectedItem = MutableLiveData<com.example.myapplication.model.Item?>()
    val selectedItem: LiveData<com.example.myapplication.model.Item?> = _selectedItem

    private var nextId = 1

    fun addItem(title: String, description: String) {
        val newItem = com.example.myapplication.model.Item(
            id = nextId++,
            title = title,
            description = description
        )
        _items.value = _items.value?.plus(newItem) ?: listOf(newItem)
    }

    fun deleteItem(item: com.example.myapplication.model.Item) {
        _items.value = _items.value?.filter { it.id != item.id }
    }

    fun selectItem(item: com.example.myapplication.model.Item?) {
        _selectedItem.value = item
    }

    fun loadSampleData() {
        val sampleItems = listOf(
            com.example.myapplication.model.Item(1, "Tâche 1", "Description de la première tâche"),
            com.example.myapplication.model.Item(2, "Tâche 2", "Description de la deuxième tâche"),
            com.example.myapplication.model.Item(3, "Tâche 3", "Description de la troisième tâche"),
            com.example.myapplication.model.Item(4, "Tâche 4", "Description de la quatrième tâche"),
            com.example.myapplication.model.Item(5, "Tâche 5", "Description de la cinquième tâche")
        )
        nextId = 6
        _items.value = sampleItems
    }
}