# 1.4 — Controller `ProductController`

> Formato: respostas curtas de entrevista.

**Qual o papel do controller?**
Porta de entrada HTTP: recebe a requisição, delega ao service e devolve a resposta. Não tem regra de negócio e só conversa com o service, nunca com o repository.

**`@RestController` x `@Controller`?**
`@RestController` = `@Controller` + `@ResponseBody`. Com `@Controller`, o retorno é interpretado como nome de uma view (template HTML renderizado no servidor). Com `@ResponseBody`, o retorno é convertido em JSON (Jackson) e escrito no corpo da resposta. APIs usam `@RestController`.

**Qual a diferença entre `PUT` e `PATCH`?**
`PUT` substitui o recurso inteiro: o cliente envia todos os campos. `PATCH` altera só uma parte (um ou vários campos). Risco: um `PUT` incompleto apaga os campos omitidos (campos opcionais como `description` somem em silêncio; obrigatórios são barrados pela validação).

**`@PathVariable`, `@RequestParam` e `@RequestBody`?**
- `@PathVariable`: valor dentro do caminho, identifica **qual** recurso. `GET /products/5`
- `@RequestParam`: query string (pares `chave=valor` depois do `?`, separados por `&`), para buscar, filtrar, paginar. `GET /products?name=ps5&page=0`
- `@RequestBody`: JSON do corpo, para enviar os dados de criação ou alteração. `POST /products` + `{ "name": ... }`

Regra prática: se tirar o valor muda **qual** recurso, é caminho; se só muda o recorte da lista, é query string.

**No `PUT /products/1` com `"id": 2` no corpo, qual id vale?**
O da URL. O `update` busca pelo id do caminho e não copia o id do corpo.

**O que é mass assignment?**
O cliente consegue atribuir campos que não deveria controlar. Aconteceu aqui: `POST /products` com `"id": 1` sobrescreveu o produto 1. O Jackson preencheu o campo privado `id` (deduzido do `getId()`, mesmo sem `setId`) e o `save`, vendo um id, fez `merge`/`UPDATE`. Exemplo clássico: mandar `"role": "ADMIN"` num cadastro.

**Como foi corrigido?**
Defesa no service: o `create` lança `IllegalArgumentException` se o produto vier com id. A correção na causa vem na etapa 1.6: o `ProductRequest` não tem campo `id`. As duas juntas são defesa em profundidade.

**Por que `GET /products/99` retorna 500 e não 404?**
A `NoSuchElementException` do service ainda não é traduzida para HTTP. Isso é a etapa 1.8 (`@RestControllerAdvice`).

## Erros que cometi
- `@PathVariable Long Id` com a URL `{id}`: o nome precisa bater (case-sensitive). Erro: `Required URI template variable 'Id' ... is not present`.
- Faltou `@RequestBody` no `PUT`: sem ele, o Spring tenta montar o objeto pela query string e o `Product` chega com campos `null`.
- Confundi `@RequestParam` com `@RequestBody`.
- Defesa no `create` com `existsById(product.getId())`: id `null` quebrou (`The given id must not be null`), a lógica estava invertida e a pergunta era errada. O certo é olhar o próprio objeto: `product.getId() != null`.
