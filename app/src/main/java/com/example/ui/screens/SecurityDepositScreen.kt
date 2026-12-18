package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgentProfile
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoBright
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.RunningGreen

const val SECURITY_DEPOSIT_TELEGRAM_HANDLE = "@Pandapaysecuritydeposit"
const val SECURITY_DEPOSIT_TELEGRAM_URL = "https://t.me/Pandapaysecuritydeposit"
const val MIN_SECURITY_DEPOSIT_USDT = 100.0

private val USDT_PRESETS = listOf("100", "250", "500", "1000")
private val USDT_NETWORKS = listOf("TRC20", "BEP20", "ERC20")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecurityDepositScreen(
  profile: AgentProfile?,
  onShowFeedback: (String) -> Unit,
) {
  val context = LocalContext.current
  val clipboard = LocalClipboardManager.current

  var amountText by rememberSaveable { mutableStateOf("100") }
  var selectedNetwork by rememberSaveable { mutableStateOf(USDT_NETWORKS.first()) }

  val parsedAmount = amountText.trim().toDoubleOrNull()
  val isBelowMinimum = parsedAmount == null || parsedAmount < MIN_SECURITY_DEPOSIT_USDT
  val displayAmount =
    if (parsedAmount != null && parsedAmount % 1.0 == 0.0) {
      parsedAmount.toLong().toString()
    } else {
      amountText.trim().ifEmpty { "0" }
    }
  val isDepositPaid = profile?.securityDepositPaid == true
  val agentCode = profile?.agentCode.orEmpty()
  val depositMessage =
    buildString {
      append("Hello, I want to make a Panda Pay Security Deposit.\n")
      if (isDepositPaid && agentCode.isNotBlank()) {
        append("Agent ID: $agentCode\n")
      }
      append("Amount: $displayAmount USDT\n")
      append("Network: $selectedNetwork")
      if (!isDepositPaid) {
        append("\nPlease activate my panel and provide my ID.")
      }
    }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(MidnightBg)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Header
    Column(modifier = Modifier.fillMaxWidth()) {
      Text(
        text = stringResource(R.string.security_deposit_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = stringResource(R.string.security_deposit_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // Minimum Requirement Notice Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MidnightSurface),
      border = BorderStroke(1.dp, IndigoAccent.copy(alpha = 0.5f)),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.Top,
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
            modifier = Modifier.size(24.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.security_deposit_min_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.security_deposit_min_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              color = IndigoContainer,
              shape = RoundedCornerShape(99.dp),
            ) {
              Text(
                text = if (isDepositPaid) "ID: ACTIVE" else "ID: NOT ISSUED",
                style = MaterialTheme.typography.labelSmall,
                color = if (isDepositPaid) RunningGreen else IndigoBright,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
            Surface(
              color = MidnightSurfaceElevated,
              shape = RoundedCornerShape(99.dp),
            ) {
              Text(
                text = "MIN: 100 USDT",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }
    }

    // USDT Deposit Amount Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MidnightSurface),
      border = BorderStroke(1.dp, MidnightOutline),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.CurrencyExchange,
            contentDescription = null,
            tint = IndigoBright,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Deposit Amount (USDT)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          USDT_PRESETS.forEach { preset ->
            FilterChip(
              selected = amountText.trim() == preset,
              onClick = { amountText = preset },
              label = { Text("$preset USDT") },
              modifier = Modifier.testTag("deposit_preset_$preset"),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = amountText,
          onValueChange = { input ->
            if (input.length <= 10 && input.all { it.isDigit() || it == '.' }) {
              amountText = input
            }
          },
          label = { Text("Enter USDT Amount") },
          placeholder = { Text("Minimum 100") },
          suffix = {
            Text(
              text = "USDT",
              fontWeight = FontWeight.Bold,
              color = IndigoBright,
            )
          },
          isError = amountText.isNotEmpty() && isBelowMinimum,
          supportingText = {
            Text(
              text =
                if (amountText.isNotEmpty() && isBelowMinimum) {
                  "Minimum security deposit is 100 USDT"
                } else {
                  "Deposit starts from 100 USDT"
                },
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("security_deposit_amount_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Preferred Network",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          USDT_NETWORKS.forEach { network ->
            FilterChip(
              selected = selectedNetwork == network,
              onClick = { selectedNetwork = network },
              label = { Text(network) },
              modifier = Modifier.testTag("deposit_network_${network.lowercase()}"),
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          modifier = Modifier.fillMaxWidth(),
          color = MidnightSurfaceElevated,
          shape = RoundedCornerShape(14.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(
                text = "ID Status",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text =
                  if (isDepositPaid && agentCode.isNotBlank()) "$agentCode • Active"
                  else "Deposit ke baad milega",
                style = MaterialTheme.typography.titleSmall,
                color =
                  if (isDepositPaid) RunningGreen
                  else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "Deposit Amount",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "$displayAmount USDT ($selectedNetwork)",
                style = MaterialTheme.typography.titleSmall,
                color = if (isBelowMinimum) CoralDanger else IndigoBright,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    // Telegram Deposit Action Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MidnightSurface),
      border = BorderStroke(1.dp, IndigoAccent.copy(alpha = 0.55f)),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
        Text(
          text = stringResource(R.string.security_deposit_telegram_title),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Tap the Telegram ID below to chat and complete your USDT deposit.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 60.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                openTelegramLink(context, onShowFeedback)
              }
              .testTag("telegram_link_card"),
          color = IndigoContainer,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, IndigoAccent.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(CircleShape)
                  .background(IndigoAccent),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Send,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = SECURITY_DEPOSIT_TELEGRAM_HANDLE,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = SECURITY_DEPOSIT_TELEGRAM_URL,
                style = MaterialTheme.typography.bodySmall,
                color = IndigoBright,
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
              contentDescription = stringResource(R.string.open_telegram),
              tint = IndigoBright,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
          onClick = {
            if (isBelowMinimum) {
              onShowFeedback("Minimum security deposit is 100 USDT.")
            } else {
              clipboard.setText(AnnotatedString(depositMessage))
              onShowFeedback("Deposit details copied. Opening Telegram...")
              openTelegramLink(context, onShowFeedback)
            }
          },
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 54.dp)
              .testTag("deposit_on_telegram_button"),
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = IndigoAccent,
              contentColor = Color.White,
            ),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Send,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.security_deposit_cta),
            fontWeight = FontWeight.Bold,
          )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = {
              clipboard.setText(AnnotatedString(SECURITY_DEPOSIT_TELEGRAM_URL))
              onShowFeedback("Telegram link copied")
            },
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .testTag("copy_telegram_link_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MidnightOutline),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy Link")
          }
          OutlinedButton(
            onClick = {
              clipboard.setText(AnnotatedString(depositMessage))
              onShowFeedback("Deposit message copied")
            },
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .testTag("copy_deposit_message_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MidnightOutline),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy Details")
          }
        }
      }
    }

    // How it works Card
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MidnightSurface),
      border = BorderStroke(1.dp, MidnightOutline),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
        Text(
          text = "How to Deposit",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        DepositStepRow(number = "1", text = "Select at least 100 USDT and your network (TRC20 / BEP20 / ERC20).")
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = MidnightOutline.copy(alpha = 0.6f),
        )
        DepositStepRow(number = "2", text = "Tap Deposit via Telegram to open $SECURITY_DEPOSIT_TELEGRAM_HANDLE.")
        HorizontalDivider(
          modifier = Modifier.padding(vertical = 8.dp),
          color = MidnightOutline.copy(alpha = 0.6f),
        )
        DepositStepRow(number = "3", text = "Deposit confirm hone ke baad aapko apna Panda Pay ID mil jayega.")
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
  }
}

@Composable
private fun DepositStepRow(
  number: String,
  text: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(28.dp)
          .clip(CircleShape)
          .background(IndigoContainer),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = number,
        style = MaterialTheme.typography.labelLarge,
        color = IndigoBright,
        fontWeight = FontWeight.Bold,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f),
    )
  }
}

private fun openTelegramLink(
  context: Context,
  onShowFeedback: (String) -> Unit,
) {
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SECURITY_DEPOSIT_TELEGRAM_URL))
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    onShowFeedback("No app found to open Telegram link: $SECURITY_DEPOSIT_TELEGRAM_URL")
  }
}
