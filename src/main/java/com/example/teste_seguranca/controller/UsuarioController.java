package com.example.teste_seguranca.controller;

import java.util.Optional;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.teste_seguranca.model.Usuario;
import com.example.teste_seguranca.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    
    }

    @GetMapping("")
    public Optional<Usuario> listarUsuarios() {
        return usuarioService.buscarPorUsername(null)   ;
    }

        @GetMapping("/{id}")
    public ResponseEntity<?> buscarUsuario(@PathVariable Long id) {

        Usuario usuario = usuarioService.buscarPorId(id);
        return ResponseEntity.ok(usuario);

    }
    
}
