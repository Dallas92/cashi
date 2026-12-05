package com.cashi.feew.service

import com.cashi.feew.exception.AssetTypeMismatchException
import com.cashi.feew.exception.InvalidAmountException
import com.cashi.feew.exception.InvalidAmountPrecisionException
import com.cashi.feew.exception.UnsupportedTransactionTypeException
import com.cashi.feew.fee.MobileTopUpFeeRule
import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals

class FeeCalculatorServiceTest {
    private val fixedClock = Clock.fixed(Instant.parse("2023-08-30T15:42:17.610059Z"), ZoneOffset.UTC)
    private val calculator = FeeCalculatorService(listOf(MobileTopUpFeeRule()), fixedClock)

    private fun transaction(
        amount: String,
        asset: Asset,
        assetType: AssetType,
        type: TransactionType,
    ) = FeeTransaction("txn_001", BigDecimal(amount), asset, assetType, type)

    @Test
    fun `given a mobile top up of 1000 USD when the fee is calculated then fee is 1_5 at rate 0_0015`() {
        val result = calculator.calculate(transaction("1000", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))

        assertEquals(BigDecimal("1.50"), result.fee)
        assertEquals(BigDecimal("0.0015"), result.rate)
        assertEquals("Standard fee rate of 0.15%", result.description)
    }

    @Test
    fun `given a calculation when it is made then created at is taken from the clock`() {
        val result = calculator.calculate(transaction("1000", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))

        assertEquals(Instant.parse("2023-08-30T15:42:17.610059Z"), result.createdAt)
    }

    @Test
    fun `given a fiat fee with more than two decimals when calculated then it is rounded half up to two decimals`() {
        assertEquals(
            BigDecimal("0.05"),
            calculator.calculate(transaction("33.33", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP)).fee,
        )
        assertEquals(
            BigDecimal("0.01"),
            calculator.calculate(transaction("3.34", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP)).fee,
        )
        assertEquals(
            BigDecimal("0.00"),
            calculator.calculate(transaction("3.33", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP)).fee,
        )
    }

    @Test
    fun `given a crypto asset when the fee is calculated then it is rounded to two decimals like fiat`() {
        val result =
            calculator.calculate(
                transaction("1000.50", Asset.BTC, AssetType.CRYPTO, TransactionType.MOBILE_TOP_UP),
            )

        assertEquals(BigDecimal("1.50"), result.fee)
    }

    @Test
    fun `given a crypto amount with more than two decimals when the fee is calculated then it is rejected`() {
        assertThrows<InvalidAmountPrecisionException> {
            calculator.calculate(transaction("0.12345678", Asset.BTC, AssetType.CRYPTO, TransactionType.MOBILE_TOP_UP))
        }
    }

    @Test
    fun `given an amount of zero when the fee is calculated then it is rejected`() {
        assertThrows<InvalidAmountException> {
            calculator.calculate(transaction("0", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }

    @Test
    fun `given a negative amount when the fee is calculated then it is rejected`() {
        assertThrows<InvalidAmountException> {
            calculator.calculate(transaction("-10", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }

    @Test
    fun `given a fiat amount with more than two decimals when the fee is calculated then it is rejected`() {
        assertThrows<InvalidAmountPrecisionException> {
            calculator.calculate(transaction("10.005", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }

    @Test
    fun `given trailing zeros beyond the allowed decimals when the fee is calculated then it is accepted`() {
        val result =
            calculator.calculate(
                transaction("10.500", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP),
            )

        assertEquals(BigDecimal("0.02"), result.fee)
    }

    @Test
    fun `given an asset whose type differs from the asset type when the fee is calculated then it is rejected`() {
        assertThrows<AssetTypeMismatchException> {
            calculator.calculate(transaction("1000", Asset.BTC, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }

    @Test
    fun `given a euro fiat transaction when the fee is calculated then the same rate applies`() {
        val result = calculator.calculate(transaction("1000", Asset.EUR, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))

        assertEquals(BigDecimal("1.50"), result.fee)
    }

    @Test
    fun `given a type without a fee rule when the fee is calculated then it is rejected`() {
        val emptyCalculator = FeeCalculatorService(emptyList(), fixedClock)

        assertThrows<UnsupportedTransactionTypeException> {
            emptyCalculator.calculate(transaction("1000", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }
}
