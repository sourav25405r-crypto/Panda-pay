package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SettlementAccount
import com.example.data.UiState
import com.example.ui.components.AccountRowCard
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoBright
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface

@Composable
fun AccountsScreen(
  accountsState: UiState<List<SettlementAccount>>,
  isDepositPaid: Boolean,
  onOpenAddBank: () -> Unit,
  onSetPrimary: (String) -> Unit,
  onToggleStatus: (SettlementAccount) -> Unit,
  onPayoutAccount: (SettlementAccount) -> Unit,
  onDeleteAccount: (String) -> Unit,
) {
  Scaffold(
    containerColor = MidnightBg,
    floatingActionButton = {
      FloatingActionButton(
        onClick = onOpenAddBank,
        containerColor = IndigoAccent,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("accounts_add_fab"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add Bank")
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .background(MidnightBg)
          .padding(innerPadding)
          .padding(horizontal = 16.dp)
    ) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(text = "Active Bank Accounts", style = MaterialTheme.typography.headlineSmall)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Add Saving or Current bank accounts with KYC to run and withdraw funds.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(14.dp))

      when (accountsState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        is UiState.Error -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(accountsState.message, color = MaterialTheme.colorScheme.error)
          }
        }
        is UiState.Success -> {
          val accounts = accountsState.data
          if (accounts.isEmpty()) {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = MidnightSurface),
              border = BorderStroke(1.dp, MidnightOutline),
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalance,
                  contentDescription = null,
                  tint = IndigoBright,
                  modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = stringResource(R.string.empty_accounts_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.empty_accounts_subtitle),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                  onClick = onOpenAddBank,
                  modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                  Text("Add Bank")
                }
              }
            }
          } else {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(bottom = 88.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(accounts, key = { it.id }) { account ->
                AccountRowCard(
                  account = account,
                  isDepositPaid = isDepositPaid,
                  onSetPrimary = { onSetPrimary(account.id) },
                  onToggleStatus = { onToggleStatus(account) },
                  onPayoutNow = { onPayoutAccount(account) },
                  onDelete = { onDeleteAccount(account.id) },
                )
              }
            }
          }
        }
      }
    }
  }
}
