package com.frablamo.hateoas_demo

import com.frablamo.hateoas_demo.assembler.OrderModelAssembler
import com.frablamo.hateoas_demo.model.Order
import com.frablamo.hateoas_demo.model.OrderStatus
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OrderModelAssemblerTest {

    private val assembler = OrderModelAssembler()

    @Test
    fun `adds cancel and complete links when status is IN_PROGRESS`() {
        val order = Order(id = 1L, description = "test", status = OrderStatus.IN_PROGRESS)
        val model = assembler.toModel(order)

        assertTrue(model.links.any { it.rel.value() == "cancel" })
        assertTrue(model.links.any { it.rel.value() == "complete" })
    }

    @Test
    fun `does not add cancel and complete links when status is COMPLETED`() {
        val order = Order(id = 2L, description = "test", status = OrderStatus.COMPLETED)
        val model = assembler.toModel(order)

        assertTrue(model.links.none { it.rel.value() == "cancel" })
        assertTrue(model.links.none { it.rel.value() == "complete" })
    }

    @Test
    fun `does not add cancel and complete links when status is CANCELLED`() {
        val order = Order(id = 3L, description = "test", status = OrderStatus.CANCELLED)
        val model = assembler.toModel(order)

        assertTrue(model.links.none { it.rel.value() == "cancel" })
        assertTrue(model.links.none { it.rel.value() == "complete" })
    }

    @Test
    fun `always adds self and orders links`() {
        val order = Order(id = 1L, description = "test", status = OrderStatus.IN_PROGRESS)
        val model = assembler.toModel(order)

        assertTrue(model.links.any { it.rel.value() == "self" })
        assertTrue(model.links.any { it.rel.value() == "orders" })
    }
}
