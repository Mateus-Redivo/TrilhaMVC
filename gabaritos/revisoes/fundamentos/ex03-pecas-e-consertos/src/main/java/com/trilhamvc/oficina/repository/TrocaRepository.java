package com.trilhamvc.oficina.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import com.trilhamvc.oficina.model.Troca;

@Repository
public class TrocaRepository {

    private final List<Troca> trocas = new ArrayList<>();

    public List<Troca> listarTodas() {
        return trocas;
    }

    public Troca salvar(Troca troca) {
        troca.setId((long) trocas.size() + 1);
        trocas.add(troca);
        return troca;
    }
}
