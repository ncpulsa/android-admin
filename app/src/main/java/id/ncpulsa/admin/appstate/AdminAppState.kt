package id.ncpulsa.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * UI-only state for the design preview.
 * This is intentionally not persisted and is not connected to the NcPulsa API.
 */
internal class AdminAppState {
    var isPreviewEntered by mutableStateOf(false)
    var activeMenu by mutableStateOf("Ringkasan")
    var isMenuSheetOpen by mutableStateOf(false)

    fun selectMenu(menu: String) {
        activeMenu = menu
        isMenuSheetOpen = false
    }

    fun exitPreview() {
        isPreviewEntered = false
        activeMenu = "Ringkasan"
        isMenuSheetOpen = false
    }
}
