package com.trilhamvc.clientes.controller;

import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.trilhamvc.clientes.model.Cliente;
import com.trilhamvc.clientes.repository.ClienteRepository;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository repository;

    public ClienteController(ClienteRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@RequestBody Cliente cliente) {
        Cliente salvo = repository.save(cliente);
        return ResponseEntity.created(URI.create("/clientes/" + salvo.getId())).body(salvo);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> buscar(@PathVariable Long id) {
        Cliente cliente = repository.findById(id).orElse(null);
        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cliente);
    }

    @GetMapping("/{id}/documento-final")
    public ResponseEntity<String> finalDoDocumento(@PathVariable Long id) {
        Cliente cliente = repository.findById(id).orElse(null);
        if (cliente == null || cliente.getDocumento() == null || cliente.getDocumento().length() < 3) {
            return ResponseEntity.notFound().build();
        }
        String documento = cliente.getDocumento();
        return ResponseEntity.ok(documento.substring(documento.length() - 3));
    }
}
