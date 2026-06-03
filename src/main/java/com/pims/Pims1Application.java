package com.pims;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.pims.mapper")
@SpringBootApplication
public class Pims1Application {

	public static void main(String[] args) {
		SpringApplication.run(Pims1Application.class, args);
	}

}
