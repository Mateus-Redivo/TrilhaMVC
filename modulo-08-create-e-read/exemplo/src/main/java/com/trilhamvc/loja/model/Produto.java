package com.trilhamvc.loja.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

// MODEL: o que é um produto neste sistema. Cada objeto vira uma linha da tabela "produto".
@Entity
public class Produto {

    // READ_ONLY (desde o módulo 07): quem escolhe o id é o banco, nunca o cliente.
    // Se o POST trouxer "id": 1, o valor é ignorado e o banco gera o próximo número.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    // Double (e não double): null quer dizer "não informado", que é diferente de zero
    private Double preco;

    // Dado interno da loja: entra no POST, mas nunca sai na resposta
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Double custo;

    // Sai na resposta, mas o cliente não consegue definir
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
        if (preco == null) {
            return null;
        }
        return preco * 0.9;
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
