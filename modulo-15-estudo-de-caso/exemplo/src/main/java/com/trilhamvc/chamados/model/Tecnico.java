package com.trilhamvc.chamados.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

// MODEL: a pessoa da equipe de TI que atende os chamados.
// Repare que Tecnico NÃO tem uma lista de chamados. O relacionamento existe só
// do lado do Chamado (@ManyToOne), e a rota /tecnicos/{id}/chamados usa um
// query method. Compare com Setor, que tem a lista espelho: os dois jeitos funcionam.
@Entity
public class Tecnico {

    // READ_ONLY (módulo 07): o id sai na resposta, mas um "id" mandado no POST é ignorado
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long id;

    @NotBlank(message = "o nome e obrigatorio")
    @Size(max = 100, message = "o nome deve ter no maximo 100 caracteres")
    @Column(nullable = false, length = 100)
    private String nome;

    // unique = true: o banco também recusa e-mail repetido. O Controller confere antes
    // (existsByEmailIgnoreCase) para responder 409 com uma mensagem clara.
    @NotBlank(message = "o email e obrigatorio")
    @Email(message = "o email deve ser valido")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    // WRITE_ONLY (módulo 07): a senha entra no POST, mas nunca sai em resposta nenhuma,
    // nem aqui nem dentro do JSON de um chamado.
    @NotBlank(message = "a senha e obrigatoria")
    @Size(min = 6, message = "a senha deve ter pelo menos 6 caracteres")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String senha;

    // Todo técnico novo começa ativo. Técnico inativo não recebe chamados.
    // O data.sql informa a coluna, porque o INSERT não passa por este inicializador.
    private boolean ativo = true;

    public Tecnico() {
        // Construtor vazio: exigido pelo JPA e usado pelo Jackson
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
