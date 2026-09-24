package com.trilhamvc.chamados.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

// MODEL: um pedido de ajuda aberto por um setor e atendido (ou não) por um técnico.
// É a entidade central do sistema: quase toda regra gira em torno dela.
@Entity
public class Chamado {

    // READ_ONLY (módulo 07): o id sai na resposta, mas um "id" mandado no POST é ignorado
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "o titulo e obrigatorio")
    @Size(max = 120, message = "o titulo deve ter no maximo 120 caracteres")
    @Column(nullable = false, length = 120)
    private String titulo;

    // Opcional: pode faltar, mas não pode passar de 1000 caracteres
    @Size(max = 1000, message = "a descricao deve ter no maximo 1000 caracteres")
    @Column(length = 1000)
    private String descricao;

    // NOVO no módulo 15: um atributo cujo tipo é um enum.
    // EnumType.STRING grava o NOME ("ALTA") na coluna. Sem ele, o JPA gravaria a
    // POSIÇÃO (0, 1, 2), e reordenar o enum embaralharia os dados antigos.
    @NotNull(message = "a prioridade e obrigatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridade prioridade;

    // READ_ONLY (módulo 07): sai no JSON, mas o cliente não escolhe o status.
    // Todo chamado nasce ABERTO; depois, só muda pelo PATCH /chamados/{id}/status.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private StatusChamado status = StatusChamado.ABERTO;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(nullable = false)
    private LocalDateTime dataAbertura = LocalDateTime.now();

    // Lado dono do relacionamento (módulo 13): a coluna setor_id fica nesta tabela.
    // No POST, o cliente manda só a referência: "setor": { "id": 1 }.
    @NotNull(message = "o setor e obrigatorio")
    @ManyToOne
    @JoinColumn(name = "setor_id", nullable = false)
    private Setor setor;

    // Opcional: um chamado recém-aberto ainda não tem técnico.
    // READ_ONLY porque o técnico só entra pelo PATCH /chamados/{id}/tecnico,
    // que confere se ele existe e se está ativo.
    @ManyToOne
    @JoinColumn(name = "tecnico_id")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Tecnico tecnico;

    public Chamado() {
        // Construtor vazio: exigido pelo JPA e usado pelo Jackson
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    public StatusChamado getStatus() { return status; }
    public void setStatus(StatusChamado status) { this.status = status; }

    // Sem setter: a data de abertura é definida uma vez, na criação do objeto
    public LocalDateTime getDataAbertura() { return dataAbertura; }

    public Setor getSetor() { return setor; }
    public void setSetor(Setor setor) { this.setor = setor; }

    public Tecnico getTecnico() { return tecnico; }
    public void setTecnico(Tecnico tecnico) { this.tecnico = tecnico; }
}
