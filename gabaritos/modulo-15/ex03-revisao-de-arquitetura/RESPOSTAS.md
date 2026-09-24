# Respostas — Exercício 03 do módulo 15

## Partes 1 e 2

Os comportamentos marcados com "(testado)" foram conferidos com o código do colega rodando sobre o exemplo do módulo, com dois equipamentos no `data.sql`.

| # | Onde | O que está errado | O que acontece | Módulo | Tipo |
| --- | --- | --- | --- | --- | --- |
| 1 | `Equipamento.id` | Sem `READ_ONLY` | Um `POST` com `"id": 1` no corpo **sobrescreve** o equipamento 1, apagando a senha e o setor dele (testado) | 07, 08 | A, B |
| 2 | `Equipamento.senhaAdministrador` | Sem `WRITE_ONLY` | A senha de administrador de cada máquina sai em toda listagem (testado: `"senhaAdministrador":"admin123"`) | 07 | B |
| 3 | `Equipamento.descricao` e `numeroPatrimonio` | Nenhuma validação | `{ "descricao": "" }` é gravado com sucesso (testado) | 11 | A |
| 4 | `Equipamento.setor` | Sem `@NotNull` e sem `@JoinColumn(nullable = false)` | Equipamento sem setor é aceito; depois, o `listarPorSetor` quebra nele (item 10) | 11, 13 | A |
| 5 | `Equipamento.status` | `String` em vez de `enum` | Qualquer texto cabe; o Controller precisa conferir à mão, e a conferência quebra com status ausente (item 12) | 15 | A, C |
| 6 | `Setor.equipamentos` | Lista espelho sem `@JsonIgnore` | JSON infinito: Equipamento → setor → equipamentos → setor... (testado). E o JSON de `/setores` e de `/chamados` (que mostra o setor) mudou para todo mundo | 13 | A, C |
| 7 | `EquipamentoController.cache` | O Controller guarda dados numa lista estática | A lista não acompanha o banco: depois de um POST com `"id": 1`, o `GET /getEquipamentos` mostra o equipamento 1 duas vezes, uma delas com os dados antigos (testado). Remoções e alterações nunca aparecem | 01, 02, 04 | A, C |
| 8 | Classe inteira | Sem `@RequestMapping("/equipamentos")` | O prefixo é repetido em cada rota, e duas rotas escaparam do padrão (item 9) | 05 | C |
| 9 | `listar` e `remover` | Verbo no caminho: `/getEquipamentos`, `/equipamentos/deletar/{id}` | Rotas fora da convenção REST; o verbo HTTP já diz a ação | 05 | C |
| 10 | `buscar` | `.get()` sem conferir, dentro de um `try/catch` que devolve `null` | Id inexistente responde `200` com corpo vazio, em vez de `404` (testado) | 08, 12 | A |
| 11 | `listarPorSetor` | Busca **todos** os equipamentos e filtra em Java | Carrega a tabela inteira a cada chamada; e um equipamento sem setor (item 4) faz `e.getSetor().getId()` lançar exceção, virando `500` | 10 | A, C |
| 12 | `cadastrar` | Sem `@Valid`; devolve `200` em vez de `201` + `Location`; o setor do corpo não é buscado no banco | Dados inválidos entram (item 3); o cliente não recebe o endereço do recurso criado; setor inexistente só é recusado pelo banco, como `500` (testado) | 06, 11, 13 | A |
| 13 | `alterarStatus` | `Map` em vez de uma classe com `@Valid`; comparação de texto à mão | Corpo sem `status` gera `NullPointerException` e `500` (testado); status inválido responde texto solto, fora do formato único (testado) | 11, 12, 15 | A, C |
| 14 | `alterarStatus` | Regra de negócio respondida com `500` | "Equipamento descartado não muda de status" é um conflito com o estado atual: `409`, não `500` (testado: `500` com texto) | 06, 12 | A |
| 15 | `remover` | Não confere se o id existe; devolve texto com `200` | `DELETE` de um id inexistente responde `200` "Equipamento removido" (testado); o certo é `404`, e `204` sem corpo quando remove | 06, 09 | A |

Quinze itens; acertar doze é o critério. Agrupar dois deles numa linha só (por exemplo, 12 e 3) também vale.

## Parte 3

Esta versão foi compilada e testada sobre o exemplo do módulo.

**`model/StatusEquipamento.java`**

```java
public enum StatusEquipamento {
    ATIVO,
    EM_MANUTENCAO,
    DESCARTADO
}
```

**`model/Equipamento.java`** (só os atributos; getters e setters como antes, com o tipo novo do `status`)

```java
@Entity
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)             // item 1
    private Long id;

    @NotBlank(message = "a descricao e obrigatoria")                  // item 3
    @Size(max = 120, message = "a descricao deve ter no maximo 120 caracteres")
    @Column(nullable = false, length = 120)
    private String descricao;

    @NotBlank(message = "o numero de patrimonio e obrigatorio")       // item 3
    @Size(max = 20, message = "o numero de patrimonio deve ter no maximo 20 caracteres")
    @Column(nullable = false, unique = true, length = 20)
    private String numeroPatrimonio;

    @Enumerated(EnumType.STRING)                                      // item 5
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)             // nasce ATIVO; muda só pelo PATCH
    private StatusEquipamento status = StatusEquipamento.ATIVO;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)            // item 2
    private String senhaAdministrador;

    @NotNull(message = "o setor e obrigatorio")                       // item 4
    @ManyToOne
    @JoinColumn(name = "setor_id", nullable = false)
    private Setor setor;
}
```

**`model/Setor.java`** (item 6): apague a lista `equipamentos` e o getter dela. Os equipamentos de um setor saem por `GET /equipamentos?setorId=`. Se a lista for mesmo necessária, ela precisa de `@JsonIgnore`, como a de `chamados`.

**`repository/EquipamentoRepository.java`** (item 11)

```java
public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    List<Equipamento> findBySetorId(Long setorId);
}
```

**`controller/AlteracaoDeStatusDoEquipamento.java`** (item 13), no mesmo padrão do `AlteracaoDeStatus` dos chamados

```java
public class AlteracaoDeStatusDoEquipamento {

    @NotNull(message = "o status e obrigatorio")
    private StatusEquipamento status;

    public StatusEquipamento getStatus() { return status; }
    public void setStatus(StatusEquipamento status) { this.status = status; }
}
```

**`controller/EquipamentoController.java`**

```java
@RestController
@RequestMapping("/equipamentos")                                           // itens 8 e 9
public class EquipamentoController {

    private final EquipamentoRepository repository;                        // item 7: sem cache
    private final SetorRepository setorRepository;

    public EquipamentoController(EquipamentoRepository repository, SetorRepository setorRepository) {
        this.repository = repository;
        this.setorRepository = setorRepository;
    }

    // GET /equipamentos ou GET /equipamentos?setorId=1                    // item 11
    @GetMapping
    public List<Equipamento> listar(@RequestParam(required = false) Long setorId) {
        if (setorId == null) {
            return repository.findAll();
        }
        return repository.findBySetorId(setorId);
    }

    @GetMapping("/{id}")                                                   // item 10
    public Equipamento buscar(@PathVariable Long id) {
        return equipamentoExistente(id);
    }

    @PostMapping                                                           // item 12
    public ResponseEntity<Equipamento> cadastrar(@Valid @RequestBody Equipamento equipamento) {
        Long setorId = equipamento.getSetor().getId();
        if (setorId == null) {
            throw new RecursoNaoEncontradoException("setor", setorId);
        }
        Setor setor = setorRepository.findById(setorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("setor", setorId));
        equipamento.setSetor(setor);
        Equipamento salvo = repository.save(equipamento);
        return ResponseEntity.created(URI.create("/equipamentos/" + salvo.getId())).body(salvo);
    }

    @PatchMapping("/{id}/status")                                          // itens 13 e 14
    public Equipamento alterarStatus(@PathVariable Long id,
                                     @Valid @RequestBody AlteracaoDeStatusDoEquipamento pedido) {
        Equipamento equipamento = equipamentoExistente(id);
        if (equipamento.getStatus() == StatusEquipamento.DESCARTADO) {
            throw new RegraDeNegocioException("equipamento descartado nao pode mudar de status");
        }
        equipamento.setStatus(pedido.getStatus());
        return repository.save(equipamento);
    }

    @DeleteMapping("/{id}")                                                // itens 9 e 15
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Equipamento equipamento = equipamentoExistente(id);
        repository.delete(equipamento);
        return ResponseEntity.noContent().build();
    }

    private Equipamento equipamentoExistente(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("equipamento", id));
    }
}
```

Com essa versão, testada: `POST` com `"id": 1` cria o equipamento 3 e deixa o 1 intacto; a listagem não mostra a senha; `GET /setores/1` volta a `{"id":1,"nome":"Secretaria"}`; status inválido responde `400` "corpo da requisicao invalido"; status ausente responde `400` com `"campos":{"status":"o status e obrigatorio"}`; equipamento descartado responde `409`; `DELETE` de id inexistente responde `404`.

A rota por setor também poderia ser `GET /setores/{id}/equipamentos`, no `SetorController`, como a de chamados. As duas são aceitáveis; a do gabarito evita mexer num Controller que já existia.

## Perguntas

**a)** A senha de administrador saindo no JSON (item 2), ou o POST que sobrescreve outro equipamento (item 1). Os dois são de segurança: o primeiro entrega a senha de todas as máquinas a qualquer um que faça um GET; o segundo deixa qualquer cliente apagar dados de um registro alheio só mandando um id. Os demais geram respostas erradas, mas não expõem nem destroem dados.

**b)** Com `StatusEquipamento` no lugar de `String`: a comparação `novo.equals("ATIVO")` nem existiria (o Jackson recusa um valor fora da lista antes do Controller, item 13); um erro de digitação como `"DESCARTDO"` no código não compilaria; e o `setStatus("ATIVO")` do cadastro viraria `StatusEquipamento.ATIVO`, conferido pelo compilador.

**c)** Um `requisicoes.http` com os casos de erro teria revelado os itens de comportamento: o `200` vazio do `buscar` (10), o `200` do DELETE inexistente (15), o `500` do descartado (14) e do status ausente (13), o JSON infinito (6), a senha no JSON (2) e a sobrescrita pelo id (1), se alguém pensasse em testar esse caso. Só a leitura do código revela os de arquitetura: o cache estático (7) até parece funcionar num teste curto, o filtro em Java (11) responde certo com poucos dados, e as rotas fora do padrão (8, 9) funcionam.

**d)** Um exemplo: "Obrigado pelo código, as rotas respondem mesmo. O problema é o que acontece nos casos que o teste não cobriu: um `GET /equipamentos/99` responde `200` vazio em vez de `404`, e o cliente não tem como saber que o equipamento não existe. Mais grave, a listagem mostra a senha de administrador de todas as máquinas para qualquer pessoa. Deixei na revisão a lista completa, com o módulo da trilha que trata cada ponto; posso revisar com você a versão corrigida."
