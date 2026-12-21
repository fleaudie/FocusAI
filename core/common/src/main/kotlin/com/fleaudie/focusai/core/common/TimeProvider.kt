package com.fleaudie.focusai.core.common

import java.time.Clock
import java.time.LocalDate

class TimeProvider(private val clock: Clock? = null) {
    fun today(): LocalDate = LocalDate.now(clock ?: Clock.systemDefaultZone())
    fun nowMillis(): Long = (clock ?: Clock.systemUTC()).millis()
}
