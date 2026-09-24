package com.trilhamvc.eventos.model;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "o nome e obrigatorio")
    @Size(min = 3, max = 100, message = "o nome deve ter entre 3 e 100 caracteres")
    private String nome;

    @NotBlank(message = "o local e obrigatorio")
    private String local;

    // O mesmo formato vale para a entrada e para a saída: "09/11/2026"
    @NotNull(message = "a data de inicio e obrigatoria")
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataInicio;

    @NotNull(message = "a data de fim e obrigatoria")
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataFim;

    @NotNull(message = "o numero de vagas e obrigatorio")
    @Positive(message = "o numero de vagas deve ser maior que zero")
    private Integer vagas;

    public Evento() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLocal() { return local; }
    public void setLocal(String local) { this.local = local; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }

    public Integer getVagas() { return vagas; }
    public void setVagas(Integer vagas) { this.vagas = vagas; }

    // A regra envolve dois campos, então não cabe em nenhum atributo: vira um método.
    // O nome começa com "is" para a Bean Validation tratá-lo como a propriedade "periodoValido".
    // Se uma das datas não veio, devolve true: quem reclama da ausência é o @NotNull,
    // e assim não há NullPointerException nem erro duplicado.
    // O @JsonIgnore é necessário porque o Jackson também enxerga isX() como getter:
    // sem ele, toda resposta traria "periodoValido": true.
    @AssertTrue(message = "a data de fim deve ser igual ou posterior a data de inicio")
    @JsonIgnore
    public boolean isPeriodoValido() {
        if (dataInicio == null || dataFim == null) {
            return true;
        }
        return !dataFim.isBefore(dataInicio);
    }
}
