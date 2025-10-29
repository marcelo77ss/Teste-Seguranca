package com.example.teste_seguranca.security;

import java.util.Date;
import javax.crypto.SecretKey; // IMPORTAÇÃO CORRIGIDA: Usa SecretKey em vez do genérico Key

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import jakarta.annotation.PostConstruct; // Importação para o método de inicialização

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

// Componente Spring (não estático)
@Component
public class JwtUtil {

    // 1. Injeta a chave secreta do arquivo de configuração (ex: application.properties)
    // O valor após ':' é um fallback de teste. VOCÊ DEVE USAR UMA CHAVE MAIS FORTE NO ARQUIVO DE PROPRIEDADES.
    // Exemplo em application.properties: jwt.secret=UmSegredoMuitoLongoDePeloMenos256Bits
    @Value("${jwt.secret:A_Muito_Secreta_Chave_Padrao_de_Teste_Que_Deve_Ter_Mais_De_32_Bytes}")
    private String secret;

    private static final long EXPIRATION_TIME = 86400000; // 24 horas em milissegundos
    private SecretKey key; // Tipo alterado para SecretKey

    // 2. Método de inicialização que roda após a injeção do 'secret'
    @PostConstruct
    public void init() {
        // Forma moderna de criar uma chave segura a partir de uma string de segredo.
        // Keys.hmacShaKeyFor retorna uma SecretKey
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    // 3. Métodos não estáticos: padrão para componentes Spring que usam @Value
    public String generateToken(String username) {
        // Uso da API fluente moderna do JJWT (JwtBuilder)
        return Jwts.builder()
                .subject(username) // Substitui o setSubject() obsoleto
                .issuedAt(new Date(System.currentTimeMillis())) // Adiciona a data de emissão (iat)
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Substitui o setExpiration() obsoleto
                // Agora o compilador reconhece signWith(SecretKey, MacAlgorithm)
                .signWith(this.key, Jwts.SIG.HS256) 
                .compact();
    }

    public String extractUsername(String token) {
        // Uso da API fluente moderna do JJWT (JwtParser)
        Claims claims = Jwts.parser()
                // verifyWith(SecretKey) agora é aplicável
                .verifyWith(this.key) 
                .build()
                .parseSignedClaims(token) // Substitui parseClaimsJws(token)
                .getPayload(); // getPayload() substitui getBody()

        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        try {
            // O parser verificará automaticamente a assinatura e a validade da expiração (JJWT faz o trabalho pesado)
            Jwts.parser()
                    // verifyWith(SecretKey) agora é aplicável
                    .verifyWith(this.key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        }
        // Captura exceções específicas do JWT (expiração, assinatura inválida, etc.)
        catch(JwtException | IllegalArgumentException e) {
            // É útil logar o erro para fins de depuração, mas retornar 'false' para o cliente.
            System.err.println("Falha na validação do Token: " + e.getMessage());
            return false;
        }
    }
}
