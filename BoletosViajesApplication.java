package org.example.boletosviajes;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class BoletosViajesApplication {

    public static void main(String[] args) {

        SpringApplication.run(BoletosViajesApplication.class, args);
    }

    @Bean
    public CommandLineRunner generarHash(PasswordEncoder encoder) {
        return args -> {
            // ⚠️ INGRESA LA CONTRASEÑA QUE QUIERES USAR PARA EL ADMIN
            String passwordPlana = "Hola123"; // <-- Revisa que uses "Hola123" si esa es la contraseña

            String hashGenerado = encoder.encode(passwordPlana);

            System.out.println("----------------------------------------");
            System.out.println("PASSWORD DE TEXTO PLANO: " + passwordPlana);
            System.out.println("HASH BCrypt GENERADO: " + hashGenerado);
            System.out.println("----------------------------------------");
        };
    }
}
