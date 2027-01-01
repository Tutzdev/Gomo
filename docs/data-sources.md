# Fontes de dados e ingestão

A expansão de 18/09/2026, com novas unidades, protocolos, limites e operação, está documentada em [volta-redonda-expansion.md](volta-redonda-expansion.md). O recorte de duas fontes abaixo é o registro do MVP anterior.

O banco inicial contém somente o estado e as cidades autorizadas pelo escopo: quatro na `V3` (o Rio de Janeiro já estava nela e só passou a ser atendido em 24/12/2026), Barra do Piraí e Valença na `V64`, Quatis na `V68`, Piraí na `V69`, Porto Real e Itatiaia na `V70`, Duque de Caxias e Nova Iguaçu na `V72` e Niterói e São Gonçalo na `V73`. Porto Real e Itatiaia não têm mercado próprio: são atendidas por [lojas de cidades vizinhas que entregam nelas](#lojas-que-entregam-em-cidade-vizinha). Não há fontes comerciais, lojas, produtos, estoques ou preços pré-cadastrados. Uma fonte, rede e loja são criadas somente depois de uma coleta real bem-sucedida. Os registros sintéticos usados nos testes estão exclusivamente em `src/test`.

Os coletores automáticos implementam `SupermarketCollector` e entregam um catálogo normalizado ao mesmo domínio de ingestão. A ausência de uma integração não é convertida em dados inventados.

## Regra de entrada

Um mercado só entra no Gomo com **loja online**: e-commerce ou site com catálogo e preço público, lidos como o próprio site do mercado os mostra, 3 vezes por dia (6h, 12h e 18h). As lojas da VipCommerce entram só na primeira rodada do dia, para reduzir o volume de acesso. Fonte que recusa o acesso (HTTP 401/403) é tentada só uma vez por dia, sem nova tentativa na mesma rodada. Uma resposta 403, login ou captcha descarta a fonte, sem contornar o bloqueio. Preço digitado à mão não entra: o preço anotado na prateleira, a contribuição de usuário, o preço da gôndola no modo "No mercado" e a sugestão de produto saíram em 27/11/2026 (`V60`), porque ninguém para a compra para digitar preço.

Continuam fora: agregador de delivery (iFood, Rappi), que bloqueia coleta e cobra mais que a prateleira ([teste de 25/11/2026](#ifood-em-volta-redonda-25112026)), e API paga.

## Situação das fontes

| Unidade | Fonte | Situação |
| --- | --- | --- |
| Nagumo Ponte Alta | Site Nagumo (Salesforce Commerce) | Coletado. Não publica EAN; o pareamento é pela descrição. Itens indisponíveis vêm sem preço e são ignorados. |
| Bramil, Pérola, Royal, Spani | VipCommerce | Coletados, inclusive itens vendidos por peso. O script de configuração é descoberto sozinho quando o site muda. |
| Pame, Ville, Estrela (Quatis), Princesa Copacabana (Rio de Janeiro) | Mercafácil | Coletados (o Estrela desde 15/12/2026, o Princesa desde 24/12/2026). Não publicam EAN; o tamanho extra da Mercafácil às vezes contradiz a descrição, e esses itens ficam de fora. |
| Prezunic Botafogo (Rio de Janeiro) | Loja própria (VTEX) | Coletado desde 24/12/2026, com EAN. Ver [Rio de Janeiro](#mercados-pesquisados-no-rio-de-janeiro-em-24122026). |
| Prezunic Caxias Centenário (Duque de Caxias) | Loja própria (VTEX) | Mesmo coletor do Botafogo, desde 01/01/2027. Ver [Baixada](#baixada-01012027). |
| Atacadão Duque de Caxias, Nova Iguaçu Maria da Luz e Nova Iguaçu Comendador Soares | E-commerce Atacadão (VTEX) | Mesmo coletor e mesmos departamentos de Benfica, desde 01/01/2027. Ver [Baixada](#baixada-01012027). |
| Prezunic Fonseca (Niterói) e Atacadão São Gonçalo | Lojas próprias (VTEX) | Mesmos coletores, desde 01/01/2027. Cada loja também entrega na outra cidade. Ver [Niterói e São Gonçalo](#niteroi-e-sao-goncalo-01012027). |
| Sam's Club Linha Amarela (Rio de Janeiro) | Loja própria (VTEX) | Ligado em 24/12/2026 por decisão do responsável. Só sócio pagante compra, e a loja aparece como "só para sócios". **Desligado em produção em 25/12/2026** (`SAMS_CLUB_ENABLED=false`): o site respondeu 403 à VPS desde a primeira rodada e nenhum preço chegou a entrar. |
| Hortifruti Aterrado | Site Hortifruti | Coletado, mas o `robots.txt` do site não permite a consulta usada. Ver [Hortifruti e o robots.txt](#hortifruti-e-o-robotstxt-24122026). |
| Atacadão São Geraldo, Resende e Benfica (Rio de Janeiro) | E-commerce Atacadão (VTEX) | Coletados (Benfica desde 24/12/2026, sem eletrônicos, roupas, papelaria, automotivo, esporte e jardinagem). O campo `gtin` traz código interno, não EAN. As unidades são registradas na subida por `AtacadaoStoreDirectory`. Desde 19/12/2026 o site desvia parte das visitas (HTTP 302) para `new.atacadao.com.br`, que não traz o menu de departamentos. Nesse caso o coletor usa a cópia em `collectors/atacadao-departments.json`; a consulta de produtos continua no endereço antigo. Em 25/12/2026 o catálogo online de São Geraldo caiu de ~4.800 para ~1.270 itens, igual nos dois sites. |
| Açougue Rezende Vista Alegre (Barra Mansa) | Loja própria no OlaClick ([acouguerezende.ola.click](https://acouguerezende.ola.click)) | Coletado desde 01/12/2026, no endereço atual desde 24/12/2026. Carnes e mercearia, cerca de 450 itens. Ver [a pesquisa de 01/12/2026](#mercados-pesquisados-em-01122026). |
| Padaria Vitória Centro (Barra do Piraí), Mercadinho Delivery Centro e Hortifruti do Julinho Leve Mais Barroso (Valença) | Cardápio público do DeliveryOn | Coletados desde 02/12/2026. Na leitura real de 02/12/2026: 1.511, 132 e 29 itens. Ver [DeliveryOn](#deliveryon). |
| Açougue Beira Rio Centro (Barra do Piraí) | Cardápio público do DeliveryOn | Adicionado em 24/12/2026. Na leitura real: 84 itens. Ver [a pesquisa de 24/12/2026](#mercados-pesquisados-em-24122026). |
| Padaria A Jóia do Nilo Centro (Valença) | Cardápio público do DeliveryOn | Adicionada em 24/12/2026, só com itens embalados e pães simples. Na leitura real: 220 itens. Ver [a pesquisa de 24/12/2026](#mercados-pesquisados-em-24122026). |
| Bons Amigos Centro (Piraí) | Loja própria no Sistema JJ ([bonsamigos.sistemajj.com.br](https://bonsamigos.sistemajj.com.br)) | Adicionado em 24/12/2026, com EAN. Supermercado completo: 6.310 ofertas na leitura real. Ver [Pinheiral, Piraí e Mendes](#pinheiral-pirai-e-mendes-24122026). |

### Mercados retirados em 10/2026

A migração `V34` desativou (`active = false`) as duas unidades sem loja online. Nada foi apagado: histórico de preços, favoritos e notificações de alerta continuam no banco. Uma loja inativa não aparece na lista de mercados, na comparação, na recomendação, nos filtros da busca nem no monitor de coletas. Os favoritos dela deixam de ser listados (e voltam se ela voltar), e ela não aceita novo favorito. Um `storeIds` com uma loja inativa ou desconhecida é ignorado; se nenhuma sobrar, a resposta é a mesma de quando nenhum mercado é escolhido.

| Unidade | Motivo |
| --- | --- |
| Atacadão Vila Rica | Entre as 220 lojas do e-commerce Atacadão, a única de Volta Redonda é São Geraldo (`atacadaobr815`). Vila Rica só tinha encartes revisados à mão, vencidos em 21/09. O importador de encartes foi removido. |
| Supermarket Aterrado | Só o cadastro do diretório oficial, sem preço ([supermarket-aterrado.md](supermarket-aterrado.md)). A fonte `SUPERMARKET_OFFICIAL_DIRECTORY` foi desligada. |

A fonte `atacadao_reviewed_flyers` continua existindo com o nome "Diretório oficial de lojas Atacadão": ela é dona da unidade São Geraldo em produção, e trocar o código criaria uma segunda unidade separada do histórico.

A lista de supermercados (`GET /api/v1/stores`) mostra todos os mercados ativos com `priceStatus`: `CURRENT` (online, preço dentro de `PRICE_MAX_AGE`), `OUTDATED` (fora do ar: a coleta parou e os preços venceram) ou `NO_PRICES`, além de `lastPriceCollectedAt`. Só os mercados `CURRENT` entram nas buscas e comparações. O monitoramento de cada coletor está em [operations.md](operations.md#3-monitor-das-coletas).

### Mercados de Volta Redonda pesquisados em 20/10/2026

Busca de novas unidades em Volta Redonda pela regra de entrada: sites dos próprios mercados, diretórios de lojas e buscas na web. Encartes (Tiendeo, ShopFully) serviram só para descobrir unidades, nunca como fonte de preço.

| Mercado / unidade | Plataforma | Situação | Motivo |
| --- | --- | --- | --- |
| Pame, outras lojas | Mercafácil | Fora | `/loja-01/nossas-lojas` lista uma única loja (Rua Mil e Cinquenta e Seis, 9, Santo Agostinho), já ativa. `loja-01` é só o slug. |
| Ville, outras lojas | Mercafácil | Fora | `/loja/nossas-lojas` lista só a Loja Sessenta (Rua Trinta e Cinco, 48), já ativa. |
| Nagumo, outras lojas | Salesforce Commerce | Fora | A única loja de Volta Redonda é a 036 (Ponte Alta), já ativa. |
| Atacadão, outras lojas | VTEX | Fora | Entre as 220 lojas do e-commerce, só São Geraldo é de Volta Redonda (ver acima). |
| Hortifruti, outras lojas | GraphQL do site | Fora | Só a unidade do Aterrado aparece em Volta Redonda. |
| Royal: Aterrado (Av. Paulo de Frontin, 669), Av. Amaral Peixoto, 348, Av. São Lucas, 368, Rua 328, 2 e Empório Royale | VipCommerce | Fora | Conferido em 31/10/2026 nos centros de distribuição da loja online: em Volta Redonda só o Retiro (1) está ativo. O Royale Empório Porão (2, Jardim Amália) existe mas está desativado. As outras lojas físicas não aparecem. A unidade do Voldac é só um plano noticiado em 08/2026. |
| Bramil, Spani e Pérola, outras unidades | VipCommerce | Fora | Conferido em 31/10/2026: a única unidade de Volta Redonda em cada loja online é a já ativa (Bramil 24, Spani 6, Pérola 1). |
| Rede Supermarket (Centro, Av. Amaral Peixoto, 748; Av. Antônio de Almeida, 611) e Floresta | Site da rede, iFood | Fora | O botão "compra online" da página da loja não leva a catálogo, e o filtro "Compre Online" da rede não mostra Volta Redonda. O Floresta só aparece no iFood, que bloqueou a coleta (ver [iFood em Volta Redonda](#ifood-em-volta-redonda-25112026)). |
| Empório Brasil | — | Fora | Só loja física e encartes; sem e-commerce. |
| Paiva (São Lucas) | — | Fora | Atacarejo sem site de compras. |
| Diga | — | Fora | Nenhuma loja online encontrada. |
| Sensor Supermercados | WhatsApp | Fora | Pedido por WhatsApp e Instagram, sem catálogo público com preço. |
| Assaí | App, Mercado Livre, iFood | Fora | Sem e-commerce próprio com preço por loja. |
| Carrefour, Supermercados BH, Guanabara, Mundial, Prezunic, Super Rede, Vila Nova, Bahamas, Max, Tenda | — | Fora | Nenhuma loja dessas redes encontrada em Volta Redonda; do Grupo Carrefour, só o Atacadão. |

### Mercados de Barra Mansa pesquisados em 31/10/2026

Mesma regra de entrada. A cidade já estava no banco desde a `V3`. Nas redes VipCommerce, cada unidade da loja online é um centro de distribuição com CNPJ, endereço e `ativo`. Foi lida a lista de todos os centros de cada rede (os de retirada da filial e os ids de 1 a 50), com a mesma sessão anônima que o próprio site abre. Só entra o centro ativo com cidade Barra Mansa.

| Mercado / unidade | Plataforma | Situação | Motivo |
| --- | --- | --- | --- |
| Bramil PV11, Av. Domingos Mariano, 485, Centro | VipCommerce, organização 53 / filial 1 / CD 23, CNPJ 32296378002033 | **Coletado** (`bramil_barra_mansa_centro`) | Ativo e com retirada na loja online. |
| Pérola Ano Bom, Av. Presidente Kennedy, 833 | VipCommerce, organização 329 / filial 1 / CD 2, CNPJ 07954309000321 | **Coletado** (`perola_ano_bom`) | Ativo e com retirada na loja online. |
| Royal Barra Mansa, Av. Vereador Hamilton Reis Alves, 1391, Jardim Boa Vista | VipCommerce, organização 255 / CD 6, CNPJ 17659742000207 | Fora | O centro existe na loja online, mas está desativado (`ativo = false`). Pode entrar quando for ativado; o Royal tem coletor próprio (`RoyalClient`), que hoje só conhece o Retiro. |
| Spani | VipCommerce | Fora | Nenhum dos 43 centros da rede é de Barra Mansa. A unidade mais próxima fora de Volta Redonda é Resende (CD 7). |
| Atacadão | VTEX | Fora | O CEP do Centro de Barra Mansa (27310-060) é atendido pelo vendedor `atacadaobr815`, o São Geraldo de Volta Redonda, já ativo. Não há vendedor de Barra Mansa. |
| Supermarket (Av. Domingos Mariano, 149), Assaí e mercados de bairro | iFood, encartes | Fora | Sem loja online própria com preço. |

**Resende (11/2026):** o Spani Resende (CD 7, Av. Dorival Marcondes Godoy, 594 - Paraíso, CNPJ 05868574001252) entra com o mesmo coletor VipCommerce de Volta Redonda (`spani_resende`), conferindo CNPJ e cidade da unidade a cada coleta. É o primeiro mercado da cidade; a cidade aparece no site quando a primeira coleta grava preços.

Os coletores das duas unidades são os mesmos `VipStoreCollector` de Volta Redonda, com a cidade na definição (`ServedCity`). Fonte e rede são compartilhadas com a unidade de Volta Redonda; a loja, o código do coletor e a referência de cada preço são próprios.

### Barra Mansa: mercados sem loja online (03/11/2026, retirados em 27/11/2026)

A lista da própria VipCommerce para Barra Mansa traz só Bramil, Pérola e Royal (desativado); a lista "Compre Online" do Supermarket não tem Barra Mansa; não há Nagumo, Hortifruti nem Assaí na cidade. A `V52` chegou a cadastrar cinco mercados físicos (Supermarket Centro, Royal Jardim Boa Vista, MAX Goiabal, Pingo de Mel e Bom Jesus) para receber preço anotado na loja; a `V60` os apagou junto com essa regra. Se o Royal ativar o CD 6 na loja online, a unidade pode entrar com um coletor.

### VipCommerce fora do ar desde 25/11/2026

Desde a coleta das 6h de 25/11/2026, a API da VipCommerce responde HTTP 403 ao servidor do Gomo nas sete lojas que dependem dela: Bramil (Santo Agostinho e Centro), Pérola (Água Limpa e Ano Bom), Spani (Volta Redonda e Resende) e Royal Retiro. Os logs mostram o erro já na consulta `/organizacoes/filiais/dominio/...`. Em 01/12/2026, uma consulta feita de outra rede recebeu 403 no login das quatro redes.

Os preços dessas lojas venceram, e elas saíram das comparações. O 403 é tratado como recusa de acesso: o Gomo não troca a identificação nem usa proxy ou navegador para contorná-lo. A volta depende de autorização da VipCommerce ou das redes. Com o banco vazio, as fontes ativas continuam sendo consultadas depois da carga dos snapshots, inclusive estas.

Conferido em 08/12/2026: a tentativa diária das 6h continua recebendo 403 da Azion na primeira consulta, nas sete lojas. Os domínios `bramilemcasa.com.br`, `perolasupermercados.com.br`, `spanionline.com.br` e `royalsupermercados.com.br` ainda apontam para os servidores da VipCommerce, então nenhuma das redes abriu loja própria em outra plataforma. A importação semanal de domingo às 3h também tentava essas lojas, e a rodada das 6h repetia a tentativa; agora uma recusa na importação semanal vale para o resto do dia. As três lojas da Instabuy (365, Venturão Valença e Venturão Barra do Piraí) seguem com o coletor desligado desde a recusa de 02/12/2026.

### Hortifruti e o robots.txt (24/12/2026)

O `robots.txt` de `www.hortifruti.com.br`, com `Last-Modified` de 22/12/2026, tem no grupo `User-agent: *`, que vale para o coletor, as linhas `Allow: /` e `Disallow: /*?*`. Vale a regra mais específica, então todo endereço com `?` está proibido.

| Endereço que o coletor pede | Situação |
| --- | --- |
| `/api/graphql?operationName=ClientPickupPointsQuery&...` (confirma a unidade) | Proibido |
| `/api/graphql?operationName=GetSellersByPostalCodeQuery&...` (confirma a região) | Proibido |
| `/api/graphql?operationName=ClientManyProductsQuery&...` (todos os preços) | Proibido |
| 13 páginas de categoria, como `/bebidas` | Permitido |
| `/_next/static/*.js` (só quando o site troca as consultas) | Permitido |

As páginas permitidas não servem de fonte. Categoria e produto saem do servidor com `regionId` vazio e só com o vendedor `1`, o padrão do site, e nunca com `hortifrutibraterradohf`. Cada categoria traz só 12 itens; o resto depende da consulta proibida. O sitemap não tem página de loja nem de cidade, e a página `/encarte` não cita o Aterrado.

O preço padrão também não é o do Aterrado. Dos 155 itens lidos nas 13 categorias, 87 tinham preço no Gomo (coleta de 23/12/2026, 18h) e 8 eram diferentes: Lombo de Bacalhau Riberalves 800g, R$ 249,99 no padrão e R$ 189,99 no Aterrado; Filé Mignon sem Cordão, R$ 191,84 e R$ 223,84. Parte da diferença pode vir do intervalo entre as leituras, mas a página não permite provar de qual loja é o preço.

Mandar a mesma consulta por `POST`, codificar o `?` ou usar outro endereço da plataforma seria contornar a regra, e não foi tentado. O coletor só volta a ser permitido se o site liberar a consulta, publicar o preço da unidade em página sem `?` ou der autorização.

### Mercados pesquisados em 01/12/2026

Varredura de Volta Redonda, Barra Mansa, Resende, Barra do Piraí e Valença, com mercados de bairro. Catálogo pequeno (uns 50 itens de compra) passou a valer, então os descartes antigos por tamanho foram revistos. A regra de entrada não mudou.

| Cidade | Mercado / unidade | Site / plataforma | Situação | Motivo e evidência |
| --- | --- | --- | --- | --- |
| Resende | Atacadão, Av. Francisco Fortes Filho, 5, Jardim Aliança | atacadao.com.br (VTEX), vendedor `atacadaobr207` | **Adicionado** (`atacadao_resende_online`) | Os CEPs 27525-598 e 27511-000 têm só esse vendedor; `store-info` confirma nome, endereço e CEP. Os 17 departamentos somam 7.177 registros, e na primeira página de cada um todos os preços são dele. O coletor completo, rodado no site real em 01/12/2026 sem gravar no banco, trouxe 7.052 produtos, sem avisos. Os 125 que faltam são de mercearia: o departamento informa 1.921, mas as subcategorias do menu, usadas quando há mais de 1.000 registros, somam 1.796. Depois da correção, o coletor também lê as páginas do departamento, até o limite de 1.000. A leitura real só da mercearia trouxe 1.873 (+77), em cerca de 95 s a mais. Os 48 restantes geram aviso e deixam a coleta `PARTIAL`, sem impedir a atualização dos preços. |
| Barra Mansa | Açougue Rezende, Av. Cristiano dos Reis Meireles Filho, 530, Vista Alegre | [acouguerezende.ola.click](https://acouguerezende.ola.click) (OlaClick); até 10/12/2026, acouguerezende.com | **Adicionado** (`rezende_vista_alegre`) | Loja própria, "carnes e mercearia". A página publica endereço e preços, e o `robots.txt` só bloqueia carrinho, pagamento, rastreio e `/health`. 455 ofertas lidas e 6 descartadas. |
| Resende, Barra Mansa, Barra do Piraí e Valença | Novas unidades de Bramil, Pérola, Spani e Royal | VipCommerce | Pendente | Bramil Barra do Piraí (CD 21) e Valença (CD 22) apareceram na lista de 31/10/2026, mas falta confirmar CNPJ, `ativo` e preços. O Royal abriu a loja da Estamparia (Barra Mansa) em 10/2026 e tem loja em Resende. Em 01/12/2026, o responsável rodou a consulta das unidades, e as quatro redes responderam HTTP 403 em `/auth/loja/login`. Isso foi tratado como bloqueio: a consulta não foi repetida nem contornada. |
| Barra do Piraí | Venturão, Rua João Pessoa, 361 | [DeliveryOn](https://web.deliveryon.com.br/cardapio/venturao) | Fora (preços de 2024, conferido em 02/12/2026) | A página pública tem 6.447 itens com preço, mas o DeliveryOn é um app com várias lojas e o site do Venturão não aponta para ele. O sitemap informa a última alteração em 13/08/2024. Em 02/12/2026 os mesmos produtos foram comparados com os preços do dia no Gomo: Açúcar Cristal Coagro 5kg a R$ 20,95 (R$ 16,90 no Atacadão São Geraldo), arroz tipo 1 5kg a partir de R$ 31,90 (R$ 15,90 a R$ 20,90 hoje), feijão carioca 1kg de R$ 9,85 a R$ 12,25 (R$ 4,49 a R$ 10,99 hoje) e Óleo de Soja Soya 900ml a R$ 6,39 (R$ 7,39 a R$ 9,59 hoje). O que barateou desde 2024 está mais caro na página, e o que encareceu está mais barato: os preços são os de 2024. |
| Valença | Mercadinho Delivery, Praça Balbina Fonseca, 7, Centro (132 itens), e Hortifruti do Julinho Leve Mais, Rua do Barroso, 150 (31) | [DeliveryOn](https://web.deliveryon.com.br/cardapio/mercadinho) ([Julinho](https://web.deliveryon.com.br/cardapio/mercearialevemais)) | **Adicionado em 02/12/2026** (`mercadinho_delivery_valenca`, `hortifruti_julinho_valenca`) | A única loja online encontrada é no DeliveryOn, aceita pelo responsável em 02/12/2026. A leitura real trouxe 132 e 29 itens; as 2 uvas em bandeja com peso aproximado ficaram de fora. O `lastmod` do sitemap é 04/06/2025 no Mercadinho e 18/09/2026 no Julinho: é a data da página, não do preço, e o do Mercadinho pode indicar preços antigos. |
| Barra do Piraí | Padaria Vitória, Rua Aureliano Garcia, 244, Centro | [DeliveryOn](https://web.deliveryon.com.br/cardapio/vitoria) | **Adicionado em 02/12/2026** (`padaria_vitoria_barra_do_pirai`) | Está cadastrada como padaria, mas tem 1.516 itens, com cereais, hortifruti, frios, limpeza e higiene. A leitura real trouxe 1.511; ficaram de fora 2 nomes repetidos com preços diferentes (Toddy Pote 370g e um Schweppes). `lastmod` de 11/11/2026 no sitemap. |
| Barra Mansa | 365, Beira Rio, Bramil, Chave de Ouro, Empório da Proteína, Panamil, Royale, Supermarket e Verj | [Pague Bem Menos](https://paguebemmenos.barramansa.rj.gov.br/), da Prefeitura | Fora (decisão do usuário de 02/12/2026) | Não é a loja do mercado. O site diz que os próprios supermercados inserem os preços e que o Procon fiscaliza. A imprensa local fala em atualização diária até as 9h, mas a página não mostra a data. O `robots.txt` libera o acesso. A página mostra só o menor preço de cada um dos 50 produtos; o filtro por mercado apenas esconde cartões, sem lista completa de nenhum mercado. Na leitura de 02/12/2026: Beira Rio 15 itens (uma lista para as lojas de Ano Bom, Centro, Praça da Preguiça, Vila Nova e Boa Sorte), Bramil Centro 8, Empório da Proteína (Monte Cristo) 8, Royale (Jardim Boa Vista) 7, Verj 6 (sem bairro), e 365, Chave de Ouro, Panamil e Supermarket nenhum. Em 01/12 eram 53 preços, de 1 a 15 por mercado. Todos ficam muito abaixo dos ~50 itens, e cada item publicado é, por definição, o mais barato do dia, o que faria esses mercados parecerem mais baratos do que são. O Bramil Centro provavelmente é a loja que o Gomo já tem pela VipCommerce. O coletor não foi escrito. |
| Barra do Piraí e Valença | Casa do Arroz | hsc.deliveryon.com.br, Bnex | Fora | O endereço da loja no DeliveryOn responde "temporariamente indisponível"; a Bnex é só a área do cliente. |
| Valença | Venturão, Av. Nilo Peçanha, 331 no site oficial e 341 no resumo da loja | venturao.instabuy.app.br | Fora: a loja recusou o coletor com HTTP 403 em 02/12/2026 (coletor `instabuy` pronto, desligado por `INSTABUY_ENABLED=false`) | O responsável salvou a página inicial no próprio navegador; a página traz CNPJ, razão social e endereço da unidade, e os preços vêm com promoções válidas até 03 a 07/12/2026. O coletor lê só os dados que o servidor manda no HTML (início, /cat, /sub e páginas seguintes), uma vez por dia, e nunca pede /next_api/, /pesquisar nem /listas/, que o robots.txt fecha para todos. Nenhuma sessão da Claude abriu as lojas. A cobertura do catálogo só será conhecida na primeira coleta real. |
| Barra do Piraí | Venturão, Rua João Pessoa, 361 | venturao2.instabuy.app.br | Fora: a loja recusou o coletor com HTTP 403 em 02/12/2026 (coletor `instabuy` pronto, desligado por `INSTABUY_ENABLED=false`) | O responsável salvou a página inicial no próprio navegador; a página traz CNPJ, razão social e endereço da unidade, e os preços vêm com promoções válidas até 03 a 07/12/2026. O coletor lê só os dados que o servidor manda no HTML (início, /cat, /sub e páginas seguintes), uma vez por dia, e nunca pede /next_api/, /pesquisar nem /listas/, que o robots.txt fecha para todos. Nenhuma sessão da Claude abriu as lojas. A cobertura do catálogo só será conhecida na primeira coleta real. |
| Resende | Alegria | supermercadoalegria.com.br | Fora | Site em manutenção, sem loja online. |
| Resende | Máximo (Jardim Jalisco e Morada da Colina) | maximosupermercados.com.br | Fora | Anuncia televendas "em breve", sem catálogo. |
| Resende | Dom Atacadista | — | Fora | Nenhuma loja online encontrada. |
| Volta Redonda | Açougue Padrão, Av. Nossa Senhora do Amparo, 758, Voldac | acouguepadrao.dvstore.com.br (DeliveryVip) | Entra (decisão de 02/12/2026, coletor `deliveryvip`) | A unidade está confirmada: a página da loja e o diretório Solutudo trazem o mesmo endereço. O responsável aceita o açougue, com "Açougue" no nome, se os preços forem atuais, e isso ainda não está provado. Os preços são os da vitrine de pedidos. Na consulta, a loja estava fechada, e nenhum pedido foi testado. O `lastmod` do sitemap é a data da página do produto, sem dizer o que mudou: não é a data do preço. Simulação com as páginas salvas em 01/12/2026, sem kits, peso aproximado, preço "a partir de" e item sem medida clara: entrariam 34 itens, 2 deles carnes (com data de 01/09/2026); as outras 14 carnes e itens da casa têm peso aproximado. Só 1 dos 34 (um tempero) tem data a partir de 02/09/2026, os últimos 90 dias. O `robots.txt` não tem regras. |
| Volta Redonda | Loja do Zé, Rua 44, 15, Vila Santa Cecília | [lojadozevr.com.br](https://www.lojadozevr.com.br/), com link para cardapi.us/lojadoze | Fora por enquanto | O site do mercado aponta para a loja online, mas ela responde "Site temporariamente desabilitado". Vale conferir de novo. |
| Volta Redonda | Paiva, São Lucas | paivasupermercado.com.br (SiteMercado) | Fora | O domínio leva a uma página do SiteMercado que responde 404. |
| Barra Mansa | Açougue Dois Amigos | WhatsApp | Fora | Carnes e mercearia, mas o pedido é por WhatsApp, sem catálogo. |
| Barra Mansa | 2 Irmãos Hortifruti, Rod. Pres. Getúlio Vargas, 1290, Santa Clara | [InstaDelivery](https://instadelivery.com.br/2irmaoshortifruti) | Entra (decisão de 02/12/2026, coletor `instadelivery`) | O responsável aceita loja com página própria no InstaDelivery só com prova de que a página é do mercado. Os 87 itens têm preço, com alterações até 26/11/2026. Mas as buscas pelo telefone, pelo endereço e pelo nome não acharam fonte independente (o perfil parecido no Instagram é de Belo Horizonte), e a página não informa rede social. Desde 02/12/2026, item sem medida no nome (bandeja, unidade avulsa, queijo, linguiça, pão) entra com o nome e o preço da loja: no arquivo de teste, entram os 87. Esses itens não entram no "qualquer marca" de item vendido por peso ou volume, porque não dá para calcular o preço por kg. |
| Barra Mansa | 365 Supermercados, Av. Presidente Kennedy, 3360, Ano Bom | 365supermercados.com.br (Instabuy) | Fora: a loja recusou o coletor com HTTP 403 em 02/12/2026 (coletor `instabuy` pronto, desligado por `INSTABUY_ENABLED=false`) | O responsável salvou a página inicial no próprio navegador; a página traz CNPJ, razão social e endereço da unidade, e os preços vêm com promoções válidas até 03 a 07/12/2026. O coletor lê só os dados que o servidor manda no HTML (início, /cat, /sub e páginas seguintes), uma vez por dia, e nunca pede /next_api/, /pesquisar nem /listas/, que o robots.txt fecha para todos. Nenhuma sessão da Claude abriu as lojas. A cobertura do catálogo só será conhecida na primeira coleta real. |
| Volta Redonda | VM Distribuidora de Alimentos (Santo Agostinho) e R&C Distribuidora (Santa Rita do Zarur) | InstaDelivery | Fora | Não são mercados: a VM vende 34 itens, quase todos verduras e frutas já cortadas; a R&C, 106 bebidas. Os preços estão na consulta pública, então o motivo não é o tamanho. |
| Volta Redonda | Ville Conforto | villesupermercado.com.br (Mercafácil) | Fora | A loja online só tem a unidade da Sessenta, já ativa. |
| Volta Redonda | Supermee, Market Cloud, Empório Brasil | — | Fora | Os domínios não respondem (o nome não é encontrado no DNS). |
| Volta Redonda | Quitanda do Amália | Facebook | Fora | Nenhum catálogo próprio encontrado. |
| Todas | Nagumo e Hortifruti | Sites próprios | Fora | O Nagumo lista 39 lojas, só a 036 na região. Nas cinco cidades, o Hortifruti só devolve o Aterrado, inclusive no ponto "Encomendas", que fica no mesmo endereço. |
| Todas | Rede Supermarket | Site da rede | Fora | As 40 lojas do filtro "Compre Online" não incluem nenhuma das cinco cidades. |
| Barra Mansa, Barra do Piraí e Valença | Atacadão | VTEX | Fora | A consulta por CEP (27310-060, 27123-000 e 27600-000) não devolve vendedor. O CEP de São Geraldo (27253-005) também veio sem vendedor, mas a consulta direta pelo `atacadaobr815`, que o coletor já faz nesse caso, devolveu preços. |

#### O que foi pesquisado

A base por bairro é o diretório [Guia Telefone](https://www.guiatelefone.com/empresas/volta-redonda-rj/mercados-e-supermercados/supermercados), complementado pelo RadarUp em Volta Redonda. O Guia Telefone anuncia 271 registros. A primeira leitura separou só 230; depois, as 271 fichas foram abertas, e o resultado de cada uma está nas listas por cidade. Nesta tabela, "registros" e "base" se referem à primeira leitura. Há cadastros antigos e empresas que não são mercado. **Estar na lista não significa que o site de cada empresa foi conferido.** As buscas na web usaram nomes e bairros escolhidos dessa base, com termos como "mercado", "mercearia", "hortifruti", "açougue", "pedido online", "loja virtual", "cardápio digital" e "delivery". Em buscas com vários bairros, a ferramenta às vezes ignorou os operadores, então "buscado" não garante um resultado específico para cada bairro.

| Cidade | Base do diretório | Bairros e nomes buscados na web | Bairros da base sem busca específica |
| --- | --- | --- | --- |
| Volta Redonda | 92 fichas (76 registros distintos na primeira leitura, em 31 bairros) | Retiro, Santo Agostinho, São Luiz, São João, Água Limpa, Três Poços, Vila Mury, Ponte Alta, Conforto, Eucaliptal, Jardim Amália, Laranjal, Niterói, Aterrado, Vila Americana, Vila Santa Cecília, Siderópolis, Vila Rica, Santa Cruz, Belmonte, Siderlândia, Jardim Belvedere e Padre Josimo. Por nome: Da Hora, Poupe, Real, Maravilha, Baruc, Sensor, Empório Brasil, Diga, Opção, Rei das Frutas, Ponta Leste, Jornada de Luz, Mercado da Vila, Cafezal, Armazém 239, Pabitti, Rei da Economia, Baratinho, Fluminense, Coqueiral, Mercado Popular, Super Rei, Empório Estrela, Market Cloud, Supermee e Quitanda do Amália | Morro da Conquista, Jardim Normândia e Santa Rita de Cássia. São Geraldo, São Cristóvão, Dom Bosco, Voldac, São Lucas, Monte Castelo, Jardim Europa, Minerlândia, Vila Brasília, Açude II, Aero Clube, Sessenta e Santa Rita do Zarur entraram só em buscas com vários bairros. A ferramenta deixou de fora Dom Bosco e São Cristóvão numa delas e, em outra, manteve só Minerlândia; nenhuma trouxe loja online nova |
| Barra Mansa | 59 registros em 21 bairros | Centro, Ano Bom, Vista Alegre, Boa Sorte, Vila Maria, Santa Clara, Saudade, Vila Nova e Colônia. Por nome: Barracompras, Rede Mais, Rede Somar, Compre Bem, Dois Amigos e Delicatto | Água Comprida, Morada do Vale, Jardim Boa Vista, Santa Izabel, Cantagalo, Vila Orlandélia e Piteiras. Vila Independência, Bocaininha, Monte Cristo, São Luiz, Cotiara e São Pedro entraram numa busca só, que a ferramenta encurtou, sem loja nova. Os nomes 365, Beira Rio, Chave de Ouro, Empório da Proteína, Panamil e Verj também foram pesquisados em grupo, sem achar loja; uma busca individual posterior achou a do 365 |
| Resende | 33 registros em 14 bairros | Cidade Alegria, Manejo, Paraíso, Nova Liberdade, Campos Elíseos, Surubi e Jardim Jalisco. Por nome: Máximo, Dom, Alegria, Cegil (material de construção, não é mercado), Murakami, Bonnavitta, São Sebastião, Nikkey e Gouveia | Centro, Boca do Leão, São Caetano e Santo Amaro. Santa Isabel, Cabral, Vila Julieta, Itapuca, Liberdade e Fazenda da Barra entraram numa busca só; ela só trouxe o Panamil, sem site listado |
| Barra do Piraí | 12 registros em 3 bairros | Centro, Muqueca, Matadouro, Vila Suíça, Califórnia e Ipiabas. Por nome: Venturão, Casa do Arroz, Rossi e Serve Bem (material de construção, não é mercado) | Nenhum da base; os outros bairros da cidade não foram buscados |
| Valença | 50 registros em 29 campos de bairro, alguns repetidos ou com número no lugar do nome | Busca pela cidade inteira. Por nome: Venturão, Casa do Arroz, Jopag, Diva (Cambota), Ventura, Vadinho e Mervale | Osório, Biquinha, Barroso, Carambita, João Bonito, Conservatória e Juparanã entraram numa busca só, que só cobriu parte deles e não trouxe loja nova. Os outros bairros e distritos não tiveram busca específica |

| Plataforma | Como foi pesquisada | Limite |
| --- | --- | --- |
| DeliveryOn (aceito pelo responsável em 02/12/2026) | Nomes do sitemap com 1.196 endereços; 22 páginas além do Venturão foram abertas | Mercados com nome incomum podem ter ficado de fora. |
| InstaDelivery | Lojas listadas no portal das cinco cidades, filtradas pelo nome; consulta pública de 3 lojas | O portal pode não listar todas as lojas. |
| MenuDino | Vitrines das cinco cidades | Só as lojas da primeira página; o único empório visto vende bebidas (Resende). |
| OlaClick | Buscas no domínio e endereços de quatro lojas sem cidade na busca | Uma é de Campinas; as outras três não publicam o endereço no HTML. |
| Anota AI | Nomes dos três sitemaps, com 90.721 lojas | O `robots.txt` só libera `/loja/`, os sitemaps e arquivos do site, e as páginas de loja abertas não trazem cidade nem itens. A API não foi consultada. O único nome da região com palavra de alimentos é a Delicatto BM, não confirmada como mercado. |
| Cardapi.us, Goomer, Neemo, DeliveryVip, Instabuy e SiteMercado | Buscas restritas aos domínios das plataformas (nem todas na mesma busca) | Sem lista por cidade. Nenhum mercado novo confirmado além dos casos da tabela acima. |
| Mercafácil | Unidades publicadas por Pame e Ville, mais buscas na web | Sem lista por cidade; as unidades já estão ativas. |
| VTEX (Atacadão) | CEPs das cinco cidades | Um CEP por cidade, exceto Resende (dois). |
| VipCommerce | Unidades de Bramil, Pérola, Spani e Royal, consultadas pelo responsável em 01/12/2026 | HTTP 403 em `/auth/loja/login` nas quatro redes. A lista não foi lida, e Bramil CD 21 e CD 22 continuam pendentes. |
| Instabuy e outras plataformas (segunda rodada) | 24 buscas no total, sem abrir as lojas: por cidade, tipo de mercado e nome. Na Instabuy, o grupo com outras plataformas (Mercadapp, oSuper, Bnex e Delivery Direto) e buscas próprias. Em grupo: Kyte, Nuvemshop, Loja Integrada, Vendizap, Stoqui, CardápioWeb, WhatsMenu, Saipos, Yooga, pedir.delivery, SiteMercado, Mercafácil, Supermercado Now, MeuCarrinho e Neemo | Achou o 365 e as duas lojas do Venturão; nenhum candidato em Volta Redonda ou Resende. Buscas em grupo podem esconder lojas, e os 43 nomes de Volta Redonda sem busca não foram pesquisados. |
| Nuvemshop e Kyte | Só como termos em uma busca por mercados de Volta Redonda e Barra Mansa | Não foram pesquisadas por domínio. |

#### Volta Redonda: as 92 fichas do Guia Telefone

As 92 fichas abertas em 01/12/2026 não trazem site. O extrator anterior separou 76 porque juntava registros repetidos e perdia alguns. Nenhuma ficha levou a uma loja online nova. Não achar uma loja na busca **não prova que ela não venda online**: mercado pequeno quase não aparece na web.

| Resultado | Fichas |
| --- | --- |
| Descartadas pelo nome, por não indicar mercado (8) | Rei das Utilidades do Lar; Pha Comércio & Representações; Paulo'S Bar; Bar Max; Paddle de Volta Redonda; Armazém Beer; Gold Limp; Peniel Music |
| Floresta (Rede Supermarket) ou endereço que hoje aparece como loja de rede já avaliada: Royal ou Supermarket (7) | Floresta Comércio e Indústria (Rodovia Tancredo Neves, 1001 São Geraldo); Naomi Comércio de Alimentos (Avenida Paulo de Frontin, 669 Aterrado); Poupe; Hipermercado Extra; Floresta Comércio e Indústria (Rodovia Lúcio Meira, 11000 - km-11 Dom Bosco); Floresta Comércio e Indústria (Rua Manuel Eduardo M Sousa, 49 São Lucas); Floresta Comércio e Indústria (Avenida Sávio Cota de Almeida Gama, 2095 Retiro) |
| Nome ou endereço achado em outra fonte, sem loja online encontrada (14). O endereço do Empório Eucaliptal também aparece como Supermee, e o da Lordy, como Maravilha | Mercado da Vila; Empório Estrela do São Luiz; Mercado Fluminense; Rei da Economia; Empório Brasil; Armazém 239; Pabitti Supermercado; Mercado Siderladia; Empório Eucaliptal Comércio de Cereais; Da Hora Supermercado; Dueto Armazém; Lordy Comércio de Alimentos Ltda M e; Mercearia Manacás Verduras e Frutas; Mercado Opção |
| Não deu para confirmar: buscadas pelo nome, sozinhas ou em grupo, sem achar a loja da ficha (20) | Padaria e Confeitaria Super Pão; Chave de Ouro; Coqueiral Hort-Frut; Armarinho e Minimercado São Cristóvão; Mercado Jornada de Luz; Mercearia Ideal; Mercearia e Distribuidora Água da Serra; Mercearia Rainha da Vila Americana; Mercadinho Amigo Ltda M e; Mercado Baratinho; Mercearia Bernardo; Mercado Cafezal; Cereais Irmãos Thuler; Ponta Leste Mercearia e Açougue; Mini Mercado Lance Latti; Rei das Frutas; Mercearia Rio Araguaia; Mercado Sideropolis; Mercadinho Joan; Mercadinho Guthier |
| Não deu para confirmar: sem busca pelo nome da ficha, quase sempre nome de pessoa ou empresa, endereço de apartamento ou casa, ou mercearia pequena (43) | A C Barros e Cia; Mercearia Dom Bosco; Cleria Alves Vieira; G G Tavares; Mercearia Maris Ltda M e; Adriana M F de Andrade Bar e Mercearia; César Fernandes Alves Abrantes; J e R Ruback Produtos Alimentícios; Mercearia Vale Verde de Volta Redonda; José Carmo de Azevedo; Bar e Mercearia Garcia Laurindo; G & a Bar e Mercearia; Padaria Pão Gostoso; J a Teixeira Mercearia; José Augusto Magalhães; Mercearia do Jacaré; Fábio Moreira Soares; Georgete Martins Gonçalves; Adriana de Souza Freitas; Luiz Pedro Filho; Martins Spínola Carvalho; Dois Amigos; Dabliu Comércio de Batatas; Folha; Depósito de Leite; M J G de Freitas; Mercearia 3.250; Mercearia Casa de Pedra de Volta Redonda; Mercearia Freguês Amigo; Mercearia Reis & Las Casas; Mercearia Super; Diogo Rodrigues de Souza; Cezário Oliveira Mercearia; Paulo Roberto da Cunha; Casa Rodal; M Medina Barbosa; Cleide Oliveira Isaías; Derci Pereira Lemos; Gisele Aparecida dos Santos das Neves Mercearia; G Monteiro e Filho; A Carlos Fonseca; Pão Pão e Arroz; Naomi Comércio de Alimentos (Avenida Antônio de Almeida, 1927 Retiro) |

#### Barra Mansa, Valença, Resende e Barra do Piraí: as fichas do Guia Telefone

As 179 fichas, abertas em 01/12/2026, não trazem site. A busca na web ficou nos nomes reconhecíveis de loja, e os nomes sem busca estão listados. Nenhuma ficha levou a uma loja online nova. Em buscas com mais de um nome, a ferramenta pode ter pesquisado só um deles. Como em Volta Redonda, não achar uma loja **não prova que ela não venda online**.

| Barra Mansa: 73 fichas | Nomes |
| --- | --- |
| Descartadas pelo nome, por não indicar mercado (9) | Bar Claizis Ômega; Limpepel Comércio de Material de Limpeza; Barra Sul Embalagens; Celestecenter Comercial; J F Auto Peças Ltda; Brucutu Bar Ltda M e; José de Jesus de Souza Fausto Bar; Barrashop Magazine; Araújo Serviços e Vendas Ambulantes |
| Rede já avaliada: Bramil, Rede Supermarket ou Casa do Arroz (2) | Cereais Bramil; Floresta Comércio e Indústria |
| Nome achado em outra fonte, sem loja online encontrada (1) | Barracompras Supermercado |
| Não deu para confirmar: buscadas pelo nome, sozinhas ou em grupo, sem achar a loja da ficha (10) | Armazém Socorro (Rua Aldrovando de Oliveira, 160 - ap-1001 Ano Bom); Rede Mais (Rua São José, 211 Santa Izabel); Rede Mais (Rua Duque Caxias, 244 - LJ Centro); Real Econômico Armazém; Rede Somar; Mercado Bom Preço; Armazém Socorro (Rua Izimbardo Peixoto, 144 Centro); Atacado e Distribuidora de Frios da Vila; Mercadinho Empório; Pague Pouco |
| Não deu para confirmar: sem busca pelo nome da ficha (51) | Bar e Mercearia da Amizade; Clb da Silva Supermercado; Mini Mercado Viva Bem; Antônio Nardeli Sobrinho; A C Franco Mercado; Asmc Mini Mercado; Armando Raimundo; Armazém Lavoura do Vale; Coisas da Roca; Elias Carvalho Cardoso; J Alves Rocha; Dimel Distribuidora de Cereais; Mini Mercado Confiança; Bmcmc Minimercado; Paulino Moreira Pinto; Rlm Almeida; Adriano Paschoal Mercearia M e; Alexandre José Silva; Antônio Diniz do Nascimento; Atacadão Novaes 2009; D Parma; C dos Santos Paiva M e; Cereais Estrela Monte Cristo; Carla Calzolari Acuna; Dudu Mercearia; Mercearia Tupinambá; Osvaldo Francisco da Silva; Bar e Mercearia Carvalho; Carlos e Vagner Mercearia; José Carlos Guimarães; A Silva Supermercado; Disc Expresso; J Roberto de Oliveira; Comércio de Frios Rique; J a de Siqueira & Irmãos Ltda M e; R Siqueira de Carvalho Mercearia; Marcos Adriano Chaves; Mac Aldi de Barra Mansa Mercearia; José Moacir Pires; J G Batista Armazém; Naomi Comércio de Alimentos; Cebama Cereais Barra Mansa; Maria dos Reis Nunes Almeida; Frilat; Mercearia da Família; Geraldo de Oliveira Aniceto; Mercearia Monte Cristo; A F Pereira Mercearia; Mauro Sérgio Cardoso; Albino da Cunha Barros; Cambraia Rocha Comércio de Cereais |

| Valença: 51 fichas | Nomes |
| --- | --- |
| Descartadas pelo nome, por não indicar mercado (3) | Bar Barrozete; Performace Sem Limites; Peixaria Millena |
| Nome achado em outra fonte, sem loja online encontrada (6) | Diva Supermercado; Mervale; Cereais Aliança de Valença; D M Diniz Mercearia; Mercearia e Padaria Cerejinha; Mercearia e Padaria Jopag |
| Não deu para confirmar: buscadas pelo nome, sozinhas ou em grupo, sem achar a loja da ficha (2) | Mercado Ventura; Jumbo Mercearia |
| Não deu para confirmar: sem busca pelo nome da ficha (40) | L R Lopes Mercearia Bar Padaria; J. Márcio de a. Freitas - Mercearia; Selecta Doces; Mano'S de Osório Mercearia; Padaria Novo Sabor; Maria José Grijo; Canta Galo; Mercadinho Leny; J.G.Solucao; Leonardo Vasconcellos; Cristina e. Fialho; Casa São Cipriano; A Volta do Tião da Manilha Bar e Mercearia; Comercial Modelo; Delicias,Sonata de Amor; Mercearia Monte D'Ouro; Mercearia Sul Valenciana (Estrada Valença Pentagna, 3206 Ponte Funda); S de Almeida Moura Mercearia; Nova Mercearia do Carambita; Mercearia da Varginha; Mercearia Sul Valenciana (Estrada Valença Pentagna, 3206 - AP 101 Ozório); Maria Aparecida Franco; L S Resende Mercearia; Nivalda Aparecida da Silva; Jugus; Mercearia Carvalho; Mercearia Cambota; Mercadinho Francisquinha; Guimarães e Bueno; Brazilian Spirit; Rimulo & Dionízio Ltda M e; Mercearia Maranata; Mara Ester Camargo da Silva; Alyadine Moreira Bitaraes Rodegheri; Jarcy de Paula Campos; Marcelo de Souza Vivas; Ferpal; Dodo Portugal Sabor; Mini Mercado Master; Mercearia São Fernando |

| Resende: 38 fichas | Nomes |
| --- | --- |
| Descartadas pelo nome, por não indicar mercado (2) | Casa de Ração Amigo Bicho; Badini Bar |
| Rede já avaliada: Bramil, Rede Supermarket ou Casa do Arroz (1) | Floresta Comércio e Indústria |
| Nome achado em outra fonte, sem loja online encontrada (8) | Hortifruti Murakami Ltda; Mercado Bonnavitta; Cereais Panamil de São Caetano; Cereais Panamil de Resende; Mercado Gouveia do Paraíso Comércio de Gêneros Alimentícios; Comercial Santa Isabel; Frutaria Nikkey; Mini Mercado Nova Era |
| Não deu para confirmar: buscadas pelo nome, sozinhas ou em grupo, sem achar a loja da ficha (3) | Mercado São Sebastião; Mercado Ideal; Mercado São Caetano |
| Não deu para confirmar: sem busca pelo nome da ficha (24) | A a M D Mercearia; Armazém Greyce Kely; M M T Mercearia; Compre Bem; Neide Rimis da Silva Minimercado; Denise V B de Andrade Mercearia; Cereais Alambari de Resende Ltda M e; Bar e Mercearia Agulhas Negras; Bar e Mercearia Joia do Paraíso; Lair Dias Silva; A Fornecedora; Comércio e Distribuidora de Alimentos Cng; Mercearia Santa Eny; Aristides Rodrigues de Paula; Flávio Gomes Sandi; Cereais São José; Comercial Popo; Ebenézer Comércio de Gêneros Alimentícios; Padaria e Costelão Gonçalves e Diniz; Nova Resende Comércio de Produtos Alimentícios; Flamar Distribuidora de Alimentos; Sebastião Francisco de Jesus; B S Quinane; Osvaldo e Glória Mercearia |

| Barra do Piraí: 17 fichas | Nomes |
| --- | --- |
| Rede já avaliada: Bramil, Rede Supermarket ou Casa do Arroz (2) | Casa do Arroz (Praça Nilo Peçanha, 115 Centro); Casa do Arroz (Rua Paulo de Frontin, 32 - 1 A 6 SS 28 Centro) |
| Não deu para confirmar: buscadas pelo nome, sozinhas ou em grupo, sem achar a loja da ficha (2) | Armazém Irmãos Pinheiro; Casa do Biscoito |
| Não deu para confirmar: sem busca pelo nome da ficha (13) | Casa do Doce, Balas e Biscoitos; José Carlos Thommen Dobele; Mini-Mercado 14; Isabel e Elena; M . L. Ribeiro Pinheiro; Dois Irmãos; Mercearia Oliveira Pereira; Ronele; Mercearia Farias; Sabrosa; J S T Santos; Mercearia da Casa; Mercearia Rio |

**Decisões de 02/12/2026.** O responsável reverteu as recusas do dia anterior: Açougue Padrão e 2 Irmãos entram, porque uma página de loja com preço atualizado dificilmente não é do próprio mercado. A chave Pix publicada pelo 2 Irmãos é o CNPJ 44.781.129/0001-50. Os dois coletores publicavam só item com base de preço clara (kg ou medida no nome). No mesmo dia, o 2 Irmãos passou a publicar também bandeja e unidade avulsa com o preço da loja; peso aproximado continua de fora nos dois. DeliveryOn entra com Padaria Vitória, Mercadinho Delivery e Hortifruti do Julinho. O Pague Bem Menos fica de fora por decisão do responsável: o site mostra só o menor preço de cada produto, nenhum mercado chega a 50 itens e todos pareceriam mais baratos do que são (ver a linha dessa fonte).

**Decisões de 01/12/2026.** Pague Bem Menos e DeliveryOn ficam de fora; as linhas "Pendente" deles na tabela são o registro da pesquisa. Aceitar uma página própria no InstaDelivery não libera agregadores de entrega.

**OlaClick.** O coletor lê a página inicial, que precisa publicar o endereço esperado, e o estado público de `/products` (`__NUXT_DATA__`). O JSON-LD da página não serve: ele só traz o preço da primeira variação, sem o tamanho (a muçarela de R$ 5,39 custa isso por 100 g). Cada variação vira um item. No produto pesado, o preço por kg é o da variação de 1 kg; sem ela, cada variação mantém a medida publicada. Item pesado sem medida, peso aproximado, sob encomenda ou sem preço é descartado com motivo. Kits e assados ficam de fora, e os destaques só repetem produtos das outras categorias. `original_price` maior que o preço indica promoção; sem data de fim, vale a regra geral de promoção sem prazo. O domínio acouguerezende.com venceu em 10/12/2026 e passou a mostrar uma página de estacionamento, e a coleta parou por falta do endereço. Desde 24/12/2026 o coletor lê acouguerezende.ola.click, que a própria loja publica como seu endereço: mesmo endereço físico, coordenadas e identificadores de produto. A leitura real desse dia trouxe 455 ofertas e 3 descartes.

<a id="deliveryon"></a>**DeliveryOn.** O DeliveryOn é um aplicativo Flutter: o cardápio é desenhado no canvas, e o JSON dele só responde com a chave embutida no aplicativo, que o Gomo não usa. O coletor lê o bloco `#seo-content` que a plataforma gera no servidor para buscadores em cada `/cardapio/<loja>`: categoria (`h2`), "nome — preço" (`h3`) e a descrição (`p`), mais o endereço do JSON-LD, que precisa ser o esperado. É uma requisição por loja, e o `robots.txt` libera tudo. Não há código do produto, foto nem preço promocional, então a referência do item é o nome normalizado. "KG" sem número no nome vira o preço de 1 kg. O tamanho da embalagem vem da descrição só quando ela traz um único tamanho ("embalagem com 1kg"). Peso aproximado e nome repetido com preços diferentes são descartados com motivo; nome repetido com o mesmo preço entra uma vez. O Venturão de Barra do Piraí no DeliveryOn fica de fora porque os preços da página são de 2024.

### Mercados pesquisados em 15/12/2026

Quatis entrou como sexta cidade, e a varredura das outras cinco foi refeita só no que mudou desde 01/12/2026: plataformas novas e lojas novas no DeliveryOn. A regra de entrada não mudou.

| Cidade | Mercado / unidade | Site / plataforma | Situação | Motivo e evidência |
| --- | --- | --- | --- | --- |
| Quatis | Estrela Supermercados, Rua Faustino Pinheiro, 140, Centro (CNPJ 10.734.089/0001-73) | [estrelaquatis.com.br](https://www.estrelaquatis.com.br/loja) (Mercafácil) | **Adicionado** (`estrela_quatis`) | Loja própria na mesma plataforma de Pame e Ville; o coletor confere id `1`, CNPJ, slug `loja` e `active` em cada página. Os diretórios trazem Av. Euclídes Alves Guimarães Cotia, 140; a loja publica Rua Faustino Pinheiro, 140, CEP 27410-970, e vale o que a loja publica. Na leitura de 15/12/2026, os 18 departamentos somam 12.284 registros. Preços do dia: Arroz Bom Prato tipo 1 5kg a R$ 19,99, Feijão Carioca Tucumã 1kg a R$ 8,99 e Farinha de Trigo Tulipa 1kg a R$ 3,79, no mesmo patamar dos mercados de Volta Redonda (arroz de R$ 15,90 a R$ 20,90 em 02/12), e não no de 2024. O `robots.txt` só fecha `/busca`, que o coletor não usa. A coleta completa leva uns 30 a 40 minutos, porque são cerca de 410 páginas de 30 itens. |
| Quatis | Smart Supermercado | [linktr.ee/smartsupermercado](https://linktr.ee/smartsupermercado) | Fora | O pedido é pelo WhatsApp; o app Clube Smart é programa de fidelidade da rede, sem catálogo com preço. |
| Quatis | Mercearia Reis (Mirandópolis), Mercearia Quatis (Nossa Senhora do Rosário), Mercearia Braga (Santa Bárbara), Hortifruti Quatis, Galo de Ouro | Diretórios (Solutudo, Diário Cidade, cnpj.biz) | Fora | Nenhuma loja online encontrada. As buscas por nome da cidade em DeliveryOn (sitemap com 1.206 endereços), InstaDelivery, Anota AI, OlaClick, Kyte, Loja Integrada e Instabuy não acharam nenhuma loja de Quatis. |
| Barra do Piraí | Açougue da Tereza, Travessa Assumpção, 37, Centro | [DeliveryOn](https://web.deliveryon.com.br/cardapio/acouguedatereza) | Pendente (decisão do responsável) | Apareceu no sitemap do DeliveryOn depois de 01/12/2026 (`lastmod` 11/12/2026). A leitura real com o coletor `deliveryon` trouxe 34 itens: 29 cortes de carne, linguiça e bacon sem medida no nome, 3 kits (R$ 150 a R$ 230) e carvão 2,5kg. O cardápio diz que o valor final varia com o corte, então o preço por kg não está escrito, e os kits precisariam ser excluídos. Não foi adicionado. |
| Barra do Piraí e Valença | Empório Distribuidora, MS Distribuidora, Empório Ed'Minas, Mister Kilo, Agrobi | DeliveryOn | Fora | Distribuidora de bebidas, doceria, restaurante e agropecuária: não são mercados. |
| Todas | Mercafácil | Busca por lojas da plataforma nas cinco cidades | Fora | Só Pame e Ville, que já estão ativas. |

VipCommerce e Instabuy continuam recusando o coletor (403) e não foram consultadas de novo; iFood e Pague Bem Menos continuam fora.

### Mercados pesquisados no Rio de Janeiro em 24/12/2026

Entrou a cidade do Rio de Janeiro (o município), só com redes grandes e atacados. Mercadinhos, padarias, açougues e hortifrutis pequenos ficaram de fora do levantamento. Cada site foi consultado com um nome de cliente genérico, começando pelo `robots.txt`. O preço muda de loja para loja, então cada rede entra com uma unidade só, e o nome dela aparece no Gomo.

| Rede / unidade | Site / plataforma | Situação | Motivo e evidência |
| --- | --- | --- | --- |
| Prezunic, Rua General Polidoro, 260, Botafogo (loja 731) | [prezunic.com.br](https://www.prezunic.com.br/) (VTEX) | **Adicionado** (`prezunic_botafogo`) | O `robots.txt` libera o catálogo. O CEP 22280-003 devolve uma loja só (`prezunicb731`), e o coletor confere o CEP e o número dela antes de ler. A busca regional bateu com a simulação de compra em 20 de 20 itens. Entre quatro regiões do Rio, os itens em comum (56 a 85 por par) tinham o mesmo preço; muda a disponibilidade. Leitura completa: 7.277 ofertas em 223 s, 6.692 com EAN e 474 por kg. Arroz Camil 2kg a R$ 14,29, Óleo de Soja Liza 900ml a R$ 8,79. |
| Princesa, Rua Bolívar, 34, Copacabana (CNPJ 27.833.615/0004-06) | [princesasupermercados.com.br](https://www.princesasupermercados.com.br/copacabana) (Mercafácil) | **Adicionado** (`princesa_copacabana`) | O `robots.txt` só fecha `/busca`. O coletor confere id, CNPJ, slug e `active` em cada página. A rede tem loja online também em Pechincha e Cosme Velho. Leitura completa: 2.363 ofertas em 192 s, das quais 106 traziam no nome uma marca interna da loja (`<<< INATIVO >>>`, `<<< ANALISE >>>`, `<<< MORTO >>>`), algumas com preço fictício de R$ 1.050,00; o coletor passou a recusá-las, e sobram 2.257. Arroz Tio João 1kg a R$ 9,19 (R$ 7,99 na promoção). |
| Atacadão, Av. Brasil, 3702, Benfica (loja 249) | [atacadao.com.br](https://www.atacadao.com.br/) (VTEX) | **Adicionado** (`atacadao_benfica_online`) | Mesmo coletor de São Geraldo e Resende. Fora Benfica, a rede publica Barra, Jacarepaguá, Santa Cruz, Automóvel Clube, Realengo, Guadalupe e Bangu. Leitura completa: 8.414 ofertas em 1.036 s, 4.146 com preço por quantidade. Ficaram fora 243 itens por peso sem base de preço clara, 171 sem preço unitário da loja e 115 da mercearia que o site anuncia mas não lista. Arroz Kicaldo 5kg a R$ 19,90, Óleo de Soja Liza 900ml a R$ 7,99. |
| Sam's Club, Rua Santiago Guerra, 345, Cachambi (loja 6277, Linha Amarela) | [samsclub.com.br](https://www.samsclub.com.br/) (VTEX) | **Adicionado** (`sams_club_linha_amarela`), por decisão do responsável | O preço é público, mas a compra exige assinatura paga. A loja aparece como "só para sócios". Leitura completa: 3.333 ofertas em 101 s, 497 em promoção. |
| Zona Sul | zonasul.com.br (plataforma própria) | Fora | O `robots.txt` fecha `/api/`, e as páginas de categoria vêm sem preço. Só as páginas de produto têm preço: são 11.786 no sitemap, de uns 160 KB cada, peso demais para três leituras por dia. |
| Mundial | supermercadosmundial.com.br | Fora | O site publica 558 ofertas com preço e validade, mas todas são de encarte ou de ativação no aplicativo. Não há loja online. |
| Guanabara | supermercadosguanabara.com.br | Fora | Só encarte, aplicativo e cartão. |
| Assaí | assai.com.br | Fora | HTTP 403 na página inicial. |
| Carrefour | mercado.carrefour.com.br | Fora | As categorias mostram o preço nacional padrão. As consultas de região e de busca responderam 503 em todas as tentativas, então o preço do Rio não pode ser confirmado. |
| Pão de Açúcar e Extra | paodeacucar.com, extramercado.com.br | Fora | O HTML não traz preço, e o site carrega um script antirrobô. |
| Rede Supermarket | supermarketdelivery.com.br (Instabuy), superentregasm.com.br e smentregafacil.com.br (VipCommerce) | Bloqueado | As duas plataformas recusam o coletor (403). |
| SuperPrix, Redeconomia (Delivery da Economia) | VipCommerce | Bloqueado | Identificados pelo DNS, sem consulta às lojas. |
| Costa Azul | costazulmultimercado.com.br | Fora | Responde HTTP 202 com página vazia, comportamento de verificação antirrobô. |
| Hortifruti | hortifruti.com.br | Fora | O `robots.txt` atual traz `Disallow: /*?*`, que fecha a consulta usada pelo coletor. O Hortifruti Aterrado, já ativo, usa a mesma consulta e precisa de uma decisão. |
| Nagumo | nagumo.com.br | Fora | Das 39 lojas listadas, nenhuma fica na cidade do Rio. |
| Campeão, Vianense | — | Fora | Só iFood, WhatsApp, aplicativo ou encarte. |
| Inter | supermercadosinter.com.br | Fora | O domínio leva hoje a uma página de apostas sem relação com a rede. |
| MultiMarket, Super Unidos | — | Fora | Os domínios encontrados são de outras empresas. |

O item vendido por peso usa o preço de 1 kg: na VTEX, `Price` já é por kg quando `measurementUnit` é `kg`. Se a região passar a ter outra loja, ou se uma página vier com menos itens do que o anunciado, a leitura para em vez de gravar preço de outra unidade.

**Carga.** A leitura real do Prezunic foi gravada quatro vezes em um banco de teste: 50 MB na primeira importação (uns 7 KB por oferta, com o produto) e de 6 a 8 MB a cada rodada, que a compactação noturna devolve quando o preço não muda. As quatro redes ligadas somam cerca de 21,3 mil ofertas e 64 mil linhas de preço por dia, uns 150 MB na entrada. Depois, a estimativa é de 6 a 7 MB por dia (uma linha de menor preço por produto e dia, mais uns 8% de preços que mudam), perto de 1,2 GB ao fim dos 180 dias de histórico. A leitura leva uns 4 minutos no Prezunic, 3 no Princesa, 2 no Sam's Club e 17 no Atacadão por rodada, medidos no computador local. Se a VPS sentir, o primeiro a desligar é o Atacadão Benfica. `PREZUNIC_ENABLED`, `PRINCESA_ENABLED`, `SAMS_CLUB_ENABLED` e `ATACADAO_BENFICA_ENABLED` (padrão `true`) desligam cada uma sem mudar o código.

### Mercados pesquisados em 24/12/2026

Varredura das seis cidades (o município do Rio de Janeiro é tratado à parte). A regra de entrada não mudou. VipCommerce, Instabuy, iFood, Pague Bem Menos e o Venturão no DeliveryOn seguem fechados e não entraram na pesquisa. **Entraram duas lojas novas**, um açougue e uma padaria com mercearia; nenhum supermercado completo novo foi encontrado com loja online acessível.

| Cidade | Mercado / unidade | Site / plataforma | Situação | Motivo e evidência |
| --- | --- | --- | --- | --- |
| Barra do Piraí | Açougue Beira Rio, Avenida Ramiro Jaime da Fonseca, 32, Centro | [DeliveryOn](https://web.deliveryon.com.br/cardapio/beirario) | **Adicionado** (`acougue_beira_rio_barra_do_pirai`) | Passou nas duas varreduras anteriores porque elas filtravam o sitemap pelo nome, e o endereço é só `beirario`. A leitura real com o coletor trouxe 84 itens e nenhum descarte: 41 com preço por kg escrito no nome (carnes, miúdos e frios), além de temperos, molhos, bebidas e carvão. `lastmod` de 04/12/2026 e preços no patamar do vizinho Açougue da Tereza, lido no mesmo dia: patinho a R$ 52,90 (R$ 51,90 na Tereza), acém a R$ 45,90 (R$ 44,90) e filé de peito a R$ 24,90 nos dois. A página avisa que o valor final varia com o corte: é o peso que varia, não o preço do kg. O servidor de imagens do DeliveryOn respondeu 403, então o logo não foi baixado. |
| Barra do Piraí | Açougue da Tereza, Travessa Assumpção, 37, Centro | [DeliveryOn](https://web.deliveryon.com.br/cardapio/acouguedatereza) | Fora (decisão do responsável de 24/12/2026) | A página nunca diz se o preço é por kg: são 35 itens, e nenhum corte traz a unidade. Os valores batem com os do Beira Rio por kg, mas isso é indício, não informação da loja. |
| Barra do Piraí | Mercearia do Tio Paulinho, Restaurante Raquel e Peixaria Precioso | DeliveryOn | Fora | A mercearia e o restaurante vendem refeição pronta (o Tio Paulinho tem 6 itens). A peixaria cobra por peso aproximado. |
| Barra do Piraí | Supermercado Emas (Muqueca), Federal (Praça Heitor Vale) e FAN | Diretório | Fora | Nenhum site no cadastro e nenhuma loja online encontrada. |
| Barra do Piraí e Valença | Casa do Arroz | casadoarroz.com.br | Fora | O site tem encarte, cartão e a área do cliente na Bnex. Não há loja online. |
| Barra do Piraí e Valença | Venturão | venturao.com.br | Fora | O site só divulga encarte, aplicativo e delivery por contato. As lojas da Instabuy não foram consultadas. |
| Valença | Padaria A Jóia do Nilo, Rua Comendador Araújo Leite, 127, Centro (em frente ao Fórum) | [DeliveryOn](https://web.deliveryon.com.br/cardapio/ajoiadonilo) | **Adicionada** por decisão do responsável de 24/12/2026 (`padaria_joia_do_nilo_valenca`) | Dos 333 itens da página, ficaram 220. Saíram 84 de oito categorias de preparo (lanches, salgados, bolos, confeitaria, sucos e vitaminas), 16 folhados, pizzas, sanduíches e pães doces ou recheados, 9 com peso aproximado e 4 sem medida nem quantidade. A página não informa a data de cada preço. O `lastmod` é de 23/12/2026, e os valores estão no patamar das outras lojas do DeliveryOn lidas em 24/12/2026: óleo Soya 900 ml a R$ 11,90, café Três Corações 250 g a R$ 19,90 (R$ 21,75 na Padaria Vitória) e Coca-Cola 2 L a R$ 16,90 (R$ 15,00 no Mercadinho Delivery). São preços de conveniência. |
| Valença | Padaria Faculdade do Pão (150 itens), Legran (87), Reis do Pão (58) e Quase Tudo Tem (21) | DeliveryOn | Fora | Padarias e lanchonete. A Faculdade do Pão, no mesmo endereço do Mercadinho Delivery, tem só 19 itens de mercearia. |
| Valença | Magalhães e Soares (distribuidoras de bebidas) | DeliveryOn | Fora | Vendem bebidas. |
| Barra Mansa | VERJ, Rua Santa Luzia, 190, Vista Alegre, e Rua Arthur Oscar, 534, Vila Nova | [verjsupermercados.com.br](https://verjsupermercados.com.br/) | Fora por enquanto | O site diz "Em breve, suas compras a um clique. Estamos preparando nossa loja online". É o candidato mais promissor da cidade: conferir de novo a cada varredura. |
| Volta Redonda, Resende, Barra Mansa e Valença | Rede Supermarket: Retiro (2), Aterrado, Centro, Santa Cecília e São Lucas; Praça da Concórdia, 55 (Resende); Av. Domingos Mariano, 149 (Barra Mansa); Av. Nilo Peçanha, 308 (Valença) | redesupermarket.com.br | Fora | O botão "Compra online" está desligado nas nove lojas; o que existe é WhatsApp (Aterrado) e iFood. O endereço `smpravc.com.br`, que o diretório associa às lojas do Retiro e de Resende, leva a um domínio que não existe mais. |
| Volta Redonda, Resende e Barra Mansa | Diga | linktr.ee/digasupermercados | Fora | Só grupo de ofertas no WhatsApp. |
| Volta Redonda | Loja do Zé, Vila Santa Cecília | cardapi.us/lojadoze | Fora por enquanto | Continua "Site temporariamente desabilitado". |
| Volta Redonda | Paiva, São Lucas | SiteMercado | Fora | Continua em 404. |
| Resende | Alegria e Máximo | supermercadoalegria.com.br; maximosupermercados.com.br | Fora | O site do Alegria não tem loja; o domínio do Máximo não existe mais. |
| Quatis | Smart Supermercado | linktr.ee/smartsupermercado | Fora | Continua com pedido por WhatsApp e aplicativo de fidelidade. |
| Todas | Nagumo, Atacadão e Multi Market | Sites próprios | Fora | O Nagumo continua com 39 lojas, só a 036 na região. No Atacadão, só o CEP de Resende devolve vendedor (`atacadaobr207`). O Multi Market lista 46 lojas, nenhuma nas seis cidades. |

| Plataforma ou base | Como foi pesquisada | Resultado e limite |
| --- | --- | --- |
| DeliveryOn | Páginas `/home/<cidade>` de Barra do Piraí (303 lojas), Valença (225), Volta Redonda (52), Barra Mansa (32) e Ipiabas (12), que listam todas as lojas por categoria | Substitui o filtro por nome do sitemap. A categoria é a que a loja escolheu: o Mercadinho Delivery está como restaurante. Não há página de Resende nem de Quatis. |
| InstaDelivery | Portal das seis cidades: 58, 24, 53, 17, 12 e 3 lojas | O único mercado é o 2 Irmãos, já ativo. |
| MenuDino e aiqfome | Páginas das seis cidades | Só restaurantes, lanches, açaí e doces. A MenuDino mostra apenas as lojas em destaque. |
| Anota AI | Nomes dos três sitemaps (90.717 lojas) comparados com os mercados do diretório | As coincidências são de nomes comuns, e a página não informa a cidade. Nenhuma confirmada. |
| Bendito Guia | 691 fichas de mercado, mercearia, hortifruti, açougue e afins nas seis cidades, escolhidas pelo nome entre 29.793 empresas do sitemap | 86 trazem link: redes já avaliadas, Instagram, Facebook e domínios que não existem mais. Nenhuma loja online nova. Ficha sem link **não prova** que o mercado não venda online. |
| Solutudo e Apontador | Uma tentativa em cada | Recusaram o acesso (403) e não foram mais consultados. |
| OlaClick, Kyte, Goomer, Cardápio Web, Osuper, Mercadapp, SiteMercado, DeliveryVip e Mercafácil | Buscas na web por cidade e tipo de mercado | Não publicam lista por cidade, e a busca quase não mostra loja pequena. |

**Cobertura.** A meta de três supermercados completos por cidade continua cumprida só em Volta Redonda. O que falta nas outras cinco está nas redes da VipCommerce (Bramil, Spani, Royal e Pérola) e da Instabuy (365 e Venturão), que dependem de autorização.

### <a id="pinheiral-pirai-e-mendes-24122026"></a>Pinheiral, Piraí e Mendes (24/12/2026)

Pesquisa para levar o Gomo a três cidades vizinhas, com a mesma regra de entrada. **Só Piraí entrou**, com um supermercado completo. Pinheiral e Mendes ficam fora do código: nenhum mercado das duas tem, hoje, preço atual em loja online acessível. VipCommerce, Instabuy, iFood, Pague Bem Menos, Solutudo e Apontador não foram consultados.

| Cidade | Mercado / unidade | Site / plataforma | Situação | Motivo e evidência |
| --- | --- | --- | --- | --- |
| Piraí | Bons Amigos, Rua Barão do Piraí, 504, Centro, CEP 27175-000 | [bonsamigos.sistemajj.com.br](https://bonsamigos.sistemajj.com.br) (Sistema JJ) | **Adicionado** (`bons_amigos_pirai`) | O domínio próprio, supermercadobonsamigos.com.br, leva a esse endereço, e a página publica rua, CEP e cidade, que o coletor confere a cada leitura. O `robots.txt` libera o catálogo, e o site oferece um feed de produtos "para comparadores". Ele declara que os preços vêm do caixa da loja várias vezes ao dia. As 39 áreas de entrega são de Piraí, com pedido mínimo de R$ 150,00. Leitura completa: 6.310 ofertas em 75 s, 5.786 com EAN, 232 por kg, 23 em promoção e 2 descartes. Arroz Rei da Panela T1 5kg a R$ 19,90, Óleo de Soja Vitaliv 900ml a R$ 8,39 e Leite Barra Mansa Integral 1L a R$ 5,75 (R$ 4,99 na promoção). |
| Piraí | Mercearia da Cris (207 itens), Mercearia Guadalajara (125) e Mercearia da Vila (58) | DeliveryOn | Fora | Preços de 2021: o `lastmod` das três é de setembro de 2021, e o café de 250 g custa de R$ 6,50 a R$ 9,45 (R$ 19,90 na Jóia do Nilo no mesmo dia). |
| Piraí | Nova Piraí Distribuidora, Camisa 10 e Ludo | DeliveryOn | Fora | Vendem bebidas, com `lastmod` de agosto e setembro de 2021. |
| Piraí | César do Peixe | DeliveryOn | Fora | Está como peixaria, mas vende refeição pronta. |
| Piraí | Disprol | disprolatacadista.com.br | Fora | Atacado para lojistas, com pedido por vendedor. |
| Piraí | Arrozal, Steter, Mimerpil, SuperSouza, Economia das Laranjeiras e Serve Bem | Diretórios | Fora | Nenhuma loja online encontrada. |
| Pinheiral | Bramil, Rua das Acácias, 17-19, Oriente, e Av. Nilton Penna Botelho, 95, São Jorge | [bramil.com.br](https://bramil.com.br/) (institucional) | Depende de autorização | Endereços confirmados no site institucional, que não traz preço. A loja online do Bramil é VipCommerce, fechada para o coletor, e não foi consultada: não se sabe se ela vende por essas unidades. |
| Pinheiral | Padaria Kellymar, Rua Nini Cambraia, 259, Centro | [DeliveryOn](https://web.deliveryon.com.br/cardapio/padariakellymar) | Fora (decisão possível do responsável) | `lastmod` de 02/06/2026. Dos 44 itens, 30 são pães, frios por kg, biscoito e bebidas; o resto é marmitex, açaí, cestas, bolos e tortas. Não chega a 50 itens nem tem arroz, feijão, óleo ou café. |
| Pinheiral | Oficina da Carne (6 itens) e Depósito de Bebidas Eliezer (74) | DeliveryOn | Fora | `lastmod` de setembro e outubro de 2021. O depósito vende bebidas e descartáveis. |
| Pinheiral | Estação do Pão, Cheirinho de Pão, Feito Nany e Rainha do Peixe | DeliveryOn | Fora | Lanches, pães artesanais, bolos e marmitex. |
| Pinheiral | Rede Supermarket, Rua Bulhões de Carvalho, 374, Rolamão | redesupermarket.com.br | Fora | "Compra online" está desligada na página da unidade. |
| Pinheiral | Multi Mais, Praça Getúlio Vargas, 71, Centro | linktr.ee/redemultimaissupermercado | Fora | Só Instagram e WhatsApp. |
| Pinheiral | Empório Brasil, Av. Nilton Penna Botelho, 248, São Jorge (endereço de diretório) | — | Fora | Sites de encarte citam uma loja virtual, mas supermercadoemporiobrasil.com.br não existe no DNS. |
| Mendes | Stock Distribuidora, Rua Falcão Dias, 275 | DeliveryOn | Fora | 120 itens, com `lastmod` de 21/10/2026, mas são bebidas, gelo, espetinhos, açaí e kits. |
| Mendes | Drogarias Povão | DeliveryOn | Fora | É farmácia. |
| Mendes | Leal, São Luiz, Kualimp, Nagato, Mini Mercado Beira Rio, Mercearia do Agnelo e outras mercearias | Diretórios | Fora | Nenhuma loja online encontrada. |

| Plataforma ou base | Como foi pesquisada | Resultado e limite |
| --- | --- | --- |
| DeliveryOn | Páginas `/home/<cidade>`: Pinheiral (49 lojas), Piraí (50) e Mendes (36). As 1.191 lojas do sitemap estão todas em alguma página de cidade. | Nenhum mercado com preço atual. O `lastmod` separa as lojas abandonadas em 2021. |
| InstaDelivery | Portal: 3, 8 e 4 lojas | Só doces, lanches, pizza, churrasco e um armarinho. |
| MenuDino | Páginas das três cidades: 1, 0 e 2 lojas em destaque | Nenhum mercado. |
| aiqfome | Endereço das três cidades | 404. |
| Bendito Guia | 145 fichas das três cidades, no sitemap | Um mercado (em Santanésia) e um açougue gourmet (Verdejo), sem link de loja online. |
| Sistema JJ | Buscas na web | A plataforma não publica lista de lojas. Só o Bons Amigos foi encontrado. |
| OlaClick, Mercafácil, Goomer, DeliveryVip, Kyte e Cardápio Web | Buscas na web por cidade e tipo de mercado | Nenhuma loja. A busca quase não mostra loja pequena, então isso **não prova** que não exista. |

**Sistema JJ.** O coletor lê a página inicial, que precisa publicar o endereço esperado, e o feed `/feeds/google-products.xml`, com o catálogo inteiro em uma requisição (3,2 MB, uns 20 s). A API pública entrega os mesmos produtos em páginas de até 50, mas cada página leva os mesmos 20 s: seriam 127 consultas pesadas por rodada. O feed não informa a unidade de venda. Nome terminado em "KG", sem número antes e sem EAN, é preço de 1 kg. Nos casos em que o nome não resolve (açougue, frios e hortifruti sem EAN, ou "KG" em item com EAN, 47 na leitura de 24/12/2026), o coletor pergunta a unidade à API, um produto por vez. É assim que "Alho Nacional Roxo N° 8 KG" não vira um pacote de 8 kg e "Laranja Pera" aparece por kg. Se a API recusar, ele para de perguntar e deixa esses itens de fora. Item com nome por kg vendido por unidade é descartado. A promoção só vale dentro do período publicado. Uma busca por texto na API respondeu 504 em 24/12/2026; o coletor não usa essa busca. O milhar escrito com espaço ("1 000ML") é juntado, senão a quantidade viraria zero. O catálogo lido foi gravado em um banco de teste: 6.310 produtos e preços, sem erro, e a segunda carga não criou nada.

### Porto Real, Itatiaia e Rio Claro (24/12/2026)

Pesquisa para incluir as três cidades fluminenses. A regra de entrada não mudou. **Nenhum mercado delas entrou**: não foi encontrado mercado com unidade em uma delas e preço atual publicado em loja online acessível. Por isso não há cidade em `ServedCity` nem coletor novo. No mesmo dia, o responsável aprovou mostrar Porto Real e Itatiaia pelas lojas vizinhas que entregam nelas; Rio Claro continua fora. Rio Claro aqui é a do estado do Rio (CEP 27460-000, DDD 24), que as buscas confundem com a de São Paulo (DDD 19).

**Lojas de cidades vizinhas que entregam.** As duas já são coletadas, na cidade onde ficam, e continuam pertencendo a ela. Como aparecem nas cidades vizinhas está em [Lojas que entregam em cidade vizinha](#lojas-que-entregam-em-cidade-vizinha).

| Cidade atendida | Loja | Evidência de 24/12/2026 | Limite |
| --- | --- | --- | --- |
| Porto Real | Estrela Supermercados (Quatis) | A página [Regiões e horários de atendimento](https://www.estrelaquatis.com.br/loja/regioes-e-horarios-atendimento) lista "Porto Real (Exceto Bulhões e Parque Mariana)", CEP 27570-000 a 27579-999, de segunda a sábado, e tem linhas próprias para Bulhões e Parque Mariana, de terça a sexta. | Não foi feito pedido de teste. Taxa e valor mínimo não foram confirmados. |
| Itatiaia, inclusive Penedo | Atacadão Resende (`atacadaobr207`) | A consulta de região do site devolve a loja de Resende para os CEPs 27580-000 e 27598-000. A simulação de frete de um item devolveu "Entrega padrão" em 1 dia útil e retirada em Resende. | Um item só, no centro de cada CEP. Frete e mínimo de uma compra completa não foram conferidos. |
| Rio Claro | Nenhuma | O Atacadão não devolve loja para 27460-000, 27470-000 e 27475-000, e a simulação em 27460-000 recusou a entrega. | Pame e Ville descrevem a entrega por raio, sem citar cidade. |

O Atacadão também recusou a entrega em Porto Real (27570-000).

#### <a id="lojas-que-entregam-em-cidade-vizinha"></a>Lojas que entregam em cidade vizinha

Em cidade sem mercado próprio com preço online, o Gomo mostra a loja de uma cidade vizinha que entrega ali e sempre diz onde ela fica ("Fica em Quatis, entrega em Porto Real"). Os dois pares abaixo foram aprovados em 24/12/2026. Desde 01/01/2027, [Niterói e São Gonçalo](#niteroi-e-sao-goncalo-01012027) também usam essa regra, mesmo tendo mercado próprio.

| Cidade | Loja | Dias | Taxa e pedido mínimo |
| --- | --- | --- | --- |
| Porto Real | Estrela Supermercados (Quatis) | Segunda a sábado; Bulhões e Parque Mariana, terça a sexta | Não publicados. Os dados da página trazem `price` 0.00 em todos os horários e `price` nulo em todas as regiões; isso não prova entrega grátis, então o Gomo não afirma nada. As páginas públicas não falam em valor mínimo. |
| Itatiaia, inclusive Penedo | Atacadão Resende | Não publicados por cidade. A simulação de um item devolveu 1 dia útil. | Não publicados. A central de ajuda (`sac-fale-conosco-front.cloud.carrefour.com.br`) respondeu 403, e a consulta ao Atacadão parou ali. A região dos CEPs 27580-000 e 27598-000 continua devolvendo a loja de Resende. |

- A tabela `store_delivery_areas` (`V70`) liga fonte e referência da loja à cidade atendida, porque a loja nasce na coleta e o id dela muda de banco para banco. A visão `store_deliveries` resolve o id: em produção a entrega vale assim que a migração roda, e em banco novo, quando a loja é coletada.
- A loja, o preço e a coleta não são duplicados. `GET /api/v1/stores` devolve `cityId` (onde a loja fica) e `deliveries` (onde ela só entrega).
- Para incluir ou tirar um par, crie uma migração que altere `store_delivery_areas`. Confira antes a página de entrega da loja; `delivery_days` só leva o que ela publica.
- A compra registrada em "Minha economia" continua na cidade da loja e é comparada com os mercados de lá.

| Cidade | Mercados | Situação | Motivo e evidência |
| --- | --- | --- | --- |
| Porto Real | Mercado Porto Real, Mercado Vivinho, Mercado JL, Mercado Bulhões, Mercearia Canaã, Mercearia Vila Real, Hortifruti do Mineiro, Padaria e Mercearia Kisabor e Supermercado Bazar da Divisa | Fora | Só endereço e telefone nos diretórios. Nenhuma loja online encontrada. |
| Porto Real | Açougue do Olavo, Estrada Bulhões-Resende, 320 | Fora | O único link é o Instagram. |
| Itatiaia | Supermercado Merisa, Supermercado Nova Penedo, Supermercado Paraíso, Mercado Netinho, Casa dos Cereais, Sávios, Mercado da Montanha, Avelar Boutique de Carnes e Quatro Marias Minimercado | Fora | Só endereço e telefone; o Merisa também tem página no Facebook, que não foi aberta. Nenhuma loja online encontrada. `merisa.com.br` é de uma loteadora. |
| Itatiaia | Mercadinho Online de Itatiaia RJ, Rua Juliana Campos Neves, 1011, Vila Esperança | Fora | Apesar do nome, a ficha só traz telefone e WhatsApp. |
| Itatiaia | Smart Center Itatiaia, Rua Prefeito Assunção, 216, Centro | Fora | O site indicado na ficha (Wix) responde 404. |
| Rio Claro | Supermercado MG, Mercado Bom Retiro, Mercado Panaino, Mercado Vila Velha, Mercado Luíza, Cereais 3 Irmãos Lopes, Lídice Mercado, MH Hortifruti, Sacolão do Mineiro e Açougue Serra Verde | Fora | Só endereço e telefone. Nenhuma loja online encontrada. |
| Rio Claro | Supermercado Milênio, Rua Waldemiro Gonçalves, 144, Passa Três | Fora | Só foi encontrada a página no Facebook, que não foi aberta. O domínio `supermercadomilenio.com.br` não respondeu, e não há prova de que seja dele. |
| Rio Claro/SP | Covabra, Savegnago, Oba e Mercadão Horticenter | Fora | São de outra cidade, no estado de São Paulo. |

| Plataforma ou base | Como foi pesquisada | Resultado e limite |
| --- | --- | --- |
| DeliveryOn | Sitemap (1.191 lojas) e as 15 páginas `/home/<cidade>` publicadas | Não há página das três cidades (404), e toda loja do sitemap aparece em uma das 15. |
| InstaDelivery | Portal das três cidades (em Rio Claro, o endereço é `rio-claro-2`) | 7 lojas em Porto Real, 13 em Itatiaia e 1 em Rio Claro: lanches, doces, açaí e salgados. Nenhum mercado. |
| MenuDino e aiqfome | Páginas das três cidades | Só restaurantes, lanches e doces. |
| Anota AI | Nomes dos três sitemaps (90.721 lojas), filtrados pelos nomes das cidades e de parte dos mercados acima | Nenhum mercado das três cidades. A página não informa a cidade. |
| Mercafácil | `/loja/nossas-lojas` do Estrela | A rede publica uma só unidade, a de Quatis. |
| Atacadão e Rede Supermarket | Consulta por CEP e lista de lojas | Nenhuma unidade nas três cidades. |
| Guia Telefone e supermercado.net.br | Listas de supermercados das três cidades | As listas não mostram site de loja. As fichas individuais não foram abertas. |
| Bendito Guia | 53 fichas de mercado, mercearia, açougue, hortifruti e padaria, escolhidas pelo nome | Os poucos links são de redes sociais ou de sites fora do ar. Ficha sem link **não prova** que o mercado não venda online. |
| OlaClick, Kyte e Goomer | Buscas na web por cidade e tipo de mercado | Nada encontrado. Não publicam lista por cidade, e a busca quase não mostra loja pequena. |

VipCommerce, Instabuy, iFood, Pague Bem Menos, Solutudo e Apontador não foram consultados.

### <a id="baixada-01012027"></a>Duque de Caxias e Nova Iguaçu (01/01/2027)

Entraram as duas cidades, com redes que já tinham coletor. Cada loja tem uma chave para ser desligada sozinha. Nova Iguaçu tem duas unidades do Atacadão, exceção à regra de uma unidade por rede: sem a segunda, a cidade teria um mercado só, e o preço muda entre elas (Bombom Nestlé Especialidades 220g a R$ 15,49 em Maria da Luz e a R$ 10,99 em Comendador Soares). A leitura completa abaixo foi feita nos sites reais, a partir do computador local e sem gravar no banco.

| Cidade | Loja | Coletor | Leitura completa de 01/01/2027 |
| --- | --- | --- | --- |
| Duque de Caxias | Prezunic Caxias Centenário, Avenida Doutor Manoel Reis, 175 (`prezunicb713`) | `prezunic_caxias_centenario` (`PREZUNIC_CAXIAS_ENABLED`) | 6.762 ofertas em 207 s; 6 itens sem preço positivo ficaram fora. |
| Duque de Caxias | Atacadão, Rodovia Washington Luiz, 12139 (`atacadaobr174`) | `atacadao_duque_de_caxias_online` (`ATACADAO_DUQUE_DE_CAXIAS_ENABLED`) | 5.344 ofertas em 703 s, de 5.764 registros. |
| Nova Iguaçu | Atacadão, Rua Alan Kardec, 464, Maria da Luz (`atacadaobr67`) | `atacadao_maria_da_luz_online` (`ATACADAO_MARIA_DA_LUZ_ENABLED`) | 7.680 ofertas em 951 s, de 8.247 registros. |
| Nova Iguaçu | Atacadão, Rodovia Presidente Dutra, Km 185, Comendador Soares (`atacadaobr291`) | `atacadao_comendador_soares_online` (`ATACADAO_COMENDADOR_SOARES_ENABLED`) | 7.589 ofertas em 1090 s, de 8.206 registros. |

Nos três Atacadão ficaram fora itens por peso sem base de preço clara e itens sem preço válido, e a mercearia anuncia mais itens do que lista, como em Benfica.

**Prezunic em Nova Iguaçu: fora.** A consulta de região devolve a loja de Caxias, mas a simulação de compra em três CEPs da cidade só oferece retirada nessa loja, e em um quarto recusa o pedido. Região devolvida não prova entrega. Belford Roxo e Nilópolis também só têm retirada; São João de Meriti tem entrega.

### <a id="niteroi-e-sao-goncalo-01012027"></a>Niterói e São Gonçalo (01/01/2027)

Cada cidade tem uma loja própria, e cada loja entrega na outra (`store_delivery_areas`, `V73`).

| Loja | Coletor | Leitura completa de 01/01/2027 | Entrega na cidade vizinha |
| --- | --- | --- | --- |
| Prezunic Fonseca, Alameda São Boaventura, 1012, Niterói (`prezunicb722`) | `prezunic_fonseca` (`PREZUNIC_FONSECA_ENABLED`) | 5.958 ofertas em 217 s. Higiene e beleza falhou no meio com um erro HTTP e veio inteira (1.058 itens) ao ser lida de novo minutos depois. | São Gonçalo: a simulação devolveu entrega nos CEPs 24440-000 e 24710-000. |
| Atacadão São Gonçalo, Rua Oliveira Botelho, 349 (`atacadaobr681`) | `atacadao_sao_goncalo_online` (`ATACADAO_SAO_GONCALO_ENABLED`) | 5.353 ofertas em 742 s, de 5.690 registros. | Niterói: a simulação devolveu entrega nos CEPs 24020-005 e 24220-000, e recusou Itaipu (24340-000). |

- O site publica a loja 681 como "Loja - Manilha", na cidade "RIO DE JANEIRO". O CEP 24425-005 é de São Gonçalo, então o coletor confere a cidade como o site a escreve e grava a loja em São Gonçalo.
- O Atacadão também recusou a entrega em Alcântara (24710-000), dentro de São Gonçalo.
- A simulação usou poucos itens por CEP. Frete e pedido mínimo de uma compra completa não foram conferidos, e a entrega não cobre a cidade inteira.

### iFood em Volta Redonda (25/11/2026)

Levantamento no site do iFood, sem login, com entrega na Av. Amaral Peixoto, 748, Centro, e na Av. Antônio de Almeida, 611, Retiro. O único supermercado que o Gomo ainda não tinha era o Supermarket Floresta - Volta Redonda (Aterrado). Os outros supermercados do iFood já entram pela loja online própria (Nagumo, Hortifruti Aterrado, Atacadão São Geraldo, Royal Retiro, Pérola). Bramil, Assaí, as outras unidades do Royal, a Rede Supermarket do Centro, Diga e Paiva não aparecem lá.

Um coletor do Floresta pelo iFood foi testado em produção em 25/11/2026, por volta de 13:30 (BRT). O servidor recebeu HTTP 403 da Cloudflare já no primeiro pedido. Pela regra de entrada, a fonte foi descartada e o coletor saiu do código.

## Fontes ativas do MVP

O recorte inicial foi validado em **17/09/2026**; suas evidências históricas estão em [mvp-data-check.md](mvp-data-check.md). A configuração atual percorre os departamentos públicos das duas fontes e preserva o banco existente. Contagens variam conforme a loja publica seu estoque.

### Nagumo Ponte Alta

- Rede Nagumo, unidade **036-V.REDONDA**, external ID **36**.
- Endereço cadastrado: Via Sérgio Braga, 951, Ponte Alta, Volta Redonda/RJ. A resposta pública identifica via, bairro e cidade, mas **não informa o número 951**; ele é o endereço configurado da unidade, não um campo extraído do JSON.
- Fonte: <https://www.nagumo.com.br>, JSON público do próprio e-commerce.
- `NagumoCollector`, código `nagumo_volta_redonda`, fonte `nagumo_delivery`. Flag: `NAGUMO_COLLECTION_ENABLED`.
- Abre sessão pública; consulta `Stores-AvailableStores`; exige ID, nome, cidade, bairro, endereço e operação; seleciona por `Stores-SelectStore?storeId=36`; confirma a seleção antes e depois do catálogo. Nunca seleciona a primeira loja da cidade.
- Consulta `Search-UpdateGrid?cgid=<categoria>&start=<posição>&sz=50`, sob `/on/demandware.store/Sites-Nagumo-Site/pt_BR/`. Percorre MP-GERAL e 15 departamentos verificados nos links públicos: açougue, básicos e matinais, bazar, bebidas, frios e laticínios, hortifruti, limpeza, padaria, peixaria, pet shop, mercearia doce, mercearia salgada, higiene, jardinagem e orientais. `NAGUMO_ADDITIONAL_CATEGORY_IDS` configura esse escopo. Não afirma cobrir produtos que a fonte não publica.
- A contagem de busca e as páginas podem divergir por filtragem da filial e atualização do índice. A coleta segue `showMoreUrl` até `finished`, sem parar prematuramente numa página curta; detecta páginas repetidas e falhas HTTP. Cada produto observado mantém seu próprio identificador.
- Produtos pesáveis recebem a indicação “preço de 1 kg” somente quando preço por kg × peso médio reproduz o preço da porção declarado pela fonte. A quantidade da lista representa kg nesses itens. Casos sem base de cálculo confirmada são descartados com motivo.
- Preserva ID, nome, marca, categoria, conteúdo descritivo, preço normal, preço promocional e disponibilidade. O total declarado conta disponíveis, mas as páginas também trazem indisponíveis; `foundCount` conta todos os registros recebidos.
- **GTIN não fornecido.** Quando um canônico recebe GTIN do Royal por vínculo revisado, isso não significa que o Nagumo o forneceu.
- Estoque: `available=true/false` vira `AVAILABLE/UNAVAILABLE`; ausência vira `UNKNOWN`.
- **Item em falta que nunca esteve à venda na loja não é gravado** (cerca de 22 mil dos 30 mil em falta por coleta): o site lista a rede toda. Continuam gravados o item básico, para o aviso "em falta no site", e o que já esteve à venda na loja. A execução conta os demais como ignorados por regra, sem erro. Quando um deles chega com estoque, é cadastrado na mesma coleta, sem esperar a importação de domingo. As fontes com essa regra ficam em `PRICE_COLLECTION_SKIP_NEVER_STOCKED_SOURCES` (padrão `nagumo_delivery`), e ela vale loja a loja.
- Bandeira `NGM_36_M`: preço condicionado a **Meu Nagumo**, preservado separadamente. Não há validade explícita: `validUntil` e `promotionValidUntil` ficam nulos. Não se fabrica prazo diário.
- No recorte inicial: 472 registros, 462 preços válidos, 10 descartados por preço normal ausente/inválido. Esses números são históricos; consulte as execuções administrativas para a coleta atual.

### Royal Retiro

- Rede Royal Supermercados, **Royal Supermercados - Retiro**, Avenida Antônio de Almeida, **1477**, Retiro, Volta Redonda/RJ, CEP 27277-330.
- Identidade: organização **255**, aplicação pública **290**, filial **2**, centro de distribuição **1**, ID VipCommerce **959**, CNPJ **39553144000100**. **Não é Aterrado.**
- Loja oficial: <https://www.royalsupermercados.com.br>. API contratada e utilizada pelo próprio frontend: <https://services.vipcommerce.com.br>. Não é agregador de preços.
- `RoyalCollector`, código `royal_retiro`, fonte `royal_delivery`, referência `royal:store:255:2:1`. Flag: `ROYAL_COLLECTION_ENABLED`.
- Consulta `/api-admin/v1/organizacoes/filiais/dominio/royalsupermercados.com.br`; valida organização, aplicação, nome, operação e domínio técnico `royaleemporio.com.br`.
- O storefront inicia uma **sessão anônima de loja**, sem conta de consumidor: baixa o JavaScript público de configuração e envia os mesmos campos `lojaUser`/`lojaAuthJWT` em `POST /api-admin/v1/org/255/auth/loja/login`. A chave pública é lida a cada coleta, nunca gravada no código. Não usa credenciais de cliente nem contorna proteção.
- Consulta `/api-admin/v1/org/255/filial/2/loja/centros_distribuicoes/retiradas`, exige exatamente o CD 1 e valida nome, CNPJ, IDs, endereço completo e operação. Revalida `/api-admin/v1/org/255/loja/centros_distribuicoes/1` antes e depois do catálogo.
- A seleção é explícita no caminho `/api-admin/v1/org/255/filial/2/centro_distribuicao/1/loja/`. Com `ROYAL_FULL_CATALOG=true` (padrão), lê `classificacoes_mercadologicas/departamentos/arvore` e percorre todas as páginas de cada departamento em `classificacoes_mercadologicas/departamentos/<id>/produtos?page=<n>`.
- Confere `paginator.page`, `total_pages` e `total_items`. O modo limitado por `ROYAL_SEARCH_TERMS` permanece disponível apenas quando `ROYAL_FULL_CATALOG=false`; não há fallback silencioso para o recorte antigo.
- ID estável: **produto_id**, não o identificador da linha de estoque. Descrição pode vir abreviada; marca/categoria nem sempre são declaradas. `codigo_barras` é aceito somente como GTIN válido; códigos internos curtos permanecem sem GTIN. Estoque explícito preservado; ausência = `UNKNOWN`.
- Preço e `oferta` fornecem regular/promocional, tipo e quantidade mínima quando existentes. Condições preservadas. Sem validade comprovada, a promoção não substitui o preço regular na comparação. Unidades fracionárias/alternativas não suportadas são rejeitadas, sem conversão presumida.
- No recorte inicial: 225 registros/preços válidos; 179 disponíveis e 46 indisponíveis. Consulte as execuções administrativas para a coleta atual.
- `ROYAL_PUBLIC_CONFIGURATION_PATH` aponta para o bundle público observado (`/chunk-TLHOSSIT.js`). Um deploy do fornecedor pode alterar esse caminho ou contrato; a coleta falha explicitamente e exige revalidar a configuração pública. Timeouts, intervalos, tentativas e limites são configuráveis. Bloqueios não são contornados.

### Identidade canônica revisada

Os vínculos persistidos continuam em `product_source_references`. [`nagumo-royal.json`](../src/main/resources/product-mappings/nagumo-royal.json) contém **20 pares revisados**, IDs de ambas as fontes, nomes exatos, GTIN fornecido pelo Royal, data, páginas e imagens públicas usadas na revisão de marca, variante, conteúdo e embalagem. Não contém preços nem seeds comerciais.

`VerifiedProductMappings` aceita apenas os IDs/fontes revisados e confere nomes/GTIN. Mudança exige revisão e gera erro; não há fuzzy match. Produtos sem correspondência continuam separados. Dois canônicos já existentes separadamente exigem revisão dos históricos, sem mesclagem automática. O fluxo limpo é Nagumo seguido de Royal. Pares com divergência de peso na imagem ou de variante foram excluídos.

As duas coletas reais produziram 20 canônicos compartilhados; **14 tinham preço utilizável nas duas lojas** naquele momento. Nos outros seis, pelo menos uma fonte informou indisponibilidade.

### Outras investigações

Aterrado não integra este MVP. O encarte oficial Supermarket anteriormente investigado excluía Sul Fluminense; o e-commerce Royal não oferecia Aterrado para retirada. Não se atribuem a essas unidades os preços de Retiro. O fallback não foi necessário: Royal Retiro foi coletado ao vivo.

## Execução automática e manual

A agenda atual (quatro atualizações por dia e uma importação completa semanal) está em [operations.md](operations.md#4-agenda-das-coletas). O cron, fuso, intervalo entre coletores, timeouts, tentativas e intervalo entre requisições estão em `application.properties` e podem ser substituídos pelas variáveis documentadas em `.env.example`. Use `PRICE_COLLECTION_ENABLED=false` para desativar apenas o agendamento ou as flags `NAGUMO_COLLECTION_ENABLED=false` / `ROYAL_COLLECTION_ENABLED=false` para desativar cada coletor.

Um administrador pode iniciar a mesma rotina sem reiniciar a aplicação:

```http
POST /api/v1/admin/collections
Authorization: Bearer <token-administrativo>
```

As execuções podem ser consultadas em `GET /api/v1/admin/collections` e `GET /api/v1/admin/collections/{id}`. Nagumo (`@Order(10)`) roda antes de Royal (`@Order(20)`); uma falha é finalizada como `FAILED` e não impede o próximo coletor.

Contagens: `createdCount` = produtos criados; `updatedCount` / `observationsInsertedCount` = observações inseridas; `skippedCount` = descartes com erro + observações idempotentes; `observationsSkippedCount` = observações idempotentes; `productsUpdatedCount` = cadastros/referências temporais atualizados. `availableCount`, `unavailableCount` e `unknownAvailabilityCount` contam os produtos normalizados com preço válido, não os registros rejeitados pelo parser. Vincular outro ID de fonte ao canônico existente não cria produto. `errorMessage` identifica descartes; falha externa não vira catálogo vazio.

## Adicionar uma fonte real

1. Confirme a existência da fonte, a autorização de acesso e o que seus dados realmente representam. Registre a documentação e a URL da origem. Uma rede conhecida não comprova a existência de uma unidade em determinada cidade.
2. Para uma integração manual, cadastre a fonte por `POST /api/v1/admin/sources`. Um coletor automático pode registrá-la somente depois que a resposta real e a unidade forem validadas, como faz `CollectionCatalogService`.
3. Implemente `SupermarketCollector` em um pacote próprio da integração. Mantenha o protocolo externo, a seleção de filial e o parsing fora do domínio principal.
4. Configure credenciais externamente e defina timeouts de conexão e leitura. Valide a resposta da origem antes de transformá-la em observações. Falhas técnicas devem ser propagadas ou registradas como falha da coleta, sem convertê-las em uma consulta vazia bem-sucedida.
5. Persista primeiro os registros necessários de catálogo, pelos serviços internos correspondentes, e somente depois envie observações de preços a `PriceService.appendObservation`. Não faça chamadas externas dentro da transação de persistência.
6. Execute testes de contrato com respostas controladas e verificadas da fonte, cobrindo falhas, paginação, identidade da loja, duplicação e dados inválidos. Adicione o coletor à rotina existente; não crie um scheduler específico para cada rede.

Não associe produtos automaticamente por semelhança de nome. Um GTIN válido e os identificadores já verificados da fonte permitem identificação conservadora; diferenças de marca, embalagem ou quantidade exigem conferência antes de vincular registros.

## Identidade e rastreabilidade do preço

Cada `PriceObservation` exige produto, loja, fonte, referência da observação, preço regular positivo, moeda `BRL`, data de coleta e disponibilidade declarada. Quando a fonte não informa estoque, use `UNKNOWN`.

`sourceReference` identifica **uma observação imutável dentro da fonte**. Não use apenas a URL de uma página que muda diariamente. Uma fonte que oferece um identificador de evento pode usá-lo diretamente. Para páginas mutáveis, o adapter precisa de uma referência estável da coleta, preservada em tentativas repetidas, vinculada à URL e ao instante realmente observado. Uma coleta nova deve ter uma referência nova. Não gere uma referência aleatória diferente a cada retry.

A combinação `(sourceId, sourceReference)` é única. Repetir o mesmo conteúdo retorna o registro original; repetir a referência com conteúdo diferente gera conflito. Correções devem ser novas observações com sua própria origem e referência, sem sobrescrever o histórico.

Os campos temporais têm significados distintos:

| Campo | Significado |
| --- | --- |
| `collectedAt` | Instante observado pela coleta; não pode estar no futuro. |
| `recordedAt` | Instante em que o backend registrou a observação. |
| `validUntil` | Validade explícita da observação de preço, quando fornecida. |
| `promotionValidUntil` | Fim conhecido da promoção, quando fornecido. |
| `promotionCondition` | Clube, aplicativo, CPF ou outra condição necessária para obter o preço. |

Os timestamps são persistidos em UTC com precisão de microssegundos, compatível com PostgreSQL. A normalização também participa da verificação de idempotência.

`regularPrice` e `promotionalPrice` usam `BigDecimal` com até duas casas decimais. Promoção, quando informada, deve ser positiva e menor que o preço regular. A ingestão não arredonda silenciosamente um valor com precisão inválida.

## Preços atuais e comparação

O endpoint de histórico retorna observações, inclusive preços antigos e promoções encerradas. Ele não afirma que esses valores continuam vigentes.

A comparação seleciona exatamente uma observação por produto e loja, ordenando por `collectedAt DESC`, `recordedAt DESC` e `id DESC`. Uma observação recebida mais tarde, mas coletada antes, não substitui a mais recente. Se a observação escolhida estiver expirada, não há recuo para um preço histórico mais conveniente.

O prazo configurado em `app.prices.max-age` limita a idade aceita do preço; o padrão é `P2D`. Quando `validUntil` informa um prazo menor, prevalece esse prazo. A expiração ocorre no próprio instante limite. O frescor é uma política operacional e não uma garantia de que o estabelecimento ainda praticará aquele preço.

Uma promoção só compõe o preço atual quando `promotionValidUntil` é conhecido, está no futuro e `promotionCondition` não está preenchido. Sem validade ou com uma condição especial, o valor promocional permanece visível no histórico e a comparação usa o valor regular. `promotionApplied` informa a decisão e `expiresAt` informa o limite do preço efetivamente utilizado.

O coletor gera uma referência determinística com coletor, filial, ID externo do produto e instante UTC da coleta normalizado a microssegundos. Reprocessar o mesmo catálogo com o mesmo instante não duplica observações; conteúdo diferente para a mesma referência gera conflito. Uma nova consulta temporal gera outra observação, mesmo no mesmo dia e sem mudança de valor. Não há validade diária inventada. `collectedAt`, `status` e `expiresAt` permitem ao frontend diferenciar preço atual, expirado e ausente; `PRICE_MAX_AGE` controla o limite de stale quando a fonte não fornece prazo menor.

O contrato de `PriceQuote` diferencia:

| `status` | Efeito na comparação |
| --- | --- |
| `KNOWN` | Existe um preço aceito pela política temporal. Estoque ainda pode ser `UNKNOWN`. |
| `NO_OBSERVATION` | Não há observação para o produto/loja; preço e total da linha são `null`. |
| `EXPIRED` | A última observação perdeu validade; preço e total da linha são `null`. |
| `OUT_OF_STOCK` | A última observação válida informa indisponibilidade; a linha não compõe o subtotal. |

Ausência ou expiração de preço não afirmam falta de estoque. Nesses casos, a disponibilidade atual é `UNKNOWN`; a disponibilidade originalmente observada continua visível nos metadados históricos.

Nas listas, cada preço conhecido é multiplicado pela quantidade solicitada. O valor de cada linha é arredondado para centavos com `HALF_UP`, e o subtotal soma as linhas já arredondadas. `requestedItems`, `pricedItems` e `missingItems` contam linhas de produtos distintos, não a soma das quantidades.

`subtotalKnown` é `null` quando nenhuma linha tem preço. `completeShoppingList` indica que todas as linhas de uma lista não vazia possuem preços utilizáveis; não garante estoque quando a origem o declara desconhecido. Uma lista vazia tem subtotal `null` e nunca é marcada completa.

As lojas da comparação detalhada são paginadas por nome e ID, com até 100 lojas por requisição. Todos os preços da página são consultados em um único lote, limitado às lojas da página e aos produtos da lista.

A recomendação de compra usa um endpoint separado e consulta em lote todas as lojas elegíveis da cidade. Se a quantidade ultrapassar `RECOMMENDATION_MAX_STORES`, a API retorna 422 em vez de declarar uma vencedora parcial. Somente uma loja com preço utilizável para todos os itens pode ser recomendada; candidatos incompletos são apresentados separadamente como cobertura, nunca como vencedor.

## Catálogo por loja e compra dividida

`GET /api/v1/stores/{id}/products?query=...&page=0&size=30` consulta somente produtos com observações naquela loja. A paginação ocorre no banco; um `EXISTS` evita duplicar produtos com vários registros históricos. Os preços da página são carregados em lote e passam pela mesma `PricePolicy` das comparações. O catálogo inclui itens indisponíveis ou desatualizados, identificados pelo status.

A busca geral e por loja aceita texto sem acentos. As migrations V13 e V14 criam índices de ordenação e trigramas para as colunas pesquisadas. O limite por página continua 100; não existe um limite global de produtos da lista de seleção. O frontend solicita 30 resultados por página e permite pesquisar o catálogo inteiro.

O campo `combination` da recomendação escolhe a menor linha válida de cada produto, já multiplicada pela quantidade e arredondada. Agrupa os itens por loja e informa os produtos ausentes. Somente uma combinação completa pode ter `savingsAgainstCompleteStore`, calculada contra a loja mais barata com a mesma lista completa. Não se compara subtotal parcial com total completo; frete e deslocamento não entram no cálculo. Empates favorecem a loja vencedora completa para evitar divisões sem economia.

É possível repetir uma única fonte por `POST /api/v1/admin/collections?collectorCode=nagumo_volta_redonda` ou `royal_retiro`. O bloqueio de coleta simultânea continua valendo; código desconhecido retorna 404. Sem parâmetro, ambas são executadas sequencialmente.

