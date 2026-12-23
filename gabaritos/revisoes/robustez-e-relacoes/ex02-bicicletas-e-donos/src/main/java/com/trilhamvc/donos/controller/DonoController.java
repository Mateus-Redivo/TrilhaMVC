package com.trilhamvc.donos.controller;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.donos.exception.RecursoNaoEncontradoException;
import com.trilhamvc.donos.exception.RegraDeNegocioException;
import com.trilhamvc.donos.model.Bicicleta;
import com.trilhamvc.donos.model.Dono;
import com.trilhamvc.donos.repository.BicicletaRepository;
import com.trilhamvc.donos.repository.DonoRepository;

@RestController
@RequestMapping("/donos")
public class DonoController {

    private final DonoRepository donos;
    private final BicicletaRepository bicicletas;

    public DonoController(DonoRepository donos, BicicletaRepository bicicletas) {
        this.donos = donos;
        this.bicicletas = bicicletas;
    }

    @PostMapping
    public ResponseEntity<Dono> cadastrar(@Valid @RequestBody Dono dono) {
        Dono salvo = donos.save(dono);
        return ResponseEntity.created(URI.create("/donos/" + salvo.getId())).body(salvo);
    }

    @GetMapping("/{id}/bicicletas")
    public List<Bicicleta> listarBicicletas(@PathVariable Long id) {
        buscar(id);
        return bicicletas.findByDonoId(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Dono dono = buscar(id);
        if (bicicletas.existsByDonoId(id)) {
            throw new RegraDeNegocioException("o dono ainda tem bicicletas");
        }
        donos.delete(dono);
        return ResponseEntity.noContent().build();
    }

    private Dono buscar(Long id) {
        return donos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("dono", id));
    }
}
