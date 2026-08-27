package com.example.b

import kotlin.test.Test
import kotlin.test.assertEquals

class BarTest {
  @Test
  fun `greet returns expected message`() {
    assertEquals("Hello from module b", Bar().greet())
  }
}
