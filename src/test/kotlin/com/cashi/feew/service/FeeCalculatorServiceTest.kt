package com.cashi.feew.service

import com.cashi.feew.exception.AmountTooLargeException
import com.cashi.feew.exception.AssetTypeMismatchException
import com.cashi.feew.exception.InvalidAmountException
import com.cashi.feew.exception.InvalidAmountPrecisionException
import com.cashi.feew.exception.UnsupportedTransactionTypeException
import com.cashi.feew.fee.BillPaymentFeeRule
import com.cashi.feew.fee.InternationalTransferFeeRule
import com.cashi.feew.fee.MobileTopUpFeeRule
import com.cashi.feew.model.Asset
import com.cashi.feew.model.AssetType
import com.cashi.feew.model.FeeTransaction
import com.cashi.feew.model.TransactionType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import java.math.BigDecimal
import kotlin.test.assertEquals

class FeeCalculatorServiceTest {
    private val calculator =
        FeeCalculatorService(listOf(MobileTopUpFeeRule(), BillPaymentFeeRule(), InternationalTransferFeeRule()))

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

    @ParameterizedTest(name = "{0} {1} amount {2} gives a fee of {3}")
    @CsvSource(
        "USD, FIAT, 1000, 1.50",
        "EUR, FIAT, 1000, 1.50",
        "USD, FIAT, 33.33, 0.05",
        "USD, FIAT, 3.34, 0.01",
        "USD, FIAT, 3.33, 0.00",
        "USD, FIAT, 10.500, 0.02",
        "BTC, CRYPTO, 1000.50, 1.50",
        "ETH, CRYPTO, 2500.50, 3.75",
        "USDT, CRYPTO, 100, 0.15",
    )
    fun `given an amount when the fee is calculated then it is rounded half up to two decimals`(
        asset: Asset,
        assetType: AssetType,
        amount: String,
        expectedFee: String,
    ) {
        val result = calculator.calculate(transaction(amount, asset, assetType, TransactionType.MOBILE_TOP_UP))

        assertEquals(BigDecimal(expectedFee), result.fee)
    }

    @ParameterizedTest(name = "amount {0} is rejected")
    @ValueSource(strings = ["0", "-10"])
    fun `given a zero or negative amount when the fee is calculated then it is rejected`(amount: String) {
        assertThrows<InvalidAmountException> {
            calculator.calculate(transaction(amount, Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }

    @ParameterizedTest(name = "{0} amount {2} is rejected")
    @CsvSource(
        "USD, FIAT, 10.005",
        "BTC, CRYPTO, 0.12345678",
    )
    fun `given an amount with more than two decimals when the fee is calculated then it is rejected`(
        asset: Asset,
        assetType: AssetType,
        amount: String,
    ) {
        assertThrows<InvalidAmountPrecisionException> {
            calculator.calculate(transaction(amount, asset, assetType, TransactionType.MOBILE_TOP_UP))
        }
    }

    @ParameterizedTest(name = "amount {0} is above the maximum and is rejected")
    @ValueSource(strings = ["1000000000.01", "1000000001", "99999999999999999999"])
    fun `given an amount above the maximum when the fee is calculated then it is rejected`(amount: String) {
        assertThrows<AmountTooLargeException> {
            calculator.calculate(transaction(amount, Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }

    @Test
    fun `given the maximum amount when the fee is calculated then it is accepted`() {
        val result =
            calculator.calculate(
                transaction("1000000000", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP),
            )

        assertEquals(BigDecimal("1500000.00"), result.fee)
    }

    @ParameterizedTest(name = "{0} with {1} is rejected")
    @CsvSource(
        "USD, CRYPTO",
        "EUR, CRYPTO",
        "BTC, FIAT",
        "ETH, FIAT",
        "USDT, FIAT",
    )
    fun `given an asset whose type differs from the asset type when the fee is calculated then it is rejected`(
        asset: Asset,
        assetType: AssetType,
    ) {
        assertThrows<AssetTypeMismatchException> {
            calculator.calculate(transaction("1000", asset, assetType, TransactionType.MOBILE_TOP_UP))
        }
    }

    @ParameterizedTest(name = "{0} of {1} {2} gives a fee of {3} at rate {4}: {5}")
    @CsvSource(
        "BILL_PAYMENT, USD, 1000, 2.50, 0.0025, Standard fee rate of 0.25%",
        "BILL_PAYMENT, EUR, 33.33, 0.08, 0.0025, Standard fee rate of 0.25%",
        "INTERNATIONAL_TRANSFER, USD, 1000, 15.00, 0.015, Premium fee rate of 1.5%",
        "INTERNATIONAL_TRANSFER, EUR, 250.50, 3.76, 0.015, Premium fee rate of 1.5%",
    )
    fun `given a bill payment or an international transfer when the fee is calculated then its own rate is used`(
        type: TransactionType,
        asset: Asset,
        amount: String,
        expectedFee: String,
        expectedRate: String,
        expectedDescription: String,
    ) {
        val result = calculator.calculate(transaction(amount, asset, AssetType.FIAT, type))

        assertEquals(BigDecimal(expectedFee), result.fee)
        assertEquals(BigDecimal(expectedRate), result.rate)
        assertEquals(expectedDescription, result.description)
    }

    @Test
    fun `given a type without a fee rule when the fee is calculated then it is rejected`() {
        val emptyCalculator = FeeCalculatorService(emptyList())

        assertThrows<UnsupportedTransactionTypeException> {
            emptyCalculator.calculate(transaction("1000", Asset.USD, AssetType.FIAT, TransactionType.MOBILE_TOP_UP))
        }
    }
}
