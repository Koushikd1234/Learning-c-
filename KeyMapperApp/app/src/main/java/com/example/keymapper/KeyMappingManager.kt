package com.example.keymapper

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class KeyMappingManager(context: Context) {

    private val sharedPreferences = context.getSharedPreferences("key_mappings", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveKeyMappings(keyMappings: ArrayList<KeyMapping>) {
        val json = gson.toJson(keyMappings)
        sharedPreferences.edit().putString("mappings", json).apply()
    }

    fun loadKeyMappings(): ArrayList<KeyMapping> {
        val json = sharedPreferences.getString("mappings", null)
        return if (json != null) {
            val type = object : TypeToken<ArrayList<KeyMapping>>() {}.type
            gson.fromJson(json, type)
        } else {
            ArrayList()
        }
    }
}
