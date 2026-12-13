package com.gestureflow

import android.content.Context
import android.content.Intent

/** Sends a command to the running [GestureControllerService] by broadcast. */
object GestureCommands {
    fun send(context: Context, command: String) {
        val intent = Intent(GestureContract.ACTION_COMMAND)
            .setPackage(context.packageName)
            .putExtra(GestureContract.EXTRA_COMMAND, command)
        context.sendBroadcast(intent)
    }
}
