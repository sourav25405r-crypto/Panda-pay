package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.AgentProfile
import com.example.data.AgentTier
import com.example.data.UiState
import com.example.data.formatInrExactFromPaise
import com.example.ui.theme.IndigoBright
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.MidnightOutline

@Composable
fun ProfileSettingsScreen(
  profileState: UiState<AgentProfile?>,
  isBusy: Boolean,
  onTogglePanelActive: (Boolean) -> Unit,
  onUpdateAgentName: (String) -> Unit,
  onSelectFundType: (AgentTier) -> Unit,
  onOpenSecurityDeposit: () -> Unit,
) {
  val profile = (profileState as? UiState.Success)?.data
  var showEditNameDialog by remember { mutableStateOf(false) }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(text = "Agent Panel Settings", style = MaterialTheme.typography.headlineSmall)

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(54.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.VerifiedUser,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = profile?.displayName ?: "Panda Agent",
            style = MaterialTheme.typography.titleLarge,
          )
          Spacer(modifier = Modifier.height(6.dp))
          val badgeTier = profile?.agentTier ?: AgentTier.MIX_FUND
          val isDepositPaid = profile?.securityDepositPaid == true
          Surface(
            color = IndigoContainer,
            shape = RoundedCornerShape(99.dp),
          ) {
            Text(
              text =
                if (isDepositPaid)
                  "ID: ${profile.agentCode} • ${badgeTier.label} (${badgeTier.ratePercentLabel()})"
                else "ID deposit ke baad diya jayega",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        IconButton(
          onClick = { showEditNameDialog = true },
          modifier = Modifier.testTag("edit_agent_name_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Edit,
            contentDescription = "Edit Agent Name",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MidnightOutline),
    ) {
      val depositPaid = profile?.securityDepositPaid == true
      Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "ID Activation Status", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text =
                if (depositPaid) "Pause or resume incoming Pay-In order routing on your panel."
                else "Minimum 100 USDT security deposit ke baad aapka ID diya jayega aur activate hoga.",
              style = MaterialTheme.typography.bodyMedium,
              color = if (depositPaid) MaterialTheme.colorScheme.onSurfaceVariant else IndigoBright,
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Switch(
            checked = profile?.isIdActivated == true,
            enabled = !isBusy && profile != null && depositPaid,
            onCheckedChange = onTogglePanelActive,
          )
        }
        if (!depositPaid) {
          Spacer(modifier = Modifier.height(12.dp))
          Button(
            onClick = onOpenSecurityDeposit,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_deposit_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Security,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.security_deposit_title))
          }
        }
      }
    }

    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
        Text(text = "Fund Commission Rates", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Tap any fund to activate its rate on your panel.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(10.dp))
        AgentTier.entries.forEachIndexed { idx, tier ->
          val active = (profile?.agentTier ?: AgentTier.MIX_FUND) == tier
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = !isBusy && !active) { onSelectFundType(tier) }
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .testTag("fund_slab_${tier.name.lowercase()}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${tier.label} - ${tier.ratePercentLabel()}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color =
                  if (active) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = if (active) "Active commission rate" else "Tap to activate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (active) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(99.dp),
              ) {
                Text(
                  text = "ACTIVE",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            } else {
              Text(
                text = tier.ratePercentLabel(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
              )
            }
          }
          if (idx < AgentTier.entries.lastIndex) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
          }
        }
      }
    }

    if (profile != null) {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Text(text = "Lifetime Summary", style = MaterialTheme.typography.titleMedium)
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "Total Earned Commission: ${formatInrExactFromPaise(profile.totalCommissionPaise)}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }

  if (showEditNameDialog && profile != null) {
    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    AlertDialog(
      onDismissRequest = { showEditNameDialog = false },
      title = { Text("Update Agent Name") },
      text = {
        OutlinedTextField(
          value = draftName,
          onValueChange = { draftName = it },
          label = { Text("Agent Display Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onUpdateAgentName(draftName)
            showEditNameDialog = false
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
      },
    )
  }
}
