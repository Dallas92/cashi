package com.cashi.feew.fee

import com.cashi.feew.model.FeeCategory
import com.cashi.feew.model.TransactionType
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class InternationalTransferFeeRule :
    PercentageFeeRule(TransactionType.INTERNATIONAL_TRANSFER, BigDecimal("0.015"), FeeCategory.PREMIUM)
