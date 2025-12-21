package com.keyboard_utils_plugin.utils

import android.content.Context
import android.content.res.Resources
import android.util.Log
import java.lang.reflect.Field
import java.lang.reflect.Method

class Utils {

    fun getStatusBarHeight(context: Context): Int {
        val resources: Resources = context.resources
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        val height = resources.getDimensionPixelSize(resourceId)
        Log.v("dbw", "Status height:$height")
        return height
    }

    fun getStatusBarHeight2(context: Context): Int {
        var statusBarHeight = 0
        try {
            val c = Class.forName("com.android.internal.R\$dimen")
            val objectInstance = c.getDeclaredConstructor().newInstance()
            val field: Field = c.getField("status_bar_height")
            val x = field.get(objectInstance) as Int
            statusBarHeight = context.resources.getDimensionPixelSize(x)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return statusBarHeight
    }

    fun getNavigationBarHeight(context: Context): Int {
        val resources: Resources = context.resources
        val resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        val height = resources.getDimensionPixelSize(resourceId)
        Log.v("dbw", "Navi height:$height")
        return height
    }

    //获取是否存在NavigationBar
    companion object {
        fun checkDeviceHasNavigationBar(context: Context): Boolean {
            var hasNavigationBar = false
            val rs = context.resources
            val id = rs.getIdentifier("config_showNavigationBar", "bool", "android")
            if (id > 0) {
                hasNavigationBar = rs.getBoolean(id)
            }
            try {
                val systemPropertiesClass = Class.forName("android.os.SystemProperties")
                val m: Method = systemPropertiesClass.getMethod("get", String::class.java)
                val navBarOverride = m.invoke(systemPropertiesClass, "qemu.hw.mainkeys") as? String
                when (navBarOverride) {
                    "1" -> hasNavigationBar = false
                    "0" -> hasNavigationBar = true
                }
            } catch (e: Exception) {
                // Ignored
            }
            return hasNavigationBar
        }
    }
}

