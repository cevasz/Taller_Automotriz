package com.usta.taller.config;

import com.usta.taller.models.daos.UsuarioDao;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.jdbc.JdbcDaoImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;
import java.util.Set;

@Configuration
public class SecurityConfig {
    @Bean
    UserDetailsService usuariosDelTaller(DataSource dataSource) {
        JdbcDaoImpl usuarios = new JdbcDaoImpl();
        usuarios.setDataSource(dataSource);
        usuarios.setUsersByUsernameQuery(
                "SELECT gmail, clave, estado_usuario FROM usuarios WHERE gmail = ?");
        usuarios.setAuthoritiesByUsernameQuery("""
                SELECT u.gmail, r.nombre_rol
                FROM usuarios u JOIN roles r ON r.id_rol = u.id_rol
                WHERE u.gmail = ?
                """);
        usuarios.setRolePrefix("ROLE_");
        return usuarios;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http, UsuarioDao usuarios) throws Exception {
        var administrador = accesoVigente(usuarios, Set.of("ADMINISTRADOR"));
        var taller = accesoVigente(usuarios, Set.of("ADMINISTRADOR", "MECANICO"));
        return http
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/css/**", "/js/**").permitAll()
                        .requestMatchers("/usuarios", "/usuarios/**").access(administrador)
                        .requestMatchers("/modelos/nuevo", "/modelos/*/editar",
                                "/vehiculos/nuevo", "/vehiculos/*/editar",
                                "/repuestos/nuevo", "/repuestos/*/editar").access(administrador)
                        .requestMatchers(HttpMethod.POST, "/modelos", "/modelos/**",
                                "/vehiculos", "/vehiculos/**", "/repuestos", "/repuestos/**").access(administrador)
                        .requestMatchers(HttpMethod.POST, "/reparaciones", "/reparaciones/**").access(taller)
                        .requestMatchers(HttpMethod.GET, "/", "/modelos", "/modelos/**",
                                "/vehiculos", "/vehiculos/**", "/repuestos", "/repuestos/**",
                                "/reparaciones", "/reparaciones/**").access(taller)
                        .anyRequest().denyAll())
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/modelos", true)
                        .permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    private AuthorizationManager<RequestAuthorizationContext> accesoVigente(UsuarioDao usuarios, Set<String> roles) {
        return (autenticacion, contexto) -> {
            var sesion = autenticacion.get();
            boolean permitido = sesion != null && sesion.isAuthenticated()
                    && sesion.getAuthorities().stream().anyMatch(rol -> rol.getAuthority().startsWith("ROLE_")
                            && roles.contains(rol.getAuthority().substring(5)))
                    && usuarios.findByGmail(sesion.getName()).filter(usuario -> usuario.isActivo()
                            && roles.contains(usuario.getRol().getNombre())
                            && sesion.getAuthorities().stream().anyMatch(rol ->
                                    rol.getAuthority().equals("ROLE_" + usuario.getRol().getNombre()))).isPresent();
            return new AuthorizationDecision(permitido);
        };
    }

}
