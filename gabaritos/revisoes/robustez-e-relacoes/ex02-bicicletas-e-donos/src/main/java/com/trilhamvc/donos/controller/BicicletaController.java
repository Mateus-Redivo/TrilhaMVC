package com.trilhamvc.donos.controller;

import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.donos.exception.ErroResposta;
import com.trilhamvc.donos.exception.RecursoNaoEncontradoException;
import com.trilhamvc.donos.model.Bicicleta;
import com.trilhamvc.donos.model.Dono;
import com.trilhamvc.donos.repository.BicicletaRepository;
import com.trilhamvc.donos.repository.DonoRepository;

@RestController
@RequestMapping("/bicicletas")
public class BicicletaController {

    private final BicicletaRepository bicicletas;
    private final DonoRepository donos;

    public BicicletaController(BicicletaRepository bicicletas, DonoRepository donos) {
        this.bicicletas = bicicletas;
        this.donos = donos;
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody Bicicleta bicicleta) {
        Long donoId = bicicleta.getDono().getId();
        if (donoId == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id do dono", null));
        }
        Dono dono = donos.findById(donoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("dono", donoId));
        bicicleta.setDono(dono);
        Bicicleta salva = bicicletas.save(bicicleta);
        return ResponseEntity.created(URI.create("/bicicletas/" + salva.getId())).body(salva);
    }
}
