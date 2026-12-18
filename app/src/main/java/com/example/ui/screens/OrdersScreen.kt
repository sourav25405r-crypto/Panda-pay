package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OrderStatus
import com.example.data.OrderType
import com.example.data.PanelOrder
import com.example.data.UiState
import com.example.ui.components.OrderRowCard

private enum class OrderFilter(val label: String) {
  ALL("All"),
  PAYIN("Pay-In"),
  PAYOUT("Payout"),
  PENDING("Pending"),
  SUCCESS("Success"),
}

@Composable
fun OrdersScreen(
  ordersState: UiState<List<PanelOrder>>,
  onOpenAddPayIn: () -> Unit,
  onSelectOrder: (PanelOrder) -> Unit,
  onSettleOrder: (PanelOrder, OrderStatus) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedFilter by remember { mutableStateOf(OrderFilter.ALL) }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = onOpenAddPayIn,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("orders_add_fab"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "Add Pay-In Order")
      }
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 16.dp)
    ) {
      Spacer(modifier = Modifier.height(12.dp))
      Text(text = "Orders & Ledger", style = MaterialTheme.typography.headlineSmall)
      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search by UTR, payer, or channel") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("orders_search_input"),
      )

      Spacer(modifier = Modifier.height(10.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(OrderFilter.entries) { filter ->
          FilterChip(
            selected = selectedFilter == filter,
            onClick = { selectedFilter = filter },
            label = { Text(filter.label) },
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      when (ordersState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
          }
        }
        is UiState.Error -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(ordersState.message, color = MaterialTheme.colorScheme.error)
          }
        }
        is UiState.Success -> {
          val filtered =
            remember(ordersState.data, searchQuery, selectedFilter) {
              val q = searchQuery.trim().lowercase()
              ordersState.data.filter { order ->
                val matchesFilter =
                  when (selectedFilter) {
                    OrderFilter.ALL -> true
                    OrderFilter.PAYIN -> order.typeEnum == OrderType.PAYIN
                    OrderFilter.PAYOUT -> order.typeEnum == OrderType.PAYOUT
                    OrderFilter.PENDING -> order.statusEnum == OrderStatus.PENDING
                    OrderFilter.SUCCESS -> order.statusEnum == OrderStatus.SUCCESS
                  }
                val matchesSearch =
                  q.isEmpty() ||
                    order.referenceUtr.lowercase().contains(q) ||
                    order.counterparty.lowercase().contains(q) ||
                    order.channelEnum.label.lowercase().contains(q)
                matchesFilter && matchesSearch
              }
            }

          if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = Icons.Rounded.ReceiptLong,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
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
          } else {
            Row(
              modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "${filtered.size} transactions",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(bottom = 88.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(filtered, key = { it.id }) { order ->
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
  }
}
