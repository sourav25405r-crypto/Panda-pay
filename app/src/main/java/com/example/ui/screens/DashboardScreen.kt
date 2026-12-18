package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgentProfile
import com.example.data.OrderStatus
import com.example.data.PanelOrder
import com.example.data.SettlementAccount
import com.example.data.UiState
import com.example.data.formatInrExactFromPaise
import com.example.data.formatInrFromPaise
import com.example.ui.components.ActiveBankRowCard
import com.example.ui.components.OrderRowCard
import com.example.ui.components.PanelStatusTogglePill
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoBright
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated

@Composable
fun DashboardScreen(
  profileState: UiState<AgentProfile?>,
  ordersState: UiState<List<PanelOrder>>,
  accountsState: UiState<List<SettlementAccount>>,
  isBusy: Boolean,
  onTogglePanelActive: (Boolean) -> Unit,
  onOpenAddBank: () -> Unit,
  onOpenSecurityDeposit: () -> Unit,
  onOpenEnterIdDialog: () -> Unit,
  onOpenAddPayIn: () -> Unit,
  onOpenPayout: (SettlementAccount?) -> Unit,
  onOpenQr: () -> Unit,
  onToggleBankStatus: (SettlementAccount) -> Unit,
  onOpenAllOrders: () -> Unit,
  onSelectOrder: (PanelOrder) -> Unit,
  onSettleOrder: (PanelOrder, OrderStatus) -> Unit,
  onRetryProfile: () -> Unit,
) {
  when (profileState) {
    is UiState.Loading -> {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }
    is UiState.Error -> {
      Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = profileState.message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
          )
          Spacer(modifier = Modifier.height(12.dp))
          Button(onClick = onRetryProfile) { Text("Retry") }
        }
      }
    }
    is UiState.Success -> {
      val profile = profileState.data
      if (profile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
        return
      }

      val orders = (ordersState as? UiState.Success)?.data.orEmpty()
      val accounts = (accountsState as? UiState.Success)?.data.orEmpty()
      val recentOrders = orders.take(4)

      LazyColumn(
        modifier = Modifier.fillMaxSize().background(MidnightBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Top Header Bar matching Screenshot 2 ("🐼 Panda Pay   P638204")
        item {
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                  painter = painterResource(id = R.drawable.img_panda_launcher_1797593701230),
                  contentDescription = "Panda Pay",
                  modifier = Modifier.size(40.dp).clip(CircleShape),
                  contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                )
              }

              if (profile.securityDepositPaid) {
                Text(
                  text = profile.agentCode,
                  style = MaterialTheme.typography.titleMedium,
                  color = IndigoBright,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              PanelStatusTogglePill(
                isOnline = profile.isIdActivated,
                isDepositPaid = profile.securityDepositPaid,
                enabled = !isBusy,
                onToggle = { next ->
                  if (!profile.securityDepositPaid) {
                    onOpenEnterIdDialog()
                  } else {
                    onTogglePanelActive(next)
                  }
                },
              )
              Surface(
                color = MidnightSurface,
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.dp, MidnightOutline),
              ) {
                Text(
                  text = "Comm: ${formatInrExactFromPaise(profile.totalCommissionPaise)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = IndigoBright,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }
        }

        // Live Dashboard Card matching Screenshot 2
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, MidnightOutline),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                  contentDescription = null,
                  tint = IndigoBright,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Live Dashboard",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  fontWeight = FontWeight.SemiBold,
                )
              }

              if (!profile.securityDepositPaid) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                  color = IndigoContainer,
                  shape = RoundedCornerShape(99.dp),
                  border = BorderStroke(1.dp, MidnightOutline),
                ) {
                  Text(
                    text = stringResource(R.string.id_inactive_deposit_required),
                    style = MaterialTheme.typography.labelSmall,
                    color = IndigoBright,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = formatInrFromPaise(profile.availableBalancePaise),
                style =
                  MaterialTheme.typography.displaySmall.copy(
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                color = IndigoAccent,
                modifier = Modifier.testTag("available_balance_text"),
              )

              Spacer(modifier = Modifier.height(16.dp))

              // Volume mini pills
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Surface(
                  modifier = Modifier.weight(1f),
                  color = MidnightSurfaceElevated,
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = "Pay-In",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = formatInrFromPaise(profile.todayPayInPaise),
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
                Surface(
                  modifier = Modifier.weight(1f),
                  color = MidnightSurfaceElevated,
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = "Payout",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                      text = formatInrFromPaise(profile.todayPayoutPaise),
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              // Quick Actions
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = onOpenAddPayIn,
                  modifier =
                    Modifier.weight(1f).heightIn(min = 48.dp).testTag("quick_payin_button"),
                  shape = RoundedCornerShape(12.dp),
                  colors =
                    ButtonDefaults.buttonColors(
                      containerColor = IndigoAccent,
                      contentColor = Color.White,
                    ),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Pay-In", fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                  onClick = { onOpenPayout(null) },
                  modifier =
                    Modifier.weight(1f).heightIn(min = 48.dp).testTag("quick_payout_button"),
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Payout")
                }

                OutlinedButton(
                  onClick = onOpenQr,
                  modifier = Modifier.heightIn(min = 48.dp).testTag("quick_qr_button"),
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MidnightOutline),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = stringResource(R.string.quick_qr),
                    modifier = Modifier.size(20.dp),
                    tint = IndigoBright,
                  )
                }
              }
            }
          }
        }

        // Security Deposit Shortcut Card (USDT min 100 via Telegram)
        item {
          Card(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onOpenSecurityDeposit)
                .testTag("dashboard_security_deposit_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, MidnightOutline),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier =
                  Modifier.size(44.dp)
                    .clip(CircleShape)
                    .background(IndigoContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Security,
                  contentDescription = null,
                  tint = IndigoBright,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "ID Activation Required",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Min 100 USDT security deposit ke baad ID activate hoga",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                color = IndigoAccent,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = "Deposit",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }
        }

        // Active Bank Section Card matching Screenshot 2
        item {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MidnightSurface),
            border = BorderStroke(1.dp, MidnightOutline),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = IndigoBright,
                    modifier = Modifier.size(22.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "Active Bank",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                  )
                }

                Surface(
                  modifier =
                    Modifier.heightIn(min = 40.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable(onClick = onOpenAddBank)
                      .testTag("dashboard_add_bank_button"),
                  color = MaterialTheme.colorScheme.primaryContainer,
                  shape = RoundedCornerShape(10.dp),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Add,
                      contentDescription = null,
                      tint = IndigoBright,
                      modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Add Bank",
                      style = MaterialTheme.typography.labelLarge,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              if (accounts.isEmpty()) {
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  color = MidnightSurfaceElevated,
                  shape = RoundedCornerShape(14.dp),
                  border = BorderStroke(1.dp, MidnightOutline),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = "No Active Bank Added",
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Tap Add Bank to link your Saving or Current bank account with KYC.",
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  accounts.forEach { bank ->
                    ActiveBankRowCard(
                      account = bank,
                      isDepositPaid = profile.securityDepositPaid,
                      onToggleStatus = { onToggleBankStatus(bank) },
                      onPayoutNow = { onOpenPayout(bank) },
                    )
                  }
                }
              }
            }
          }
        }

        // Recent Ledger Header
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.recent_activity),
              style = MaterialTheme.typography.titleLarge,
            )
            if (orders.isNotEmpty()) {
              TextButton(
                onClick = onOpenAllOrders,
                modifier = Modifier.heightIn(min = 48.dp),
              ) {
                Text("View All (${orders.size})")
              }
            }
          }
        }

        if (recentOrders.isEmpty()) {
          item {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MidnightSurface),
              border = BorderStroke(1.dp, MidnightOutline),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                  contentDescription = null,
                  tint = IndigoBright,
                  modifier = Modifier.size(36.dp),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = stringResource(R.string.empty_orders_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = stringResource(R.string.empty_orders_subtitle),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(recentOrders, key = { it.id }) { order ->
            OrderRowCard(
              order = order,
              onClick = { onSelectOrder(order) },
              onMarkSuccess = { onSettleOrder(order, OrderStatus.SUCCESS) },
              onMarkFailed = { onSettleOrder(order, OrderStatus.FAILED) },
            )
          }
        }
      }
    }
  }
}
