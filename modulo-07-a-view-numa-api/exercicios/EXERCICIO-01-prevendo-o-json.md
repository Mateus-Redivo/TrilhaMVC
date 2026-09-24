# Exercício 01 — Prevendo o JSON (fixação)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 1 de 3 | 30 min | serialização, getters calculados, `@JsonIgnore`, `WRITE_ONLY`, `@JsonProperty`, `@JsonFormat`, ordem alfabética |

## Objetivo

Olhar para uma classe e saber, sem rodar nada, qual JSON ela gera. É a habilidade que evita vazar um dado por descuido: quem sabe prever o JSON percebe o `getSenha()` perigoso antes de ele chegar ao cliente.

## As classes

Considere que cada objeto abaixo é devolvido por um método de `@RestController` e que os valores são os dos atributos. As anotações são as do módulo. `LocalDateTime.of(2026, 11, 20, 19, 30)` cria a data 20/11/2026 às 19:30.

### Classe A

```java
public class Aluno {

    private Long id = 7L;
    private String nome = "Ana";
    private String sobrenome = "Souza";
    private int idade = 17;
    private String senha = "abc123";

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getSobrenome() { return sobrenome; }
    public int getIdade() { return idade; }

    public String getNomeCompleto() {
        return nome + " " + sobrenome;
    }

    public boolean isMaiorDeIdade() {
        return idade >= 18;
    }

    public String calcularApelido() {
        return nome.toUpperCase();
    }
}
```

### Classe B

```java
public class Conta {

    private Long numero = 1234L;
    private String titular = "Bruno Lima";

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String senha = "segredo";

    private Double saldo = 500.0;

    @JsonIgnore
    private Double limite = 1000.0;

    public Long getNumero() { return numero; }
    public String getTitular() { return titular; }
    public String getSenha() { return senha; }
    public Double getSaldo() { return saldo; }
    public Double getLimite() { return limite; }

    @JsonProperty("saldo_disponivel")
    public Double getSaldoDisponivel() {
        return saldo + limite;
    }
}
```

### Classe C

```java
public class Evento {

    private String titulo = "Feira de Ciencias";

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
    private LocalDateTime data = LocalDateTime.of(2026, 11, 20, 19, 30);

    private int vagas = 30;
    private int inscritos = 30;

    public String getTitulo() { return titulo; }
    public LocalDateTime getData() { return data; }

    public int getVagasRestantes() {
        return vagas - inscritos;
    }

    @JsonIgnore
    public boolean isLotado() {
        return getVagasRestantes() == 0;
    }
}
```

## Parte 1 — Escreva o JSON

Para cada classe, escreva o JSON exato que o Spring devolve, com os campos na ordem certa e os valores certos.

## Parte 2 — Perguntas

**a)** Na classe A, a `senha` não aparece. Ela está protegida? O que acontece se um colega criar um `getSenha()` amanhã para usar num relatório?

**b)** Na classe B, o `limite` não aparece, mas o `saldo_disponivel` usa o valor dele. Isso é um problema? Por quê?

**c)** Na classe B, se um cliente fizer um `POST` com `{"numero": 1, "titular": "Carla", "senha": "123456", "limite": 5000}`, quais valores o objeto recebe? Qual deles é ignorado, e com que valor esse atributo fica?

**d)** Na classe C, os atributos `vagas` e `inscritos` não aparecem. Por quê? E o `isLotado()`, apareceria sem o `@JsonIgnore`? Com qual nome?

## Critérios de aceitação

- [ ] Os três JSONs escritos, com campos em ordem alfabética e valores corretos
- [ ] Nenhum campo a mais nem a menos em nenhum deles
- [ ] (a) a (d) respondidas com suas palavras

## Dica

Não leia os atributos primeiro. Leia os métodos públicos que começam com `get` ou `is`: cada um é um candidato a campo. Depois risque os que têm `@JsonIgnore` ou `WRITE_ONLY` e, por último, troque os nomes que têm `@JsonProperty("...")`.
