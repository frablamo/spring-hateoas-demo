package com.frablamo.hateoas_demo

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun `create order returns 201 with HAL body and Location header`() {
        val json = """{"description": "integration test order"}"""

        mockMvc.perform(
            post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
        )
            .andExpect(status().isCreated)
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.description").value("integration test order"))
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.orders").exists())
            .andExpect(jsonPath("$._links.cancel").exists())
            .andExpect(jsonPath("$._links.complete").exists())
    }

    @Test
    fun `list orders returns collection`() {
        val json = """{"description": "list test"}"""
        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isCreated)

        mockMvc.perform(get("/orders").accept("application/hal+json"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$._embedded.orderList").exists())
            .andExpect(jsonPath("$._links.self").exists())
    }

    @Test
    fun `get single order returns HAL resource`() {
        val json = """{"description": "single test"}"""
        val result = mockMvc.perform(
            post("/orders").contentType(MediaType.APPLICATION_JSON).content(json)
        ).andReturn()

        val location = result.response.getHeader("Location")

        mockMvc.perform(get(location!!).accept("application/hal+json"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.description").value("single test"))
            .andExpect(jsonPath("$._links.self").exists())
            .andExpect(jsonPath("$._links.orders").exists())
    }

    @Test
    fun `cancel order transitions status`() {
        val json = """{"description": "cancel test"}"""
        val result = mockMvc.perform(
            post("/orders").contentType(MediaType.APPLICATION_JSON).content(json)
        ).andReturn()
        val location = result.response.getHeader("Location")

        mockMvc.perform(post("$location/cancel"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("CANCELLED"))
            .andExpect(jsonPath("$._links.cancel").doesNotExist())
            .andExpect(jsonPath("$._links.complete").doesNotExist())
    }

    @Test
    fun `complete order transitions status`() {
        val json = """{"description": "complete test"}"""
        val result = mockMvc.perform(
            post("/orders").contentType(MediaType.APPLICATION_JSON).content(json)
        ).andReturn()
        val location = result.response.getHeader("Location")

        mockMvc.perform(post("$location/complete"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("COMPLETED"))
            .andExpect(jsonPath("$._links.cancel").doesNotExist())
            .andExpect(jsonPath("$._links.complete").doesNotExist())
    }

    @Test
    fun `cancel already completed order returns 409`() {
        val json = """{"description": "double cancel test"}"""
        val result = mockMvc.perform(
            post("/orders").contentType(MediaType.APPLICATION_JSON).content(json)
        ).andReturn()
        val location = result.response.getHeader("Location")

        // complete first
        mockMvc.perform(post("$location/complete")).andExpect(status().isOk)

        // now try to cancel -> 409
        mockMvc.perform(post("$location/cancel"))
            .andExpect(status().isConflict)
    }

    @Test
    fun `get non existent order returns 404`() {
        mockMvc.perform(get("/orders/99999"))
            .andExpect(status().isNotFound)
    }
}
