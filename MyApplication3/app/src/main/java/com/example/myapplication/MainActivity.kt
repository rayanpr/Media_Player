package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityMainBinding
import com.example.myapplication.databinding.DialogAddItemBinding
import com.example.myapplication.model.Item
import com.example.myapplication.ui.ItemAdapter
import com.example.myapplication.viewmodel.ItemViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ItemViewModel by viewModels()
    private lateinit var adapter: ItemAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeViewModel()

        viewModel.loadSampleData()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupRecyclerView() {
        adapter = ItemAdapter(
            onItemClick = { item -> showItemDetails(item) },
            onDeleteClick = { item -> confirmDelete(item) }
        )
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            showAddItemDialog()
        }
    }

    private fun observeViewModel() {
        viewModel.items.observe(this) { items ->
            adapter.submitList(items)
        }
    }

    private fun showAddItemDialog() {
        val dialogBinding = DialogAddItemBinding.inflate(LayoutInflater.from(this))

        AlertDialog.Builder(this)
            .setTitle(R.string.add_item)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.add) { _, _ ->
                val title = dialogBinding.editTitle.text.toString().trim()
                val description = dialogBinding.editDescription.text.toString().trim()
                if (title.isNotEmpty()) {
                    viewModel.addItem(title, description)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showItemDetails(item: Item) {
        AlertDialog.Builder(this)
            .setTitle(item.title)
            .setMessage(item.description)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun confirmDelete(item: Item) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete)
            .setMessage(R.string.confirm_delete)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteItem(item)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}