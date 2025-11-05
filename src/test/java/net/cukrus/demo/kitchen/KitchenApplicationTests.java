package net.cukrus.demo.kitchen;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class KitchenApplicationTests {

	@Test
	@DisplayName("Spring context loads and app starts-up")
	void contextLoads() {
		assertTrue(true);
	}

}
