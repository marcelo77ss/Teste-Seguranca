package com.example.teste_seguranca.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.teste_seguranca.exceptions.RecursoNaoEncontradoException;
import com.example.teste_seguranca.model.Produto;
import com.example.teste_seguranca.repository.ProdutoRepository;

@Service
public class ProdutoService {
    
        private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }    
        public List<Produto> listarProdutos() {
            return produtoRepository.findAll();
        }

        public Produto buscarPorId(Long id) {
            return produtoRepository.findById(id)
            .orElseThrow(() ->new RecursoNaoEncontradoException("Produto com ID "+id+" não encontrado!"));
        }

        public Produto slvarProduto(Produto produto) {
            return produtoRepository.save(produto);
        }
        
        public void deletarProduto(Long id){

            if(!produtoRepository.existsById(id)){
                throw new RecursoNaoEncontradoException("Produto com ID" +id+" não encontrado!");
            }
        }
}
