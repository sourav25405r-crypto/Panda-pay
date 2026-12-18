package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "agent_profile")
data class AgentProfileEntity(
  @PrimaryKey val id: String = "local_agent",
  val displayName: String = "Panda Agent",
  val agentCode: String = "P638204",
  val panelActive: Boolean = false,
  val securityDepositPaid: Boolean = false,
  val availableBalancePaise: Long = 0L,
  val totalCommissionPaise: Long = 0L,
  val todayPayInPaise: Long = 0L,
  val todayPayoutPaise: Long = 0L,
  val tier: String = AgentTier.MIX_FUND.name,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
) {
  fun toDomain(): AgentProfile =
    AgentProfile(
      userId = id,
      displayName = displayName,
      email = "",
      agentCode = agentCode,
      panelActive = panelActive,
      securityDepositPaid = securityDepositPaid,
      availableBalancePaise = availableBalancePaise,
      totalCommissionPaise = totalCommissionPaise,
      todayPayInPaise = todayPayInPaise,
      todayPayoutPaise = todayPayoutPaise,
      tier = tier,
    )
}

@Entity(tableName = "panel_orders")
data class PanelOrderEntity(
  @PrimaryKey val id: String,
  val orderType: String,
  val channel: String,
  val amountPaise: Long,
  val commissionPaise: Long,
  val status: String,
  val referenceUtr: String,
  val counterparty: String,
  val accountId: String? = null,
  val note: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
) {
  fun toDomain(): PanelOrder =
    PanelOrder(
      id = id,
      userId = "local_agent",
      orderType = orderType,
      channel = channel,
      amountPaise = amountPaise,
      commissionPaise = commissionPaise,
      status = status,
      referenceUtr = referenceUtr,
      counterparty = counterparty,
      accountId = accountId,
      note = note,
      createdAt = createdAt,
    )
}

@Entity(tableName = "settlement_accounts")
data class SettlementAccountEntity(
  @PrimaryKey val id: String,
  val accountType: String,
  val bankName: String,
  val bankCategory: String,
  val bankStatus: String,
  val holderName: String,
  val identifier: String,
  val ifscOrProvider: String,
  val aadhaarLast4: String,
  val primaryAccount: Boolean,
  val verified: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
) {
  fun toDomain(): SettlementAccount =
    SettlementAccount(
      id = id,
      userId = "local_agent",
      accountType = accountType,
      bankName = bankName,
      bankCategory = bankCategory,
      bankStatus = bankStatus,
      holderName = holderName,
      identifier = identifier,
      ifscOrProvider = ifscOrProvider,
      aadhaarLast4 = aadhaarLast4,
      primaryAccount = primaryAccount,
      verified = verified,
      createdAt = createdAt,
    )
}

@Dao
interface PandaPayDao {
  @Query("SELECT * FROM agent_profile WHERE id = 'local_agent' LIMIT 1")
  fun observeProfile(): Flow<AgentProfileEntity?>

  @Query("SELECT * FROM agent_profile WHERE id = 'local_agent' LIMIT 1")
  suspend fun getProfileOnce(): AgentProfileEntity?

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertProfileIfAbsent(profile: AgentProfileEntity)

  @Update
  suspend fun updateProfile(profile: AgentProfileEntity)

  @Query("SELECT * FROM panel_orders ORDER BY createdAt DESC")
  fun observeOrders(): Flow<List<PanelOrderEntity>>

  @Query("SELECT * FROM panel_orders WHERE id = :orderId LIMIT 1")
  suspend fun getOrderById(orderId: String): PanelOrderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: PanelOrderEntity)

  @Query("UPDATE panel_orders SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
  suspend fun updateOrderStatus(orderId: String, status: String, updatedAt: Long)

  @Query("SELECT * FROM settlement_accounts ORDER BY primaryAccount DESC, createdAt DESC")
  fun observeAccounts(): Flow<List<SettlementAccountEntity>>

  @Query("SELECT COUNT(*) FROM settlement_accounts")
  suspend fun countAccounts(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAccount(account: SettlementAccountEntity)

  @Query("UPDATE settlement_accounts SET primaryAccount = CASE WHEN id = :targetId THEN 1 ELSE 0 END, updatedAt = :now")
  suspend fun setPrimaryAccount(targetId: String, now: Long)

  @Query("UPDATE settlement_accounts SET bankStatus = :status, updatedAt = :now WHERE id = :targetId")
  suspend fun updateBankStatus(targetId: String, status: String, now: Long)

  @Query("UPDATE settlement_accounts SET primaryAccount = 0, updatedAt = :now")
  suspend fun clearPrimaryAccounts(now: Long)

  @Query("DELETE FROM settlement_accounts WHERE id = :accountId")
  suspend fun deleteAccountById(accountId: String)

  @Transaction
  suspend fun createPayInAtomic(
    order: PanelOrderEntity,
    settleImmediately: Boolean,
  ) {
    val profile = getProfileOnce() ?: AgentProfileEntity().also { insertProfileIfAbsent(it) }
    val commission =
      AgentTier.safeFrom(profile.tier).calculateCommissionPaise(order.amountPaise, OrderType.PAYIN)
    val finalOrder = order.copy(commissionPaise = commission)
    insertOrder(finalOrder)

    if (settleImmediately) {
      val newPayIn = profile.todayPayInPaise + order.amountPaise
      updateProfile(
        profile.copy(
          availableBalancePaise = profile.availableBalancePaise + order.amountPaise + commission,
          totalCommissionPaise = profile.totalCommissionPaise + commission,
          todayPayInPaise = newPayIn,
          updatedAt = System.currentTimeMillis(),
        )
      )
    }
  }

  @Transaction
  suspend fun createPayoutAtomic(order: PanelOrderEntity) {
    val profile = getProfileOnce() ?: AgentProfileEntity().also { insertProfileIfAbsent(it) }
    require(profile.availableBalancePaise >= order.amountPaise) {
      "Insufficient panel balance (${formatInrFromPaise(profile.availableBalancePaise)}) for this payout."
    }
    val commission =
      AgentTier.safeFrom(profile.tier).calculateCommissionPaise(order.amountPaise, OrderType.PAYOUT)
    insertOrder(order.copy(commissionPaise = commission))
    updateProfile(
      profile.copy(
        availableBalancePaise = profile.availableBalancePaise - order.amountPaise + commission,
        totalCommissionPaise = profile.totalCommissionPaise + commission,
        todayPayoutPaise = profile.todayPayoutPaise + order.amountPaise,
        updatedAt = System.currentTimeMillis(),
      )
    )
  }

  @Transaction
  suspend fun settlePendingOrderAtomic(orderId: String, targetStatus: OrderStatus) {
    val existing = getOrderById(orderId) ?: error("Order not found.")
    require(OrderStatus.safeFrom(existing.status) == OrderStatus.PENDING) {
      "Only pending orders can be updated."
    }
    val now = System.currentTimeMillis()
    updateOrderStatus(orderId, targetStatus.name, now)

    if (targetStatus == OrderStatus.SUCCESS && OrderType.safeFrom(existing.orderType) == OrderType.PAYIN) {
      val profile = getProfileOnce() ?: AgentProfileEntity().also { insertProfileIfAbsent(it) }
      val newPayIn = profile.todayPayInPaise + existing.amountPaise
      updateProfile(
        profile.copy(
          availableBalancePaise =
            profile.availableBalancePaise + existing.amountPaise + existing.commissionPaise,
          totalCommissionPaise = profile.totalCommissionPaise + existing.commissionPaise,
          todayPayInPaise = newPayIn,
          updatedAt = now,
        )
      )
    }
  }

  @Transaction
  suspend fun addAccountAtomic(account: SettlementAccountEntity) {
    val now = System.currentTimeMillis()
    val hasNone = countAccounts() == 0
    val makePrimary = account.primaryAccount || hasNone
    if (makePrimary) {
      clearPrimaryAccounts(now)
    }
    insertAccount(account.copy(primaryAccount = makePrimary, updatedAt = now))
  }
}

@Database(
  entities = [AgentProfileEntity::class, PanelOrderEntity::class, SettlementAccountEntity::class],
  version = 3,
  exportSchema = false,
)
abstract class PandaPayDatabase : RoomDatabase() {
  abstract fun pandaPayDao(): PandaPayDao

  companion object {
    @Volatile private var instance: PandaPayDatabase? = null

    fun getInstance(context: Context): PandaPayDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                PandaPayDatabase::class.java,
                "panda_pay_panel.db",
              )
              .fallbackToDestructiveMigration(true)
              .build()
              .also { instance = it }
        }
    }
  }
}
