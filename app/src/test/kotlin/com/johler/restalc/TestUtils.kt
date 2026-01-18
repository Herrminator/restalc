package com.johler.restalc

import android.content.Context
import android.content.SharedPreferences
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock

fun mockPreferences(prefs: MutableMap<String, Any> = mutableMapOf()): SharedPreferences {
    val editor = mock<SharedPreferences.Editor>() {
        on { putInt(any(), any()) }.then { call ->
            prefs[call.arguments[0] as String] = call.arguments[1]
            return@then it
        }
        on { putFloat(any(), any()) }.then { call ->
            prefs[call.arguments[0] as String] = call.arguments[1]
            return@then it
        }
    }
    return mock<SharedPreferences>() {
        on { getInt(any(), any()) }.then { call ->
            prefs.getOrDefault(call.arguments[0], call.arguments[1])
        }
        on { getFloat(any(), any()) }.then { call ->
            prefs.getOrDefault(call.arguments[0], call.arguments[1])
        }
        on { edit() }.thenReturn(editor)
    }
}

fun mockContext(prefs: MutableMap<String, Any> = mutableMapOf()): Context {
    val mockPrefs = mockPreferences(prefs)
    return mock<Context>() {
        on { getSharedPreferences(eq("promille-prefs"), eq(Context.MODE_PRIVATE)) }
            .thenReturn(mockPrefs)
    }
}
