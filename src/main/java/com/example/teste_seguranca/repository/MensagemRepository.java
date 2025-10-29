package com.example.teste_seguranca.repository;

import org.springframework.stereotype.Repository;

@Repository
public class MensagemRepository {
    
     public String obterMensagem() {
        return "Olá do Repository...";
    }
}
