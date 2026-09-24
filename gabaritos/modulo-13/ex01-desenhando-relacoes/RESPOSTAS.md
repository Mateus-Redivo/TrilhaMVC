# Respostas — Exercício 01 do módulo 13

## Parte 1

| # | Cardinalidade | Chave estrangeira | `@ManyToOne` em | `@OneToMany(mappedBy)` em | Ao apagar o pai |
| --- | --- | --- | --- | --- | --- |
| 1 | 1:N (turma → alunos) | `aluno.turma_id` | `Aluno` (`private Turma turma`) | `Turma` (`mappedBy = "turma"`) | Recusar (409): apagar uma turma não pode sumir com os alunos; eles mudam de turma antes |
| 2 | 1:N (pedido → itens) | `item_pedido.pedido_id` | `ItemPedido` (`private Pedido pedido`) | `Pedido` (`mappedBy = "pedido"`) | Apagar os itens junto: um item não existe sem o seu pedido |
| 3 | 1:N (tutor → animais) | `animal.tutor_id` | `Animal` (`private Tutor tutor`) | `Tutor` (`mappedBy = "tutor"`) | Recusar (409): o histórico do animal é valioso. Desligar só faria sentido se "animal sem tutor" fosse permitido, e a frase diz que todo animal tem um |
| 4 | N:N (alunos ↔ disciplinas) | Nenhuma das duas: precisa de uma terceira tabela (veja a) | Na terceira classe, duas vezes | `Aluno` e `Disciplina`, se quiser navegar | Recusar enquanto houver matrículas |

A pergunta que decide o lado dono é sempre a mesma: em qual tabela a coluna cabe com **um valor só** por linha? Um aluno tem uma turma (cabe); uma turma tem muitos alunos (não cabe).

## Parte 2

**a)** Com `aluno.disciplina_id`, cada aluno só poderia cursar uma disciplina. Com `disciplina.aluno_id`, cada disciplina só teria um aluno. Uma coluna guarda um valor só, e dos dois lados há "muitos". A solução é uma tabela de ligação, por exemplo `matricula (id, aluno_id, disciplina_id)`, que transforma o N:N em dois 1:N: um aluno tem muitas matrículas, uma disciplina tem muitas matrículas. Como bônus, a matrícula ganha lugar para os seus próprios dados (semestre, nota final).

**b)**

```java
// Em Aluno (lado dono: a coluna turma_id fica na tabela aluno)
@ManyToOne
@JoinColumn(name = "turma_id")
private Turma turma;

// Em Turma (o espelho, opcional)
@OneToMany(mappedBy = "turma")
@JsonIgnore
private List<Aluno> alunos = new ArrayList<>();
```

O `@JsonIgnore` não era obrigatório na resposta, mas sem ele (ou outra forma de corte) o JSON fica infinito.

**c)** `GET /tutores/7/animais` responde `200 []`: o tutor existe e não tem animais, e lista vazia não é erro. `GET /tutores/99/animais` responde `404`, porque o pai não existe. Para isso a rota precisa checar o tutor antes (`existsById`); sem a checagem, ela devolveria `200 []` também, e o cliente seria enganado.

**d)** Aparece uma tabela a mais, `turma_alunos`, com duas colunas de id. Sem o `mappedBy`, o JPA entende o `@OneToMany` como um segundo relacionamento, independente do `@ManyToOne`, e cria uma tabela de ligação para ele. O pior: as duas ligações não conversam, e gravar de um lado não aparece do outro.
