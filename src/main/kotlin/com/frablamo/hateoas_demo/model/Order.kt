package com.frablamo.hateoas_demo.model

import jakarta.persistence.*
import java.time.Instant

@Entity
@Table(name = "orders")
data class Order(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    val description: String,

    @Enumerated(EnumType.STRING)
    var status: OrderStatus = OrderStatus.IN_PROGRESS,

    val createdAt: Instant = Instant.now()
)
