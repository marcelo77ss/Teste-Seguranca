package com.example.teste_seguranca.controller;

import com.example.teste_seguranca.security.JwtUtil;
import com.example.teste_seguranca.model.Usuario;
import com.example.teste_seguranca.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.Optional;

// Presumindo que você tem um serviço e um modelo
// imports omitidos para brevidade, mas devem incluir
// @Autowired, @RestController, etc.

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil; // Injetar JwtUtil

    // Injeção de Dependência via construtor
    public AuthController(UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        Usuario usuario = usuarioService.registrarUsuario(request.get("username"), request.get("password"));
        return ResponseEntity.ok(usuario);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        // Validação básica (deve usar Spring Security AuthenticationManager para produção)
        Optional<Usuario> usuario = usuarioService.buscarPorUsername(request.get("username"));
        
        // Cuidado: Esta é uma verificação simples. Use BCryptPasswordEncoder para senhas reais.
        if (usuario.isPresent() && usuario.get().getPassword().equals(request.get("password"))) {
            
            // Chama o método generateToken da instância injetada
            String token = jwtUtil.generateToken(usuario.get().getUsername());
            
            return ResponseEntity.ok(Map.of("token", token));
        } else {
            return ResponseEntity.status(401).body("Credenciais inválidas");
        }
    }
}
