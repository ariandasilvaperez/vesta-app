package com.vesta.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vesta.app.R
import com.vesta.app.ui.components.VestaSnackbarHost
import kotlinx.coroutines.launch
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vesta.app.data.model.AppLanguage
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.ui.screens.DashboardScreen
import com.vesta.app.ui.screens.DetailScreen
import com.vesta.app.ui.screens.FormScreen
import com.vesta.app.ui.screens.InvoicesScreen
import com.vesta.app.ui.screens.SettingsScreen
import com.vesta.app.ui.viewmodel.DashboardViewModelFactory
import com.vesta.app.ui.viewmodel.DetailLoadState
import com.vesta.app.ui.viewmodel.DetailViewModelFactory
import com.vesta.app.ui.viewmodel.FormViewModelFactory
import com.vesta.app.ui.viewmodel.InvoicesViewModelFactory
import com.vesta.app.ui.viewmodel.SettingsViewModelFactory
import com.vesta.app.ui.viewmodel.SettingsSavedOutcome
import kotlinx.coroutines.delay

// grafo de navegación principal — aquí se cablean pantallas, VMs y callbacks de vuelta
@Composable
fun VestaNavHost(
    navController: NavHostController = rememberNavController(),
    repository: InvoiceRepository,
    onBrandArgbApplied: (Int) -> Unit = {},
    onCurrencyApplied: (DisplayCurrency) -> Unit = {},
    onLanguageApplied: (AppLanguage) -> Unit = {}
) {
    // contador que fuerza recarga del dashboard; al volver hay que refrescar o se quedan datos viejos
    var dashboardRefreshTrigger by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val settingsSavedMessage = stringResource(R.string.settings_saved)
    val deleteErrorMessage = stringResource(R.string.delete_error)
    val invoiceDeletedMessage = stringResource(R.string.invoice_deleted_success)

    fun scheduleDashboardRefresh() {
        scope.launch {
            // esperamos a que termine el fade-out antes de recargar, si no se ve un parpadeo raro
            delay(NAV_FADE_MS.toLong())
            dashboardRefreshTrigger++
        }
    }

    fun goBackOneScreen() {
        navController.popBackStack()
        scheduleDashboardRefresh()
    }

    fun goBackToDashboard() {
        if (!navController.popBackToDashboard()) {
            navController.popBackStack()
        }
        scheduleDashboardRefresh()
    }

    suspend fun handleSettingsSaved(outcome: SettingsSavedOutcome) {
        goBackToDashboard()
        onBrandArgbApplied(outcome.brandArgb)
        onCurrencyApplied(outcome.displayCurrency)
        // cambio de idioma requiere recrear la Activity desde MainActivity
        if (outcome.languageChanged) {
            onLanguageApplied(outcome.appLanguage)
        }
        snackbarHostState.showSnackbar(
            message = settingsSavedMessage,
            duration = SnackbarDuration.Short
        )
    }
    fun onSaveSuccessWithNotification(message: String) {
        goBackToDashboard()
        scope.launch {
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }
    fun onDeleteSuccessWithNotification() {
        goBackToDashboard()
        scope.launch {
            snackbarHostState.showSnackbar(
                message = invoiceDeletedMessage,
                duration = SnackbarDuration.Short
            )
        }
    }
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Dashboard,
        modifier = Modifier.fillMaxSize()
    ) {
        vestaComposable(NavRoutes.Dashboard) { backStackEntry ->
            val viewModel: com.vesta.app.ui.viewmodel.DashboardViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = DashboardViewModelFactory(repository)
            )
            DashboardScreen(
                state = viewModel.state,
                refreshTrigger = dashboardRefreshTrigger,
                onRefresh = viewModel::load,
                onViewAll = { navController.navigate(NavRoutes.Invoices) },
                onAddInvoice = { navController.navigate(NavRoutes.InvoiceForm) },
                onInvoiceClick = { id -> navController.navigate(NavRoutes.invoiceDetail(id)) },
                onChartGranularityChange = viewModel::setChartGranularity,
                onChartMonthPrevious = viewModel::selectPreviousChartMonth,
                onChartMonthNext = viewModel::selectNextChartMonth,
                onOpenSettings = { navController.navigate(NavRoutes.Settings) }
            )
        }
        vestaComposable(NavRoutes.Settings) { backStackEntry ->
            val settingsVm: com.vesta.app.ui.viewmodel.SettingsViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = SettingsViewModelFactory(repository)
            )
            SettingsScreen(
                state = settingsVm.state,
                onMonthlyGoalChange = settingsVm::setMonthlyGoalText,
                onBrandArgbChange = settingsVm::setBrandArgb,
                onDisplayCurrencyChange = settingsVm::setDisplayCurrency,
                onAppLanguageChange = settingsVm::setAppLanguage,
                onRecentCountChange = settingsVm::setRecentCountText,
                onBack = { goBackOneScreen() },
                onSaveRequest = settingsVm::save,
                onSettingsSaved = { outcome -> handleSettingsSaved(outcome) }
            )
        }
        vestaComposable(NavRoutes.Invoices) {
            val viewModel: com.vesta.app.ui.viewmodel.InvoicesViewModel = viewModel(
                factory = InvoicesViewModelFactory(repository)
            )
            InvoicesScreen(
                searchQuery = viewModel.searchQuery,
                invoices = viewModel.invoices,
                onSearchChange = viewModel::setSearchQuery,
                onBack = { goBackOneScreen() },
                onAdd = { navController.navigate(NavRoutes.InvoiceForm) },
                onInvoiceClick = { id -> navController.navigate(NavRoutes.invoiceDetail(id)) }
            )
        }
        vestaComposable(
            route = NavRoutes.InvoiceDetail,
            arguments = listOf(navArgument("invoiceId") { type = NavType.LongType })
        ) { backStackEntry ->
            val invoiceId = backStackEntry.arguments?.getLong("invoiceId") ?: 0L
            if (invoiceId <= 0L) {
                LaunchedEffect(Unit) { goBackOneScreen() } // id inválido, nos vamos
                return@vestaComposable
            }
            val viewModel: com.vesta.app.ui.viewmodel.DetailViewModel = viewModel(
                factory = DetailViewModelFactory(repository, invoiceId)
            )
            val detailLoadState by viewModel.loadState.collectAsState()
            DetailScreen(
                loadState = detailLoadState,
                onBack = { goBackOneScreen() },
                onEdit = {
                    val state = detailLoadState
                    if (state is DetailLoadState.Loaded) {
                        navController.navigate(NavRoutes.invoiceFormEdit(state.detail.invoice.id))
                    }
                },
                onDelete = viewModel::delete,
                onRefresh = viewModel::load,
                onDeleteSuccess = { onDeleteSuccessWithNotification() },
                onDeleteFailed = {
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = deleteErrorMessage,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            )
        }
        vestaComposable(NavRoutes.InvoiceForm) {
            val viewModel: com.vesta.app.ui.viewmodel.FormViewModel = viewModel(
                factory = FormViewModelFactory(repository, editId = null)
            )
            val formLoadState by viewModel.loadState.collectAsState()
            FormScreen(
                state = viewModel.state,
                isEdit = viewModel.isEdit,
                loadState = formLoadState,
                onAmountChange = viewModel::setAmount,
                onClientNameChange = viewModel::setClientName,
                onDueDateChange = viewModel::setDueDate,
                onDescriptionChange = viewModel::setDescription,
                onAddProductLine = viewModel::addProductLine,
                onRemoveProductLine = viewModel::removeProductLine,
                onProductNameChange = viewModel::setProductName,
                onProductQuantityChange = viewModel::setProductQuantity,
                onProductUnitPriceChange = viewModel::setProductUnitPrice,
                onBack = { goBackOneScreen() },
                onSaveRequest = { viewModel.save() },
                onSaveSuccess = { onSaveSuccessWithNotification(it) }
            )
        }
        vestaComposable(
            route = NavRoutes.InvoiceFormEdit,
            arguments = listOf(navArgument("invoiceId") { type = NavType.LongType })
        ) { backStackEntry ->
            val invoiceId = backStackEntry.arguments?.getLong("invoiceId") ?: 0L
            if (invoiceId <= 0L) {
                LaunchedEffect(Unit) { goBackOneScreen() }
                return@vestaComposable
            }
            val viewModel: com.vesta.app.ui.viewmodel.FormViewModel = viewModel(
                factory = FormViewModelFactory(repository, editId = invoiceId)
            )
            val formLoadState by viewModel.loadState.collectAsState()
            FormScreen(
                state = viewModel.state,
                isEdit = true,
                loadState = formLoadState,
                onAmountChange = viewModel::setAmount,
                onClientNameChange = viewModel::setClientName,
                onDueDateChange = viewModel::setDueDate,
                onDescriptionChange = viewModel::setDescription,
                onAddProductLine = viewModel::addProductLine,
                onRemoveProductLine = viewModel::removeProductLine,
                onProductNameChange = viewModel::setProductName,
                onProductQuantityChange = viewModel::setProductQuantity,
                onProductUnitPriceChange = viewModel::setProductUnitPrice,
                onBack = { goBackOneScreen() },
                onSaveRequest = { viewModel.save() },
                onSaveSuccess = { onSaveSuccessWithNotification(it) }
            )
        }
    }
        VestaSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.fillMaxSize()
        )
    }
    }
}
