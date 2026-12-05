package com.cashi.feew.fee

import com.cashi.feew.model.FeeCategory
import com.cashi.feew.model.TransactionType
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class MobileTopUpFeeRule : PercentageFeeRule(TransactionType.MOBILE_TOP_UP, BigDecimal("0.0015"), FeeCategory.STANDARD)
