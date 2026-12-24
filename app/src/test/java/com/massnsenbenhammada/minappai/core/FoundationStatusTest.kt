package com.massnsenbenhammada.minappai.core

import org.junit.Assert.assertEquals
import org.junit.Test

class FoundationStatusTest {
    @Test
    fun messageReturnsExpectedFoundationState() {
        assertEquals("MiniApp AI foundation is ready", FoundationStatus.message())
    }
}
