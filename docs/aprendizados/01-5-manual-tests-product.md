# 1.5 — Testes manuais dos endpoints de produtos

> Formato: respostas curtas de entrevista.

**Por que testar de forma sistemática, e não "solta"?**
Para cobrir não só o caminho feliz, mas os casos de erro e de borda, registrar o esperado x obtido e ter testes repetíveis. Foi feito com a coleção `docs/api/products.postman_collection.json` (28 requisições, cada uma com teste de status).

**O que é idempotência?**
Uma operação é idempotente quando executá-la várias vezes tem o mesmo **efeito no servidor** que executá-la uma vez. Vale o efeito, não a resposta.

**Quais métodos HTTP são idempotentes?**
`GET`, `PUT` e `DELETE` são. `POST` não é. `PATCH` não é garantido: depende de a operação definir um valor absoluto ("preço passa a ser 3500", idempotente) ou uma variação ("some 10 ao estoque", não idempotente).

**O `DELETE` é idempotente se a segunda chamada dá erro?**
Sim. A resposta muda (sucesso e depois "não encontrado"), mas o estado do servidor é o mesmo: o recurso não existe.

**O que é um método seguro (safe)?**
Um método que não altera nada no servidor (`GET`, `HEAD`). Todo método seguro é idempotente; o contrário não vale.

**Por que idempotência importa na prática?**
Retentativas. Num timeout, o cliente não sabe se a requisição chegou. Repetir um método idempotente é seguro; bibliotecas e gateways repetem `GET`/`PUT`/`DELETE` sozinhos, mas nunca `POST`. Um `POST /orders` repetido gera pedido e cobrança em dobro: a solução é uma chave de idempotência (`Idempotency-Key`), tema da etapa 8.4.

**Produtos repetidos com o mesmo nome são um bug?**
Não com o modelo atual. O nome não identifica um produto (num marketplace há vários anúncios iguais). O que identificaria seria um SKU ou código de barras, com restrição de unicidade e 409 Conflict (padrão que aparece no e-mail do cliente, Módulo 2).

**Que padrão apareceu nos status de erro?**
Erros detectados pelo **Spring** já saem como 4xx: JSON malformado e tipo errado (400), rota inexistente (404), método não permitido (405), `Content-Type` errado (415). Erros do **meu código** (exceções do service e Bean Validation) saem como **500**. 500 diz "o servidor falhou" quando quem errou foi o cliente, e dispararia alertas falsos.

**Por que a mensagem da exceção não aparece no corpo do 500?**
Por padrão, o Spring Boot esconde a mensagem das exceções na resposta (segurança); ela aparece só no log.

## Hoje x ideal

| Caso | Hoje | Ideal | Etapa |
|---|---|---|---|
| `POST` válido | 200 | 201 + `Location` | 1.9 |
| `DELETE` existente | 200 | 204 | 1.9 |
| `GET`/`PUT`/`DELETE` id inexistente | 500 | 404 | 1.8 |
| `POST` com id no corpo | 500 | 400 | 1.6 / 1.8 |
| `POST` com dados inválidos (nome, preço, estoque) | 500 | 400 com o campo que falhou | 1.7 |
| JSON malformado, `price: "abc"`, `/products/abc` | 400 | 400 | – |
| `/produtos` | 404 | 404 | – |
| `DELETE /products` | 405 | 405 | – |
| `Content-Type: text/plain` | 415 | 415 | – |

## Observações
- Estoque negativo é barrado pela validação Java (`@PositiveOrZero`) **antes** de chegar ao `CHECK` do banco.
- Nunca commitar tokens, senhas ou environments do Postman com segredos.
