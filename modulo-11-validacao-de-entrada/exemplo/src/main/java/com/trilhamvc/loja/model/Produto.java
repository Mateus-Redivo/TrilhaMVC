package com.trilhamvc.loja.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

// MODEL: o que é um produto neste sistema. Cada objeto vira uma linha da tabela "produto".
// NOVO no módulo 11: as regras de entrada moram aqui, como anotações nos atributos.
// Sozinhas, elas não fazem nada: quem manda conferir é o @Valid no Controller.
@Entity
public class Produto {

    // READ_ONLY no id: quem escolhe o id é o banco, nunca o cliente
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    // @Column é regra do BANCO (a coluna); @NotBlank e @Size são regras da ENTRADA (o JSON).
    // Sem o @Size, um nome de 150 letras passaria pela API e só estouraria no banco.
    @NotBlank(message = "o nome e obrigatorio")
    @Size(max = 100, message = "o nome deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    // Duas perguntas diferentes: "veio?" (@NotNull) e "o valor faz sentido?" (@PositiveOrZero).
    // @PositiveOrZero sozinha deixaria passar o preço ausente: para ela, null não é negativo.
    @NotNull(message = "o preco e obrigatorio")
    @PositiveOrZero(message = "o preco deve ser maior ou igual a zero")
    private Double preco;

    // Opcional: pode faltar, mas, se vier, não pode ser negativo
    @PositiveOrZero(message = "o custo deve ser maior ou igual a zero")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double custo;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime dataCadastro = LocalDateTime.now();

    public Produto() {
        // Construtor vazio: obrigatório para o JPA (ler do banco) e para o Jackson (ler o JSON)
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Double getPreco() { return preco; }
    public void setPreco(Double preco) { this.preco = preco; }

    public Double getCusto() { return custo; }
    public void setCusto(Double custo) { this.custo = custo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }

    // Getter calculado: aparece no JSON como "precoPix", mas não vira coluna
    public Double getPrecoPix() {
        return preco == null ? null : preco * 0.9;
    }

    // Existe no objeto, mas não aparece na resposta
    @JsonIgnore
    public Double getMargem() {
        if (preco == null || custo == null) {
            return null;
        }
        return preco - custo;
    }
}
