
package cl.nexostore.api.security;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtFilter jwt) throws Exception {
        return http
                .csrf(c -> c.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a

                        // Autenticacion y Swagger
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/health",
                                "/error",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // Carrito y H2
                        .requestMatchers("/api/cart/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()

                        // Catalogo
                        .requestMatchers(HttpMethod.GET,
                                "/api/catalog",
                                "/api/catalog/**").permitAll()

                        // Pedidos y mensajes
                        .requestMatchers(HttpMethod.POST,
                                "/api/orders",
                                "/api/messages").permitAll()

                        .requestMatchers(HttpMethod.GET,
                                "/api/orders/**").permitAll()

                        // Productos y categorias
                        .requestMatchers(HttpMethod.GET,
                                "/api/products/**",
                                "/api/categories/**").permitAll()

                        .requestMatchers(
                                "/api/admin/**",
                                "/api/state").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST,
                                "/api/products/**",
                                "/api/categories/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT,
                                "/api/products/**",
                                "/api/categories/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/products/**",
                                "/api/categories/**").hasRole("ADMIN")

                        // ENTIDAD 1: PELICULAS
                        .requestMatchers(HttpMethod.GET,
                                "/api/peliculas",
                                "/api/peliculas/**").permitAll()

                        .requestMatchers(
                                "/api/peliculas",
                                "/api/peliculas/**").hasRole("ADMIN")

                        // ENTIDAD 2: SALAS
                        .requestMatchers(HttpMethod.GET,
                                "/api/salas",
                                "/api/salas/**").permitAll()

                        .requestMatchers(
                                "/api/salas",
                                "/api/salas/**").hasRole("ADMIN")

                        // ENTIDAD 3: FUNCIONES
                        .requestMatchers(HttpMethod.GET,
                                "/api/funciones",
                                "/api/funciones/**").permitAll()

                        .requestMatchers(
                                "/api/funciones",
                                "/api/funciones/**").hasRole("ADMIN")
                        
                        // ENTIDAD 4: ASIENTOS
                        .requestMatchers(HttpMethod.GET,
                                "/api/asientos",
                                "/api/asientos/**").permitAll()

                        .requestMatchers(
                                "/api/asientos",
                                "/api/asientos/**").hasRole("ADMIN")    
                        

                        // CONSULTAR DISPONIBILIDAD DE ASIENTOS
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/disponibilidad",
                                "/api/disponibilidad/**"
                        ).permitAll()

                        // RESERVA DE BUTACAS PARA CLIENTES AUTENTICADOS
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/reservas-butacas"
                        ).authenticated()

                        // ENTIDAD 5: RESERVAS
                        .requestMatchers(HttpMethod.GET,
                                "/api/reservas",
                                "/api/reservas/**").hasRole("ADMIN")

                        .requestMatchers(
                                "/api/reservas",
                                "/api/reservas/**").hasRole("ADMIN")
                        
                        // ENTIDAD 6: ENTRADAS
                        .requestMatchers(HttpMethod.GET,
                                "/api/entradas",
                                "/api/entradas/**").hasRole("ADMIN")

                        .requestMatchers(
                                "/api/entradas",
                                "/api/entradas/**").hasRole("ADMIN")    


                        // ENTIDAD 7: PAGOS
                        .requestMatchers(HttpMethod.GET,
                                "/api/pagos",
                                "/api/pagos/**").hasRole("ADMIN")

                        .requestMatchers(
                                "/api/pagos",
                                "/api/pagos/**").hasRole("ADMIN")

                        
                        // ENTIDAD 8: USUARIOS
                        .requestMatchers(
                                "/api/usuarios",
                                "/api/usuarios/**"
                        ).hasRole("ADMIN")


                        // Resto de solicitudes
                        .anyRequest().authenticated()
                )
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origin}") String origin) {

        CorsConfiguration c = new CorsConfiguration();

        c.setAllowedOrigins(List.of(
                origin,
                "http://127.0.0.1:5173"
        ));

        c.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        c.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        c.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);

        return s;
    }
}
