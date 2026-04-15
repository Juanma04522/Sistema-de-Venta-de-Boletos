package org.example.boletosviajes.seguridad;

import org.example.boletosviajes.servicios.MiUserDetailsService; // Necesario para la inyección de la interfaz
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // Inyecciones necesarias
    @Autowired
    private JwtAuthFilter jwtAuthFilter;
    @Autowired
    private UserDetailsService miUserDetailsService;


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 1. Configuración del proveedor de autenticación (CONEXIÓN CRÍTICA)
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(miUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // 2. Definición del Bean CORS (Soluciona el 403 Forbidden en Login/Register)
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Cache-Control"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    // 3. Cadena de Seguridad Final
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Aplicar la configuración CORS
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Deshabilitar CSRF
                .csrf(csrf -> csrf.disable())

                // Configurar gestión de sesión (JWT)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Definir las reglas de autorización
                .authorizeHttpRequests(auth -> auth
                        // Rutas PÚBLICAS de archivos estáticos y Auth
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/admin.html",
                                "/style.css",
                                "/app.js",
                                "/api/auth/**",
                                "/Logo.png"
                        ).permitAll()
                        .requestMatchers("/api/boletos/boleto/pdf/**").permitAll()

                        // Rutas PÚBLICAS de Consulta (GET)
                        .requestMatchers(HttpMethod.GET,
                                "/api/viajes/**",       // Buscar vuelos
                                "/api/destinos/**",     // Listar destinos
                                "/api/aviones/**",
                                "/api/aerolineas/**",
                                "/api/asientos/viaje/**", // Asientos disponibles
                                "/api/catalogos/**"       // <--- ¡NUEVA LÍNEA AGREGADA! (Permite Puestos, Turnos y Métodos)
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/pagos")
                        .hasAnyAuthority("ROLE_ADMIN", "ROLE_VENTA_FISICA")

                        // Todo lo demás requiere autenticación (Token JWT)
                        .anyRequest().authenticated()
                )

                // Conectar el Proveedor de Autenticación y el Filtro JWT
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
