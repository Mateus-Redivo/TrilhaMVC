package com.trilhamvc.chamados.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "o texto e obrigatorio")
    @Size(max = 500, message = "o texto deve ter no maximo 500 caracteres")
    @Column(nullable = false, length = 500)
    private String texto;

    @NotBlank(message = "o autor e obrigatorio")
    @Size(max = 100, message = "o autor deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String autor;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Column(nullable = false)
    private LocalDateTime dataCriacao = LocalDateTime.now();

    // O chamado vem da URL (/chamados/{id}/comentarios), nunca do corpo.
    // Sem @NotNull: o @Valid roda antes de o Controller associar o chamado.
    // @JsonIgnore: nem entra nem sai; quem lê o comentário já sabe de qual chamado ele é.
    @ManyToOne
    @JoinColumn(name = "chamado_id", nullable = false)
    @JsonIgnore
    private Chamado chamado;

    public Comentario() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public LocalDateTime getDataCriacao() { return dataCriacao; }

    public Chamado getChamado() { return chamado; }
    public void setChamado(Chamado chamado) { this.chamado = chamado; }
}
