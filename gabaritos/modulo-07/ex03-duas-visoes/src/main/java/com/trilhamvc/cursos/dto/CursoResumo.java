package com.trilhamvc.cursos.dto;

import com.trilhamvc.cursos.model.Curso;

// Não é entidade (não tem @Entity, não vira tabela) e não é Controller.
// Existe só para dar forma a UMA resposta: a lista de cursos. Ou seja, é View.
// Na trilha de arquitetura em camadas, classes assim se chamam DTO (Data Transfer
// Object) e ganham um pacote próprio, como este.
public class CursoResumo {

    private Long id;
    private String nome;
    private Integer cargaHoraria;

    public CursoResumo(Curso curso) {
        this.id = curso.getId();
        this.nome = curso.getNome();
        this.cargaHoraria = curso.getCargaHoraria();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public Integer getCargaHoraria() { return cargaHoraria; }
}
