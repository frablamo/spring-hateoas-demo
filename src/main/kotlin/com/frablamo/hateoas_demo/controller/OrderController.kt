package com.frablamo.hateoas_demo.controller

import com.frablamo.hateoas_demo.assembler.OrderModelAssembler
import com.frablamo.hateoas_demo.dto.CreateOrderDto
import com.frablamo.hateoas_demo.exception.OrderNotFoundException
import com.frablamo.hateoas_demo.model.Order
import com.frablamo.hateoas_demo.model.OrderStatus
import com.frablamo.hateoas_demo.repository.OrderRepository
import org.springframework.hateoas.CollectionModel
import org.springframework.hateoas.EntityModel
import org.springframework.hateoas.IanaLinkRelations
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/orders")
class OrderController(
    private val repository: OrderRepository,
    private val assembler: OrderModelAssembler
) {

    @GetMapping
    fun all(): CollectionModel<EntityModel<Order>> {
        val orders = repository.findAll().map { assembler.toModel(it) }
        return CollectionModel.of(orders, linkTo(methodOn(OrderController::class.java).all()).withSelfRel())
    }

    @GetMapping("/{id}")
    fun one(@PathVariable id: Long): EntityModel<Order> =
        repository.findById(id)
            .map { assembler.toModel(it) }
            .orElseThrow { OrderNotFoundException(id) }

    @PostMapping
    fun newOrder(@RequestBody dto: CreateOrderDto): ResponseEntity<EntityModel<Order>> {
        val saved = repository.save(Order(description = dto.description))
        val model = assembler.toModel(saved)
        val selfUri = model.getRequiredLink(IanaLinkRelations.SELF).toUri()
        return ResponseEntity.created(selfUri).body(model)
    }

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: Long): ResponseEntity<EntityModel<Order>> {
        val order = repository.findById(id).orElseThrow { OrderNotFoundException(id) }
        if (order.status != OrderStatus.IN_PROGRESS) {
            throw IllegalStateException("Cannot cancel order in status ${order.status}")
        }
        order.status = OrderStatus.CANCELLED
        val saved = repository.save(order)
        return ResponseEntity.ok(assembler.toModel(saved))
    }

    @PostMapping("/{id}/complete")
    fun complete(@PathVariable id: Long): ResponseEntity<EntityModel<Order>> {
        val order = repository.findById(id).orElseThrow { OrderNotFoundException(id) }
        if (order.status != OrderStatus.IN_PROGRESS) {
            throw IllegalStateException("Cannot complete order in status ${order.status}")
        }
        order.status = OrderStatus.COMPLETED
        val saved = repository.save(order)
        return ResponseEntity.ok(assembler.toModel(saved))
    }
}
