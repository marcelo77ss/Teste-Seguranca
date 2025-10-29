package com.example.teste_seguranca.security;

import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class JwtAuthFilter extends OncePerRequestFilter {
    
    // Agora injetamos o JwtUtil (ele é um componente Spring)
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    // Construtor que recebe ambas as dependências

    public JwtAuthFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        
        // 1. Verifica se o cabeçalho existe e começa com "Bearer"
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extrai o token, removendo o prefixo "Bearer " (que tem 7 caracteres)
        String token = authHeader.substring(7);
        
        // 3. Usa a instância injetada de jwtUtil
        String username = jwtUtil.extractUsername(token);

        // 4. Verifica se o nome de usuário é válido e se o usuário AINDA NÃO está autenticado
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            
            UserDetails userdetails = userDetailsService.loadUserByUsername(username);
            
            // 5. Usa a instância injetada de jwtUtil para validar o token
            if (userdetails != null && jwtUtil.validateToken(token)) {
                
                // Cria o token de autenticação do Spring Security
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(userdetails, null, userdetails.getAuthorities());
                
                // Define o usuário no contexto de segurança do Spring
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 6. Continua a cadeia de filtros
        filterChain.doFilter(request, response);
    }
}
