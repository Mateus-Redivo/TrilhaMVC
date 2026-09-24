package com.trilhamvc.filmes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
public class Filme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    // O @Size acompanha o length da coluna: a API recusa antes de o banco estourar
    @NotBlank(message = "o titulo e obrigatorio")
    @Size(max = 150, message = "o titulo deve ter no maximo 150 caracteres")
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "o diretor e obrigatorio")
    @Size(max = 100, message = "o diretor deve ter no maximo 100 caracteres")
    private String diretor;

    // @Min sozinho aceitaria o ano ausente (null): por isso o @NotNull junto
    @NotNull(message = "o ano de lancamento e obrigatorio")
    @Min(value = 1888, message = "o ano de lancamento deve ser 1888 ou depois")
    private Integer anoLancamento;

    @NotNull(message = "a duracao e obrigatoria")
    @Positive(message = "a duracao deve ser maior que zero")
    private Integer duracaoMinutos;

    @NotBlank(message = "o genero e obrigatorio")
    @Size(max = 30, message = "o genero deve ter no maximo 30 caracteres")
    private String genero;

    public Filme() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDiretor() { return diretor; }
    public void setDiretor(String diretor) { this.diretor = diretor; }

    public Integer getAnoLancamento() { return anoLancamento; }
    public void setAnoLancamento(Integer anoLancamento) { this.anoLancamento = anoLancamento; }

    public Integer getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(Integer duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
}
