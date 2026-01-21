package com.allegro.zabix.card.sanity;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.utility.TestcontainersConfiguration;

@TestPropertySource(locations = "classpath:test.properties")
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CardApplicationTests
{

	@Test
	void contextLoads()
	{
	}

}
