package id.ncpulsa.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import id.ncpulsa.admin.data.auth.AdminAuthRepository
import id.ncpulsa.admin.data.network.AdminIdentity
import kotlinx.coroutines.launch

@Composable
internal fun NcPulsaAdminApp() {
    val context = LocalContext.current
    val repository = remember(context) { AdminAuthRepository(context) }
    val appState = remember { AdminAppState() }
    val scope = rememberCoroutineScope()
    var admin by remember { mutableStateOf<AdminIdentity?>(null) }
    var restoringSession by remember { mutableStateOf(true) }
    var loginLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repository) {
        admin = repository.restoreSession()
        restoringSession = false
    }

    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Teal,
            onPrimary = androidx.compose.ui.graphics.Color.White,
            background = PageBg,
            surface = androidx.compose.ui.graphics.Color.White,
            onSurface = Ink
        )
    ) {
        when {
            restoringSession -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Teal)
            }
            admin == null -> AdminLoginScreen(
                onLogin = { username, password ->
                    loginLoading = true
                    loginError = null
                    scope.launch {
                        runCatching { repository.login(username, password) }
                            .onSuccess { admin = it }
                            .onFailure { loginError = it.message ?: "Login gagal. Periksa koneksi dan akun admin." }
                        loginLoading = false
                    }
                },
                isLoading = loginLoading,
                errorMessage = loginError
            )
            else -> AdminShell(
                admin = requireNotNull(admin),
                activeMenu = appState.activeMenu,
                onMenuSelected = appState::selectMenu,
                menuSheetOpen = appState.isMenuSheetOpen,
                onMenuSheetChange = { appState.isMenuSheetOpen = it },
                onLogout = {
                    scope.launch {
                        repository.logout()
                        admin = null
                        appState.resetAfterLogout()
                    }
                }
            )
        }
    }
}
