package com.allegro.zabix.frog;

import org.springframework.boot.SpringApplication;

public class TestFrogApplication {

	public static void main(String[] args) {
		SpringApplication.from(FrogApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
