package com.johler.restalc.ifc

import android.support.v7.app.AppCompatActivity
import android.support.v7.app.AppCompatDelegate
import android.view.Window

interface App<A : AppCompatActivity, D : AppCompatDelegate> {
    fun savePreferences()
    val delegate: D
    val window: Window?
    // extend as required...
}