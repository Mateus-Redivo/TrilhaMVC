package com.trilhamvc.balcao.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import com.trilhamvc.balcao.model.Conserto;

// MODEL (acesso aos dados): o único que sabe onde os consertos ficam
@Repository
public class ConsertoRepository {

    private final List<Conserto> consertos = new ArrayList<>();
    private long proximoId = 1;

    public List<Conserto> listarTodos() {
        return consertos;
    }

    public Conserto buscarPorId(long id) {
        for (Conserto conserto : consertos) {
            if (conserto.getId() == id) {
                return conserto;
            }
        }
        return null;
    }

    public Conserto salvar(Conserto conserto) {
        conserto.setId(proximoId++);
        consertos.add(conserto);
        return conserto;
    }
}
