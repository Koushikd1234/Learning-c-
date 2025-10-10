package com.example.keymapper

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.util.Log
import dev.rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class InputService : InputMethodService() {

    private lateinit var keyMappingManager: KeyMappingManager
    private lateinit var keyMappings: ArrayList<KeyMapping>

    override fun onCreate() {
        super.onCreate()
        keyMappingManager = KeyMappingManager(this)
        keyMappings = keyMappingManager.loadKeyMappings()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        val mapping = keyMappings.find { it.keyCode == keyCode }
        if (mapping != null) {
            executeShellCommand("input tap ${mapping.x} ${mapping.y}")
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun executeShellCommand(command: String) {
        try {
            val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                // You can log the output if needed
            }
            process.waitFor()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
