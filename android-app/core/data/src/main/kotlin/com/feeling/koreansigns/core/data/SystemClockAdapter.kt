package com.feeling.koreansigns.core.data

import com.feeling.koreansigns.core.domain.ClockPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemClockAdapter
    @Inject
    constructor() : ClockPort {
        override fun nowMillis(): Long = System.currentTimeMillis()
    }
