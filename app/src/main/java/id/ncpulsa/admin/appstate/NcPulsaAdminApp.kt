package id.ncpulsa.admin

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun NcPulsaAdminApp() {
    val context = LocalContext.current
    val repository = remember(context) { AdminAuthRepository(context) }
    val appState = remember { AdminAppState() }
    val scope = rememberCoroutineScope()
    var admin by remember { mutableStateOf<AdminIdentity?>(null) }
    var restoringSession by remember { mutableStateOf(true) }
    var restoreError by remember { mutableStateOf<String?>(null) }
    var loginLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }
    val notificationPermissionPrefs = remember(context) {
        context.getSharedPreferences("ncpulsa_admin_notification_permission", android.content.Context.MODE_PRIVATE)
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { notificationPermissionPrefs.edit().putBoolean("requested", true).apply() }
    )

    // Android 13+ blocks all app notifications until the user grants this runtime permission.
    // Ask once after the admin session is authenticated; the bell/settings screen remains
    // available if the user declines and wants to enable notifications later. The callback
    // records the result so a failed launcher invocation can be retried on the next session.
    LaunchedEffect(admin?.id) {
        if (
            admin != null &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED &&
            !notificationPermissionPrefs.getBoolean("requested", false)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    suspend fun restore() {
        restoringSession = true
        restoreError = null
        try {
            admin = repository.restoreSession()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            restoreError = error.message ?: "Koneksi belum tersedia. Coba lagi."
        } finally {
            restoringSession = false
        }
    }

    LaunchedEffect(repository) { restore() }

    // FCM token retrieval and push-token registration are best-effort network work.
    // Run them only after the authenticated UI can already be shown, so a slow
    // Firebase/API response cannot delay opening the Admin dashboard.
    LaunchedEffect(admin?.id) {
        if (admin != null) repository.registerCurrentDevice()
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
            restoreError != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text("Belum dapat memeriksa sesi admin.", color = Ink)
                    Text(restoreError.orEmpty(), color = androidx.compose.ui.graphics.Color.Gray)
                    Button(onClick = { scope.launch { restore() } }) { Text("Coba lagi") }
                }
            }
            admin == null -> AdminLoginScreen(
                onLogin = { username, password ->
                    loginLoading = true
                    loginError = null
                    scope.launch {
                        try {
                            admin = repository.login(username, password)
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (error: Exception) {
                            loginError = error.message ?: "Login gagal. Periksa koneksi dan akun admin."
                        } finally {
                            loginLoading = false
                        }
                    }
                },
                isLoading = loginLoading,
                errorMessage = loginError
            )
            else -> AdminShell(
                admin = requireNotNull(admin),
                activeMenu = appState.activeMenu,
                onMenuSelected = appState::selectMenu,
                onLogout = {
                    scope.launch {
                        try {
                            repository.logout()
                        } finally {
                            // Always leave the authenticated UI after local logout cleanup.
                            admin = null
                            appState.resetAfterLogout()
                        }
                    }
                }
            )
        }
    }
}
