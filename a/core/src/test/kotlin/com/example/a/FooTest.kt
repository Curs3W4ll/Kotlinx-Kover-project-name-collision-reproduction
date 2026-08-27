package com.example.a

import kotlin.test.Test
import kotlin.test.assertEquals

class FooTest {
  @Test
  fun `greet returns expected message`() {
    assertEquals("Hello from module a", Foo().greet())
  }
}
