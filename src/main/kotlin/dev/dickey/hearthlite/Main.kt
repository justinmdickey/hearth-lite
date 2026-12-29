package dev.dickey.hearthlite

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.dickey.hearthlite.feature.shell.AppRoot
import java.awt.Dimension

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Hearth Lite",
    ) {
        // Set the starting size once, on the real window. rememberWindowState only sets an
        // initial size and fought the window manager when the window was resized or maximised:
        // the content stayed painted at 1000x720 inside a bigger window.
        var sized by remember { mutableStateOf(false) }
        LaunchedEffect(window) {
            if (!sized) {
                window.setSize(1200, 820)
                window.minimumSize = Dimension(820, 560)
                sized = true
            }
        }
        AppRoot()
    }
}