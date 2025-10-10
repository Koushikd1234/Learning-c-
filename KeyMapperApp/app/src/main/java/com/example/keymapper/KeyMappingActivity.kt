package com.example.keymapper

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class KeyMappingActivity : AppCompatActivity() {

    private lateinit var keyMappingListView: ListView
    private lateinit var addMappingButton: Button
    private lateinit var keyMappings: ArrayList<KeyMapping>
    private lateinit var adapter: ArrayAdapter<KeyMapping>
    private lateinit var keyMappingManager: KeyMappingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_key_mapping)

        keyMappingManager = KeyMappingManager(this)
        keyMappingListView = findViewById(R.id.keyMappingListView)
        addMappingButton = findViewById(R.id.addMappingButton)

        keyMappings = keyMappingManager.loadKeyMappings()
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, keyMappings)
        keyMappingListView.adapter = adapter

        addMappingButton.setOnClickListener {
            showAddMappingDialog()
        }
    }

    private fun showAddMappingDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Add New Mapping")

        val view = layoutInflater.inflate(R.layout.dialog_add_mapping, null)
        builder.setView(view)

        builder.setPositiveButton("Add") { _, _ ->
            val keyCodeEditText = view.findViewById<EditText>(R.id.keyCodeEditText)
            val xEditText = view.findViewById<EditText>(R.id.xEditText)
            val yEditText = view.findViewById<EditText>(R.id.yEditText)

            val keyCode = keyCodeEditText.text.toString().toInt()
            val x = xEditText.text.toString().toInt()
            val y = yEditText.text.toString().toInt()

            keyMappings.add(KeyMapping(keyCode, x, y))
            keyMappingManager.saveKeyMappings(keyMappings)
            adapter.notifyDataSetChanged()
        }
        builder.setNegativeButton("Cancel", null)

        builder.show()
    }
}
