package co.pizzadiana.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Punto de arranque de la API REST de inventario y ventas de Pizza Diana. */
@SpringBootApplication
public class PizzaDianaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PizzaDianaApiApplication.class, args);
    }
}
