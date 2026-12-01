# 1.3 — Service `ProductService`

> Formato: respostas curtas de entrevista.

**Para que serve a camada de service?**
É onde fica a regra de negócio e a orquestração dos repositories. Controller, job e consumidor de fila são só portas de entrada que chamam o mesmo service.

**Se amanhã a mesma regra precisar rodar num consumidor de fila, onde ela deveria estar?**
No service. Se estivesse no controller, a fila teria que duplicá-la. Controller e consumidor são adaptadores de entrada diferentes para o mesmo núcleo (ideia da Arquitetura Hexagonal / Ports and Adapters).

**O que o `@Service` faz?**
É um `@Component` especializado: registra a classe como bean. O efeito técnico é o mesmo; o nome comunica que ali mora regra de negócio. Sem ele, ninguém consegue injetar o service (`No qualifying bean of type ...`).

**Como as dependências chegam ao service?**
Por injeção via construtor: campo `final`, o Spring entrega o proxy do repository. Com um único construtor, `@Autowired` é dispensável. Facilita testes com mocks.

**`findById` ou `getReferenceById` para buscar um produto?**
`findById`. O `getReferenceById` não vai ao banco: devolve um proxy "oco" sem verificar se o registro existe, e o erro (`EntityNotFoundException` / `LazyInitializationException`) só aparece depois, longe da causa. Ele serve para referenciar uma entidade por id sem carregá-la (ex.: associar pedido a cliente).

**O que o service faz quando o produto não existe?**
Lança uma exceção com mensagem e id (`orElseThrow(() -> new ...)`). Não retorna `null` (quem chama esquece de verificar) nem `String` (apresentação é papel da camada HTTP). A tradução para 404 fica para a etapa 1.8. Todas as situações de "não encontrado" usam a mesma exceção.

**Por que o `orElseThrow` recebe uma lambda e não a mensagem?**
Ele recebe um `Supplier`, uma receita para criar a exceção, que só é executada se o `Optional` estiver vazio.

**Como funciona o update?**
Busca o produto existente pelo id (se não existir, a exceção interrompe o método), copia os novos valores campo a campo pelos setters (nunca o id) e salva. Como o objeto tem id, o `save` faz `UPDATE`.

**Por que não fazer `save(data)` direto no update?**
Porque o `data` tem id `null`: o `save` faria `INSERT` e criaria um produto novo, deixando o antigo intacto. Sem erro, só dado duplicado.

**Por que usar o retorno do `save` em vez do objeto passado?**
Para produto novo, o `persist` preenche o id no próprio objeto; para existente, o `merge` devolve outra instância (a gerenciada). O contrato garante que o retorno é o objeto atualizado, então sempre usar o retorno.

**O que acontece com `deleteById` de um id inexistente?**
O Spring Data ignora em silêncio. Por isso o `delete` verifica com `existsById` antes e lança exceção (decisão: excluir o inexistente é erro).

**O que é uma guard clause?**
Tratar a condição de erro primeiro e sair (`if (...) throw`), deixando o caminho feliz no fim, sem `else` e sem aninhamento.

**Por que o update faz dois `select` sem transação?**
O produto retornado pelo `findById` fica detached quando o método termina; o `save` faz `merge`, que busca de novo antes do `UPDATE`. Com `@Transactional` (etapa 3.4) isso some (dirty checking).

**O `ProductDataLoader` existe no mundo real?**
Como teste do service, não: isso é papel de testes automatizados (Módulo 4). Como seeder de dados de desenvolvimento, sim, mas restrito ao perfil `dev`. Dados iniciais obrigatórios vão em migrations (Flyway).

## Erros que cometi
- `getReferenceById` para buscar: não verifica existência.
- Faltou o `@Service`: a classe não era bean.
- Copiei código de outro projeto com uma lista em memória (`List<Product>`), que ignorava o banco, retornava `String` e usava `ResponseStatusException` (HTTP dentro do service). Além de não compilar (`unreachable statement` depois do `return`).
- Variável booleana com nome de objeto (`productToDelete`).
- Duas exceções diferentes para o mesmo "não encontrado".
- `orElseThrow("mensagem")`: o método espera um `Supplier`, não uma `String`.
