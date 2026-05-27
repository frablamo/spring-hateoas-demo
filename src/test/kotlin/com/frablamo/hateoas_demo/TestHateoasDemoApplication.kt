package com.frablamo.hateoas_demo

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<HateoasDemoApplication>().with(TestcontainersConfiguration::class).run(*args)
}
