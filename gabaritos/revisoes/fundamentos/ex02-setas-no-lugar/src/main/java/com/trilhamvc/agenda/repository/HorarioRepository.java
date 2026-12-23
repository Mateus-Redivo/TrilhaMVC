package com.trilhamvc.agenda.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Repository;
import com.trilhamvc.agenda.model.Horario;

@Repository
public class HorarioRepository {

    private final List<Horario> horarios = new ArrayList<>();

    public List<Horario> listarTodos() {
        return horarios;
    }

    public boolean diaOcupado(String dia) {
        for (Horario horario : horarios) {
            if (horario.getDia().equals(dia)) {
                return true;
            }
        }
        return false;
    }

    public Horario salvar(Horario horario) {
        horarios.add(horario);
        return horario;
    }

    public int contar() {
        return horarios.size();
    }
}
