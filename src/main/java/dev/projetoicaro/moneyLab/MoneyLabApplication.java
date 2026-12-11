package dev.projetoicaro.moneyLab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing // faz o @CreatedDate do Usuario funcionar
public class MoneyLabApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoneyLabApplication.class, args);
	}

}
