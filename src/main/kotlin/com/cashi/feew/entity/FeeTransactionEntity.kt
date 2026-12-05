package com.cashi.feew.entity

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.TransactionState
import com.cashi.feew.model.TransactionType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "fee_transactions")
class FeeTransactionEntity(
    @Id
    @Column(name = "transaction_id", length = 64)
    val transactionId: String,
    @Column(nullable = false, precision = 19, scale = 2)
    val amount: BigDecimal,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    val asset: Asset,
    @Enumerated(EnumType.STRING)
    @Column(name = "asset_type", nullable = false, length = 10)
    val assetType: AssetType,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    val type: TransactionType,
    @Column(nullable = false, precision = 19, scale = 2)
    val fee: BigDecimal,
    @Column(nullable = false, precision = 10, scale = 6)
    val rate: BigDecimal,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    val state: TransactionState,
    @Column(nullable = false)
    val description: String,
    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,
)
