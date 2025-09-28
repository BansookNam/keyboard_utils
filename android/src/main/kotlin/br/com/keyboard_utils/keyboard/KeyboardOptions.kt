package com.keyboard_utils_plugin.keyboard;

import org.json.JSONObject

/**
 * Created by Wilson Martins on 2019-10-25.
 */
class KeyboardOptions(private val isKeyboardOpen: Boolean, private val height: Float) {
    fun toJson(): String = JSONObject().apply {
        put("isKeyboardOpen", isKeyboardOpen)
        put("keyboardHeight", height)
    }.toString()
}