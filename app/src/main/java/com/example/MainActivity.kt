package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AgentTier
import com.example.data.PandaPayDatabase
import com.example.data.PandaPayRepository
import com.example.data.PanelOrder
import com.example.data.SettlementAccount
import com.example.data.UiState
import com.example.ui.PandaPayViewModel
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.AddBankScreen
import com.example.ui.screens.AddPayInSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EnterIdDialog
import com.example.ui.screens.InitiatePayoutSheet
import com.example.ui.screens.OrderDetailSheet
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ReceiveQrSheet
import com.example.ui.screens.SecurityDepositScreen
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PandaPayTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(MidnightBg.toArgb()),
      navigationBarStyle = SystemBarStyle.dark(MidnightSurface.toArgb()),
    )
    setContent {
      PandaPayTheme {
        PandaPayPanelHost()
      }
    }
  }
}

private enum class PanelTab(
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  PANEL(R.string.nav_panel, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
  ORDERS(
    R.string.nav_orders,
    Icons.AutoMirrored.Rounded.ReceiptLong,
    Icons.AutoMirrored.Outlined.ReceiptLong,
  ),
  ACCOUNTS(R.string.nav_accounts, Icons.Rounded.AccountBalance, Icons.Outlined.AccountBalance),
  DEPOSIT(R.string.nav_deposit, Icons.Rounded.Security, Icons.Outlined.Security),
  SETTINGS(R.string.nav_profile, Icons.Rounded.Settings, Icons.Outlined.Settings),
}

@Composable
fun PandaPayPanelHost() {
  val viewModel: PandaPayViewModel =
    viewModel(
      factory =
        viewModelFactory {
          initializer {
            val app = checkNotNull(this[APPLICATION_KEY])
            val dao = PandaPayDatabase.getInstance(app).pandaPayDao()
            PandaPayViewModel(repository = PandaPayRepository(dao))
          }
        },
    )

  val profileState by viewModel.profileState.collectAsStateWithLifecycle()
  val ordersState by viewModel.ordersState.collectAsStateWithLifecycle()
  val accountsState by viewModel.accountsState.collectAsStateWithLifecycle()
  val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
  val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()
  LaunchedEffect(feedbackMessage) {
    val msg = feedbackMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearFeedback()
  }

  var activeTab by rememberSaveable { mutableStateOf(PanelTab.PANEL) }
  var showAddBankScreen by rememberSaveable { mutableStateOf(false) }
  var showAddPayIn by remember { mutableStateOf(false) }
  var showPayoutSheet by remember { mutableStateOf(false) }
  var preselectedPayoutAccount by remember { mutableStateOf<SettlementAccount?>(null) }
  var showQrSheet by remember { mutableStateOf(false) }
  var showEnterIdDialog by remember { mutableStateOf(false) }
  var inspectedOrder by remember { mutableStateOf<PanelOrder?>(null) }

  BackHandler(enabled = !showAddBankScreen && activeTab != PanelTab.PANEL) {
    activeTab = PanelTab.PANEL
  }

  val profile = (profileState as? UiState.Success)?.data
  val accounts = (accountsState as? UiState.Success)?.data.orEmpty()
  val currentTier = profile?.agentTier ?: AgentTier.MIX_FUND

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      containerColor = MidnightBg,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail && !showAddBankScreen) {
          NavigationBar(
            containerColor = MidnightSurface,
            windowInsets = WindowInsets.navigationBars,
          ) {
            PanelTab.entries.forEach { tab ->
              val selected = activeTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { activeTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = { Text(stringResource(tab.labelRes)) },
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail && !showAddBankScreen) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MidnightSurface,
          ) {
            PanelTab.entries.forEach { tab ->
              val selected = activeTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { activeTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = stringResource(tab.labelRes),
                  )
                },
                label = { Text(stringResource(tab.labelRes)) },
              )
            }
          }
        }

        Box(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          contentAlignment = Alignment.TopCenter,
        ) {
          Box(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
            if (showAddBankScreen) {
              AddBankScreen(
                isBusy = isBusy,
                isDepositPaid = profile?.securityDepositPaid == true,
                onBack = { showAddBankScreen = false },
                onSubmit = { category, bankName, holder, accNo, ifsc, aadhaar, activateNow, makePrimary ->
                  viewModel.addBankAccount(
                    bankCategory = category,
                    bankName = bankName,
                    holderName = holder,
                    accountNumber = accNo,
                    ifscCode = ifsc,
                    aadhaarDigits = aadhaar,
                    activateImmediately = activateNow,
                    makePrimary = makePrimary,
                    onSuccess = { showAddBankScreen = false },
                  )
                },
              )
            } else {
              when (activeTab) {
                PanelTab.PANEL -> {
                  DashboardScreen(
                    profileState = profileState,
                    ordersState = ordersState,
                    accountsState = accountsState,
                    isBusy = isBusy,
                    onTogglePanelActive = { active ->
                      viewModel.togglePanelActive(active) { activeTab = PanelTab.DEPOSIT }
                    },
                    onOpenAddBank = { showAddBankScreen = true },
                    onOpenSecurityDeposit = { activeTab = PanelTab.DEPOSIT },
                    onOpenEnterIdDialog = { showEnterIdDialog = true },
                    onOpenAddPayIn = { showAddPayIn = true },
                    onOpenPayout = { preselected ->
                      preselectedPayoutAccount = preselected
                      showPayoutSheet = true
                    },
                    onOpenQr = { showQrSheet = true },
                    onToggleBankStatus = { bank ->
                      viewModel.toggleBankStatus(bank) { activeTab = PanelTab.DEPOSIT }
                    },
                    onOpenAllOrders = { activeTab = PanelTab.ORDERS },
                    onSelectOrder = { inspectedOrder = it },
                    onSettleOrder = viewModel::settlePendingOrder,
                    onRetryProfile = viewModel::ensureProfileInitialized,
                  )
                }
                PanelTab.ORDERS -> {
                  OrdersScreen(
                    ordersState = ordersState,
                    onOpenAddPayIn = { showAddPayIn = true },
                    onSelectOrder = { inspectedOrder = it },
                    onSettleOrder = viewModel::settlePendingOrder,
                  )
                }
                PanelTab.ACCOUNTS -> {
                  AccountsScreen(
                    accountsState = accountsState,
                    isDepositPaid = profile?.securityDepositPaid == true,
                    onOpenAddBank = { showAddBankScreen = true },
                    onSetPrimary = { id -> viewModel.setPrimaryAccount(id) },
                    onToggleStatus = { bank ->
                      viewModel.toggleBankStatus(bank) { activeTab = PanelTab.DEPOSIT }
                    },
                    onPayoutAccount = { acc ->
                      preselectedPayoutAccount = acc
                      showPayoutSheet = true
                    },
                    onDeleteAccount = viewModel::deleteAccount,
                  )
                }
                PanelTab.DEPOSIT -> {
                  SecurityDepositScreen(
                    profile = profile,
                    onShowFeedback = { msg ->
                      coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                  )
                }
                PanelTab.SETTINGS -> {
                  ProfileSettingsScreen(
                    profileState = profileState,
                    isBusy = isBusy,
                    onTogglePanelActive = { active ->
                      viewModel.togglePanelActive(active) { activeTab = PanelTab.DEPOSIT }
                    },
                    onUpdateAgentName = viewModel::updateAgentName,
                    onSelectFundType = viewModel::selectFundType,
                    onOpenSecurityDeposit = { activeTab = PanelTab.DEPOSIT },
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showAddPayIn) {
    AddPayInSheet(
      tier = currentTier,
      isBusy = isBusy,
      onDismiss = { showAddPayIn = false },
      onSubmit = { amount, channel, counterparty, utr, settleNow, note ->
        viewModel.submitPayIn(
          amountRupeesText = amount,
          channel = channel,
          counterparty = counterparty,
          referenceUtr = utr,
          settleImmediately = settleNow,
          note = note,
          onSuccess = { showAddPayIn = false },
        )
      },
    )
  }

  if (showPayoutSheet) {
    InitiatePayoutSheet(
      availableBalancePaise = profile?.availableBalancePaise ?: 0L,
      tier = currentTier,
      accounts = accounts,
      preselectedAccount = preselectedPayoutAccount,
      isBusy = isBusy,
      onDismiss = { showPayoutSheet = false },
      onOpenAddBank = {
        showPayoutSheet = false
        showAddBankScreen = true
      },
      onSubmit = { amount, account, utr, note ->
        viewModel.submitPayout(
          amountRupeesText = amount,
          account = account,
          referenceUtr = utr,
          note = note,
          onSuccess = { showPayoutSheet = false },
        )
      },
    )
  }

  if (showQrSheet && profile != null) {
    ReceiveQrSheet(
      profile = profile,
      onDismiss = { showQrSheet = false },
      onRecordPayIn = { showAddPayIn = true },
    )
  }

  if (showEnterIdDialog) {
    EnterIdDialog(
      onDismiss = { showEnterIdDialog = false },
      onOpenSecurityDeposit = { activeTab = PanelTab.DEPOSIT },
    )
  }

  inspectedOrder?.let { order ->
    OrderDetailSheet(
      order = order,
      isBusy = isBusy,
      onDismiss = { inspectedOrder = null },
      onMarkStatus = { targetStatus ->
        viewModel.settlePendingOrder(order, targetStatus)
        inspectedOrder = null
      },
    )
  }
}
