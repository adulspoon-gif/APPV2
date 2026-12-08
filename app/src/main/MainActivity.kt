package id.kasirpribadi.kasir

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import id.kasirpribadi.kasir.core.*
import id.kasirpribadi.kasir.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            KasirTheme {
                KasirRoot()
            }
        }
    }
}

@Composable
fun KasirRoot(app: AppState = viewModel()) {
    AppBackground {
        when {
            app.booting -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ThemeColors.Blue3)
                }
            }
            app.me == null -> LoginScreen(app)
            app.me?.role == "pelanggan" -> CustomerPortalScreen(app)
            app.me?.isAdmin == true && app.workspace == WorkspaceMode.Picker -> WorkspacePickerScreen(app)
            app.me?.isAdmin == true && app.workspace == WorkspaceMode.Asset -> AssetShell(app)
            else -> AdminShell(app)
        }
        ToastOverlay(app.toast)

        app.updateAvailable?.let { info ->
            AutoUpdateDialog(
                info = info,
                serverUrl = app.serverURL,
                onDismiss = { app.updateAvailable = null }
            )
        }
    }
}

@Composable
private fun AdminShell(app: AppState) {
    Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        when (app.tab) {
            AppTab.Dashboard -> DashboardScreen(app)
            AppTab.Kasir -> PosScreen(app)
            AppTab.Riwayat -> SalesScreen(app)
            AppTab.Pelanggan -> CustomersScreen(app)
            AppTab.Lainnya -> MoreScreen(app)
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            FloatingTabBar(
                current = app.tab,
                cartCount = app.cartCount,
                allowed = { t -> app.hasPerm(t.perm) },
                onSelect = { app.tab = it }
            )
        }
    }
}
