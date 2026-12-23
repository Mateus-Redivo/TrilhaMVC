package com.trilhamvc.oficina.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import com.trilhamvc.oficina.model.Peca;

@Repository
public class PecaRepository {

    private final List<Peca> pecas = new ArrayList<>();

    public List<Peca> listarTodas() {
        return pecas;
    }

    public Peca buscarPorId(long id) {
        for (Peca peca : pecas) {
            if (peca.getId() == id) {
                return peca;
            }
        }
        return null;
    }

    public Peca salvar(Peca peca) {
        peca.setId((long) pecas.size() + 1);
        pecas.add(peca);
        return peca;
    }
}
