package com.johler.restalc

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.res.Configuration
import android.os.Process
import android.support.v7.app.AppCompatActivity
import android.support.v7.app.AppCompatDelegate
import android.util.Log
import com.johler.restalc.ifc.App

object Util {
    @JvmStatic
    fun isDarkMode(ctx: Context): Boolean {
        return (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                == Configuration.UI_MODE_NIGHT_YES)
    }

    @JvmStatic
    fun setDarkMode(
        app: App<AppCompatActivity, AppCompatDelegate>,
        allowRestart: Boolean,
        mode: Int
    ) {
        val prev = AppCompatDelegate.getDefaultNightMode()
        AppCompatDelegate.setDefaultNightMode(mode)
        val applied: Boolean = app.delegate.applyDayNight()

        Log.d(
            "restalc", String.format(
                "setDarkMode allowRestart = %s, mode = %s, prev = %s, applied = %s",
                allowRestart, mode, prev, applied
            )
        )

        if (mode != prev && !applied && allowRestart) {
            // `applied` is false if:
            //   - the mode didn't differ ***OR***
            //   - especially if mode is MODE_NIGHT_FOLLOW_SYSTEM!
            // If `applied` is true, then `recreate()` was called, too! So no need for that.
            // But `finish()` doesn't close the app completely. So we'll use the `force`
            confirm(app.window!!.context, R.string.warning_theme) {
                app.savePreferences()
                forceClose()
            }
        }
    }

    @JvmStatic
    fun confirm(ctx: Context, messageId: Int, action: () -> Unit?) {
        AlertDialog.Builder(ctx)
            .setMessage(messageId)
            .setPositiveButton(android.R.string.ok) { dialog: DialogInterface?, which: Int -> action() }
            .setNegativeButton(android.R.string.cancel) { _: DialogInterface?, _: Int -> }
            .show()
    }

    @JvmStatic
    fun forceClose() {
        Process.killProcess(Process.myPid())
    }

}

@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class ExcludeFromGeneratedCoverage

