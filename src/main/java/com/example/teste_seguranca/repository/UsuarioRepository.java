package com.example.teste_seguranca.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.teste_seguranca.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>  {
    
    Optional<Usuario> findByUsername(String username);
    
}
