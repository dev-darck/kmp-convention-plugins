/*
 * Sample Android application entry point.
 *
 * This module uses `androidApp { }` which sets up AGP + Kotlin Android + Compose.
 * It is a standalone Android module (AGP 9+ ready) that depends on shared KMP
 * libraries via standard Gradle project dependencies.
 *
 * The shared code in `core/greeting/api` and `core/greeting/impl` is written in
 * `commonMain` and consumed by both this Android app and the Desktop app.
 */
package com.example.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import co.touchlab.kermit.Logger
import com.example.core.greeting.api.Greeting
import com.example.core.greeting.impl.GreetingImpl

/** Main Activity — thin shell that delegates to shared KMP modules. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Logger.i { "Opening Android greeting screen" }
        val greeting: Greeting = GreetingImpl()
        setContent {
            MaterialTheme {
                Text(greeting.greet())
            }
        }
    }
}
