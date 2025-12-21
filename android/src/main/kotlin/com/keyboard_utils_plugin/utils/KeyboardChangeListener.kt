package com.keyboard_utils_plugin.utils

import android.app.Activity
import android.app.Dialog
import android.graphics.Point
import android.graphics.Rect
import android.os.Build
import android.util.Log
import android.view.Display
import android.view.View
import android.view.ViewTreeObserver
import android.view.Window

/**
 * simple and powerful Keyboard show/hidden listener,view {@android.R.id.content} and {@ViewTreeObserver.OnGlobalLayoutListener}
 * Created by yes.cpu@gmail.com 2016/7/13.
 */
class KeyboardChangeListener private constructor(contextObj: Any?) : ViewTreeObserver.OnGlobalLayoutListener {
    
    interface KeyboardListener {
        /**
         * call back
         *
         * @param isShow         true is show else hidden
         * @param keyboardHeight keyboard height
         */
        fun onKeyboardChange(isShow: Boolean, keyboardHeight: Int)
    }

    companion object {
        private const val TAG = "KeyboardChangeListener"
        const val MIN_KEYBOARD_HEIGHT = 300

        fun create(activity: Activity): KeyboardChangeListener {
            return KeyboardChangeListener(activity)
        }

        fun create(dialog: Dialog): KeyboardChangeListener {
            return KeyboardChangeListener(dialog)
        }
    }

    private var mKeyboardListener: KeyboardListener? = null
    private var mShowFlag = false
    private var mWindow: Window? = null
    private var mContentView: View? = null

    init {
        if (contextObj != null) {
            when (contextObj) {
                is Activity -> {
                    mContentView = findContentView(contextObj)
                    mWindow = contextObj.window
                }
                is Dialog -> {
                    mContentView = findContentView(contextObj)
                    mWindow = contextObj.window
                }
            }
            if (mContentView != null && mWindow != null) {
                addContentTreeObserver()
            }
        } else {
            Log.d(TAG, "contextObj is null")
        }
    }

    fun setKeyboardListener(keyboardListener: KeyboardListener?) {
        this.mKeyboardListener = keyboardListener
    }

    private fun findContentView(activity: Activity): View? {
        return activity.findViewById(android.R.id.content)
    }

    private fun findContentView(dialog: Dialog): View? {
        return dialog.findViewById(android.R.id.content)
    }

    private fun addContentTreeObserver() {
        mContentView?.viewTreeObserver?.addOnGlobalLayoutListener(this)
    }

    override fun onGlobalLayout() {
        if (mContentView == null || mWindow == null) {
            return
        }
        val currentViewHeight = mContentView!!.height
        if (currentViewHeight == 0) {
            Log.d(TAG, "currHeight is 0")
            return
        }
        val screenHeight = getScreenHeight()
        val rect = Rect()
        mWindow!!.decorView.getWindowVisibleDisplayFrame(rect)
        val windowBottom = rect.bottom
        val keyboardHeight = screenHeight - windowBottom

        //Log.d(TAG, "onGlobalLayout() called " + " screenHeight " + screenHeight + " VisibleDisplayHeight " + windowBottom)

        mKeyboardListener?.let { listener ->
            val currentShow = keyboardHeight > MIN_KEYBOARD_HEIGHT
            if (mShowFlag != currentShow) {
                mShowFlag = currentShow
                listener.onKeyboardChange(currentShow, keyboardHeight)
            }
        }
    }

    private fun getScreenHeight(): Int {
        val defaultDisplay: Display = mWindow!!.windowManager.defaultDisplay
        val point = Point()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            defaultDisplay.getRealSize(point)
        } else {
            @Suppress("DEPRECATION")
            defaultDisplay.getSize(point)
        }
        return point.y
    }

    fun destroy() {
        mContentView?.let { contentView ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                contentView.viewTreeObserver.removeOnGlobalLayoutListener(this)
            }
        }
    }
}

