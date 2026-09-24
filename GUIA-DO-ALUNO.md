# Guia do Aluno

Este guia resolve a parte chata antes da parte divertida: deixar seu computador pronto para rodar uma API Spring Boot, e ensinar o fluxo de trabalho que usaremos em todos os módulos.

## 1. Instalando o que é necessário

### JDK (Java Development Kit)

Recomendamos o **JDK 25** (a versão LTS mais recente), a mesma versão usada nos exemplos.

1. Baixe o [Eclipse Temurin 25](https://adoptium.net/) (gratuito).
2. Instale aceitando as opções padrão (no Windows, marque a opção que configura o `JAVA_HOME`).
3. Abra um terminal novo e confira:

```bash
java -version
javac -version
```

As duas precisam responder com `25` (ou mais).

### Maven

O Maven baixa as bibliotecas do projeto (o Spring, por exemplo) e compila tudo de uma vez. Confira se ele já está instalado:

```bash
mvn -version
```

Se não estiver, baixe em [maven.apache.org](https://maven.apache.org/download.cgi), descompacte e adicione a pasta `bin` ao `PATH`. Na dúvida, peça ajuda em aula: é a etapa que mais dá trabalho, e só precisa ser feita uma vez.

### Editor: VS Code

Instale o [VS Code](https://code.visualstudio.com/) e as extensões:

- **Extension Pack for Java** (Microsoft)
- **Spring Boot Extension Pack** (VMware)
- **REST Client** (Huachao Mao): para rodar os arquivos `requisicoes.http`

Postman ou Insomnia também servem para testar a API. O REST Client só tem a vantagem de deixar as requisições salvas junto do código.

## 2. Como rodar os exemplos

Todo `exemplo/` é um projeto Spring Boot completo. Dentro da pasta do exemplo:

```bash
cd modulo-01-por-que-arquitetura/exemplo/versao-mvc
mvn spring-boot:run
```

A primeira execução demora: o Maven está baixando o Spring. Quando aparecer no terminal uma linha com `Started ... in X seconds`, a API está no ar em `http://localhost:8080`.

Para parar, `Ctrl + C` no terminal.

## 3. Como testar a API

Uma API não tem tela. Para conversar com ela você manda **requisições HTTP** e lê as **respostas**.

Abra o `requisicoes.http` do exemplo no VS Code. Acima de cada requisição aparece um link **Send Request**: clique e a resposta abre ao lado, com o status e o JSON.

```http
### Lista todos os produtos
GET http://localhost:8080/produtos

### Cadastra um produto
POST http://localhost:8080/produtos
Content-Type: application/json

{
  "nome": "Teclado",
  "preco": 150.0
}
```

A linha `###` separa uma requisição da outra. Uma linha em branco separa os cabeçalhos do corpo, e ela é obrigatória.

## 4. Como escrever o código: a convenção do repositório

| Onde | Acento | Por quê |
| --- | --- | --- |
| Comentários e Javadoc | **Com acento**, português correto | O comentário existe para ser lido por gente |
| Nomes de classes, métodos, variáveis e rotas | Sem acento | `buscarPorNome`, `/produtos`, nunca `/produtos-disponíveis` |
| Mensagens devolvidas pela API (erros no JSON) | Sem acento | O JSON pode ser lido por qualquer cliente, em qualquer sistema; sem acento, nada embaralha |

Pacotes seguem sempre o mesmo padrão:

```text
com.trilhamvc.<projeto>.model
com.trilhamvc.<projeto>.repository
com.trilhamvc.<projeto>.controller
com.trilhamvc.<projeto>.exception
```

## 5. Como fazer os exercícios

1. Leia o enunciado em `modulo-XX/exercicios/`.
2. Gere um projeto novo no [Spring Initializr](https://start.spring.io/) com as dependências que o enunciado pedir, **fora** das pastas de exemplo (sugestão: `minhas-solucoes/modulo-XX/exNN/` na raiz do repositório, essa pasta é sua).
3. Siga a estrutura de pacotes pedida no enunciado.
4. Escreva um `requisicoes.http` com as requisições do "Roteiro de teste" do enunciado e compare as respostas.
5. Passe pelos "Critérios de aceitação", um por um.
6. Só depois disso, se quiser, compare com o [gabarito](gabaritos/).

## 6. Fluxo de estudo recomendado

O diagrama resume o ciclo de estudo de cada módulo, do README ao checklist.

```mermaid
flowchart LR
    A["Ler o README do módulo"] --> B["Rodar o exemplo"]
    B --> C["Fazer as requisições"]
    C --> D["Mexer no exemplo e quebrar coisas"]
    D --> E["Fazer os exercícios"]
    E --> F["Checklist de auto-avaliação"]
    F -->|"Tudo ok"| G["Próximo módulo"]
    F -->|"Travou em algo"| A
```

O passo D é sério: tire uma anotação, troque um verbo HTTP, mande um JSON faltando campo, e veja o que a API responde. Ler a resposta de erro com calma é metade do aprendizado.

## 7. Onde pedir ajuda

- Releia a seção "Erros comuns" do módulo: provavelmente seu problema está lá.
- Leia o terminal onde a API está rodando: o erro de verdade quase sempre está lá, não na resposta.
- Consulte o [GLOSSARIO.md](GLOSSARIO.md) quando um termo não fizer sentido. Se forem muitos termos de uma vez, releia a [introdução](modulo-00-introducao/), que explica as ideias principais com analogias.
- Traga a dúvida para a aula: erro de configuração é assunto de aula, não motivo de vergonha.
