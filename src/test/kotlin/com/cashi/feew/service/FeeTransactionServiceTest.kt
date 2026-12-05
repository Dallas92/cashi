package com.cashi.feew.service

import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeCalculation
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionState
import com.cashi.feew.model.TransactionType
import com.cashi.feew.repository.FeeTransactionRepository
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertNull

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(FeeTransactionService::class, FeeTransactionServiceTest.FixedClockConfig::class)
class FeeTransactionServiceTest {
    @TestConfiguration
    class FixedClockConfig {
        @Bean
        fun clock(): Clock = Clock.fixed(Instant.parse("2023-08-30T15:42:17.610059Z"), ZoneOffset.UTC)
    }

    @Autowired
    private lateinit var service: FeeTransactionService

    @Autowired
    private lateinit var repository: FeeTransactionRepository

    @Autowired
    private lateinit var entityManager: EntityManager

    private val createdAt = Instant.parse("2023-08-30T15:42:17.610059Z")

    private fun transaction(
        id: String,
        amount: String,
        asset: Asset,
        assetType: AssetType,
    ) = FeeTransaction(id, BigDecimal(amount), asset, assetType, TransactionType.MOBILE_TOP_UP)

    private fun calculation(fee: String) =
        FeeCalculation(BigDecimal(fee), BigDecimal("0.0015"), "Standard fee rate of 0.15%")

    private fun reload(id: String) =
        entityManager.run {
            flush()
            clear()
            repository.findById(id).orElseThrow()
        }

    @Test
    fun `given a completed fee calculation when it is recorded then all values are stored`() {
        service.record(
            transaction("txn_store", "1000.00", Asset.USD, AssetType.FIAT),
            calculation("1.50"),
            TransactionState.SETTLED_PENDING_FEE,
        )

        val stored = reload("txn_store")

        assertEquals("txn_store", stored.transactionId)
        assertEquals(BigDecimal("1000.00"), stored.amount)
        assertEquals(Asset.USD, stored.asset)
        assertEquals(AssetType.FIAT, stored.assetType)
        assertEquals(TransactionType.MOBILE_TOP_UP, stored.type)
        assertEquals(BigDecimal("1.50"), stored.fee)
        assertEquals(BigDecimal("0.001500"), stored.rate)
        assertEquals(TransactionState.SETTLED_PENDING_FEE, stored.state)
        assertEquals("Standard fee rate of 0.15%", stored.description)
        assertEquals(createdAt, stored.createdAt)
    }

    @Test
    fun `given a crypto transaction when it is recorded then the asset and decimals are kept`() {
        service.record(
            transaction("txn_crypto", "2500.50", Asset.BTC, AssetType.CRYPTO),
            calculation("3.75"),
            TransactionState.SETTLED_PENDING_FEE,
        )

        val stored = reload("txn_crypto")

        assertEquals(Asset.BTC, stored.asset)
        assertEquals(BigDecimal("2500.50"), stored.amount)
        assertEquals(BigDecimal("3.75"), stored.fee)
    }

    @Test
    fun `given an existing transaction id when it is recorded again then no duplicate is created`() {
        val first =
            service.record(
                transaction("txn_dup", "1000.00", Asset.USD, AssetType.FIAT),
                calculation("1.50"),
                TransactionState.SETTLED_PENDING_FEE,
            )
        val second =
            service.record(
                transaction("txn_dup", "2000.00", Asset.EUR, AssetType.FIAT),
                calculation("3.00"),
                TransactionState.SETTLED_PENDING_FEE,
            )

        assertEquals(1, repository.findAll().count { it.transactionId == "txn_dup" })
        assertEquals(first.amount, second.amount)
        assertEquals(Asset.USD, second.asset)
    }

    @Test
    fun `given an unknown id when it is looked up then nothing is found`() {
        assertEquals(false, repository.findById("txn_missing").isPresent)
    }

    @Test
    fun `given a recorded transaction when it is looked up then the stored row is returned`() {
        service.record(
            transaction("txn_find", "1000.00", Asset.USD, AssetType.FIAT),
            calculation("1.50"),
            TransactionState.SETTLED_PENDING_FEE,
        )

        val found = service.find("txn_find")

        assertEquals(BigDecimal("1.50"), found?.fee)
        assertEquals(createdAt, found?.createdAt)
    }

    @Test
    fun `given an unknown transaction id when it is looked up then nothing is returned`() {
        assertNull(service.find("txn_missing"))
    }
}
