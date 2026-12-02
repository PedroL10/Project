# ROADMAP — E-commerce do zero à produção

> Roteiro de estudo do projeto. As regras de comportamento da IA ficam no `CLAUDE.md` da raiz.
> Para marcar o que já sabe e fazer anotações, use o `docs/painel-estudos.html` (abra no navegador).

Cada etapa segue o ciclo: **entender → escrever → testar manualmente → revisar → commitar → registrar o aprendizado**.

Cada etapa tem uma **❓ pergunta-chave**: se você consegue respondê-la com as próprias palavras, entendeu a etapa.

---

## Módulo 0 — Preparação

- [x] **0.1** Entender a estrutura gerada pelo Initializr (o que é cada pasta e arquivo)
  - ❓ Para que servem o `pom.xml`, o `mvnw` e as pastas `src/main` e `src/test`?
- [x] **0.2** Configurar banco (H2 em memória para começar; PostgreSQL depois)
  - ❓ Por que começar com H2 e não com PostgreSQL? O que se perde com isso?
- [x] **0.3** Subir a aplicação e acessar o console do H2
  - ❓ O que o Spring Boot configurou sozinho só porque o H2 está no classpath?
- [x] **0.4** Definir a organização de pacotes (por camada ou por feature e por quê)
  - ❓ Quais as vantagens de organizar por feature quando o projeto cresce (e na migração para microsserviços)?

## Módulo 1 — Produtos (CRUD básico, camada por camada)

- [x] **1.1** **Entity** `Product` (id, name, description, price, stock): JPA e mapeamento objeto-relacional
  - ❓ Por que usar `BigDecimal` e não `double` para preço?
- [x] **1.2** **Repository** `ProductRepository`: o que o Spring gera sozinho e por quê
  - ❓ Quais métodos você ganha de graça ao estender `JpaRepository`?
- [x] **1.3** **Service** `ProductService`: por que a regra de negócio não fica no controller
  - ❓ Se amanhã a mesma regra precisar rodar num consumidor de fila, onde ela deveria estar?
- [x] **1.4** **Controller** `ProductController`: `GET /products`, `GET /products/{id}`, `POST`, `PUT`, `DELETE`
  - ❓ Qual a diferença entre `PUT` e `PATCH`? E entre `@PathVariable` e `@RequestParam`?
- [x] **1.5** Testar tudo manualmente (Postman/Insomnia/curl)
  - ❓ O que é idempotência e quais desses métodos HTTP são idempotentes?
- [ ] **1.6** **DTOs** `ProductRequest` / `ProductResponse`: por que não expor a entidade
  - ❓ Por que o request não deve ter o campo `id`?
- [ ] **1.7** **Validação** com Bean Validation
  - ❓ O que acontece se você esquecer o `@Valid` no parâmetro do controller?
- [ ] **1.8** **Tratamento de exceções**: `ResourceNotFoundException` + `@RestControllerAdvice` + erro padronizado
  - ❓ Por que não deixar o stack trace chegar ao cliente da API?
- [ ] **1.9** Status HTTP corretos (201 com `Location`, 204, 400, 404)
  - ❓ Para que serve o header `Location` no 201?
- [ ] **1.10** Paginação em `GET /products`
  - ❓ Qual o problema de paginação por `OFFSET` em tabelas muito grandes?

## Módulo 2 — Clientes (Usuários)

> Clientes vem antes de Pedidos porque um pedido pertence a um cliente.

- [ ] **2.1** Entity `Customer` (id, name, email único, createdAt)
  - ❓ Garantir e-mail único só no código basta? Por que também ter constraint no banco?
- [ ] **2.2** Repository com query method (`findByEmail`, `existsByEmail`)
  - ❓ Como o Spring Data transforma o nome do método numa query SQL?
- [ ] **2.3** Service com regra de negócio (e-mail repetido → conflito 409)
  - ❓ Por que 409 e não 400 para e-mail já cadastrado?
- [ ] **2.4** Controller + DTOs + validação (reaproveitando o padrão do Módulo 1, sem ajuda da IA se possível)
  - ❓ Que partes você escreveu sem consultar nada? Quais ainda precisou olhar?
- [ ] **2.5** Revisão: comparar com Produtos e identificar o que se repete
  - ❓ O que vale a pena abstrair agora e o que é cedo demais para abstrair?

## Módulo 3 — Pedidos (relacionamentos e regras de negócio)

- [ ] **3.1** Modelagem: `Order`, `OrderItem`, enum `OrderStatus` — desenhar antes de codar
  - ❓ Por que guardar o preço no `OrderItem` se ele já existe no `Product`?
- [ ] **3.2** Relacionamentos JPA: `Order`→`Customer`, `Order`→`OrderItem`, `OrderItem`→`Product`
  - ❓ Qual a diferença entre `FetchType.LAZY` e `EAGER` e qual o padrão de cada anotação?
- [ ] **3.3** Criar pedido: validar cliente e produtos, checar e baixar estoque, calcular total
  - ❓ Dois clientes compram o último item ao mesmo tempo. O que acontece com o estoque?
- [ ] **3.4** `@Transactional`: o que acontece se falhar no meio
  - ❓ Por que `@Transactional` não funciona quando o método é chamado de dentro da mesma classe?
- [ ] **3.5** Mudança de status (`PENDING → PAID → SHIPPED`, `CANCELED` devolve estoque)
  - ❓ Onde fica a regra de quais transições de status são válidas?
- [ ] **3.6** Endpoints: `POST /orders`, `GET /orders/{id}`, `GET /customers/{id}/orders`, `PATCH /orders/{id}/status`
  - ❓ Por que `PATCH` para mudar o status e não `PUT`?
- [ ] **3.7** Problemas clássicos: recursão infinita no JSON, `LazyInitializationException`, N+1
  - ❓ O que é o problema N+1 e como você o detectaria nos logs?

## Módulo 4 — Qualidade

- [ ] **4.1** Testes unitários dos Services (JUnit + Mockito)
  - ❓ Que cenários de erro do `OrderService` precisam de teste?
- [ ] **4.2** Testes de integração dos Controllers (`MockMvc`)
  - ❓ O que `@WebMvcTest` carrega e o que ele deixa de fora em relação a `@SpringBootTest`?
- [ ] **4.3** Documentação com Swagger/OpenAPI (springdoc)
  - ❓ Por que documentação gerada a partir do código tende a ficar menos desatualizada?
- [ ] **4.4** Migrar para PostgreSQL + Flyway
  - ❓ Por que não usar `ddl-auto=update` em produção?

## Módulo 5 — Catálogo de e-commerce

- [ ] **5.1** Categorias (`Category` ↔ `Product`), busca por nome e filtro por categoria/preço
  - ❓ Como modelar subcategorias (Eletrônicos → Celulares → Smartphones)?
- [ ] **5.2** Imagens de produto (banco x disco x storage tipo S3)
  - ❓ Por que guardar a imagem num storage e só a URL no banco?
- [ ] **5.3** Carrinho de compras (`Cart`, `CartItem`) e conversão carrinho → pedido
  - ❓ O carrinho deve reservar estoque? Quais os prós e contras?

## Módulo 6 — Segurança

- [ ] **6.1** Spring Security: autenticação x autorização
  - ❓ Qual a diferença entre 401 e 403?
- [ ] **6.2** Cadastro e login com senha criptografada (BCrypt)
  - ❓ Por que hash e não criptografia reversível? O que é salt?
- [ ] **6.3** JWT (access token, expiração, refresh token)
  - ❓ Se um JWT vazar, como você o invalida antes de expirar?
- [ ] **6.4** Papéis: `CUSTOMER` x `ADMIN`
  - ❓ Como impedir que um cliente veja o pedido de outro cliente?
- [ ] **6.5** CORS (necessário quando o React entrar)
  - ❓ Por que o navegador bloqueia a chamada mas o Postman não?

## Módulo 7 — Front-end com React

- [ ] **7.0** **Por que React e não HTML/CSS/JS puro?** Fazer antes uma tela em JS puro (lista + carrinho) e comparar
  - ❓ Que dores você sentiu no JS puro que o React resolve? Quando JS puro ainda é a melhor escolha?
- [ ] **7.1** Setup com Vite + TypeScript; estrutura de pastas
  - ❓ O que o TypeScript te dá que o JavaScript não dá?
- [ ] **7.2** Componentes, props e estado (`useState`, `useEffect`)
  - ❓ Por que não se altera o estado diretamente no React?
- [ ] **7.3** Consumo da API (fetch/axios), loading e tratamento de erros
  - ❓ Quais são os três estados de uma requisição que a tela precisa tratar?
- [ ] **7.4** Rotas (React Router): home, produto, carrinho, login, meus pedidos
  - ❓ O que é uma SPA e como a navegação funciona sem recarregar a página?
- [ ] **7.5** Estado global do carrinho e do usuário logado (Context API e alternativas)
  - ❓ Quando o estado deve ser local e quando deve ser global?
- [ ] **7.6** Login com JWT no front (guardar token, rotas protegidas)
  - ❓ localStorage ou cookie httpOnly para o token? Quais os riscos de cada um?
- [ ] **7.7** Formulários e validação
  - ❓ Se o front já valida, por que o back-end precisa validar de novo?
- [ ] **7.8** Painel admin simples (CRUD de produtos)
  - ❓ Esconder o botão de admin no front protege a API? Por quê?

## Módulo 8 — Pagamento (vender de verdade)

- [ ] **8.1** Como funciona um gateway (Mercado Pago / Stripe) e por que nunca tocar em dados de cartão
  - ❓ O que é PCI-DSS e por que o gateway tira esse peso de você?
- [ ] **8.2** Integração em modo de teste/sandbox (checkout)
  - ❓ Por que nunca confiar no front dizendo "o pagamento deu certo"?
- [ ] **8.3** Webhooks: confirmar pagamento e atualizar status do pedido
  - ❓ Como garantir que o webhook veio mesmo do gateway?
- [ ] **8.4** Idempotência (o webhook chegou duas vezes, e agora?)
  - ❓ Como processar o mesmo evento duas vezes sem baixar o estoque duas vezes?
- [ ] **8.5** Antes de vender de verdade: termos de uso, privacidade/LGPD, requisitos do gateway (só discutir)
  - ❓ Que dados pessoais seu sistema guarda e por quanto tempo precisa guardá-los?

## Módulo 9 — Docker e deploy do monolito

- [ ] **9.1** Container x VM; por que Docker
  - ❓ O que significa "funciona na minha máquina" e como o Docker resolve isso?
- [ ] **9.2** `Dockerfile` da API (multi-stage build)
  - ❓ Por que a imagem final não precisa do Maven nem do JDK completo?
- [ ] **9.3** `docker-compose` com API + PostgreSQL (+ front)
  - ❓ Como a API encontra o banco dentro da rede do compose?
- [ ] **9.4** Perfis `dev`/`prod`, variáveis de ambiente e segredos
  - ❓ Você commitou uma senha por engano. Apagar o arquivo resolve? O que fazer?
- [ ] **9.5** Escolha de hospedagem barata (Render, Railway, Fly.io, VPS, AWS free tier)
  - ❓ O que você ganha e o que perde numa PaaS em comparação com uma VPS?
- [ ] **9.6** Primeiro deploy público: API + banco + front
  - ❓ Qual o checklist mínimo antes de expor a API na internet?
- [ ] **9.7** Domínio próprio e HTTPS
  - ❓ O que o HTTPS protege e o que ele não protege?
- [ ] **9.8** CI/CD com GitHub Actions (build + testes + deploy a cada push na `main`)
  - ❓ Qual a diferença entre integração contínua, entrega contínua e deploy contínuo?

## Módulo 10 — Operação e observabilidade

- [ ] **10.1** Logs estruturados e níveis de log
  - ❓ O que nunca deve aparecer num log?
- [ ] **10.2** Spring Boot Actuator (health check, métricas)
  - ❓ Por que um load balancer precisa de um endpoint de health check?
- [ ] **10.3** Monitoramento (Prometheus + Grafana) e alertas
  - ❓ Quais são os quatro sinais de ouro (golden signals) de um serviço?
- [ ] **10.4** Backup do banco e simulação de incidente
  - ❓ Um backup que nunca foi restaurado em teste é um backup? Por quê?

## Módulo 11 — Migração para microsserviços (over-engineering consciente)

- [ ] **11.1** Quando microsserviços valem a pena e quando são um erro; custos reais
  - ❓ Cite três custos que os microsserviços trazem e um monolito não tem.
- [ ] **11.2** Identificar fronteiras (bounded contexts): catálogo, clientes, pedidos, pagamentos
  - ❓ O "produto" significa a mesma coisa para o catálogo e para o pedido?
- [ ] **11.3** Primeiro, deixar o monolito modular
  - ❓ Por que modularizar antes de separar em serviços?
- [ ] **11.4** Strangler Fig: extrair o primeiro serviço
  - ❓ Por que migrar aos poucos e não reescrever tudo de uma vez?
- [ ] **11.5** Comunicação síncrona (REST/OpenFeign) x assíncrona (RabbitMQ ou Kafka)
  - ❓ Se o serviço de pagamento cair, o que acontece com o pedido em cada abordagem?
- [ ] **11.6** Um banco por serviço, consistência eventual e Saga no fluxo de pedido
  - ❓ Como desfazer uma operação distribuída sem uma transação única?
- [ ] **11.7** API Gateway (Spring Cloud Gateway) e service discovery
  - ❓ Que responsabilidades faz sentido centralizar no gateway?
- [ ] **11.8** Resiliência: timeout, retry, circuit breaker (Resilience4j)
  - ❓ Por que retry sem limite pode derrubar um serviço que já está com problema?
- [ ] **11.9** Tracing distribuído (OpenTelemetry)
  - ❓ Como descobrir em qual dos cinco serviços uma requisição ficou lenta?

## Módulo 12 — Kubernetes

- [ ] **12.1** Por que orquestrar containers; Kubernetes x docker-compose
  - ❓ O que o Kubernetes faz que o docker-compose não faz?
- [ ] **12.2** Cluster local (kind ou minikube)
  - ❓ O que são o control plane e os nodes?
- [ ] **12.3** Pod, Deployment, Service, ConfigMap, Secret, Ingress
  - ❓ Por que não acessar um Pod diretamente pelo IP dele?
- [ ] **12.4** Escalar um serviço e simular a queda de um pod
  - ❓ O que muda nos readiness e liveness probes durante a queda?
- [ ] **12.5** (Opcional) Helm e cluster gerenciado na nuvem (avaliar custo antes)
  - ❓ Para este projeto, um cluster gerenciado se justifica? Por quê?

---

> **Simulações do dia a dia:** em qualquer módulo, a IA pode propor cenários realistas (ex.: "o PO pediu cupom de desconto", "bug em produção: estoque ficou negativo", "a tela de produtos está lenta") para resolver como no trabalho.

---

## Progresso atual

> Atualizar ao fim de cada sessão de estudo.

- **Etapa atual:** 1.6
- **Última sessão:** 2026-12-01 — etapas 1.3 a 1.5 concluídas (service, controller e testes manuais com a coleção `docs/api/products.postman_collection.json`); aprendizados de 1.1 a 1.5 em `docs/aprendizados/`
- **Dúvidas pendentes / pontos para retomar:**
  - Fronteiras entre features (`Order` → `Product` pela API pública, não pelo repository): retomar quando o `Order` for criado (Módulo 3)
  - Bean Validation está na entidade: rever na etapa 1.7 para não duplicar regras com o DTO
  - O `CHECK` de estoque é gerado pelo Hibernate: levar para a migration na etapa 4.4 (Flyway)
