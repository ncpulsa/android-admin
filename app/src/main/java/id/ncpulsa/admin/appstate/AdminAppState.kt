package id.ncpulsa.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Holds local workspace navigation state only; authenticated data belongs in feature repositories. */
internal class AdminAppState {
    var activeMenu by mutableStateOf("Ringkasan")

    fun selectMenu(menu: String) {
        activeMenu = menu
    }

    fun resetAfterLogout() {
        activeMenu = "Ringkasan"
    }
}
