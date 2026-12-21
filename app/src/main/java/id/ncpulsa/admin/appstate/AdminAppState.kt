package id.ncpulsa.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Holds local navigation state only; authenticated data belongs in feature repositories. */
internal class AdminAppState {
    var activeMenu by mutableStateOf("Ringkasan")
    var isMenuSheetOpen by mutableStateOf(false)

    fun selectMenu(menu: String) {
        activeMenu = menu
        isMenuSheetOpen = false
    }

    fun resetAfterLogout() {
        activeMenu = "Ringkasan"
        isMenuSheetOpen = false
    }
}
