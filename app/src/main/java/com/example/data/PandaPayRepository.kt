package com.example.data

import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PandaPayRepository(
  private val dao: PandaPayDao,
) {

  suspend fun ensureAgentProfile(): Result<Unit> =
    try {
      dao.insertProfileIfAbsent(AgentProfileEntity())
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  fun observeAgentProfile(): Flow<AgentProfile?> =
    dao.observeProfile().map { it?.toDomain() }

  fun observeOrders(): Flow<List<PanelOrder>> =
    dao.observeOrders().map { list -> list.map { it.toDomain() } }

  fun observeAccounts(): Flow<List<SettlementAccount>> =
    dao.observeAccounts().map { list -> list.map { it.toDomain() } }

  suspend fun togglePanelActive(active: Boolean): Result<Unit> =
    try {
      val current = dao.getProfileOnce() ?: AgentProfileEntity()
      require(!active || current.securityDepositPaid) {
        "ID activate karne ke liye minimum 100 USDT security deposit zaroori hai."
      }
      dao.updateProfile(
        current.copy(
          panelActive = active && current.securityDepositPaid,
          updatedAt = System.currentTimeMillis(),
        )
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun updateAgentName(displayName: String): Result<Unit> =
    try {
      val clean = displayName.trim()
      require(clean.length in 2..80) { "Agent name must be 2 to 80 characters." }
      val current = dao.getProfileOnce() ?: AgentProfileEntity()
      dao.updateProfile(
        current.copy(
          displayName = clean,
          updatedAt = System.currentTimeMillis(),
        )
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun updateFundType(tier: AgentTier): Result<Unit> =
    try {
      val current = dao.getProfileOnce() ?: AgentProfileEntity()
      dao.updateProfile(
        current.copy(
          tier = tier.name,
          updatedAt = System.currentTimeMillis(),
        )
      )
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun createPayInOrder(
    amountPaise: Long,
    channel: PaymentChannel,
    counterparty: String,
    referenceUtr: String,
    settleImmediately: Boolean,
    note: String?,
  ): Result<Unit> =
    try {
      require(amountPaise in 100L..10_000_000_00L) {
        "Amount must be between ₹1 and ₹1,00,00,000."
      }
      val cleanParty = counterparty.trim()
      val cleanUtr = referenceUtr.trim()
      require(cleanParty.length in 1..80) { "Payer name must be 1 to 80 characters." }
      require(cleanUtr.length in 3..64) { "Reference / UTR must be 3 to 64 characters." }
      val cleanNote = note?.trim()?.takeIf { it.isNotBlank() }?.take(200)
      val now = System.currentTimeMillis()
      val status = if (settleImmediately) OrderStatus.SUCCESS else OrderStatus.PENDING

      val entity =
        PanelOrderEntity(
          id = UUID.randomUUID().toString(),
          orderType = OrderType.PAYIN.name,
          channel = channel.name,
          amountPaise = amountPaise,
          commissionPaise = 0L,
          status = status.name,
          referenceUtr = cleanUtr,
          counterparty = cleanParty,
          note = cleanNote,
          createdAt = now,
          updatedAt = now,
        )
      dao.createPayInAtomic(entity, settleImmediately)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun createPayoutOrder(
    amountPaise: Long,
    account: SettlementAccount,
    referenceUtr: String,
    note: String?,
  ): Result<Unit> =
    try {
      require(amountPaise in 100L..10_000_000_00L) {
        "Payout amount must be between ₹1 and ₹1,00,00,000."
      }
      val cleanUtr = referenceUtr.trim()
      require(cleanUtr.length in 3..64) { "Reference / UTR must be 3 to 64 characters." }
      val cleanNote = note?.trim()?.takeIf { it.isNotBlank() }?.take(200)
      val channel =
        if (account.typeEnum == AccountType.UPI) PaymentChannel.UPI_ID else PaymentChannel.IMPS
      val label =
        if (account.typeEnum == AccountType.BANK) "${account.bankName} (${account.maskedAccountDisplay()})"
        else "${account.holderName} (${account.identifier})"
      val counterparty = label.take(80)
      val now = System.currentTimeMillis()

      val entity =
        PanelOrderEntity(
          id = UUID.randomUUID().toString(),
          orderType = OrderType.PAYOUT.name,
          channel = channel.name,
          amountPaise = amountPaise,
          commissionPaise = 0L,
          status = OrderStatus.SUCCESS.name,
          referenceUtr = cleanUtr,
          counterparty = counterparty,
          accountId = account.id.takeIf { it.isNotBlank() },
          note = cleanNote,
          createdAt = now,
          updatedAt = now,
        )
      dao.createPayoutAtomic(entity)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun updatePendingOrderStatus(
    order: PanelOrder,
    targetStatus: OrderStatus,
  ): Result<Unit> =
    try {
      require(order.id.isNotBlank()) { "Order ID missing." }
      require(targetStatus == OrderStatus.SUCCESS || targetStatus == OrderStatus.FAILED) {
        "Target status must be SUCCESS or FAILED."
      }
      dao.settlePendingOrderAtomic(order.id, targetStatus)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun addBankAccount(
    bankCategory: BankAccountCategory,
    bankName: String,
    holderName: String,
    accountNumber: String,
    ifscCode: String,
    aadhaarDigits: String,
    activateImmediately: Boolean,
    makePrimary: Boolean,
  ): Result<Unit> =
    try {
      val cleanBank = bankName.trim()
      val cleanHolder = holderName.trim()
      val cleanAcc = accountNumber.trim()
      val cleanIfsc = ifscCode.trim().uppercase()
      val cleanAadhaar = aadhaarDigits.filter { it.isDigit() }

      require(cleanBank.isNotBlank()) { "Select a bank name." }
      require(cleanHolder.length in 2..80) { "Account holder name must be 2 to 80 characters." }
      require(cleanAcc.length in 6..24) { "Enter a valid bank account number (6 to 24 digits)." }
      require(cleanIfsc.length in 4..16) { "Enter a valid IFSC code (e.g., HDFC0001234)." }
      require(cleanAadhaar.length == 12) { "Enter a valid 12-digit Aadhaar number." }

      val profile = dao.getProfileOnce() ?: AgentProfileEntity()
      val canActivate = activateImmediately && profile.securityDepositPaid
      val now = System.currentTimeMillis()
      val status = if (canActivate) BankStatus.RUNNING else BankStatus.PENDING_APPROVAL

      val entity =
        SettlementAccountEntity(
          id = UUID.randomUUID().toString(),
          accountType = AccountType.BANK.name,
          bankName = cleanBank,
          bankCategory = bankCategory.name,
          bankStatus = status.name,
          holderName = cleanHolder,
          identifier = cleanAcc,
          ifscOrProvider = cleanIfsc,
          aadhaarLast4 = cleanAadhaar.takeLast(4),
          primaryAccount = makePrimary,
          verified = canActivate,
          createdAt = now,
          updatedAt = now,
        )
      dao.addAccountAtomic(entity)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun updateBankStatus(accountId: String, status: BankStatus): Result<Unit> =
    try {
      require(accountId.isNotBlank()) { "Account ID missing." }
      val profile = dao.getProfileOnce() ?: AgentProfileEntity()
      require(status != BankStatus.RUNNING || profile.securityDepositPaid) {
        "Bank activate karne ke liye minimum 100 USDT security deposit zaroori hai."
      }
      dao.updateBankStatus(accountId, status.name, System.currentTimeMillis())
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun setPrimaryAccount(targetId: String): Result<Unit> =
    try {
      require(targetId.isNotBlank()) { "Account ID missing." }
      dao.setPrimaryAccount(targetId, System.currentTimeMillis())
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }

  suspend fun deleteAccount(accountId: String): Result<Unit> =
    try {
      require(accountId.isNotBlank()) { "Account ID missing." }
      dao.deleteAccountById(accountId)
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Result.failure(e)
    }
}
