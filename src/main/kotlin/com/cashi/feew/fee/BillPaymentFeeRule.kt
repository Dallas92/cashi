package com.cashi.feew.fee

import com.cashi.feew.model.FeeCategory
import com.cashi.feew.model.TransactionType
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class BillPaymentFeeRule : PercentageFeeRule(TransactionType.BILL_PAYMENT, BigDecimal("0.0025"), FeeCategory.STANDARD)
