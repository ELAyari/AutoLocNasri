package tn.esprit.spring.autolocnasriayari;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AutoLocNasriAyariApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutoLocNasriAyariApplication.class, args);
	}

}
