package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}

enum class OrderType(val label: String) {
  PAYIN("Pay-In"),
  PAYOUT("Payout");

  companion object {
    fun safeFrom(raw: String): OrderType =
      entries.firstOrNull { it.name == raw } ?: PAYIN
  }
}

enum class PaymentChannel(val label: String) {
  UPI_QR("UPI QR"),
  UPI_ID("UPI ID"),
  IMPS("IMPS"),
  BANK("Bank Transfer");

  companion object {
    fun safeFrom(raw: String): PaymentChannel =
      entries.firstOrNull { it.name == raw } ?: UPI_QR
  }
}

enum class OrderStatus(val label: String) {
  PENDING("Pending"),
  SUCCESS("Success"),
  FAILED("Failed");

  companion object {
    fun safeFrom(raw: String): OrderStatus =
      entries.firstOrNull { it.name == raw } ?: PENDING
  }
}

enum class AccountType(val label: String) {
  BANK("Bank Account"),
  UPI("UPI ID");

  companion object {
    fun safeFrom(raw: String): AccountType =
      entries.firstOrNull { it.name == raw } ?: BANK
  }
}

enum class BankAccountCategory(val label: String) {
  SAVING("Saving"),
  CURRENT("Current");

  companion object {
    fun safeFrom(raw: String): BankAccountCategory =
      entries.firstOrNull { it.name == raw } ?: SAVING
  }
}

enum class BankStatus(val label: String) {
  RUNNING("Running"),
  PENDING_APPROVAL("Pending Approval");

  companion object {
    fun safeFrom(raw: String): BankStatus =
      entries.firstOrNull { it.name == raw } ?: PENDING_APPROVAL
  }
}

enum class AgentTier(
  val label: String,
  val payInRateBps: Long,
  val payoutRateBps: Long,
) {
  MIX_FUND("Mix Fund", 3500L, 3500L),
  GAME_FUND("Game Fund", 800L, 800L),
  STOCK_FUND("Stock Fund", 2200L, 2200L);

  fun ratePercentLabel(): String = commissionRatePercent(OrderType.PAYIN)

  fun commissionRatePercent(orderType: OrderType): String {
    val bps = if (orderType == OrderType.PAYIN) payInRateBps else payoutRateBps
    val whole = bps / 100
    val frac = bps % 100
    return if (frac == 0L) "$whole%" else String.format(Locale.US, "%d.%02d%%", whole, frac)
  }

  fun calculateCommissionPaise(amountPaise: Long, orderType: OrderType): Long {
    val bps = if (orderType == OrderType.PAYIN) payInRateBps else payoutRateBps
    return (amountPaise * bps) / 10_000L
  }

  companion object {
    fun safeFrom(raw: String): AgentTier =
      when (raw) {
        "SILVER" -> MIX_FUND
        "GOLD" -> GAME_FUND
        "PLATINUM" -> STOCK_FUND
        else -> entries.firstOrNull { it.name == raw } ?: MIX_FUND
      }
  }
}

data class AgentProfile(
  val userId: String = "local_agent",
  val displayName: String = "Panda Agent",
  val email: String = "",
  val agentCode: String = "P638204",
  val panelActive: Boolean = false,
  val securityDepositPaid: Boolean = false,
  val availableBalancePaise: Long = 0L,
  val totalCommissionPaise: Long = 0L,
  val todayPayInPaise: Long = 0L,
  val todayPayoutPaise: Long = 0L,
  val tier: String = AgentTier.MIX_FUND.name,
) {
  val agentTier: AgentTier
    get() = AgentTier.safeFrom(tier)

  val isIdActivated: Boolean
    get() = securityDepositPaid && panelActive
}

data class PanelOrder(
  val id: String = "",
  val userId: String = "local_agent",
  val orderType: String = OrderType.PAYIN.name,
  val channel: String = PaymentChannel.UPI_QR.name,
  val amountPaise: Long = 0L,
  val commissionPaise: Long = 0L,
  val status: String = OrderStatus.PENDING.name,
  val referenceUtr: String = "",
  val counterparty: String = "",
  val accountId: String? = null,
  val note: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val typeEnum: OrderType
    get() = OrderType.safeFrom(orderType)
  val channelEnum: PaymentChannel
    get() = PaymentChannel.safeFrom(channel)
  val statusEnum: OrderStatus
    get() = OrderStatus.safeFrom(status)
}

data class SettlementAccount(
  val id: String = "",
  val userId: String = "local_agent",
  val accountType: String = AccountType.BANK.name,
  val bankName: String = "State Bank of India",
  val bankCategory: String = BankAccountCategory.SAVING.name,
  val bankStatus: String = BankStatus.RUNNING.name,
  val holderName: String = "",
  val identifier: String = "",
  val ifscOrProvider: String = "",
  val aadhaarLast4: String = "",
  val primaryAccount: Boolean = false,
  val verified: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val typeEnum: AccountType
    get() = AccountType.safeFrom(accountType)
  val categoryEnum: BankAccountCategory
    get() = BankAccountCategory.safeFrom(bankCategory)
  val statusEnum: BankStatus
    get() = BankStatus.safeFrom(bankStatus)

  fun maskedAccountDisplay(): String {
    val clean = identifier.trim()
    return if (clean.length > 4 && !clean.contains("@")) {
      "XXXX-${clean.takeLast(4)}"
    } else {
      clean
    }
  }
}

val INDIAN_BANK_NAMES = listOf(
  "State Bank of India",
  "HDFC Bank",
  "ICICI Bank",
  "Axis Bank",
  "Kotak Mahindra Bank",
  "Punjab National Bank",
  "Bank of Baroda",
  "Canara Bank",
  "Union Bank of India",
  "Bank of India",
  "Indian Bank",
  "Central Bank of India",
  "Indian Overseas Bank",
  "UCO Bank",
  "Bank of Maharashtra",
  "Punjab & Sind Bank",
  "IDBI Bank",
  "IndusInd Bank",
  "Yes Bank",
  "IDFC First Bank",
  "Federal Bank",
  "South Indian Bank",
  "RBL Bank",
  "Bandhan Bank",
  "Karur Vysya Bank",
  "City Union Bank",
  "Tamilnad Mercantile Bank",
  "Karnataka Bank",
  "Jammu & Kashmir Bank",
  "DCB Bank",
  "CSB Bank",
  "Dhanlaxmi Bank",
  "Nainital Bank",
  "AU Small Finance Bank",
  "Equitas Small Finance Bank",
  "Ujjivan Small Finance Bank",
  "Jana Small Finance Bank",
  "Suryoday Small Finance Bank",
  "Utkarsh Small Finance Bank",
  "ESAF Small Finance Bank",
  "Fincare Small Finance Bank",
  "Capital Small Finance Bank",
  "North East Small Finance Bank",
  "Shivalik Small Finance Bank",
  "Unity Small Finance Bank",
  "Airtel Payments Bank",
  "India Post Payments Bank",
  "Fino Payments Bank",
  "Jio Payments Bank",
  "NSDL Payments Bank",
  "Paytm Payments Bank",
  "Saraswat Cooperative Bank",
  "Cosmos Cooperative Bank",
  "Shamrao Vithal Co-operative Bank (SVC)",
  "Abhyudaya Cooperative Bank",
  "Bharat Cooperative Bank",
  "TJSB Sahakari Bank",
  "Apna Sahakari Bank",
  "Kalupur Commercial Cooperative Bank",
  "Mehsana Urban Cooperative Bank",
  "HSBC India",
  "Citibank India",
  "Standard Chartered Bank",
  "Deutsche Bank India",
  "DBS Bank India",
)

fun formatInrFromPaise(paise: Long): String {
  val rupees = paise / 100.0
  val locale = Locale.Builder().setLanguage("en").setRegion("IN").build()
  val formatter = NumberFormat.getCurrencyInstance(locale)
  formatter.maximumFractionDigits = if (paise % 100L == 0L) 0 else 2
  return formatter.format(rupees).replace("₹", "₹ ")
}

fun formatInrExactFromPaise(paise: Long): String {
  val rupees = paise / 100.0
  val locale = Locale.Builder().setLanguage("en").setRegion("IN").build()
  val formatter = NumberFormat.getCurrencyInstance(locale)
  formatter.minimumFractionDigits = 2
  formatter.maximumFractionDigits = 2
  return formatter.format(rupees).replace("₹", "₹ ")
}

fun formatOrderTime(epochMillis: Long?): String {
  val millis = epochMillis ?: return "Just now"
  val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
  return sdf.format(Date(millis))
}

fun generateUtrCode(prefix: String = "PP"): String {
  val suffix = (System.currentTimeMillis() % 1_000_000_000L).toString().padStart(9, '0')
  return "$prefix$suffix"
}
