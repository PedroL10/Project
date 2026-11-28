# 1.2 — Repository `ProductRepository`

> Formato: respostas curtas de entrevista.

**O que é um repository?**
A camada que isola o acesso a dados. O resto do sistema pede "salve" ou "busque" sem saber como o banco funciona.

**Por que o `ProductRepository` é uma interface e não uma classe?**
Porque eu declaro o contrato (o que quero) e o framework decide como implementar. Isso permite ao Spring Data gerar a implementação sozinho e até criar queries a partir do nome do método (`findByEmail`).

**Se ninguém implementou a interface, como o `saveAll` funciona?**
O `ProductRepository` é só uma interface, assim como toda a hierarquia acima dele. Na inicialização, o Spring Data gera um proxy dinâmico que a implementa, registra esse proxy como bean e delega as chamadas para a `SimpleJpaRepository`, que contém a implementação real usando o `EntityManager`.

**O que é proxy?**
Um objeto que fica no lugar de outro, com a mesma interface. Ele intercepta as chamadas, pode fazer algo antes ou depois e delega para o objeto real. O Spring usa proxies em repositories, `@Transactional`, `@Cacheable` e `@Async`. Ele só intercepta chamadas que vêm de fora da classe.

**O que significam os genéricos de `JpaRepository<Product, Long>`?**
A entidade gerenciada e o tipo da chave primária (o mesmo tipo do `@Id`).

**Precisa de `@Repository` na interface?**
Não. O Spring Data já registra o proxy como bean e faz a tradução de exceções. O `@Repository` só é necessário em classes de acesso a dados escritas na mão (`JdbcTemplate`, `EntityManager`).

**Quais métodos você ganha de graça ao estender `JpaRepository`?**
- Criar e atualizar: `save`, `saveAll`. O `save` faz `INSERT` se o id é `null` e `UPDATE` se já existe; não há método `update`.
- Ler: `findById` (retorna `Optional`), `findAll` (aceita `Sort` e `Pageable`), `existsById` (retorna `boolean`, sem carregar o objeto), `count`.
- Deletar: `deleteById`, `delete`, `deleteAll` (sobrecarga).
- Os métodos vêm da hierarquia `CrudRepository` → `PagingAndSortingRepository` → `JpaRepository`, que adiciona os específicos de JPA (`flush`, `saveAndFlush`).

**Por que o `findById` retorna `Optional` e não a entidade?**
Porque o registro pode não existir. Em vez de retornar `null` (silencioso, gera `NullPointerException` longe da causa), a assinatura obriga quem chama a tratar a ausência, por exemplo com `orElseThrow` (que vira 404 na etapa 1.8). Evitar `get()` sem verificar.

**Qual a diferença entre chamar `save` várias vezes e chamar `saveAll`?**
Fora de uma transação, cada `save` abre e confirma a sua própria transação: se o terceiro falhar, os dois primeiros ficam gravados. O `saveAll` é `@Transactional`: tudo ou nada.

**Por que o `findAll()` sem paginação é perigoso?**
Ele carrega a tabela inteira na memória. Com milhares de registros, a aplicação pode cair por falta de memória. A solução é paginação (etapa 1.10).

**Como executar código quando a aplicação sobe?**
Com um bean que implementa `CommandLineRunner`: o método `run` é executado logo depois que o contexto termina de subir. Usei para inserir dados de teste. Isso não deve ir para produção (restringir ao perfil `dev` ou remover).

**`System.out.println` ou logger?**
Logger (SLF4J): tem nível, horário e origem, e pode ser configurado. `System.out` só é aceitável em código temporário.

## Erros que cometi
- Achei que a implementação estava numa "classe mãe". Não existe classe na hierarquia: são todas interfaces, e a implementação vem do proxy + `SimpleJpaRepository`.
- Citei `equals` como método do repository. Ele vem de `Object`.
- `toString()` com `return super.toString()` é o mesmo que não sobrescrever (imprime `Product@hash`).
- Deixar código comentado: o git já guarda o histórico.
