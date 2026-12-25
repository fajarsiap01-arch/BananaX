package com.jarx.bananax

import android.app.Activity
import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuManager {
    private const val REQ = 1001
    private var callback: ((Boolean) -> Unit)? = null

    private val resultListener = Shizuku.OnRequestPermissionResultListener { _, grant ->
        callback?.invoke(grant == PackageManager.PERMISSION_GRANTED)
    }

    fun isBinderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestAndRun(activity: Activity, onDone: (Boolean) -> Unit) {
        callback = onDone
        if (!isBinderAlive()) {
            onDone(false)
            return
        }
        if (hasPermission()) {
            onDone(true)
            return
        }
        Shizuku.addRequestPermissionResultListener(resultListener)
        Shizuku.requestPermission(REQ)
    }

    fun execShell(cmd: String): String = runCatching {
        val process = Shizuku.newProcess(arrayOf("sh", "-c", cmd), null, null)
        val out = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor()
        out
    }.getOrDefault("")
}