package com.barbercita;

import com.barbercita.domain.Ruta;
import com.barbercita.service.RutaService;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Persona 1: configuracion dinamica de seguridad segun las rutas y roles de la BD
@Configuration
public class SecurityConfig {

    private final RutaService rutaService;

    public SecurityConfig(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    // Las contrasenas se comparan usando BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // Obtener las rutas registradas en la base de datos
        List<Ruta> rutas = rutaService.getRutas();

        http
                .authorizeHttpRequests(auth -> {

                    // Configurar cada ruta segun su registro en la BD
                    for (Ruta ruta : rutas) {

                        if (!ruta.isRequiereRol()) {

                            // Ruta publica
                            auth.requestMatchers(ruta.getRuta()).permitAll();

                        } else if (ruta.getRol() == null) {

                            // Ruta protegida para cualquier usuario autenticado
                            auth.requestMatchers(ruta.getRuta()).authenticated();

                        } else {

                            // Ruta protegida por un rol especifico
                            auth.requestMatchers(ruta.getRuta())
                                    .hasRole(ruta.getRol().getRol());
                        }
                    }

                    // Cualquier ruta que no este registrada queda bloqueada
                    auth.anyRequest().denyAll();
                })

                // Pantalla de login propia
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("correo")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", false)

                        // Mensajes para errores de inicio de sesion
                        .failureHandler((request, response, exception) -> {
                            if (exception instanceof DisabledException) {
                                response.sendRedirect(
                                        request.getContextPath() + "/login?inactivo");
                            } else {
                                response.sendRedirect(
                                        request.getContextPath() + "/login?error");
                            }
                        })
                        .permitAll()
                )

                // Cerrar sesion
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                // Pagina de acceso denegado
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/acceso_denegado")
                );

        return http.build();
    }
}
