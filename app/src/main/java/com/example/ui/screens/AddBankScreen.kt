package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.BankAccountCategory
import com.example.data.INDIAN_BANK_NAMES
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoBright
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightDialogBg
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MidnightSurface

@Composable
fun AddBankScreen(
  isBusy: Boolean,
  isDepositPaid: Boolean,
  onBack: () -> Unit,
  onSubmit: (
    bankCategory: BankAccountCategory?,
    bankName: String,
    holderName: String,
    accountNumber: String,
    ifscCode: String,
    aadhaarDigits: String,
    activateImmediately: Boolean,
    makePrimary: Boolean,
  ) -> Unit,
) {
  BackHandler(onBack = onBack)

  var selectedCategory by remember { mutableStateOf<BankAccountCategory?>(null) }
  var selectedBankName by remember { mutableStateOf("") }
  var accountNumber by remember { mutableStateOf("") }
  var ifscCode by remember { mutableStateOf("") }
  var holderName by remember { mutableStateOf("") }
  var aadhaarNumber by remember { mutableStateOf("") }
  var activateNow by remember(isDepositPaid) { mutableStateOf(isDepositPaid) }
  var makePrimary by remember { mutableStateOf(true) }

  var showAccountTypeDialog by remember { mutableStateOf(false) }
  var showBankPickerDialog by remember { mutableStateOf(false) }

  val fieldColors =
    OutlinedTextFieldDefaults.colors(
      focusedContainerColor = MidnightSurface,
      unfocusedContainerColor = MidnightSurface,
      focusedBorderColor = IndigoAccent,
      unfocusedBorderColor = MidnightOutline,
      focusedTextColor = MaterialTheme.colorScheme.onSurface,
      unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
      focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
      unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(MidnightBg)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 12.dp),
  ) {
    // Top Header matching Screenshot 1 ("🏛️ Add Bank")
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("add_bank_back")) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = "Back",
          tint = MaterialTheme.colorScheme.onBackground,
        )
      }
      Spacer(modifier = Modifier.width(6.dp))
      Icon(
        imageVector = Icons.Rounded.AccountBalance,
        contentDescription = null,
        tint = IndigoBright,
        modifier = Modifier.size(26.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = "Add Bank",
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
      )
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Account Type Selector
    Text(
      text = "Account Type",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    DarkDropdownBox(
      text = selectedCategory?.label ?: "Select Account Type",
      isPlaceholder = selectedCategory == null,
      onClick = { showAccountTypeDialog = true },
      modifier = Modifier.testTag("select_account_type_dropdown"),
    )

    Spacer(modifier = Modifier.height(18.dp))

    // Select Bank Selector
    Text(
      text = "Select Bank",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    DarkDropdownBox(
      text = selectedBankName.ifBlank { "Select Bank Name" },
      isPlaceholder = selectedBankName.isBlank(),
      onClick = { showBankPickerDialog = true },
      modifier = Modifier.testTag("select_bank_name_dropdown"),
    )

    Spacer(modifier = Modifier.height(18.dp))

    // Account Number
    Text(
      text = "Account Number",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = accountNumber,
      onValueChange = { accountNumber = it.filter { ch -> ch.isDigit() }.take(24) },
      placeholder = { Text("Enter bank account number") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier.fillMaxWidth().testTag("bank_account_number_input"),
    )

    Spacer(modifier = Modifier.height(18.dp))

    // IFSC Code
    Text(
      text = "IFSC Code",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = ifscCode,
      onValueChange = { ifscCode = it.uppercase().take(16) },
      placeholder = { Text("e.g., HDFC0001234") },
      keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier.fillMaxWidth().testTag("bank_ifsc_input"),
    )

    Spacer(modifier = Modifier.height(18.dp))

    // Account Holder Name
    Text(
      text = "Account Holder Name",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = holderName,
      onValueChange = { holderName = it.take(80) },
      placeholder = { Text("Enter account holder name") },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier.fillMaxWidth().testTag("bank_holder_name_input"),
    )

    Spacer(modifier = Modifier.height(26.dp))

    // KYC Details Section matching Screenshot 1
    Text(
      text = "KYC Details",
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
      fontWeight = FontWeight.Bold,
    )
    Spacer(modifier = Modifier.height(12.dp))

    Text(
      text = "Aadhaar Number",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
      value = aadhaarNumber,
      onValueChange = { aadhaarNumber = it.filter { ch -> ch.isDigit() }.take(12) },
      placeholder = { Text("Enter 12 digit Aadhaar number") },
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors = fieldColors,
      modifier = Modifier.fillMaxWidth().testTag("kyc_aadhaar_input"),
    )

    Spacer(modifier = Modifier.height(16.dp))

    Surface(
      color = MidnightSurface,
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, MidnightOutline),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Instant Activate (Running)",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                if (isDepositPaid) "Off = Pending Approval queue"
                else "Min 100 USDT security deposit required first",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = isDepositPaid && activateNow,
            enabled = isDepositPaid,
            onCheckedChange = { activateNow = it },
          )
        }
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider(color = MidnightOutline.copy(alpha = 0.6f))
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Set as Primary Active Bank",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Switch(checked = makePrimary, onCheckedChange = { makePrimary = it })
        }
      }
    }

    Spacer(modifier = Modifier.height(22.dp))

    Button(
      onClick = {
        onSubmit(
          selectedCategory,
          selectedBankName,
          holderName,
          accountNumber,
          ifscCode,
          aadhaarNumber,
          activateNow,
          makePrimary,
        )
      },
      enabled = !isBusy,
      modifier = Modifier.fillMaxWidth().height(54.dp).testTag("submit_add_bank_button"),
      shape = RoundedCornerShape(14.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = IndigoAccent,
          contentColor = Color.White,
        ),
    ) {
      if (isBusy) {
        CircularProgressIndicator(
          modifier = Modifier.size(22.dp),
          color = Color.White,
          strokeWidth = 2.dp,
        )
      } else {
        Text(
          text = "Save Bank Account",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }

  // Account Type Dialog matching Screenshot 1's overlay menu (Select Account Type / Saving / Current)
  if (showAccountTypeDialog) {
    Dialog(onDismissRequest = { showAccountTypeDialog = false }) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MidnightDialogBg,
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable {
                  selectedCategory = null
                  showAccountTypeDialog = false
                }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Select Account Type",
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
            )
            RadioButton(
              selected = selectedCategory == null,
              onClick = {
                selectedCategory = null
                showAccountTypeDialog = false
              },
              colors =
                RadioButtonDefaults.colors(
                  selectedColor = Color(0xFF7AD3C8),
                  unselectedColor = Color.White.copy(alpha = 0.7f),
                ),
            )
          }
          HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

          BankAccountCategory.entries.forEachIndexed { index, category ->
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .clickable {
                    selectedCategory = category
                    showAccountTypeDialog = false
                  }
                  .padding(horizontal = 20.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = category.label,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
              )
              RadioButton(
                selected = selectedCategory == category,
                onClick = {
                  selectedCategory = category
                  showAccountTypeDialog = false
                },
                colors =
                  RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF7AD3C8),
                    unselectedColor = Color.White.copy(alpha = 0.7f),
                  ),
              )
            }
            if (index < BankAccountCategory.entries.lastIndex) {
              HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            }
          }
        }
      }
    }
  }

  // Bank Name Picker Dialog with Search
  if (showBankPickerDialog) {
    var bankSearchQuery by remember { mutableStateOf("") }
    val filteredBanks =
      remember(bankSearchQuery) {
        val q = bankSearchQuery.trim()
        if (q.isEmpty()) INDIAN_BANK_NAMES
        else INDIAN_BANK_NAMES.filter { it.contains(q, ignoreCase = true) }
      }

    Dialog(onDismissRequest = { showBankPickerDialog = false }) {
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MidnightDialogBg,
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "Select Bank Name (${INDIAN_BANK_NAMES.size})",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
          )
          OutlinedTextField(
            value = bankSearchQuery,
            onValueChange = { bankSearchQuery = it },
            placeholder = { Text("Search bank name...") },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search bank",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = fieldColors,
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("bank_search_input"),
          )
          Spacer(modifier = Modifier.height(8.dp))
          HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
          if (filteredBanks.isEmpty()) {
            Text(
              text = "No matching bank found",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White.copy(alpha = 0.7f),
              modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            )
          } else {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
              items(filteredBanks) { bank ->
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 52.dp)
                      .clickable {
                        selectedBankName = bank
                        showBankPickerDialog = false
                      }
                      .padding(horizontal = 20.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = bank,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                  )
                  RadioButton(
                    selected = selectedBankName == bank,
                    onClick = {
                      selectedBankName = bank
                      showBankPickerDialog = false
                    },
                    colors =
                      RadioButtonDefaults.colors(
                        selectedColor = Color(0xFF7AD3C8),
                        unselectedColor = Color.White.copy(alpha = 0.7f),
                      ),
                  )
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DarkDropdownBox(
  text: String,
  isPlaceholder: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick),
    color = MidnightSurface,
    shape = RoundedCornerShape(12.dp),
    border = BorderStroke(1.dp, MidnightOutline),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color =
          if (isPlaceholder) MaterialTheme.colorScheme.onSurfaceVariant
          else MaterialTheme.colorScheme.onSurface,
      )
      Icon(
        imageVector = Icons.Rounded.KeyboardArrowDown,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
