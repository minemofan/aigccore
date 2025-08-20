package org.agent.aigccore;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.agent.aigccore.dao.mappers")
public class AigccoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(AigccoreApplication.class, args);
	}

}
