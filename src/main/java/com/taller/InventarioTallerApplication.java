package com.taller;

import com.taller.configuracion.propiedades.CorsProperties;
import com.taller.seguridad.config.AdminProperties;
import com.taller.seguridad.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({CorsProperties.class, JwtProperties.class, AdminProperties.class})
public class InventarioTallerApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventarioTallerApplication.class, args);
    }

}
