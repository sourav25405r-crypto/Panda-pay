package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BankStatus
import com.example.data.OrderStatus
import com.example.data.OrderType
import com.example.data.PanelOrder
import com.example.data.SettlementAccount
import com.example.data.formatInrExactFromPaise
import com.example.data.formatInrFromPaise
import com.example.data.formatOrderTime
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.IndigoBright
import com.example.ui.theme.IndigoContainer
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MidnightSurfaceElevated
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.RunningGreen
import com.example.ui.theme.TextMuted

@Composable
fun PanelStatusTogglePill(
  isOnline: Boolean,
  isDepositPaid: Boolean,
  enabled: Boolean,
  onToggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isActive = isDepositPaid && isOnline
  val bgColor =
    when {
      !isDepositPaid -> MidnightSurface
      isActive -> MaterialTheme.colorScheme.tertiaryContainer
      else -> MaterialTheme.colorScheme.surfaceVariant
    }
  val borderColor =
    when {
      !isDepositPaid -> MidnightOutline
      isActive -> RunningGreen.copy(alpha = 0.55f)
      else -> MaterialTheme.colorScheme.outline
    }
  val contentColor =
    when {
      !isDepositPaid -> IndigoBright
      isActive -> MaterialTheme.colorScheme.onTertiaryContainer
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

  Surface(
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(99.dp))
        .clickable(enabled = enabled) { onToggle(!isActive) }
        .testTag("panel_status_toggle"),
    color = bgColor,
    shape = RoundedCornerShape(99.dp),
    border = BorderStroke(1.dp, borderColor),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (!isDepositPaid) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = null,
          tint = IndigoBright,
          modifier = Modifier.size(14.dp),
        )
      } else {
        Box(
          modifier =
            Modifier.size(9.dp)
              .clip(CircleShape)
              .background(if (isActive) RunningGreen else MaterialTheme.colorScheme.onSurfaceVariant)
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text =
          if (isActive) stringResource(R.string.panel_status_online)
          else stringResource(R.string.panel_status_offline),
        style = MaterialTheme.typography.labelSmall,
        color = contentColor,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}

@Composable
fun ActiveBankRowCard(
  account: SettlementAccount,
  isDepositPaid: Boolean,
  onToggleStatus: () -> Unit,
  onPayoutNow: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isRunning = isDepositPaid && account.statusEnum == BankStatus.RUNNING
  val statusColor =
    when {
      !isDepositPaid -> TextMuted
      isRunning -> RunningGreen
      else -> PendingAmber
    }
  val statusLabel =
    when {
      !isDepositPaid -> "Deposit Required"
      isRunning -> BankStatus.RUNNING.label
      else -> BankStatus.PENDING_APPROVAL.label
    }

  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onToggleStatus)
        .testTag("active_bank_card_${account.id}"),
    color = MidnightSurfaceElevated,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.AccountBalance,
        contentDescription = account.bankName,
        tint = IndigoBright,
        modifier = Modifier.size(26.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${account.bankName} (${account.categoryEnum.label})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = "A/C: ${account.maskedAccountDisplay()} | IFSC: ${account.ifscOrProvider}",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector =
                when {
                  !isDepositPaid -> Icons.Rounded.Lock
                  isRunning -> Icons.Rounded.CheckCircle
                  else -> Icons.Rounded.Schedule
                },
              contentDescription = statusLabel,
              tint = statusColor,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = statusLabel,
              style = MaterialTheme.typography.titleSmall,
              color = statusColor,
            )
          }

          if (isRunning) {
            Surface(
              modifier =
                Modifier.heightIn(min = 36.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onPayoutNow),
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "Payout",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          } else {
            Surface(
              modifier =
                Modifier.heightIn(min = 36.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable(onClick = onToggleStatus),
              color = MaterialTheme.colorScheme.tertiaryContainer,
              shape = RoundedCornerShape(8.dp),
            ) {
              Text(
                text = "Activate",
                style = MaterialTheme.typography.labelMedium,
                color = RunningGreen,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun OrderRowCard(
  order: PanelOrder,
  onClick: () -> Unit,
  onMarkSuccess: (() -> Unit)? = null,
  onMarkFailed: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val isPayIn = order.typeEnum == OrderType.PAYIN
  val directionColor = if (isPayIn) RunningGreen else IndigoBright
  val statusColor =
    when (order.statusEnum) {
      OrderStatus.SUCCESS -> RunningGreen
      OrderStatus.PENDING -> PendingAmber
      OrderStatus.FAILED -> CoralDanger
    }

  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .testTag("order_card_${order.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(directionColor.copy(alpha = 0.15f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector =
              if (isPayIn) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
            contentDescription = order.typeEnum.label,
            tint = directionColor,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = order.counterparty,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(status = order.statusEnum, color = statusColor)
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${order.typeEnum.label} • ${order.channelEnum.label} • ${formatOrderTime(order.createdAt)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "UTR: ${order.referenceUtr}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text =
              (if (isPayIn) "+" else "-") + formatInrFromPaise(order.amountPaise),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color =
              if (order.statusEnum == OrderStatus.FAILED) MaterialTheme.colorScheme.onSurfaceVariant
              else directionColor,
          )
          if (order.commissionPaise > 0L) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = "+${formatInrExactFromPaise(order.commissionPaise)} comm",
              style = MaterialTheme.typography.labelSmall,
              color = IndigoBright,
            )
          }
        }
      }

      if (order.statusEnum == OrderStatus.PENDING && onMarkSuccess != null && onMarkFailed != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onMarkFailed,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Mark Failed")
          }
          FilledTonalButton(
            onClick = onMarkSuccess,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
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
fun StatusBadge(status: OrderStatus, color: Color) {
  val icon =
    when (status) {
      OrderStatus.SUCCESS -> Icons.Rounded.CheckCircle
      OrderStatus.PENDING -> Icons.Rounded.Schedule
      OrderStatus.FAILED -> Icons.Rounded.Close
    }
  Surface(
    color = color.copy(alpha = 0.16f),
    shape = RoundedCornerShape(99.dp),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(12.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = status.label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = color,
      )
    }
  }
}

@Composable
fun AccountRowCard(
  account: SettlementAccount,
  isDepositPaid: Boolean,
  onSetPrimary: () -> Unit,
  onToggleStatus: () -> Unit,
  onPayoutNow: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isRunning = isDepositPaid && account.statusEnum == BankStatus.RUNNING
  val statusColor =
    when {
      !isDepositPaid -> TextMuted
      isRunning -> RunningGreen
      else -> PendingAmber
    }
  val statusLabel =
    when {
      !isDepositPaid -> "Deposit Required"
      isRunning -> BankStatus.RUNNING.label
      else -> BankStatus.PENDING_APPROVAL.label
    }

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border =
      BorderStroke(
        width = if (account.primaryAccount) 1.5.dp else 1.dp,
        color =
          if (account.primaryAccount) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
      ),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.AccountBalance,
            contentDescription = account.bankName,
            tint = IndigoBright,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "${account.bankName} (${account.categoryEnum.label})",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false),
            )
            if (account.primaryAccount) {
              Spacer(modifier = Modifier.width(8.dp))
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(99.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = IndigoBright,
                    modifier = Modifier.size(12.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "PRIMARY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "A/C: ${account.maskedAccountDisplay()} | IFSC: ${account.ifscOrProvider}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector =
                when {
                  !isDepositPaid -> Icons.Rounded.Lock
                  isRunning -> Icons.Rounded.CheckCircle
                  else -> Icons.Rounded.Schedule
                },
              contentDescription = null,
              tint = statusColor,
              modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text =
                if (account.aadhaarLast4.isNotBlank())
                  "$statusLabel • KYC ****${account.aadhaarLast4}"
                else statusLabel,
              style = MaterialTheme.typography.labelSmall,
              color = statusColor,
            )
          }
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Remove bank",
            tint = MaterialTheme.colorScheme.error,
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onToggleStatus,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(if (isRunning) "Set Pending" else "Run Bank")
        }
        if (!account.primaryAccount) {
          OutlinedButton(
            onClick = onSetPrimary,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
          ) {
            Text("Primary")
          }
        }
        FilledTonalButton(
          onClick = onPayoutNow,
          modifier = Modifier.weight(1f).heightIn(min = 48.dp),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text("Payout")
        }
      }
    }
  }
}

@Composable
fun UpiQrMatrix(
  seed: String,
  modifier: Modifier = Modifier,
) {
  val moduleCount = 17
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = Color.White,
    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
  ) {
    Canvas(modifier = Modifier.padding(16.dp).size(168.dp)) {
      val cellSize = size.width / moduleCount
      val dark = Color(0xFF0E1023)
      val indigo = Color(0xFF5D6BFF)

      fun isFinder(r: Int, c: Int): Boolean {
        val inTopLeft = r < 5 && c < 5
        val inTopRight = r < 5 && c >= moduleCount - 5
        val inBottomLeft = r >= moduleCount - 5 && c < 5
        return inTopLeft || inTopRight || inBottomLeft
      }

      fun finderFilled(r: Int, c: Int): Boolean {
        val lr = if (r >= moduleCount - 5) r - (moduleCount - 5) else r
        val lc = if (c >= moduleCount - 5) c - (moduleCount - 5) else c
        return lr == 0 || lr == 4 || lc == 0 || lc == 4 || (lr == 2 && lc == 2)
      }

      val hashBase = seed.hashCode()
      for (r in 0 until moduleCount) {
        for (c in 0 until moduleCount) {
          val filled =
            if (isFinder(r, c)) {
              finderFilled(r, c)
            } else {
              val v = (hashBase * 31 + r * 17 + c * 13 + (r * c)) and 0x7fffffff
              v % 3 != 0
            }
          if (filled) {
            val isCenter = r in 7..9 && c in 7..9
            drawRect(
              color = if (isCenter) indigo else dark,
              topLeft = Offset(c * cellSize, r * cellSize),
              size = Size(cellSize * 0.92f, cellSize * 0.92f),
            )
          }
        }
      }
    }
  }
}
