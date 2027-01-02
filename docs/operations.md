# Operação na VPS

O que precisa estar configurado no servidor para o Gomo funcionar de verdade: o Nginx com limites e cabeçalhos de segurança, o backup do banco e um monitor que avise quando um mercado para de atualizar. A configuração do Nginx e os scripts ficam no repositório, mas são instalados à mão no servidor, uma vez (o deploy não mexe neles).

## 1. Nginx

A configuração está em [`deploy/nginx/gomo.conf`](../deploy/nginx/gomo.conf) (o site) e [`deploy/nginx/gomo-proxy.conf`](../deploy/nginx/gomo-proxy.conf) (o repasse para a API). O domínio de produção não fica no repositório: os arquivos usam `gomo.example.com`, trocado na instalação.

O que ela faz:

- **Repassa o IP real e o endereço público para a API**, que roda em `127.0.0.1:8087`. O backend usa `server.forward-headers-strategy=native` e só confia nesses cabeçalhos quando eles vêm do próprio servidor. **Sem eles, todo acesso parece vir de `127.0.0.1`**: os limites por pessoa viram limites do site inteiro (5 cadastros por hora e 10 logins por minuto para todo mundo somado), e sem `X-Forwarded-Proto`/`X-Forwarded-Host` o cookie `__Host-` e a checagem de `Origin` recusam os pedidos do site (item 7). `X-Forwarded-For` recebe só o IP de quem conectou, então ninguém consegue se passar por outro IP mandando o cabeçalho.
- **Limita pedidos por IP.** `/api/` inteira: 10 por segundo com rajada de 60, o que cobre a navegação normal e deixa lento quem tenta baixar o catálogo todo. `/api/v1/auth/` (entrar, criar conta, e-mails de conta): 20 por minuto com rajada de 10. A conferência de sessão (`/api/v1/auth/session`, chamada a cada página) segue o limite geral, e o webhook da AbacatePay não tem limite. Quem passa do limite recebe 429. Muita gente atrás do mesmo IP (rede móvel com CGNAT, wi-fi de empresa) divide o limite; se aparecer 429 em uso normal no log (`limiting requests`), aumente `burst` antes de `rate`.
- **Cabeçalhos de segurança:** `Content-Security-Policy`, `Strict-Transport-Security` (1 ano, só o domínio), `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy` e `Permissions-Policy` (só a localização, usada pela rota entre mercados, fica liberada).
- Serve o frontend de `/var/www/gomo/frontend/dist`, com cache longo em `/assets/` e o `index.html` sempre novo; `www` e `http` redirecionam para `https://SEU_DOMINIO`.

A CSP libera só o que o site usa: scripts e fontes próprios (as fontes vêm dos pacotes `@fontsource`, servidas pelo próprio site), fotos de produto em qualquer endereço https (vêm dos sites dos mercados, em domínios que mudam) e os domínios de ingestão do Sentry. **Ligou o analytics** (item 8)? Acrescente o domínio do script (por exemplo `https://plausible.io`) em `script-src` e `connect-src`, senão o navegador o bloqueia.

Instalar (como root, a partir do clone em `/var/www/gomo`), trocando `SEU_DOMINIO`:

```bash
sed 's/gomo.example.com/SEU_DOMINIO/g' deploy/nginx/gomo.conf > /etc/nginx/sites-available/gomo
install -m 644 deploy/nginx/gomo-proxy.conf /etc/nginx/gomo-proxy.conf
ln -sf /etc/nginx/sites-available/gomo /etc/nginx/sites-enabled/gomo
mkdir -p /var/www/letsencrypt
nginx -t && systemctl reload nginx
```

Antes, confira: o certificado precisa cobrir `SEU_DOMINIO` e `www.SEU_DOMINIO` (`certbot certonly --webroot -w /var/www/letsencrypt -d SEU_DOMINIO -d www.SEU_DOMINIO`), e o arquivo antigo do site em `sites-enabled` sai, para não haver dois `server` com o mesmo nome. Guarde uma cópia dele: se algo der errado, é só voltar o link e recarregar.

Conferir:

```bash
curl -sI https://SEU_DOMINIO/ | grep -iE 'content-security|strict-transport|referrer|permissions'
curl -s https://SEU_DOMINIO/api/v1/status/collections | head -c 300
# 429 depois da rajada:
for i in $(seq 1 15); do curl -s -o /dev/null -w '%{http_code} ' -X POST https://SEU_DOMINIO/api/v1/auth/login; done
```

Depois abra o site com o console do navegador aberto: nenhuma mensagem "Refused to load ... Content Security Policy" deve aparecer.

### Limite de tentativas da API (em memória)

Além do Nginx, a API limita cadastros, logins e e-mails de conta por IP e por conta (`AttemptRateLimiter`). Esse limite fica na memória da API e zera quando ela reinicia, a cada deploy. Foi mantido assim de propósito no MVP:

- há uma única instância da API, então a memória enxerga todos os pedidos;
- as janelas são curtas (1 minuto para login, 1 hora para cadastro e e-mails); um deploy dá a quem ataca, no máximo, uma janela a mais, e ninguém de fora consegue provocar um deploy;
- o limite do Nginx em `/api/v1/auth/` não zera com o deploy da API e cobre esse intervalo; a senha ainda passa pelo BCrypt (custo 12) a cada tentativa;
- a política de privacidade diz que o IP usado nesses limites fica só na memória do servidor, por no máximo uma hora. Guardar no Postgres exigiria mudar esse texto e gravar IPs no banco, além de uma escrita por tentativa.

Vale rever se a API passar a rodar em mais de uma instância: aí o limite precisa ficar num lugar comum (uma tabela no Postgres ou Redis).

### Ajuste do PostgreSQL

Os valores de fábrica do Postgres (128 MB de cache, JIT ligado, consulta paralela) foram feitos para qualquer máquina, não para uma VPS de 1 vCPU com um banco de ~15 GB. Na VPS atual (1 vCPU, 3,8 GB de RAM) eles ficam em `/etc/postgresql/16/main/conf.d/90-desempenho.conf`:

```
shared_buffers = 512MB                 # exige reiniciar o PostgreSQL
effective_cache_size = 2GB
work_mem = 16MB                        # a consulta de ofertas derramava em disco com 4MB
maintenance_work_mem = 256MB           # VACUUM depois da compactação do histórico
jit = off                              # compilar o plano custava mais que executá-lo
max_parallel_workers_per_gather = 0    # 1 vCPU: consulta paralela só disputa o mesmo processador
```

`random_page_cost` fica no padrão (4): com 1.1 o planejador trocou a leitura sequencial de `daily_lowest_prices` por milhares de buscas no índice e a consulta de ofertas foi de 0,7 s para 4 s nesse disco. Com o ajuste, ela levava ~0,5 s, mas com 2,4 milhões de preços e o servidor usando swap passou de 60 s e a página `/app/ofertas` deu 504 (22/11/2026). Desde a V58 o cálculo tem duas partes: o preço atual de cada produto vem só de `latest_prices` (que agora guarda o preço, sem ir em `price_records`), e o histórico de cada item (preço de sempre e menor preço em 90 dias, ~8 s em produção) é lido uma vez por dia por cidade, porque só usa os dias antes de hoje. O visitante nunca espera pelo cálculo: as ofertas de cada cidade são calculadas quando a API sobe e depois de cada coleta, e qualquer página já calculada é servida na hora enquanto a nova é calculada em segundo plano (`DealService`).

## Publicar e voltar versão

O push na `main` roda os testes e não publica nada. Em **Actions → Deploy Gomo → Run workflow**:

- **Publicar:** deixe a versão vazia. O commit mais novo da `main` vai ao ar, se os testes dele passaram, e vira a próxima versão (`v2`, `v3`...), com a descrição que você escrever.
- **Voltar:** digite a versão (`v1`). As versões ficam em **Releases**, e a marcada como *Latest* é a que está no ar.

Voltar versão troca o código, não o banco: as migrations já aplicadas ficam. Se a versão antiga não funcionar com o banco atual (uma tabela que uma migration apagou, por exemplo), ela não sobe e o `deploy.sh` recoloca a que estava no ar.

## 2. Backup do banco

`scripts/backup.sh` gera um `pg_dump` (formato custom) e tem duas rotações separadas: as 7 cópias diárias mais recentes (`GOMO_BACKUP_KEEP`) e as 3 últimas feitas por deploy (`gomo-deploy-*.dump`, `GOMO_DEPLOY_BACKUP_KEEP`), com as variáveis no ambiente ou no próprio `/etc/gomo/gomo.env`. Assim, vários deploys no mesmo dia não apagam as cópias dos dias anteriores. O `deploy.sh` executa `backup.sh deploy` antes de publicar cada versão. Se o backup falhar, o deploy para antes das migrations, que não são desfeitas no rollback.

```bash
# Como root, a partir do clone em /var/www/gomo
install -o root -g root -m 755 scripts/backup.sh /opt/gomo/bin/backup.sh
install -o root -g root -m 755 scripts/deploy.sh /opt/gomo/bin/deploy.sh
install -d -o root -g root -m 700 /opt/gomo/backups
# O deploy (usuário deploy) chama o backup com sudo, sem senha e só esse comando:
echo "deploy ALL=(root) NOPASSWD: /opt/gomo/bin/backup.sh" > /etc/sudoers.d/gomo-backup
chmod 440 /etc/sudoers.d/gomo-backup && visudo -c
```

O script roda como root e lê `DATABASE_URL`, `DATABASE_USERNAME` e `DATABASE_PASSWORD` de `/etc/gomo/gomo.env`, o mesmo arquivo de ambiente do serviço (que só o root lê). Se o arquivo estiver em outro lugar, crie um link (`ln -s /etc/gomo.env /etc/gomo/gomo.env`): o sudo não repassa `GOMO_ENV_FILE`. O `pg_dump` vem do pacote `postgresql-client`.

Backup diário às 3h30 (`crontab -e` como root):

```cron
30 3 * * * /opt/gomo/bin/backup.sh >> /opt/gomo/backups/backup.log 2>&1
```

Restaurar:

```bash
pg_restore --clean --if-exists -h 127.0.0.1 -U <usuario> -d <banco> /opt/gomo/backups/gomo-AAAAMMDD-HHMMSS.dump
```

Vale copiar os backups para fora da VPS de vez em quando. Se o disco da VPS falhar, os backups vão junto.

## 3. Monitor das coletas

`GET /api/v1/status/collections` é público e responde:

- **200** quando todos os mercados com fonte de preços têm preço novo;
- **503** quando algum está atrasado (`STALE`, sem coleta nova há mais de `PRICE_COLLECTION_STALE_AFTER`, padrão 12 h) ou fora do ar (`DOWN`, sem preço atual e já fora das comparações).

Cadastre esse endereço num monitor de uptime gratuito (UptimeRobot, Better Stack…) para receber um e-mail no 503. Quando um mercado muda o próprio site, o coletor dele quebra. O alerta chega enquanto os preços ainda valem, ou seja, antes de o mercado sumir das comparações.

O mesmo relatório, com o último erro de cada coletor e quantos produtos cada mercado tem com preço atual, está em **Administração → Coletas** (`GET /api/v1/admin/collections/health`). Um mercado ativo sem coletor agendado aparece como `NO_SOURCE` e não dispara alerta. Mercados desativados (como os retirados em 10/2026, veja [data-sources.md](data-sources.md#mercados-retirados-em-102026)) não aparecem no relatório.

## 4. Agenda das coletas

| Quando | O quê | Variável |
| --- | --- | --- |
| 06h, 12h e 18h | Atualiza os preços dos produtos já conhecidos; as lojas da VipCommerce só entram na rodada das 6h, e fonte que recusa acesso (401/403) só é tentada de novo no dia seguinte | `PRICE_COLLECTION_CRON` |
| Domingo, 03h | Importa tudo, inclusive os produtos novos que os mercados lançaram | `PRICE_COLLECTION_FULL_CRON` (`-` desliga) |
| Ao iniciar | Importa tudo nos mercados sem importação completa nos últimos 7 dias; atualiza quem está sem coleta há mais de 8 h | `PRICE_REFRESH_WHEN_OLDER_THAN` |
| Todo dia, 10h | Recalcula as listas semanais e mensais de quem tem cidade preferida, para o Início comparar com a semana passada; apaga os dias com mais de 60 dias | `RECURRING_LISTS_CRON` (`-` desliga) |

Coleta que traz menos da metade do maior catálogo dos últimos 7 dias do mesmo mercado fica como `PARTIAL`, com o aviso "Catálogo curto" em primeiro lugar, e ganha uma nova tentativa depois da rodada. Nasceu do Atacadão, que em feriados (25/12/2026 e 01/01/2027) publicou só uma parte dos itens e a coleta passava por completa. Os preços lidos são gravados e os que faltaram continuam valendo até o prazo normal (`PRICE_MAX_AGE`).

Para dar um descanso a um coletor sem tirar nada do código, liste os códigos em `PRICE_COLLECTION_PAUSED` (separados por vírgula) e a data de volta em `PRICE_COLLECTION_PAUSED_UNTIL` (`AAAA-MM-DD`). Até lá nenhuma rodada, importação de domingo ou atualização ao iniciar consulta essas lojas; na data, elas voltam sozinhas na primeira rodada. Pausa sem data impede a aplicação de subir. O mercado pausado continua no monitor como `DOWN`. Só a coleta pedida por código em **Administração → Coletas** ignora a pausa.

A importação ao iniciar existe porque um deploy pode ensinar um coletor a ler ofertas que ele descartava (o hortifrúti pesado dos mercados VIP, os ~4.500 produtos do Atacadão). As coletas do dia só atualizam produtos conhecidos, então sem ela esses produtos esperariam até domingo. Cada execução grava em `collection_runs.full_import` se foi completa.

Fora as coletas, uma limpeza diária às 04h30 (`ACCOUNT_CLEANUP_CRON`, `-` desliga) apaga sessões e links de confirmação/redefinição vencidos e as contas que nunca confirmaram o e-mail e não entram há 30 dias (`UNVERIFIED_ACCOUNT_RETENTION`, padrão `P30D`). Conta com registro de auditoria ou pagamento nunca é apagada por essa rotina. O resultado vai para o log (`Account cleanup: ...`).

O menor preço de cada produto em cada mercado por dia fica em `daily_lowest_prices`, mantida por um trigger em `price_records` (nenhum caminho que grava preço esquece de atualizar). É dela que saem o histórico, o "preço de sempre" (média dos 30 dias antes de hoje, com pelo menos 7 dias de preço) usado pelo veredito, pelo alerta "abaixo da média", pela página de ofertas e pela "Hora de estocar". A migração V48 preenche a tabela com todo o histórico existente: o primeiro deploy com ela demora um pouco mais na etapa das migrations (o `deploy.sh` faz o backup antes). A página pública `/ofertas` é calculada uma vez por cidade e recalculada em segundo plano quando passa de 30 minutos (`DEALS_CACHE_TTL`).

Mercado sem preço não aparece para o público: `GET /api/v1/stores` (página de mercados, landing, cidade padrão) e as comparações só trazem mercados com preço usável. Um mercado com a coleta atrasada continua na lista como desatualizado.

As coletas gravam todos os produtos de todos os mercados 4 vezes por dia, e quase sempre o preço é o mesmo da vez anterior: em 11/2026 `price_records` crescia ~480 MB por dia, 92% disso repetido, e enchia o disco da VPS em semanas. Toda noite às 2h (`PRICE_HISTORY_COMPACTION_CRON`, `-` desliga) saem as observações com mais de 1 dia (`PRICE_HISTORY_DETAIL_RETENTION`, padrão `P1D`; era 3 dias até 22/11/2026) que repetem a anterior. Ficam a primeira de cada preço (o momento em que ele mudou, incluindo começo e fim de promoção e falta de estoque), a mais recente de cada mercado e produto e as que um alerta cita. Nada do que o site mostra muda: o histórico guarda cada mudança e o "preço de sempre" vem de `daily_lowest_prices`, que o trigger preenche na gravação. Apagar linhas não devolve espaço ao disco, só o libera para as próximas gravações; para devolver de uma vez depois de uma limpeza grande, `VACUUM FULL price_records` (trava a tabela; levou ~70 s em produção).

Em 22/11/2026 `price_records` tinha 14 GB para ~1 GB de dados: 18,5 milhões de linhas já tinham sido apagadas pela compactação e o autovacuum padrão (20% de linhas mortas) não reaproveitava o espaço a tempo. Um `VACUUM FULL` levou a tabela para 1,8 GB e o banco de 15 GB para 2,6 GB, e a V59 faz o autovacuum limpar `price_records` a cada 2% de linhas mortas (`latest_prices` e `daily_lowest_prices` a cada 5%). Para conferir: `SELECT pg_size_pretty(pg_total_relation_size('price_records'))`.

O histórico também tem idade máxima: na mesma rotina das 2h saem as observações e os menores preços do dia com mais de 180 dias (`PRICE_HISTORY_MAX_AGE`, padrão `P180D`; precisa passar dos 90 dias que o site mostra). O preço atual de cada mercado e o que um alerta cita nunca saem. Assim o banco para de crescer com o tempo e só cresce com mercados novos.

Travas da VPS (15/12/2026, antes do lançamento):

- **Memória do Gomo:** o drop-in `/etc/systemd/system/gomo.service.d/memoria.conf` fixa o heap em 1 GB e limita metaspace (256 MB), código JIT (128 MB) e buffers diretos (128 MB). `MemoryHigh=1600M` e `MemoryMax=1900M` seguram o processo inteiro: no pior caso o Gomo reinicia sozinho, mas não tira memória do PostgreSQL nem dos outros sistemas da VPS.
- **Banco:** o usuário `gomo` tem `temp_file_limit = 2GB` (uma consulta descontrolada não enche o disco com arquivos temporários) e `idle_in_transaction_session_timeout = 10min` (transação esquecida não segura linhas mortas nem bloqueios).
- **Checkpoints de coleta:** valem 4 horas, mas os de coletores parados ficavam para sempre (eram 304 MB). `/etc/tmpfiles.d/gomo-checkpoints.conf` apaga o que passa de 2 dias em `/opt/gomo/.local/collection-checkpoints`, pelo timer diário `systemd-tmpfiles-clean`.
- **Limpeza de 15/12/2026:** backup, depois `VACUUM (FULL, ANALYZE)` em `price_records`, `daily_lowest_prices`, `products`, `catalog_items` e outras menores (~60 s no total): o banco foi de 2,86 GB para 1,40 GB.

As fotos do Mercafacil (Pame, Ville) são originais de até 220 KB. O site as pede em `/api/v1/images/products?src=…&w=…`: a API baixa a foto uma vez por largura (96, 160, 240 ou 480 px), reduz para um JPEG de poucos KB e guarda em `.local/image-cache` (`APP_IMAGES_CACHE_DIRECTORY`; cerca de 200 MB no pior caso). Só os sites de `APP_IMAGES_RESIZE_HOSTS` são buscados; se a foto não puder ser lida, a resposta redireciona para a original. As lojas VTEX já reduzem no próprio CDN e as demais mandam arquivos pequenos.

Uma coleta manual de um mercado, pela API de admin: `POST /api/v1/admin/collections?collectorCode=royal_retiro` (com `existingOnly=true` para só atualizar preços).

## 5. Termos e Privacidade

As páginas `/termos` e `/privacidade` mostram quem responde pelo Gomo e o e-mail para pedidos sobre dados pessoais. Esses dados entram no build do frontend. Crie uma vez, na VPS, o arquivo `/var/www/gomo/frontend/.env.production.local`. Ele é ignorado pelo Git e sobrevive ao `git reset` do deploy, e o Vite o lê em todo `npm run build`:

```bash
VITE_LEGAL_RESPONSIBLE="Nome completo ou razão social (e CNPJ, se houver)"
VITE_LEGAL_CONTACT_EMAIL="contato@seudominio.com.br"
```

Sem eles, as páginas omitem essas linhas. Os textos descrevem o que o código realmente coleta e guarda. Vale a revisão de um advogado antes de escalar o produto.

No mesmo arquivo, informe o endereço público do site. Ele entra nas tags Open Graph (a prévia com imagem quando alguém cola o link no WhatsApp), nos links do botão "Compartilhar", no canonical e no JSON-LD das páginas, na linha `Sitemap:` do `robots.txt` e no `llms.txt`. Sem ele, a prévia aparece sem imagem e o Google não acha o sitemap (veja o item 11):

```bash
VITE_SITE_URL="https://seudominio.com.br"
```


## 6. Pagamento do Premium (Mercado Pago)

Enquanto não há CNPJ, o Premium é pago pelo Mercado Pago numa conta de pessoa física (CPF), com o Checkout Pro: a pessoa paga 1 mês (R$ 14,90) ou 1 ano (R$ 119,88, R$ 9,99 por mês) por Pix ou cartão, na página do Mercado Pago. Não há renovação automática. Cada pagamento aprovado soma o período ao fim do Premium que a conta já tem, e o aviso "Seu Premium vence em X dias" aparece no app nos últimos 5 dias. Boleto fica de fora, porque leva dias para compensar. Só um meio de pagamento pode ficar ligado: a aplicação não sobe com `MERCADOPAGO_ENABLED` e `ABACATEPAY_ENABLED` ao mesmo tempo.

O aviso do Mercado Pago (webhook) só serve de sinal: o Gomo sempre busca o pagamento em `GET /v1/payments/{id}` com o próprio token e só libera o Premium se ele estiver `approved`, em reais, com o valor de um dos planos, no ambiente certo (`live_mode`) e com o `external_reference` de um checkout aberto pelo Gomo. Por isso não depende da assinatura `x-signature`. Ao voltar da página de pagamento, o site também pede essa confirmação (`POST /api/v1/subscription/mercadopago/confirm`), para o Premium aparecer na hora mesmo se o aviso atrasar. Estorno (`refunded`) ou contestação (`charged_back`) encerra o Premium na hora.

O Mercado Pago só traz a pessoa de volta automaticamente nos pagamentos com cartão; no Pix ela ficava parada na página dele. Por isso o pagamento abre numa aba nova e a página `/assinar` pergunta a cada 3 segundos por `GET /api/v1/subscription/checkout/{id}`. Quando o aviso do Mercado Pago marca o checkout como pago (`billing_checkouts.paid_at`), o site fecha a aba do pagamento e mostra a confirmação. Se o navegador bloquear a aba nova, o pagamento abre na mesma aba, como antes.

1. **Crie a aplicação** em [Suas integrações](https://www.mercadopago.com.br/developers/panel/app), com a sua conta do Mercado Pago: produto "Pagamentos online", integração "Checkout Pro". Ela traz as credenciais de teste e as de produção.
2. **Teste primeiro** com as credenciais de teste e as contas de teste (comprador e vendedor) do painel. Configure no `/etc/gomo.env` e reinicie o serviço:

   ```bash
   MERCADOPAGO_ENABLED=true
   MERCADOPAGO_ACCESS_TOKEN=...          # Access Token da aplicação
   MERCADOPAGO_SITE_URL=https://SEU_DOMINIO
   MERCADOPAGO_LIVE_MODE=false           # true com as credenciais de produção
   ```

   Faltando o token ou o site, a aplicação não sobe e o log diz o que falta. Os preços vêm de `MERCADOPAGO_MONTHLY_PRICE` (padrão `14.90`) e `MERCADOPAGO_ANNUAL_PRICE` (padrão `119.88`). Eles precisam ser os mesmos de `frontend/src/lib/brand.ts`.
3. **Faça uma compra de teste** logado com a conta de teste do comprador: assinar, pagar, voltar para `/assinar?pagamento=concluido`, ver o Premium ativo e a data no perfil. Os avisos enviados ficam em "Webhooks" no painel da aplicação.
4. **Vá para produção:** troque o token pelo de produção, `MERCADOPAGO_LIVE_MODE=true`, e reinicie. Não é preciso cadastrar a URL do webhook no painel: cada checkout já informa `https://SEU_DOMINIO/api/v1/billing/mercadopago/webhook`.

Reembolso: nos 7 dias seguintes ao pagamento, quem pedir pelo suporte recebe o dinheiro de volta (direito de arrependimento). Devolva pelo painel do Mercado Pago, em "Atividade". O aviso do estorno encerra o Premium sozinho. Receber no CPF entra na sua declaração de imposto de renda (carnê-leão).

## 6b. Pagamento do Premium (AbacatePay, para quando houver CNPJ)

O Premium pago usa o checkout hospedado de assinatura da AbacatePay (API v2): o Gomo nunca vê dados de cartão. Só o webhook do provedor libera o acesso; voltar da página de pagamento não prova nada. Enquanto `ABACATEPAY_ENABLED=false`, a página do Premium avisa que a assinatura abre em breve e todas as contas ficam no plano grátis. Não há teste grátis nem beta aberto: eles só voltam quando o Gomo estiver consolidado.

1. **Teste primeiro em Dev mode.** A conta nova da AbacatePay já começa nele. Em produção, a AbacatePay exige CNPJ e a análise leva até 3 dias úteis.
2. **Crie os dois produtos** no painel, ou por `POST /products/create`, com `currency` `BRL`:

   | Plano | `externalId` | `price` (centavos) | `cycle` |
   | --- | --- | --- | --- |
   | Mensal | `gomo-premium-mensal` | `1490` | `MONTHLY` |
   | Anual | `gomo-premium-anual` | `11988` | `ANNUALLY` |

   Os ids (`prod_...`) vão em `ABACATEPAY_MONTHLY_PRODUCT_ID` e `ABACATEPAY_ANNUAL_PRODUCT_ID`. O preço da landing (`frontend/src/lib/brand.ts`) precisa ser o mesmo dos produtos.
3. **Crie uma chave de API** só com `SUBSCRIPTION:CREATE` e `SUBSCRIPTION:DELETE`. As permissões não mudam depois que a chave é criada.
4. **Cadastre o webhook** com a URL `https://SEU_DOMINIO/api/v1/billing/abacatepay/webhook`, um secret longo e aleatório (`openssl rand -hex 32`) e os eventos `subscription.completed`, `subscription.renewed`, `subscription.payment_failed` e `subscription.cancelled`. A AbacatePay manda o secret no parâmetro `webhookSecret` da URL; o Gomo também confere a assinatura HMAC do corpo.
5. **Configure** em `/etc/gomo/gomo.env` e reinicie o serviço:

   ```bash
   ABACATEPAY_ENABLED=true
   ABACATEPAY_API_KEY=...
   ABACATEPAY_WEBHOOK_SECRET=...
   ABACATEPAY_MONTHLY_PRODUCT_ID=prod_...
   ABACATEPAY_ANNUAL_PRODUCT_ID=prod_...
   ABACATEPAY_SITE_URL=https://SEU_DOMINIO
   ABACATEPAY_DEV_MODE=true    # false com a chave de produção
   ```

   Faltando qualquer um, a aplicação não sobe e o log diz o que falta. `ABACATEPAY_DEV_MODE` precisa combinar com a chave: um evento de Dev mode nunca libera Premium em produção.
6. **Teste o fluxo** com o cartão `4242 4242 4242 4242` (validade futura e qualquer CVV): assinar, voltar para `/assinar?pagamento=concluido`, ver o Premium ativo e cancelar no perfil. Os logs de entrega do webhook ficam no painel da AbacatePay.

Como o acesso funciona: cada pagamento confirmado (`subscription.completed` ou `subscription.renewed`) estende o Premium por um ciclo, contado no horário de Brasília, mais 3 dias, que cobrem as retentativas de uma renovação recusada. Cancelar pelo perfil para as cobranças e mantém o período já pago. Se as retentativas esgotarem, a AbacatePay cancela a assinatura e o Premium termina na hora. Excluir a conta cancela a assinatura antes; se a AbacatePay não confirmar, a exclusão espera.

## 7. Sessão em cookie

O site guarda a sessão no cookie `__Host-gomo_session` (HttpOnly, Secure, SameSite=Lax). Em produção não há nada para configurar: o cookie exige HTTPS, e o Nginx do item 1 já repassa `X-Forwarded-Proto` e `X-Forwarded-Host`, que a API usa para conferir o `Origin` dos pedidos que mudam dados. Sem esses cabeçalhos, todo POST do site é recusado com 403 "Pedido de outra origem recusado.". Só o ambiente local em http usa `AUTH_COOKIE_SECURE=false`, que o perfil `development` já liga.

A sessão vale 60 dias sem uso (`AUTH_TOKEN_TTL`, padrão `P60D`). Quem abre o Gomo renova o prazo inteiro, no máximo uma vez por dia, em `GET /api/v1/auth/session`; a renovação também conta como último acesso na limpeza de contas não confirmadas, que continua apagando depois de 30 dias sem acesso. As sessões ficam em `auth_tokens`, então deploy e reinício não deslogam ninguém. Trocar ou redefinir a senha e "sair de todos os aparelhos" encerram as sessões na hora.

Quem já entrou abre `/` direto no painel: o site guarda no navegador a marca `gomo:signed-in` (sem o código de acesso) e o `entrada.js`, carregado só na página inicial, troca para `/app` antes de desenhar a tela. Endereços com âncora, como `/#preco`, continuam abrindo a página inicial.

## 8. Medição de uso e de erros (opcional)

Tudo fica desligado até as variáveis existirem. Sem elas, nenhum script de terceiros é carregado.

- **Erros do backend:** `SENTRY_DSN` (e, se quiser, `SENTRY_ENVIRONMENT`) em `/etc/gomo/gomo.env`. Só os erros 500 inesperados são enviados, sem a mensagem da exceção, sem dados da requisição e sem usuário.
- **Erros do site:** `VITE_SENTRY_DSN` (e `VITE_SENTRY_ENVIRONMENT`) no `frontend/.env` do build. Use um projeto JavaScript separado no Sentry.
- **Uso do site, sem cookie:** `VITE_ANALYTICS_PROVIDER` (`plausible` ou `umami`), `VITE_ANALYTICS_SCRIPT_URL` (o `script.js` do serviço, em https) e `VITE_ANALYTICS_SITE_ID` (o domínio no Plausible ou o website id no Umami), também no build.

No Sentry, ative **Settings > Security & Privacy > Prevent Storing of IP Addresses** nos dois projetos. A Política de Privacidade diz que o IP não é guardado. As variáveis `VITE_*` entram no build, então é preciso gerar o frontend de novo depois de mudá-las. A página de privacidade passa a descrever o que estiver ligado.

## 9. Avisos de preço no WhatsApp (opcional)

Desligado enquanto `WHATSAPP_ENABLED=false`: o cartão "Avisos no WhatsApp" nem aparece na página de alertas e a API responde 503 ao salvar um número. Ligado, quem cadastra o celular (com DDD e consentimento marcado) recebe cada aviso novo também no WhatsApp, pela API oficial da Meta (Cloud API).

1. **Crie o app e o número** no [WhatsApp Business Platform](https://developers.facebook.com/docs/whatsapp/cloud-api/get-started). O número de teste da Meta serve para conferir o fluxo; em produção, o número precisa de uma conta comercial verificada.
2. **Crie o template** de categoria *Utility*, idioma `pt_BR`, com o nome `alerta_de_preco` (ou outro, em `WHATSAPP_ALERT_TEMPLATE`) e três variáveis no corpo, nesta ordem: produto, preço e mercado. Exemplo:

   > O preço que você esperava chegou! **{{1}}** está **{{2}}** no **{{3}}**. Veja no Gomo.

   Mensagem que o Gomo manda primeiro só pode sair por template aprovado.
3. **Gere um token permanente** de um usuário do sistema com a permissão `whatsapp_business_messaging`.
4. **Configure** em `/etc/gomo/gomo.env` e reinicie o serviço:

   ```bash
   WHATSAPP_ENABLED=true
   WHATSAPP_PHONE_NUMBER_ID=...   # o "Phone number ID", não o número em si
   WHATSAPP_ACCESS_TOKEN=...
   WHATSAPP_ALERT_TEMPLATE=alerta_de_preco
   ```

   Faltando o id ou o token, a aplicação não sobe e o log diz o que falta.

Como a entrega funciona: o aviso continua nascendo no sininho, dentro da coleta. Um job (`WhatsAppAlertDispatcher`, a cada minuto) manda os avisos novos de quem autorizou o número e grava cada tentativa em `whatsapp_deliveries`. Uma recusa espera 10 minutos para a próxima tentativa, até 3; aviso com mais de 6 horas não sai mais, porque o preço já pode ter mudado. Trocar o número renova o consentimento, então nada antigo vai para o número novo. O número entra na exportação de dados e sai junto com a conta.

## 10. Entrar com o Google (opcional)

Desligado enquanto `GOOGLE_CLIENT_ID` ou `GOOGLE_CLIENT_SECRET` estiverem vazios: `GET /api/v1/auth/google/config` responde `{"enabled": false}` e o botão "Continuar com Google" nem aparece.

O login acontece todo no servidor (OAuth 2.0 com *authorization code* e PKCE): o site só abre `/api/v1/auth/google/start`, a API manda para o Google e o Google volta para `/api/v1/auth/google/callback`. Nenhum script do Google é carregado no site, então a CSP do Nginx (`script-src self`) não muda.

1. **Crie o projeto** no [Google Cloud Console](https://console.cloud.google.com/) e configure a **tela de consentimento OAuth** (Google Auth Platform > Branding): nome Gomo, e-mail de suporte, logo, links da Política de Privacidade e dos Termos, e o domínio autorizado. Escopos: só `openid`, `email` e `profile` (não pedem verificação do Google). Publique o app (Audience > *In production*); em *Testing* só os e-mails de teste conseguem entrar.
2. **Crie o cliente OAuth** (Clients > Create client > *Web application*) com a URI de redirecionamento autorizada:

   ```
   https://gomoprecos.com.br/api/v1/auth/google/callback
   ```

   Para o ambiente local, acrescente `http://localhost:8081/api/v1/auth/google/callback` e rode a API com `SITE_URL=http://localhost:5173`, para que a volta caia no Vite.
3. **Configure** em `/etc/gomo/gomo.env` e reinicie o serviço:

   ```bash
   GOOGLE_CLIENT_ID=....apps.googleusercontent.com
   GOOGLE_CLIENT_SECRET=...
   # Opcional: sem ele, a API usa o próprio endereço público + /api/v1/auth/google/callback
   GOOGLE_REDIRECT_URI=https://gomoprecos.com.br/api/v1/auth/google/callback
   ```

Como as contas ficam:

- **Vínculo:** a conta é achada pelo id do Google (`app_users.google_subject`); se ainda não houver, pelo e-mail confirmado no Google, e a conta existente ganha o vínculo e o e-mail confirmado. Se essa conta tinha sido criada com senha e o e-mail nunca foi confirmado, a senha e as sessões dela caem: quem a criou não provou ser dono do e-mail.
- **Conta nova:** nome e foto do Google, e-mail confirmado, plano gratuito e nenhuma senha (`has_password = false`). Para criar uma senha, a pessoa usa "Esqueci minha senha". Trocar senha responde 400 explicando isso, e a exclusão da conta pede a palavra `EXCLUIR` no lugar da senha.
- **Foto:** `picture_url` é atualizada a cada login com o Google (só endereços https). A foto é carregada do servidor do Google pelo navegador de quem está logado.
- **Segurança:** o `state` e o *code verifier* do PKCE ficam num cookie HttpOnly de 10 minutos (`__Secure-gomo_google`, só no caminho `/api/v1/auth/google`). O `id_token` vem direto do endpoint de token do Google por HTTPS; a API confere emissor, público (`aud`/`azp`), validade e `email_verified`. O destino depois do login (`next`) só aceita caminho do próprio site. Início e retorno entram no limite de tentativas por IP do login.
- **Erros:** a volta vai para `/entrar?erro=google` (ou `/entrar?erro=google-cancelado` quando a pessoa cancela no Google). O motivo fica no log da API, sem dados pessoais.
- **LGPD:** o id do Google e a foto entram na exportação de dados (`idNoGoogle`, `fotoDoGoogle`) e saem com a conta.

## 11. Páginas para o Google e para as IAs (SEO)

O app é uma SPA: sem ajuda, quem lê o HTML sem rodar JavaScript (Bing, ChatGPT, Perplexity, Claude e a prévia do WhatsApp) encontra só um `<div id="root">` vazio. Por isso as páginas públicas já saem prontas:

- **Início, Como funciona, Planos, Dúvidas, Termos e Privacidade** são renderizados no build (`frontend/scripts/prerender.mjs`, com os próprios componentes React) e gravados em `dist/pages/`. O Nginx serve esses arquivos em `/`, `/como-funciona`, `/planos`, `/duvidas`, `/termos` e `/privacidade`.
- **Ofertas (`/ofertas`) e o preço de cada produto (`/precos/<produto>-<id>`)** mudam o dia todo. O Nginx repassa esses caminhos para a API, e o `PublicPageController` monta o HTML a partir do `index.html` do build: título, descrição, canonical, JSON-LD (`Product`/`AggregateOffer`, `BreadcrumbList`, `ItemList`), os preços no corpo e os mesmos dados em `<script id="gomo-state">`, que o React aproveita sem buscar de novo. Um endereço com nome antigo do produto recebe 301 para o atual, um produto inexistente recebe 404 e um produto sem preço atual sai com `noindex`.
- **Ofertas por cidade (`/ofertas/<cidade>`)** seguem o mesmo caminho, com título, canonical e lista de mercados da cidade. O endereço é o nome da cidade sem acentos (`CityDealsPath` no backend e `city-deals.ts` no site: mude os dois juntos). Só as cidades com preço atual entram no sitemap; cidade sem mercado com preço atual sai com `noindex` e cidade desconhecida responde 404.
- Qualquer outro caminho que não é rota do app responde **404** (antes respondia 200 com a casca do app).
- `/sitemap.xml` é o mesmo `/api/v1/sitemap.xml`, e o `robots.txt` aponta para ele.

Para ligar, a API precisa saber onde está o `index.html` do build. No `/etc/gomo.env`:

```bash
FRONTEND_INDEX_FILE=/var/www/gomo/frontend/dist/index.html
```

O build do frontend precisa do `VITE_SITE_URL` (item 5). Depois de instalar o `deploy/nginx/gomo.conf` novo, confira:

```bash
curl -sI https://SEU_DOMINIO/precos/qualquer-coisa | head -1                  # 404
curl -sI https://SEU_DOMINIO/ofertas/cidade-que-nao-existe | head -1          # 404
curl -s https://SEU_DOMINIO/ | grep -c 'rel="canonical"'                      # 1
curl -s https://SEU_DOMINIO/sitemap.xml | head -2                             # <?xml ...
```

Se a API cair, `/ofertas` e `/precos/*` voltam a abrir o `index.html` comum, como antes.

O endereço oficial é `https://gomoprecos.com.br` (Registro.br, DNS no modo avançado). O antigo, `gomo.187-127-28-99.sslip.io`, responde 301 para o novo com o mesmo caminho. Para trocar de domínio, mude juntos `SITE_URL`, `CORS_ALLOWED_ORIGINS`, `MERCADOPAGO_SITE_URL` e `VITE_SITE_URL`, cadastre a URI nova no Google (item 10) e deixe o webhook do Mercado Pago respondendo também no endereço antigo, porque um POST não segue 301.

