package com.frablamo.hateoas_demo.assembler

import com.frablamo.hateoas_demo.controller.OrderController
import com.frablamo.hateoas_demo.model.Order
import com.frablamo.hateoas_demo.model.OrderStatus
import org.springframework.hateoas.EntityModel
import org.springframework.hateoas.IanaLinkRelations
import org.springframework.hateoas.server.RepresentationModelAssembler
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn
import org.springframework.stereotype.Component

@Component
class OrderModelAssembler : RepresentationModelAssembler<Order, EntityModel<Order>> {

    override fun toModel(order: Order): EntityModel<Order> {
        val self = linkTo(methodOn(OrderController::class.java).one(order.id!!)).withRel(IanaLinkRelations.SELF)
        val orders = linkTo(methodOn(OrderController::class.java).all()).withRel("orders")
        val model = EntityModel.of(order, self, orders)
        if (order.status == OrderStatus.IN_PROGRESS) {
            model.add(linkTo(methodOn(OrderController::class.java).cancel(order.id)).withRel("cancel"))
            model.add(linkTo(methodOn(OrderController::class.java).complete(order.id)).withRel("complete"))
        }
        return model
    }
}
