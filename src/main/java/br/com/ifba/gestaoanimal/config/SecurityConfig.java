package br.com.ifba.gestaoanimal.config;

import br.com.ifba.gestaoanimal.infrastructure.exception.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// @EnableMethodSecurity liga o @PreAuthorize usado nos controllers para checar as permissões do perfil
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    // Endereços do frontend que podem chamar a API (separados por vírgula).
    // Em desenvolvimento o Vite roda em http://localhost:5173. Em produção, configure a variável CORS_ORIGINS.
    @Value("${app.cors.allowed-origins}")
    private String origensPermitidas;

    // Usado para criptografar e conferir as senhas dos usuários
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Login com HTTP Basic: o frontend envia login e senha no cabeçalho Authorization em cada requisição.
    // O Spring Security busca o usuário pelo UsuarioDetailsService e confere a senha com o BCrypt.
    // A API não guarda sessão (STATELESS) e por isso o CSRF pode ficar desativado.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, ObjectMapper objectMapper) throws Exception {

        // 401: não mandou login/senha ou mandou errado.
        // Responde em JSON e sem o cabeçalho WWW-Authenticate, para o navegador não abrir a janelinha de login.
        AuthenticationEntryPoint naoAutenticado = (request, response, ex) ->
                escreverErro(response, objectMapper, HttpStatus.UNAUTHORIZED, "Faça login para acessar este recurso.");

        // 403: está logado, mas não tem permissão
        AccessDeniedHandler acessoNegado = (request, response, ex) ->
                escreverErro(response, objectMapper, HttpStatus.FORBIDDEN, "Você não tem permissão para realizar esta operação.");

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults()) // usa o bean corsConfigurationSource abaixo
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // única rota liberada: o login (confere usuário e senha e devolve os dados do usuário)
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        // "Criar conta": a pessoa ainda não tem login, então essa rota é pública
                        .requestMatchers(HttpMethod.POST, "/api/auth/cadastro").permitAll()
                        .requestMatchers("/error").permitAll()
                        // todo o resto exige estar logado; a permissão específica é checada em cada endpoint
                        .anyRequest().authenticated())
                .httpBasic(basic -> basic.authenticationEntryPoint(naoAutenticado))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(naoAutenticado)
                        .accessDeniedHandler(acessoNegado));
        return http.build();
    }

    // CORS: permite que o frontend React (outra porta/endereço) chame a API.
    // Só as origens configuradas são liberadas (nada de "*").
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origens = Arrays.stream(origensPermitidas.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toList();
        config.setAllowedOrigins(origens);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "ngrok-skip-browser-warning"));
        config.setMaxAge(3600L); // o navegador guarda a resposta do preflight por 1 hora

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }

    // Escreve o erro no mesmo formato JSON usado pelo GlobalExceptionHandler
    private void escreverErro(HttpServletResponse response, ObjectMapper objectMapper,
            HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), GlobalExceptionHandler.corpoErro(status, mensagem));
    }

}
