package com.example.teste_seguranca.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.teste_seguranca.model.Produto;

public interface ProdutoRepository extends JpaRepository<Produto,Long> {
    
}
