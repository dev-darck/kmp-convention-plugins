/*
 * Sample Desktop application entry point.
 *
 * This module uses `desktopApp { }` which sets up Compose Desktop with
 * KMP (JVM target), Detekt, and Hot Reload. It depends on shared library
 * modules via the dependency DSL.
 *
 * To run: `./gradlew :desktop-app:run`
 */
package com.example.desktop

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.core.greeting.api.Greeting
import com.example.core.greeting.impl.GreetingImpl

fun main() = application {
    val greeting: Greeting = GreetingImpl()

    Window(
        onCloseRequest = ::exitApplication,
        title = "KMP Convention Plugins — Desktop",
    ) {
        MaterialTheme {
            Text(greeting.greet())
        }
    }
}
