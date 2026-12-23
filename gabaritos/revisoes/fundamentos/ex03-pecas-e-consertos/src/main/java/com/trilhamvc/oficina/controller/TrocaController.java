package com.trilhamvc.oficina.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.oficina.model.Peca;
import com.trilhamvc.oficina.model.Troca;
import com.trilhamvc.oficina.repository.PecaRepository;
import com.trilhamvc.oficina.repository.TrocaRepository;

@RestController
@RequestMapping("/trocas")
public class TrocaController {

    private final TrocaRepository trocas;
    private final PecaRepository pecas;

    public TrocaController(TrocaRepository trocas, PecaRepository pecas) {
        this.trocas = trocas;
        this.pecas = pecas;
    }

    @GetMapping
    public List<Troca> listar() {
        return trocas.listarTodas();
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody Troca troca) {
        Peca peca = pecas.buscarPorId(troca.getPecaId());
        if (peca == null) {
            return ResponseEntity.notFound().build();
        }
        if (troca.getQuantidade() <= 0 || troca.getQuantidade() > peca.getEstoque()) {
            return ResponseEntity.badRequest().body("Erro: quantidade invalida");
        }
        // O estoque só muda depois de todas as recusas
        peca.setEstoque(peca.getEstoque() - troca.getQuantidade());
        return ResponseEntity.ok(trocas.salvar(troca));
    }
}
