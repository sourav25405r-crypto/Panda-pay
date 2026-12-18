package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AgentProfile
import com.example.data.AgentTier
import com.example.data.OrderStatus
import com.example.data.OrderType
import com.example.data.PanelOrder
import com.example.data.PaymentChannel
import com.example.data.SettlementAccount
import com.example.data.formatInrExactFromPaise
import com.example.data.formatInrFromPaise
import com.example.data.formatOrderTime
import com.example.data.generateUtrCode
import com.example.ui.components.UpiQrMatrix
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddPayInSheet(
  tier: AgentTier,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (
    amountText: String,
    channel: PaymentChannel,
    counterparty: String,
    utr: String,
    settleNow: Boolean,
    note: String?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var amountText by remember { mutableStateOf("2500") }
  var channel by remember { mutableStateOf(PaymentChannel.UPI_QR) }
  var counterparty by remember { mutableStateOf("") }
  var utr by remember { mutableStateOf(generateUtrCode("UTR")) }
  var settleNow by remember { mutableStateOf(true) }
  var note by remember { mutableStateOf("") }

  val previewPaise = ((amountText.toDoubleOrNull() ?: 0.0) * 100.0).toLong().coerceAtLeast(0L)
  val previewComm = tier.calculateCommissionPaise(previewPaise, OrderType.PAYIN)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MidnightSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
    ) {
      Text(
        text = "Record Pay-In Collection",
        style = MaterialTheme.typography.headlineSmall,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Current rate: ${tier.label} (${tier.ratePercentLabel()})",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(16.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("500", "2500", "5000", "10000").forEach { preset ->
          FilterChip(
            selected = amountText == preset,
            onClick = { amountText = preset },
            label = { Text("₹$preset") },
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = amountText,
        onValueChange = { amountText = it },
        label = { Text("Amount (INR)") },
        prefix = { Text("₹ ") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("payin_amount_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))
      Text("Payment Channel", style = MaterialTheme.typography.labelLarge)
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(PaymentChannel.UPI_QR, PaymentChannel.UPI_ID, PaymentChannel.IMPS).forEach { ch ->
          FilterChip(
            selected = channel == ch,
            onClick = { channel = ch },
            label = { Text(ch.label) },
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = counterparty,
        onValueChange = { counterparty = it },
        label = { Text("Payer / Customer Name") },
        placeholder = { Text("e.g. Aarav Enterprises") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("payin_payer_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = utr,
        onValueChange = { utr = it },
        label = { Text("UTR / Reference Number") },
        singleLine = true,
        trailingIcon = {
          IconButton(onClick = { utr = generateUtrCode("UTR") }) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Generate UTR")
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("payin_utr_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))
      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note (Optional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(12.dp))
      Surface(
        color = MidnightSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = "Estimated Commission",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = formatInrExactFromPaise(previewComm),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Settle Now", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.width(8.dp))
            Switch(checked = settleNow, onCheckedChange = { settleNow = it })
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = {
          onSubmit(amountText, channel, counterparty, utr, settleNow, note.ifBlank { null })
        },
        enabled = !isBusy,
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("submit_payin_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        if (isBusy) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
          Text(
            text = if (settleNow) "Confirm & Credit Balance" else "Create Pending Order",
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InitiatePayoutSheet(
  availableBalancePaise: Long,
  tier: AgentTier,
  accounts: List<SettlementAccount>,
  preselectedAccount: SettlementAccount?,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onOpenAddBank: () -> Unit,
  onSubmit: (
    amountText: String,
    account: SettlementAccount,
    utr: String,
    note: String?,
  ) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedAccount by remember(accounts, preselectedAccount) {
    mutableStateOf(
      preselectedAccount
        ?: accounts.firstOrNull { it.primaryAccount }
        ?: accounts.firstOrNull()
    )
  }
  var amountText by remember { mutableStateOf("1000") }
  var utr by remember { mutableStateOf(generateUtrCode("PO")) }
  var note by remember { mutableStateOf("") }

  val previewPaise = ((amountText.toDoubleOrNull() ?: 0.0) * 100.0).toLong().coerceAtLeast(0L)
  val previewComm = tier.calculateCommissionPaise(previewPaise, OrderType.PAYOUT)

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MidnightSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding()
          .padding(bottom = 24.dp),
    ) {
      Text("Initiate Bank Payout", style = MaterialTheme.typography.headlineSmall)
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Available: ${formatInrFromPaise(availableBalancePaise)} • ${tier.label}: ${tier.ratePercentLabel()}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(16.dp))

      if (accounts.isEmpty()) {
        Surface(
          color = MidnightSurfaceElevated,
          shape = RoundedCornerShape(16.dp),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
              "No bank account added yet",
              style = MaterialTheme.typography.titleSmall,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              "Add a Saving or Current bank account first to withdraw from your panel.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = onOpenAddBank,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
              Text("Add Bank")
            }
          }
        }
      } else {
        Text("Destination Bank", style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          accounts.forEach { acc ->
            FilterChip(
              selected = selectedAccount?.id == acc.id,
              onClick = { selectedAccount = acc },
              label = { Text("${acc.bankName} (${acc.maskedAccountDisplay()})") },
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Withdrawal Amount (INR)") },
          prefix = { Text("₹ ") },
          trailingIcon = {
            if (availableBalancePaise >= 100L) {
              OutlinedButton(
                onClick = { amountText = (availableBalancePaise / 100L).toString() },
                modifier = Modifier.padding(end = 6.dp),
              ) {
                Text("MAX")
              }
            }
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("payout_amount_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = utr,
          onValueChange = { utr = it },
          label = { Text("Payout Reference ID") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text("Note (Optional)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          color = MidnightSurfaceElevated,
          shape = RoundedCornerShape(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("Payout Commission Bonus", style = MaterialTheme.typography.labelLarge)
            Text(
              text = "+${formatInrExactFromPaise(previewComm)}",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.secondary,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = {
            val acc = selectedAccount ?: return@Button
            onSubmit(amountText, acc, utr, note.ifBlank { null })
          },
          enabled = !isBusy && selectedAccount != null && availableBalancePaise >= 100L,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("submit_payout_button"),
          shape = RoundedCornerShape(14.dp),
        ) {
          if (isBusy) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          } else {
            Text("Send Instant Payout", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiveQrSheet(
  profile: AgentProfile,
  onDismiss: () -> Unit,
  onRecordPayIn: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val clipboard = LocalClipboardManager.current
  val isDepositPaid = profile.securityDepositPaid
  val upiHandle = "${profile.agentCode.lowercase()}@pandapay"

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MidnightSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
          .padding(bottom = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text("Panda Pay Merchant QR", style = MaterialTheme.typography.headlineSmall)
      Spacer(modifier = Modifier.height(6.dp))

      if (!isDepositPaid) {
        Text(
          text = "ID deposit ke baad diya jayega",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          color = MidnightSurfaceElevated,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Minimum 100 USDT security deposit complete karne ke baad aapko apna Agent ID aur Merchant QR mil jayega.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
          )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth().height(52.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("Close", fontWeight = FontWeight.Bold)
        }
      } else {
        Text(
          text = "Agent ${profile.agentCode} • ${profile.agentTier.label}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(20.dp))
        UpiQrMatrix(seed = "$upiHandle-${profile.userId}")
        Spacer(modifier = Modifier.height(16.dp))

        Surface(
          color = MidnightSurfaceElevated,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = upiHandle,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = { clipboard.setText(AnnotatedString(upiHandle)) }) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy UPI ID",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Button(
          onClick = {
            onDismiss()
            onRecordPayIn()
          },
          modifier = Modifier.fillMaxWidth().height(52.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("Log Received Payment", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailSheet(
  order: PanelOrder,
  isBusy: Boolean,
  onDismiss: () -> Unit,
  onMarkStatus: (OrderStatus) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MidnightSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp)
          .navigationBarsPadding()
          .padding(bottom = 28.dp),
    ) {
      Text(
        text = "${order.typeEnum.label} Receipt",
        style = MaterialTheme.typography.headlineSmall,
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = formatInrExactFromPaise(order.amountPaise),
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(16.dp))

      DetailLine("Counterparty", order.counterparty)
      DetailLine("Status", order.statusEnum.label)
      DetailLine("Channel", order.channelEnum.label)
      DetailLine("UTR / Reference", order.referenceUtr)
      DetailLine("Commission", "+${formatInrExactFromPaise(order.commissionPaise)}")
      DetailLine("Timestamp", formatOrderTime(order.createdAt))
      if (!order.note.isNullOrBlank()) {
        DetailLine("Note", order.note)
      }

      if (order.statusEnum == OrderStatus.PENDING) {
        Spacer(modifier = Modifier.height(18.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = { onMarkStatus(OrderStatus.FAILED) },
            enabled = !isBusy,
            modifier = Modifier.weight(1f).height(50.dp),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Mark Failed")
          }
          Button(
            onClick = { onMarkStatus(OrderStatus.SUCCESS) },
            enabled = !isBusy,
            modifier = Modifier.weight(1f).height(50.dp),
          ) {
            Icon(
              Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Settle Order")
          }
        }
      }
    }
  }
}

@Composable
private fun DetailLine(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun EnterIdDialog(
  onDismiss: () -> Unit,
  onOpenSecurityDeposit: () -> Unit,
) {
  var idInput by remember { mutableStateOf("") }
  var validationMessage by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = MidnightSurface,
    icon = {
      Icon(
        imageVector = Icons.Rounded.Lock,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = "Enter Activation ID",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "Security deposit ke baad jo Agent ID mila hai, use yahan likhein.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
          value = idInput,
          onValueChange = { raw ->
            idInput = raw.filter { it.isLetterOrDigit() || it == '-' }.uppercase().take(20)
            validationMessage = null
          },
          label = { Text("Agent ID") },
          placeholder = { Text("Enter your ID") },
          singleLine = true,
          isError = validationMessage != null,
          supportingText = validationMessage?.let { msg -> { Text(msg) } },
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Characters,
              keyboardType = KeyboardType.Ascii,
            ),
          modifier = Modifier.fillMaxWidth().testTag("enter_id_dialog_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = {
            onDismiss()
            onOpenSecurityDeposit()
          },
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("enter_id_dialog_deposit_button"),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Icon(
            imageVector = Icons.Rounded.Security,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Deposit 100 USDT to Get ID")
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val clean = idInput.trim()
          validationMessage =
            if (clean.length < 5) {
              "Sahi Agent ID enter karein (minimum 5 characters)."
            } else {
              "ID verification server abhi connected nahi hai. Deposit proof ke saath Telegram par verify karein."
            }
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("enter_id_dialog_submit_button"),
        shape = RoundedCornerShape(12.dp),
      ) {
        Text("Activate ID", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("enter_id_dialog_cancel_button"),
      ) {
        Text("Cancel")
      }
    },
  )
}
