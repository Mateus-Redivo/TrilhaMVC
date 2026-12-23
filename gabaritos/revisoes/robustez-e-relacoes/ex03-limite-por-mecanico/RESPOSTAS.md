# Respostas — Revisão 3 de robustez e relações

## Onde a regra do limite aparece

Em dois métodos do `OrdemController`: `abrir` e `transferir`. Os dois chamam `conferirLimite`, então o número está escrito uma vez, mas **lembrar de chamar** continua por conta de quem escreve cada rota. Uma terceira rota que abra ou mova ordens e esqueça a chamada fura a regra sem nenhum erro de compilação.

## Por que não é Bean Validation

A Bean Validation olha um objeto que chegou. O limite depende do que já está no banco (quantas ordens abertas aquele mecânico tem), e isso só se descobre consultando o Repository.

## Por que não é a entidade

A `Ordem` só conhece a si mesma e o seu mecânico. Ela não tem como contar as outras ordens.

## O que continua faltando

A regra está presa a uma classe que fala HTTP. Uma camada entre o Controller e o Repository (um Service) seria o lugar dela: o Controller ficaria com receber e responder, e qualquer rota que abrisse ordens passaria pelo mesmo caminho.
