package com.jfelipeosouza.saldos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "security.jwt.secret=local-test-secret-with-at-least-32-bytes")
class SaldosApplicationTests {

	@Test
	void contextLoads() {
	}

}
