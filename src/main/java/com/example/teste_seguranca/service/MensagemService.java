package com.example.teste_seguranca.service;

import org.springframework.stereotype.Service;

import com.example.teste_seguranca.repository.MensagemRepository;

@Service
public class MensagemService {
    
       private final MensagemRepository mensagemRepository;

    public MensagemService(MensagemRepository mensagemRepository) {
        this.mensagemRepository = mensagemRepository;
    }

    public String obterMensagem() {
        return mensagemRepository.obterMensagem();
    }
}
