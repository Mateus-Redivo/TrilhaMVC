# Exercício 03 — Revisão de arquitetura (desafio)

| Nível | Tempo estimado | Conceitos |
| --- | --- | --- |
| 3 de 3 | 2h | revisão de código, todos os módulos da trilha, correção sem mudar o comportamento esperado |

## Objetivo

Um colega acrescentou o controle de **equipamentos** (impressoras, computadores) à central de chamados, e a equipe pediu que você revise o código antes de ele entrar no sistema. O código compila e "funciona": as rotas respondem. Mas ele esbarra em quase tudo o que a trilha ensinou. Seu trabalho é o de um revisor: encontrar cada problema, dizer por que é um problema e propor a correção.

## O código do colega

O colega criou duas classes e mudou uma que já existia.

**`model/Equipamento.java`**

```java
@Entity
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;

    private String numeroPatrimonio;

    // "ATIVO", "EM_MANUTENCAO" ou "DESCARTADO"
    private String status;

    // senha do usuário administrador da máquina, para a equipe de TI
    private String senhaAdministrador;

    @ManyToOne
    private Setor setor;

    public Equipamento() {
    }

    // getters e setters de todos os atributos
}
```

**`model/Setor.java`**: o colega acrescentou uma lista, para "ver os equipamentos do setor":

```java
    @OneToMany(mappedBy = "setor")
    private List<Equipamento> equipamentos = new ArrayList<>();

    public List<Equipamento> getEquipamentos() { return equipamentos; }
```

**`controller/EquipamentoController.java`**

```java
@RestController
public class EquipamentoController {

    private static List<Equipamento> cache = new ArrayList<>();

    private final EquipamentoRepository repository;

    public EquipamentoController(EquipamentoRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/getEquipamentos")
    public List<Equipamento> listar() {
        if (cache.isEmpty()) {
            cache.addAll(repository.findAll());
        }
        return cache;
    }

    @GetMapping("/equipamentos/{id}")
    public Equipamento buscar(@PathVariable Long id) {
        try {
            return repository.findById(id).get();
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping("/equipamentos/setor/{setorId}")
    public List<Equipamento> listarPorSetor(@PathVariable Long setorId) {
        List<Equipamento> resultado = new ArrayList<>();
        for (Equipamento e : repository.findAll()) {
            if (e.getSetor().getId().equals(setorId)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    @PostMapping("/equipamentos")
    public Equipamento cadastrar(@RequestBody Equipamento equipamento) {
        equipamento.setStatus("ATIVO");
        Equipamento salvo = repository.save(equipamento);
        cache.add(salvo);
        return salvo;
    }

    @PatchMapping("/equipamentos/{id}/status")
    public ResponseEntity<?> alterarStatus(@PathVariable Long id, @RequestBody Map<String, String> corpo) {
        Equipamento equipamento = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("equipamento", id));
        String novo = corpo.get("status");
        if (!novo.equals("ATIVO") && !novo.equals("EM_MANUTENCAO") && !novo.equals("DESCARTADO")) {
            return ResponseEntity.badRequest().body("status invalido");
        }
        if (equipamento.getStatus().equals("DESCARTADO")) {
            return ResponseEntity.status(500).body("equipamento descartado nao pode mudar de status");
        }
        equipamento.setStatus(novo);
        return ResponseEntity.ok(repository.save(equipamento));
    }

    @DeleteMapping("/equipamentos/deletar/{id}")
    public String remover(@PathVariable Long id) {
        repository.deleteById(id);
        return "Equipamento removido";
    }
}
```

O `EquipamentoRepository` é uma interface vazia que estende `JpaRepository<Equipamento, Long>`.

## Parte 1: encontre os problemas

Liste cada problema que você encontrar. Há pelo menos **doze**, alguns óbvios, outros que só aparecem quando a API roda.

| # | Onde (classe e método ou atributo) | O que está errado | O que acontece por causa disso | Módulo |
| --- | --- | --- | --- | --- |
| | | | | |

Para achar os que só aparecem rodando, você pode colar o código numa **cópia** do exemplo do módulo, acrescentar dois equipamentos ao `data.sql` e testar. Algumas ideias do que mandar: um `GET /setores/1`, um `POST /equipamentos` com `"id": 1` no corpo, um PATCH de status sem o campo `status`, um DELETE de um id que não existe.

## Parte 2: classifique

Para cada problema da Parte 1, marque o tipo:

- **A. Comportamento**: o cliente recebe uma resposta errada (status errado, dado errado, erro `500`).
- **B. Segurança**: um dado que não devia sair sai, ou um dado que não devia entrar entra.
- **C. Arquitetura**: funciona, mas está no lugar errado ou do jeito errado, e vai dar problema quando o sistema crescer.

Um mesmo problema pode ter mais de um tipo.

## Parte 3: corrija

Reescreva o `Equipamento`, o `EquipamentoController` e o trecho do `Setor`, e crie o que mais for necessário (um `enum`, um query method, uma classe para o corpo do PATCH). A versão corrigida deve:

- Usar só o que a trilha ensinou, no mesmo estilo do resto da central de chamados.
- Ter estas rotas: `GET /equipamentos` (com um filtro opcional `?setorId=`), `GET /equipamentos/{id}`, `POST /equipamentos`, `PATCH /equipamentos/{id}/status` e `DELETE /equipamentos/{id}`.
- Responder com os status certos, e todo erro no formato do `GlobalExceptionHandler`.
- Não mudar o JSON de nenhuma rota que já existia antes do código do colega.

## Perguntas

**a)** Qual dos problemas você corrigiria primeiro se só pudesse corrigir um hoje? Por quê?

**b)** Quais problemas o compilador teria impedido se o `status` fosse um `enum` desde o começo?

**c)** Quais problemas um `requisicoes.http` bem feito teria revelado antes da revisão, e quais só uma leitura do código revela?

**d)** O colega responde à sua revisão: "mas está tudo funcionando, testei no Postman". Escreva uma resposta de três a cinco frases, educada e concreta, usando dois problemas da sua lista como exemplo.

## Critérios de aceitação

- [ ] Pelo menos doze problemas na Parte 1, cada um com o módulo relacionado
- [ ] Todos os problemas classificados na Parte 2
- [ ] A versão corrigida da Parte 3 elimina todos os problemas listados, sem usar nada que a trilha não ensinou
- [ ] `GET /setores/1` e `GET /chamados/1` devolvem o mesmo JSON que devolviam antes do código do colega
- [ ] (a) a (d) respondidas

## Dica

Revise em três passadas, uma por parte do MVC. Primeiro a entidade (o que entra, o que sai, o que é validado). Depois o Controller (rotas, status, onde estão os dados, como os erros saem). Por último, o que o código do colega mudou no que já existia.
