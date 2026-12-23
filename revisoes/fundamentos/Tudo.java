// Ponto de partida: funciona, mas tudo mora numa classe só.
// Para rodar, coloque este arquivo num projeto com Spring Web, no pacote da classe principal.
package com.trilhamvc.agenda;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Tudo {

    public static class Horario {
        private String cliente;
        private String dia;

        public String getCliente() { return cliente; }
        public void setCliente(String cliente) { this.cliente = cliente; }
        public String getDia() { return dia; }
        public void setDia(String dia) { this.dia = dia; }
    }

    private final List<Horario> horarios = new ArrayList<>();

    @GetMapping("/horarios")
    public List<Horario> listar() {
        return horarios;
    }

    @PostMapping("/horarios")
    public ResponseEntity<?> marcar(@RequestBody Horario horario) {
        for (Horario outro : horarios) {
            if (outro.getDia().equals(horario.getDia())) {
                return ResponseEntity.badRequest().body("Erro: dia ocupado");
            }
        }
        horarios.add(horario);
        return ResponseEntity.ok(horario);
    }

    @GetMapping("/resumo")
    public String resumo() {
        return "Horarios marcados: " + horarios.size();
    }
}
