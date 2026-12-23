package com.trilhamvc.limite.controller;

import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.limite.exception.ErroResposta;
import com.trilhamvc.limite.exception.RecursoNaoEncontradoException;
import com.trilhamvc.limite.exception.RegraDeNegocioException;
import com.trilhamvc.limite.model.Mecanico;
import com.trilhamvc.limite.model.Ordem;
import com.trilhamvc.limite.repository.MecanicoRepository;
import com.trilhamvc.limite.repository.OrdemRepository;

@RestController
@RequestMapping("/ordens")
public class OrdemController {

    private static final int LIMITE_DE_ABERTAS = 2;

    private final OrdemRepository ordens;
    private final MecanicoRepository mecanicos;

    public OrdemController(OrdemRepository ordens, MecanicoRepository mecanicos) {
        this.ordens = ordens;
        this.mecanicos = mecanicos;
    }

    @PostMapping
    public ResponseEntity<?> abrir(@Valid @RequestBody Ordem ordem) {
        if (ordem.getMecanico().getId() == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id do mecanico", null));
        }
        Mecanico mecanico = buscarMecanico(ordem.getMecanico().getId());
        conferirLimite(mecanico);
        ordem.setMecanico(mecanico);
        ordem.setConcluida(false);
        Ordem salva = ordens.save(ordem);
        return ResponseEntity.created(URI.create("/ordens/" + salva.getId())).body(salva);
    }

    @PatchMapping("/{id}/mecanico")
    public ResponseEntity<?> transferir(@PathVariable Long id, @RequestBody Mecanico destino) {
        if (destino.getId() == null) {
            return ResponseEntity.badRequest().body(new ErroResposta(400, "informe o id do mecanico", null));
        }
        Ordem ordem = buscarOrdem(id);
        Mecanico mecanico = buscarMecanico(destino.getId());
        conferirLimite(mecanico);
        ordem.setMecanico(mecanico);
        return ResponseEntity.ok(ordens.save(ordem));
    }

    @PatchMapping("/{id}/conclusao")
    public Ordem concluir(@PathVariable Long id) {
        Ordem ordem = buscarOrdem(id);
        if (ordem.isConcluida()) {
            throw new RegraDeNegocioException("ordem ja concluida");
        }
        ordem.setConcluida(true);
        return ordens.save(ordem);
    }

    // Regra de negócio num Controller: funciona, mas cada rota nova precisa lembrar dela
    private void conferirLimite(Mecanico mecanico) {
        if (ordens.countByMecanicoIdAndConcluidaFalse(mecanico.getId()) >= LIMITE_DE_ABERTAS) {
            throw new RegraDeNegocioException(mecanico.getNome() + " ja tem " + LIMITE_DE_ABERTAS + " ordens abertas");
        }
    }

    private Ordem buscarOrdem(Long id) {
        return ordens.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("ordem", id));
    }

    private Mecanico buscarMecanico(Long id) {
        return mecanicos.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("mecanico", id));
    }
}
