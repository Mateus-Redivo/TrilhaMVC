package com.trilhamvc.biblioteca.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.trilhamvc.biblioteca.model.Livro;

@Repository
public class LivroRepository {

    private final List<Livro> livros = new ArrayList<>();
    private long proximoId = 1;

    public LivroRepository() {
        System.out.println("LivroRepository criado pelo Spring");
    }

    public List<Livro> listarTodos() {
        return livros;
    }

    public Livro buscarPorId(long id) {
        for (Livro l : livros) {
            if (l.getId() == id) {
                return l;
            }
        }
        return null;
    }

    public Livro salvar(Livro livro) {
        livro.setId(proximoId++);
        livros.add(livro);
        return livro;
    }

    public int contar() {
        return livros.size();
    }

    // Por que aqui: é uma busca nos dados guardados ("quantos livros atendem a esta
    // condição?"), e quem conhece a lista é o Repository. No Controller, a contagem
    // obrigaria o Controller a pegar a lista inteira e a depender de como ela é guardada.
    // O ano chega por parâmetro para o mesmo método servir para 2000, 1950 etc.
    public int contarPublicadosAntesDe(int ano) {
        int total = 0;
        for (Livro l : livros) {
            if (l.getAnoPublicacao() < ano) {
                total++;
            }
        }
        return total;
    }
}
