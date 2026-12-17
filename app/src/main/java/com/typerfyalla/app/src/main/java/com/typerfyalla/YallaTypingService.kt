package com.typerfyalla

import android.accessibilityservice.AccessibilityService
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class YallaTypingService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var sendRunnable: Runnable? = null
    private var lastText = ""

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val source = event?.source ?: return
        if (source.isEditable) {
            val currentText = source.text?.toString() ?: ""
            if (currentText.isNotEmpty() && currentText != lastText) {
                lastText = currentText
                sendRunnable?.let { handler.removeCallbacks(it) }
                sendRunnable = Runnable {
                    clickSendButton()
                }
                handler.postDelayed(sendRunnable!!, 100L)
            }
        }
    }

    private fun clickSendButton() {
        val root = rootInActiveWindow ?: return
        val sendNode = findSendNode(root)
        if (sendNode != null) {
            sendNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            lastText = ""
        } else {
            val focused = findFocusedEditable(root)
            focused?.performAction(AccessibilityNodeInfo.ACTION_IME_ACTION_SEND)
        }
    }

    private fun findSendNode(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val desc = node.contentDescription?.toString()?.lowercase() ?: ""
        val text = node.text?.toString()?.lowercase() ?: ""
        if (node.isClickable && (desc.contains("send") || text.contains("send") || desc.contains("bhej"))) {
            return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findSendNode(child)
            if (result != null) return result
        }
        return null
    }

    private fun findFocusedEditable(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (node.isEditable && node.isFocused) return node
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val result = findFocusedEditable(child)
            if (result != null) return result
        }
        return null
    }

    override fun onInterrupt() {
        sendRunnable?.let { handler.removeCallbacks(it) }
    }
}
