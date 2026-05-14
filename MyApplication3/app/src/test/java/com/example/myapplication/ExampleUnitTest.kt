package com.example.myapplication

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.myapplication.model.Item
import com.example.myapplication.viewmodel.ItemViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ItemViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: ItemViewModel

    @Before
    fun setup() {
        viewModel = ItemViewModel()
    }

    @Test
    fun initial_items_are_empty() {
        assertTrue(viewModel.items.value.isNullOrEmpty())
    }

    @Test
    fun add_item_increases_list_size() {
        viewModel.addItem("Test Title", "Test Description")
        assertEquals(1, viewModel.items.value?.size)
    }

    @Test
    fun add_item_sets_correct_values() {
        viewModel.addItem("Title", "Description")
        val item = viewModel.items.value?.first()

        assertNotNull(item)
        assertEquals("Title", item?.title)
        assertEquals("Description", item?.description)
    }

    @Test
    fun delete_item_removes_from_list() {
        viewModel.addItem("Title 1", "Description 1")
        viewModel.addItem("Title 2", "Description 2")

        val itemToDelete = viewModel.items.value?.first()
        if (itemToDelete != null) {
            viewModel.deleteItem(itemToDelete)
        }

        assertEquals(1, viewModel.items.value?.size)
    }

    @Test
    fun select_item_updates_selected_item() {
        val item = Item(1, "Test", "Description")
        viewModel.addItem("Test", "Description")

        viewModel.selectItem(item)
        assertEquals(item, viewModel.selectedItem.value)
    }

    @Test
    fun load_sample_data_populates_list() {
        viewModel.loadSampleData()

        assertTrue((viewModel.items.value?.size ?: 0) > 0)
    }
}