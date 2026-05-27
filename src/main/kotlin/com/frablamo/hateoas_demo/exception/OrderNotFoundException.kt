package com.frablamo.hateoas_demo.exception

class OrderNotFoundException(id: Long) : RuntimeException("Order $id not found")
