package se.apps.arctic.prismat

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import se.apps.arctic.prismat.data.NetworkMonitor
import se.apps.arctic.prismat.domain.model.ApiState
import se.apps.arctic.prismat.domain.model.Constants
import se.apps.arctic.prismat.presentation.screens.discountscreen.DiscountScreen
import se.apps.arctic.prismat.presentation.screens.errorscreen.ErrorScreen
import se.apps.arctic.prismat.presentation.screens.loadingscreen.LoadingScreen
import se.apps.arctic.prismat.presentation.viewmodels.RepositoryViewModel
import se.apps.arctic.prismat.ui.theme.PrismatTheme
import se.apps.arctic.prismat.ui.theme.Theme

class MainActivity : AppCompatActivity() {
    private val repositoryViewModel: RepositoryViewModel by viewModels()
    private lateinit var networkMonitor: NetworkMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        networkMonitor = NetworkMonitor(this)
        observeNetwork()

        Log.d(Constants.LOGCAT_FILTER, "${getString(R.string.app_name)} ${BuildConfig.VERSION_NAME} started")

        setContent {
            PrismatTheme(dynamicColor = false) {
                AppContent(repositoryViewModel)
            }
        }
    }

    private fun observeNetwork() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                networkMonitor.isConnected.collect { isConnected ->
                    repositoryViewModel.updateNetworkStatus(isConnected)
                }
            }
        }
    }
}

@Composable
fun AppContent(repositoryViewModel: RepositoryViewModel) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Theme.colorScheme.background
    ) {
        if (repositoryViewModel.hasDiscounts && repositoryViewModel.apiState != ApiState.LOADING) {
            DiscountScreen(repositoryViewModel)
        } else {
            when (repositoryViewModel.apiState) {
                ApiState.LOADING -> LoadingScreen()
                ApiState.SUCCESS -> DiscountScreen(repositoryViewModel)
                ApiState.ERROR -> ErrorScreen(ApiState.ERROR)
                ApiState.NO_INTERNET -> ErrorScreen(ApiState.NO_INTERNET)
                ApiState.NO_DISCOUNTS -> ErrorScreen(ApiState.NO_DISCOUNTS)
            }
        }
    }
}
