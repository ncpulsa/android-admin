package id.ncpulsa.admin

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal fun NcPulsaAdminApp() {
    val appState = remember { AdminAppState() }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Teal,
            onPrimary = androidx.compose.ui.graphics.Color.White,
            background = PageBg,
            surface = androidx.compose.ui.graphics.Color.White,
            onSurface = Ink
        )
    ) {
        if (!appState.isPreviewEntered) {
            LoginPreviewScreen(onPreview = { appState.isPreviewEntered = true })
        } else {
            AdminShell(
                activeMenu = appState.activeMenu,
                onMenuSelected = appState::selectMenu,
                menuSheetOpen = appState.isMenuSheetOpen,
                onMenuSheetChange = { appState.isMenuSheetOpen = it },
                onLogout = appState::exitPreview
            )
        }
    }
}
