package com.trilhamvc.escola.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trilhamvc.escola.model.Aluno;
import com.trilhamvc.escola.repository.AlunoRepository;

// As rotas começam com /turmas, então moram aqui, mesmo devolvendo alunos.
// O mesmo AlunoRepository é entregue a este Controller e ao AlunoController.
@RestController
@RequestMapping("/turmas")
public class TurmaController {

    private final AlunoRepository repository;

    public TurmaController(AlunoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{turmaId}/alunos")
    public List<Aluno> listarAlunos(@PathVariable Long turmaId) {
        List<Aluno> daTurma = new ArrayList<>();
        for (Aluno aluno : repository.findAll()) {
            // Long é objeto: equals compara o valor; == compararia se é o mesmo objeto
            if (turmaId.equals(aluno.getTurmaId())) {
                daTurma.add(aluno);
            }
        }
        return daTurma;
    }

    // Caminho fixo: ganha de /{turmaId}/alunos/{alunoId} quando o texto é "quantidade"
    @GetMapping("/{turmaId}/alunos/quantidade")
    public int contarAlunos(@PathVariable Long turmaId) {
        return listarAlunos(turmaId).size();
    }

    @GetMapping("/{turmaId}/alunos/{alunoId}")
    public ResponseEntity<Aluno> buscarAluno(@PathVariable("turmaId") Long idDaTurma,
                                             @PathVariable("alunoId") Long idDoAluno) {
        Aluno aluno = repository.findById(idDoAluno).orElse(null);
        // O aluno existe, mas é de outra turma: para esta URL, ele não existe
        if (aluno == null || !idDaTurma.equals(aluno.getTurmaId())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(aluno);
    }
}
