package com.frablamo.hateoas_demo.repository

import com.frablamo.hateoas_demo.model.Order
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OrderRepository : JpaRepository<Order, Long>
