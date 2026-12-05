package com.cashi.feew.repository

import com.cashi.feew.entity.FeeTransactionEntity
import org.springframework.data.jpa.repository.JpaRepository

interface FeeTransactionRepository : JpaRepository<FeeTransactionEntity, String>
