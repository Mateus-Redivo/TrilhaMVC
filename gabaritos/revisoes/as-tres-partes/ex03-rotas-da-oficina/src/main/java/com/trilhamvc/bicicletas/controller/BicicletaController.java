package com.trilhamvc.bicicletas.controller;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.bicicletas.model.Bicicleta;
import com.trilhamvc.bicicletas.repository.BicicletaRepository;

@RestController
@RequestMapping("/bicicletas")
public class BicicletaController {

    private final BicicletaRepository repository;

    public BicicletaController(BicicletaRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Bicicleta> cadastrar(@RequestBody Bicicleta bicicleta) {
        Bicicleta salva = repository.save(bicicleta);
        return ResponseEntity.created(URI.create("/bicicletas/" + salva.getId())).body(salva);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Bicicleta> buscar(@PathVariable Long id) {
        Bicicleta bicicleta = repository.findById(id).orElse(null);
        if (bicicleta == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(bicicleta);
    }

    @PostMapping("/{id}/entrada")
    public ResponseEntity<?> entrada(@PathVariable Long id) {
        return mover(id, true);
    }

    @PostMapping("/{id}/saida")
    public ResponseEntity<?> saida(@PathVariable Long id) {
        return mover(id, false);
    }

    private ResponseEntity<?> mover(Long id, boolean paraDentro) {
        Bicicleta bicicleta = repository.findById(id).orElse(null);
        if (bicicleta == null) {
            return ResponseEntity.notFound().build();
        }
        if (bicicleta.isNaOficina() == paraDentro) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("Situacao ja registrada");
        }
        bicicleta.setNaOficina(paraDentro);
        return ResponseEntity.ok(repository.save(bicicleta));
    }
}
