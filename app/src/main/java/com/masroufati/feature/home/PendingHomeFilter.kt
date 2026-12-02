package com.masroufati.feature.home

import java.time.YearMonth

data class PendingHomeFilter(
    val yearMonth: YearMonth,
    val categoryId: Long?,
)
