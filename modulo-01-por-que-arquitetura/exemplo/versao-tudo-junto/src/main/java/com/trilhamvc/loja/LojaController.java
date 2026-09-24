package com.trilhamvc.loja;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

// VERSÃO TUDO JUNTO: esta classe única guarda os dados, valida, decide o formato
// da resposta e atende as rotas. Funciona. Leia o README do módulo antes de julgar.
@RestController
public class LojaController {

    // Os "produtos" são mapas de chave-valor: não existe uma classe Produto
    private final List<Map<String, Object>> produtos = new ArrayList<>();
    private long proximoId = 1;

    @GetMapping("/produtos")
    public List<Map<String, Object>> listar() {
        List<Map<String, Object>> resposta = new ArrayList<>();
        for (Map<String, Object> p : produtos) {
            resposta.add(montarResposta(p));
        }
        return resposta;
    }

    @GetMapping("/produtos/{id}")
    public ResponseEntity<?> buscar(@PathVariable long id) {
        for (Map<String, Object> p : produtos) {
            if ((long) p.get("id") == id) {
                return ResponseEntity.ok(montarResposta(p));
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/produtos")
    public ResponseEntity<?> cadastrar(@RequestBody Map<String, Object> dados) {
        // Validação escrita aqui mesmo
        Object nome = dados.get("nome");
        Object preco = dados.get("preco");
        if (nome == null || nome.toString().isBlank()) {
            return ResponseEntity.badRequest().body("Erro: o nome e obrigatorio");
        }
        if (!(preco instanceof Number) || ((Number) preco).doubleValue() < 0) {
            return ResponseEntity.badRequest().body("Erro: o preco deve ser um numero maior ou igual a zero");
        }

        // Armazenamento escrito aqui mesmo
        Map<String, Object> produto = new LinkedHashMap<>();
        produto.put("id", proximoId++);
        produto.put("nome", nome.toString().trim());
        produto.put("preco", ((Number) preco).doubleValue());
        produtos.add(produto);

        return ResponseEntity.ok(montarResposta(produto));
    }

    // Formato da resposta decidido aqui mesmo: acrescenta o preço com 10% de desconto no Pix
    private Map<String, Object> montarResposta(Map<String, Object> p) {
        Map<String, Object> r = new LinkedHashMap<>(p);
        r.put("precoPix", (double) p.get("preco") * 0.9);
        return r;
    }
}
