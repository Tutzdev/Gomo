<p align="center">
  <img src="gomo-logo.png" alt="Gomo" height="64">
</p>

<p align="center">
  <strong>Comparador de preços de supermercado em produção.</strong><br>
  Você monta a lista de compras e o Gomo mostra, com os preços de hoje, em qual mercado da cidade ela sai mais barata.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-007396?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 4.1">
  <img src="https://img.shields.io/badge/PostgreSQL-62_migrações_Flyway-4169E1?logo=postgresql&logoColor=white" alt="PostgreSQL + Flyway">
  <img src="https://img.shields.io/badge/Spring_Security-tokens_opacos-6DB33F?logo=springsecurity&logoColor=white" alt="Spring Security">
  <img src="https://img.shields.io/badge/testes-2323-success" alt="2.323 testes">
  <img src="https://img.shields.io/badge/deploy-GitHub_Actions_→_VPS-2088FF?logo=githubactions&logoColor=white" alt="Deploy pelo GitHub Actions">
</p>

## O que é

O Gomo é um **SaaS com backend em Java/Spring Boot**, do scraping ao deploy: **27 lojas** com venda online integradas em Volta Redonda, Barra Mansa, Resende, Barra do Piraí, Valença, Quatis, Piraí e Rio de Janeiro (7 delas sem preço atual desde 25/11/2026, veja [as fontes](docs/data-sources.md#vipcommerce-fora-do-ar-desde-25112026)), duas delas com entrega também em Porto Real e Itatiaia, coletadas **3 vezes por dia**, num catálogo de **~10 mil produtos comparáveis** (incluindo hortifrúti e açougue por kg). Tem contas com verificação de e-mail, plano gratuito com limites e assinatura do plano pago.

O valor do produto está numa regra simples e difícil de cumprir: **a busca devolve um produto genérico ("Coca-Cola 2 L"), nunca o anúncio de cada loja, e a comparação mostra só mercados com preço real e atual.** Nada de linha "indisponível" ou preço vencido.

## Os problemas difíceis

### 1. Cada mercado escreve o mesmo produto de um jeito

`Refr. Coca-cola 2lt Pet`, `REF COCA COLA 2L` e `Coca-Cola 2 Litros` são o mesmo item. O **catálogo genérico** reduz cada anúncio a uma chave de identidade (marca + variante + tamanho normalizado) e une as descrições equivalentes:

| Anúncio do mercado | Chave |
| --- | --- |
| `Refr. Coca-cola 2lt Pet` | `COCA COLA\|1x2000ML` |
| `Coca-Cola Sem Açúcar 2L` | `COCA COLA ZERO\|1x2000ML` |
| `Acucar Granulado Uniao 1kg Pre` (cortado em 30 caracteres) | une com `Açúcar Granulado União Premium 1kg` |

- **Expande abreviações de ERP** (`IOG`, `REQ`, `ACHOC`, `DESOD`...), lê tamanhos repetidos ("200M 0.2 lt") e reconhece marcas com número ("3 Corações").
- **Nunca une** sabor, variante ou embalagem diferente (zero, light, refil, sachê) e **descarta** kits, combos e "leve X pague Y".
- **Trava de segurança:** se a mesma loja vende SKUs com as duas descrições, elas são produtos diferentes e não são unidas.
- **IDs estáveis:** um item que perde mercados é desativado, nunca apagado, e as listas dos usuários migram sozinhas quando uma regra nova muda a chave.

Detalhes em [`docs/generic-catalog.md`](docs/generic-catalog.md) e [`docs/product-equivalence.md`](docs/product-equivalence.md).

**Qualquer marca.** O produto exato ("Pão de Hambúrguer Wickbold 200g") costuma estar em poucos mercados; o básico, em quase todos. Os 343 itens do dia a dia (pão de hambúrguer, acém, arroz, feijão, leite, ovos...) são comparados pelo **preço por kg, litro ou unidade**, com a opção mais barata de cada mercado e uma embalagem perto do tamanho de referência. Em Volta Redonda, o pão de hambúrguer passou de 3 para 9 dos 9 mercados. Quando um mercado não tem o item, a tela diz qual e por quê. Detalhes em [`docs/basic-items.md`](docs/basic-items.md).

### 2. Coletar preço de sites que não foram feitos para isso

- **6 tipos de coletor** (`nagumo`, `royal`, `vip`, `mercafacil`, `atacadao`, `hortifruti`), cada um com timeout, número de tentativas, limite de tamanho de resposta e intervalo entre requisições configuráveis.
- **Coleta paralela** (3 lojas ao mesmo tempo) com gravação sequencial no banco.
- **`PriceChangeGuard`:** um preço que varia fora da faixa esperada em relação ao anterior (ex.: erro de digitação do mercado) não é publicado; se a coleta seguinte confirmar o mesmo preço, ele vale. Preços de marcação (9999, R$ 500/kg) nunca viram preço.
- **Sites que mudam sozinhos:** quando um mercado publica uma versão nova do site, os coletores VipCommerce e Hortifruti encontram de novo a configuração e as consultas atuais nos scripts do próprio site.
- **Monitor:** `GET /api/v1/status/collections` responde 503 quando um mercado para de atualizar, antes de os preços dele vencerem; a área de admin mostra o último erro de cada coletor.
- **Agendamento** 3x ao dia (6h, 12h e 18h), mais uma importação completa semanal com os produtos novos. Na subida, só os coletores com mais de 8 h sem coleta concluída rodam de novo.
- **Servidor novo pronto sozinho:** com o banco vazio, a aplicação carrega snapshots comprimidos dos 11 mercados e monta o catálogo (~15 min, cabe em 512 MB de heap).

### 3. Comparar uma lista inteira, não um produto

`ShoppingComparisonService` calcula para cada lista o total por mercado, a cobertura (quantos itens cada um tem), o subtotal parcial quando falta item e a **melhor combinação dividindo a compra entre lojas** (`SplitSavings`).

## Funcionalidades

- **Contas:** cadastro com verificação de e-mail, recuperação de senha com token de uso único, troca de senha, "sair de todos os aparelhos" e, pela LGPD, cópia dos dados para baixar e exclusão da conta na hora.
- **Busca** que entende tamanho ("coca 1 litro") e só devolve itens com preço atual na cidade.
- **Entrega de cidade vizinha:** onde não há mercado próprio com preço online, aparece a loja vizinha que entrega ali, sempre dizendo em que cidade ela fica.
- **Comparação** por produto e por lista, do mais barato ao mais caro, com histórico de preços e um veredito em uma linha: menor preço do período, abaixo do preço de sempre, preço de sempre ou "vale esperar".
- **Preço de sempre** com uma definição só (média do menor preço de cada dia nos 30 dias antes de hoje, tabela `daily_lowest_prices` mantida por trigger), usada pelo veredito, pelo alerta, pelas ofertas e pela "Hora de estocar".
- **Ofertas da semana** em página pública (`/ofertas`, no sitemap): o que está pelo menos 10% abaixo do preço de sempre em cada mercado agora, com busca por palavra (sem acento, no nome, na marca e no mercado) e filtro de mercado e corredor; no Premium, só o que está nas listas da pessoa.
- **Páginas que o Google lê sem JavaScript:** o início e os documentos legais saem pré-renderizados do build, e as ofertas e o preço de cada produto (`/precos/<produto>`) saem da API já com título, preços, canonical e JSON-LD (`Product`, `BreadcrumbList`, `ItemList`). Endereço inexistente é 404 de verdade, nome antigo de produto é 301 e o React aproveita os dados que vieram no HTML (veja [docs/operations.md](docs/operations.md), item 11).
- **Compra dividida:** num mercado só, em **no máximo 2 mercados** (a dupla mais barata, desde que a segunda parada economize pelo menos R$ 5) ou em todos, com a rota a partir da localização e a **economia real** depois da gasolina ou do ônibus, calculada no navegador.
- **Minhas compras:** uma compra com nome ("Churrasco de sábado") e qualquer item, sem preço e sem mercado, com quantidade e sugestões dos itens básicos ao digitar. É só ir marcando; "Desmarcar tudo" reaproveita a mesma compra. Vale para toda conta, com até 50 compras de 200 itens.
- **Modo "No mercado":** a lista vira checklist no mercado escolhido, com o preço previsto de cada item e "Terminei a compra". Funciona com sinal fraco: as mudanças esperam numa fila no aparelho.
- **Minha economia:** cada compra registrada é comparada com a média dos mercados da cidade naquele momento; o Início abre com "Em outubro, o Gomo te fez economizar R$ 83".
- **Listas de compras** semanais e mensais recalculadas ("hoje sai R$ 412 no Bramil, R$ 18 a menos que semana passada"), **compartilhadas** com a casa por link de convite, com **Hora de estocar** (despensa no menor preço do período) e **equivalente mais barato** por kg ou litro.
- Cidade preferida, lojas favoritas e **alertas de preço** com notificações internas: por preço escolhido ou por **% abaixo do preço de sempre**, avisando uma vez por promoção. Os avisos também podem ir para o **WhatsApp** (Meta Cloud API, template aprovado, com consentimento e reenvio limitado), desligado até existir a conta comercial ([passo a passo](docs/operations.md#9-avisos-de-preço-no-whatsapp-opcional)).
- **Área administrativa** com monitor de coletas e auditoria.
- **Freemium** aplicado no backend: plano gratuito com limites (3 mercados mais baratos, 1 lista de até 10 itens, 2 alertas) que respondem `403 PLAN_LIMIT`. O Premium vem só da assinatura paga (ou do papel de administrador): sem teste grátis e sem beta aberto.
- **Busca aberta:** buscar, comparar e a lista de mercados funcionam sem conta (o visitante vê os 3 mercados mais baratos); listas, alertas e perfil pedem login.
- **Premium pago** pelo Mercado Pago (Checkout Pro, conta de CPF): 1 mês por R$ 14,90 ou 1 ano por R$ 119,88, por Pix ou cartão, sem renovação automática e sem dados de pagamento no Gomo. O Premium só é liberado depois que o Gomo confere o pagamento na API do Mercado Pago. A assinatura recorrente da AbacatePay continua no código para quando houver CNPJ.

## Arquitetura

```mermaid
flowchart LR
    subgraph Fontes [Sites dos mercados]
        N[Nagumo] & R[Royal / VIP] & A[Atacadão] & O[...]
    end
    Fontes -->|HTTP agendado| COL[Coletores<br/>paralelos]
    COL --> GUARD[PriceChangeGuard]
    GUARD --> DB[(PostgreSQL)]
    DB --> CAT[CatalogBuilder<br/>catálogo genérico]
    CAT --> DB
    WEB[Cliente web] -->|/api/v1| NG[Nginx]
    NG --> API[Spring Boot API]
    API --> DB
```

O backend é organizado **por funcionalidade**: `auth`, `catalog`, `collection`, `comparison`, `deal`, `purchase`, `recurring`, `shoppinglist`, `subscription`, `alert`, `admin`, `price`, `product`, `store`, `location` e `user`. Cada pacote tem seus controllers, services, repositories e DTOs. As entidades nunca são expostas pela API.

A interface web (`frontend/`, em React) consome só a API `/api/v1` e é publicada junto no mesmo domínio.

## Segurança

- **Tokens opacos** guardados no banco **só como hash**, com expiração e revogação. Nada de JWT impossível de invalidar.
- Senhas com **BCrypt** e política de tamanho (6 a 72 caracteres).
- **Rate limiting** de tentativas de login e de fluxos sensíveis (`AttemptRateLimiter`, `AbuseProtectionService`).
- Tokens de **uso único** para verificação de e-mail e redefinição de senha.
- **Webhook de pagamento** autenticado por secret e HMAC do corpo (comparação em tempo constante), idempotente pelo id da entrega e separado por ambiente: um evento de teste nunca libera Premium em produção.
- Controle de acesso por papéis e **auditoria** das operações administrativas.
- Em produção, a API fica no **mesmo domínio** do site (`/api/v1` via Nginx), com `forward-headers-strategy=native` e CORS restrito.
- Segredos só por variáveis de ambiente. Veja [`.env.example`](.env.example).

## Qualidade e entrega

- **2.323 testes**: 2.178 no backend (JUnit 5, Spring Boot Test e MockMvc) — parsers dos coletores com fixtures reais de cada site, regras do catálogo genérico, comparação de listas, limites do plano, autenticação e persistência — e 145 no frontend (Vitest) para as contas que envolvem dinheiro, a rota, a fila do modo "No mercado", o celular dos avisos no WhatsApp e os grupos da barra lateral.
- **62 migrações Flyway** versionadas, com o Hibernate só validando o schema.
- **Deploy com versões:** o push na `main` só roda os testes (GitHub Actions, com PostgreSQL descartável, e testes e build do frontend). Publicar é manual, em **Actions → Deploy Gomo → Run workflow**: cada publicação vira uma versão (`v2`, `v3`...) em Releases, e digitar uma versão antiga volta para ela. O deploy vai por SSH com *forced command* → `deploy.sh <sha>`, que faz backup do banco antes das migrations. A chave só aceita esse comando.
- **Docker Compose** com API, PostgreSQL e Mailpit para rodar o ambiente completo.

## Como rodar

Com Docker:

```bash
cp .env.example .env        # ajuste DATABASE_USERNAME e DATABASE_PASSWORD
docker compose up --build
```

Sem Docker (JDK 21, Node 20+ e PostgreSQL):

```bash
./mvnw spring-boot:run                  # API, com as variáveis de .env.example

cd frontend
cp .env.example .env
npm install && npm run dev              # http://localhost:5173
```

O guia completo do ambiente local, da coleta e das sementes está em [`docs/local-development.md`](docs/local-development.md). As fontes de dados e suas limitações estão em [`docs/data-sources.md`](docs/data-sources.md).

## Status

Em produção. Já estão no ar: coleta, catálogo, comparação, listas, alertas e plano gratuito. A cobrança do plano pago pelo Mercado Pago está pronta no código e fica desligada até o token ser configurado ([passo a passo](docs/operations.md#6-pagamento-do-premium-mercado-pago)); até lá, a página do Premium avisa que a assinatura abre em breve e todos usam o plano grátis.

---

Desenvolvido por **[Tutzdev](https://github.com/Tutzdev)**.
