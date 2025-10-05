package com.example.demo

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@SpringBootTest
@ActiveProfiles("local")
class DemoApplicationTests {

    @Test
    fun contextLoads() {
        // This test ensures that the Spring context loads successfully
        // with all beans properly configured
    }
}