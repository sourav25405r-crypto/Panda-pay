package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgentProfile
import com.example.data.AgentTier
import com.example.data.BankAccountCategory
import com.example.data.BankStatus
import com.example.data.OrderStatus
import com.example.data.PandaPayRepository
import com.example.data.PanelOrder
import com.example.data.PaymentChannel
import com.example.data.SettlementAccount
import com.example.data.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PandaPayViewModel(
  private val repository: PandaPayRepository,
) : ViewModel() {

  val profileState: StateFlow<UiState<AgentProfile?>> =
    repository
      .observeAgentProfile()
      .map<AgentProfile?, UiState<AgentProfile?>> { UiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        emit(UiState.Error(error.localizedMessage ?: "Failed to load agent panel"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val ordersState: StateFlow<UiState<List<PanelOrder>>> =
    repository
      .observeOrders()
      .map<List<PanelOrder>, UiState<List<PanelOrder>>> { UiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        emit(UiState.Error(error.localizedMessage ?: "Failed to load orders"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val accountsState: StateFlow<UiState<List<SettlementAccount>>> =
    repository
      .observeAccounts()
      .map<List<SettlementAccount>, UiState<List<SettlementAccount>>> { UiState.Success(it) }
      .catch { error ->
        if (error is CancellationException) throw error
        emit(UiState.Error(error.localizedMessage ?: "Failed to load linked accounts"))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _feedbackMessage = MutableStateFlow<String?>(null)
  val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

  init {
    ensureProfileInitialized()
  }

  fun ensureProfileInitialized() {
    viewModelScope.launch {
      val result = repository.ensureAgentProfile()
      result.onFailure { err ->
        _feedbackMessage.value = err.localizedMessage ?: "Unable to initialize panel profile"
      }
    }
  }

  fun clearFeedback() {
    _feedbackMessage.value = null
  }

  fun togglePanelActive(active: Boolean, onDepositRequired: () -> Unit = {}) {
    val profile = (profileState.value as? UiState.Success)?.data
    if (active && profile?.securityDepositPaid != true) {
      _feedbackMessage.value =
        "ID activate karne ke liye minimum 100 USDT security deposit zaroori hai."
      onDepositRequired()
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.togglePanelActive(active)
      _isBusy.value = false
      result
        .onSuccess {
          _feedbackMessage.value =
            if (active) "ID is now ACTIVE & receiving orders"
            else "ID is now INACTIVE (Offline)"
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to update panel status"
        }
    }
  }

  fun updateAgentName(name: String) {
    if (name.trim().length < 2) {
      _feedbackMessage.value = "Agent name must be at least 2 characters"
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateAgentName(name)
      _isBusy.value = false
      result
        .onSuccess { _feedbackMessage.value = "Agent display name updated" }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to update name"
        }
    }
  }

  fun selectFundType(tier: AgentTier) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateFundType(tier)
      _isBusy.value = false
      result
        .onSuccess {
          _feedbackMessage.value = "${tier.label} (${tier.ratePercentLabel()}) activated"
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to update fund type"
        }
    }
  }

  fun submitPayIn(
    amountRupeesText: String,
    channel: PaymentChannel,
    counterparty: String,
    referenceUtr: String,
    settleImmediately: Boolean,
    note: String?,
    onSuccess: () -> Unit,
  ) {
    val paise = parseRupeesToPaise(amountRupeesText)
    if (paise == null || paise < 100L) {
      _feedbackMessage.value = "Enter a valid amount of ₹1 or more"
      return
    }
    if (counterparty.isBlank()) {
      _feedbackMessage.value = "Enter payer or customer name"
      return
    }
    if (referenceUtr.trim().length < 3) {
      _feedbackMessage.value = "Enter a valid UTR / Reference ID (min 3 chars)"
      return
    }

    viewModelScope.launch {
      _isBusy.value = true
      val result =
        repository.createPayInOrder(
          amountPaise = paise,
          channel = channel,
          counterparty = counterparty,
          referenceUtr = referenceUtr,
          settleImmediately = settleImmediately,
          note = note,
        )
      _isBusy.value = false
      result
        .onSuccess {
          _feedbackMessage.value =
            if (settleImmediately) "Pay-In settled & commission credited"
            else "Pending Pay-In order created"
          onSuccess()
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to record Pay-In"
        }
    }
  }

  fun submitPayout(
    amountRupeesText: String,
    account: SettlementAccount,
    referenceUtr: String,
    note: String?,
    onSuccess: () -> Unit,
  ) {
    val paise = parseRupeesToPaise(amountRupeesText)
    if (paise == null || paise < 100L) {
      _feedbackMessage.value = "Enter a valid payout amount of ₹1 or more"
      return
    }
    if (referenceUtr.trim().length < 3) {
      _feedbackMessage.value = "Enter a valid payout reference ID"
      return
    }

    viewModelScope.launch {
      _isBusy.value = true
      val result =
        repository.createPayoutOrder(
          amountPaise = paise,
          account = account,
          referenceUtr = referenceUtr,
          note = note,
        )
      _isBusy.value = false
      result
        .onSuccess {
          _feedbackMessage.value = "Payout sent to ${account.bankName}"
          onSuccess()
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Payout failed"
        }
    }
  }

  fun settlePendingOrder(order: PanelOrder, targetStatus: OrderStatus) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updatePendingOrderStatus(order, targetStatus)
      _isBusy.value = false
      result
        .onSuccess {
          _feedbackMessage.value =
            if (targetStatus == OrderStatus.SUCCESS) "Order marked SUCCESS & balance updated"
            else "Order marked FAILED"
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to update order"
        }
    }
  }

  fun addBankAccount(
    bankCategory: BankAccountCategory?,
    bankName: String,
    holderName: String,
    accountNumber: String,
    ifscCode: String,
    aadhaarDigits: String,
    activateImmediately: Boolean,
    makePrimary: Boolean,
    onSuccess: () -> Unit,
  ) {
    if (bankCategory == null) {
      _feedbackMessage.value = "Please select Account Type (Saving or Current)"
      return
    }
    if (bankName.isBlank()) {
      _feedbackMessage.value = "Please select Bank Name"
      return
    }
    if (accountNumber.trim().length < 6) {
      _feedbackMessage.value = "Enter a valid bank account number"
      return
    }
    if (ifscCode.trim().length < 4) {
      _feedbackMessage.value = "Enter a valid IFSC code (e.g., HDFC0001234)"
      return
    }
    if (holderName.trim().length < 2) {
      _feedbackMessage.value = "Enter account holder name"
      return
    }
    val digitsOnly = aadhaarDigits.filter { it.isDigit() }
    if (digitsOnly.length != 12) {
      _feedbackMessage.value = "Enter 12 digit Aadhaar number for KYC"
      return
    }

    val profile = (profileState.value as? UiState.Success)?.data
    val effectiveActivate = activateImmediately && profile?.securityDepositPaid == true

    viewModelScope.launch {
      _isBusy.value = true
      val result =
        repository.addBankAccount(
          bankCategory = bankCategory,
          bankName = bankName,
          holderName = holderName,
          accountNumber = accountNumber,
          ifscCode = ifscCode,
          aadhaarDigits = digitsOnly,
          activateImmediately = effectiveActivate,
          makePrimary = makePrimary,
        )
      _isBusy.value = false
      result
        .onSuccess {
          _feedbackMessage.value =
            if (effectiveActivate) "$bankName added & Running"
            else "$bankName saved (Pending Security Deposit)"
          onSuccess()
        }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to add bank account"
        }
    }
  }

  fun toggleBankStatus(account: SettlementAccount, onDepositRequired: () -> Unit = {}) {
    val profile = (profileState.value as? UiState.Success)?.data
    val next =
      if (account.statusEnum == BankStatus.RUNNING) BankStatus.PENDING_APPROVAL
      else BankStatus.RUNNING
    if (next == BankStatus.RUNNING && profile?.securityDepositPaid != true) {
      _feedbackMessage.value =
        "Bank activate karne ke liye minimum 100 USDT security deposit zaroori hai."
      onDepositRequired()
      return
    }
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.updateBankStatus(account.id, next)
      _isBusy.value = false
      result
        .onSuccess { _feedbackMessage.value = "${account.bankName} is now ${next.label}" }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to update bank status"
        }
    }
  }

  fun setPrimaryAccount(accountId: String) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.setPrimaryAccount(accountId)
      _isBusy.value = false
      result
        .onSuccess { _feedbackMessage.value = "Primary bank updated" }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to update primary bank"
        }
    }
  }

  fun deleteAccount(accountId: String) {
    viewModelScope.launch {
      _isBusy.value = true
      val result = repository.deleteAccount(accountId)
      _isBusy.value = false
      result
        .onSuccess { _feedbackMessage.value = "Bank account removed" }
        .onFailure { err ->
          _feedbackMessage.value = err.localizedMessage ?: "Failed to remove bank"
        }
    }
  }

  private fun parseRupeesToPaise(input: String): Long? {
    val cleaned = input.trim().replace(",", "")
    val value = cleaned.toDoubleOrNull() ?: return null
    if (value <= 0.0 || value > 10_000_000.0) return null
    return kotlin.math.round(value * 100.0).toLong()
  }

  private companion object {
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
