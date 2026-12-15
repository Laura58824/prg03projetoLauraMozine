package br.com.ifba.gestaoanimal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Classe principal: sobe o servidor da API REST (porta 8080 por padrão)
@SpringBootApplication
public class GestaoanimalApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoanimalApplication.class, args);
    }

}
