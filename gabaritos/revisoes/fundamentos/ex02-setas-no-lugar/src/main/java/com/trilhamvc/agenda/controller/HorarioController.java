package com.trilhamvc.agenda.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.agenda.model.Horario;
import com.trilhamvc.agenda.repository.HorarioRepository;

@RestController
@RequestMapping("/horarios")
public class HorarioController {

    private final HorarioRepository repository;

    public HorarioController(HorarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Horario> listar() {
        return repository.listarTodos();
    }

    @PostMapping
    public ResponseEntity<?> marcar(@RequestBody Horario horario) {
        if (repository.diaOcupado(horario.getDia())) {
            return ResponseEntity.badRequest().body("Erro: dia ocupado");
        }
        return ResponseEntity.ok(repository.salvar(horario));
    }
}
