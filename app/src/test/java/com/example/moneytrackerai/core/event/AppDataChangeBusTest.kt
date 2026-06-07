package com.example.moneytrackerai.core.event

import kotlinx.coroutines.async
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppDataChangeBusTest {

    @Test
    fun `tryEmit emits event to collectors`() = runBlocking {
        val bus = AppDataChangeBus()
        val received = async { bus.events.take(1).toList() }
        yield()

        assertTrue(bus.tryEmit(AppDataChangeEvent.TransactionChanged("transaction-1")))

        assertEquals(
            listOf(AppDataChangeEvent.TransactionChanged("transaction-1")),
            received.await(),
        )
    }

    @Test
    fun `buffer accepts multiple quick events without crashing`() {
        val bus = AppDataChangeBus()

        repeat(64) { index ->
            assertTrue(bus.tryEmit(AppDataChangeEvent.TransactionChanged("transaction-$index")))
        }
    }
}
