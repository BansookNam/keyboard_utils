package com.keyboard_utils_plugin

import android.app.Activity
import com.keyboard_utils_plugin.keyboard.KeyboardHeightListener
import com.keyboard_utils_plugin.keyboard.KeyboardNewUtils
import com.keyboard_utils_plugin.keyboard.KeyboardOptions
import com.keyboard_utils_plugin.utils.KeyboardConstants.Companion.CHANNEL_IDENTIFIER
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.EventChannel

/**
 * Reports the keyboard of the activity the engine is attached to.
 *
 * The layout listener is (re)registered whenever there is both an activity
 * and a Dart listener, in whichever order they come: an activity attached
 * again (a configuration change, a second activity taking the engine) or a
 * stream listened to before any activity was attached used to report
 * nothing until Dart listened afresh. Each registration reports the
 * keyboard's current state at once.
 */
class KeyboardUtilsPlugin : FlutterPlugin, ActivityAware, EventChannel.StreamHandler {
    private var keyboardUtil: KeyboardNewUtils? = null
    private var activity: Activity? = null
    private var eventChannel: EventChannel? = null
    private var events: EventChannel.EventSink? = null

    private val listener = object : KeyboardHeightListener {
        override fun open(height: Float) {
            events?.success(KeyboardOptions(isKeyboardOpen = true, height = height).toJson())
        }

        override fun hide() {
            events?.success(KeyboardOptions(isKeyboardOpen = false, height = 0f).toJson())
        }
    }

    /** Registers on the current activity when someone listens; drops any older registration. */
    private fun register() {
        keyboardUtil?.unregisterKeyboardHeightListener()
        keyboardUtil = null
        val activity = this.activity ?: return
        if (events == null) return
        keyboardUtil = KeyboardNewUtils().also { it.registerKeyboardHeightListener(activity, listener) }
    }

    private fun unregister() {
        keyboardUtil?.unregisterKeyboardHeightListener()
        keyboardUtil = null
    }

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        eventChannel = EventChannel(binding.binaryMessenger, CHANNEL_IDENTIFIER).also { it.setStreamHandler(this) }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        unregister()
        eventChannel?.setStreamHandler(null)
        eventChannel = null
        events = null
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
        register()
    }

    override fun onDetachedFromActivity() {
        unregister()
        activity = null
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        onAttachedToActivity(binding)
    }

    override fun onDetachedFromActivityForConfigChanges() {
        onDetachedFromActivity()
    }

    override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
        this.events = events
        register()
    }

    override fun onCancel(arguments: Any?) {
        events = null
        unregister()
    }
}
