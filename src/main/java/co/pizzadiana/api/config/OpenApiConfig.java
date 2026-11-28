package co.pizzadiana.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación OpenAPI/Swagger disponible en /swagger-ui.html. */
@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI pizzaDianaOpenApi() {
        return new OpenAPI().info(new Info()
                .title("API Pizza Diana — Inventario y ventas")
                .version("1.0.0")
                .description("API REST (JSON) para controlar el inventario de insumos, las recetas de los productos "
                        + "y las ventas de la pizzería Pizza Diana (Cartagena). Cada venta descuenta los insumos según "
                        + "la receta y cada anulación los devuelve; todo cambio queda en el kardex.")
                .contact(new Contact().name("Trabajo colaborativo — Ingeniería de Software, Universidad de Cartagena")));
    }
}
