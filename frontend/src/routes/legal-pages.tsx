import type { ReactNode } from "react";
import { Link } from "react-router-dom";
import { BrandLogo } from "@/components/brand-logo";
import { analyticsSettings } from "@/lib/observability";
import { usePageMeta } from "@/lib/page-meta";
import { PRIVACY_HEAD, TERMS_HEAD } from "@/lib/public-heads";
import type { PageHead } from "@/lib/seo-head";

const UPDATED_AT = "24 de dezembro de 2026";
const RESPONSIBLE = import.meta.env.VITE_LEGAL_RESPONSIBLE?.trim();
const CONTACT_EMAIL = import.meta.env.VITE_LEGAL_CONTACT_EMAIL?.trim();
const ANALYTICS = analyticsSettings();
const ANALYTICS_NAME = ANALYTICS?.provider === "umami" ? "Umami" : "Plausible";
const ERROR_REPORTING = Boolean(import.meta.env.VITE_SENTRY_DSN?.trim());

export function PrivacyPage() {
  return (
    <LegalPage title="Política de Privacidade" head={PRIVACY_HEAD}>
      <p>
        Esta política explica quais dados o Gomo guarda sobre você, para quê e como você controla esses dados,
        conforme a Lei Geral de Proteção de Dados (Lei nº 13.709/2018).
      </p>
      <Controller />

      <h2>Dados que guardamos</h2>
      <ul>
        <li><strong>Conta:</strong> nome, e-mail e a confirmação do e-mail. A senha é guardada apenas como hash (BCrypt): ninguém, nem a equipe do Gomo, consegue lê-la.</li>
        <li><strong>Entrar com o Google:</strong> se você escolher essa opção, o Google nos envia seu nome, e-mail, a foto do perfil e um código que identifica sua conta Google. Não recebemos sua senha do Google nem acesso a outros dados dela. A foto aparece só para você, no menu da conta e no perfil.</li>
        <li><strong>O que você cria no app:</strong> listas de compras, as compras que você anota e marca em “Minhas compras”, alertas de preço e as notificações deles, cidade preferida e mercados favoritos.</li>
        <li><strong>Plano:</strong> se a conta é grátis ou Premium e até quando o Premium está pago. Quando você paga, guardamos o código do pagamento e se ele foi aprovado; os dados do Pix ou do cartão ficam só com o Mercado Pago.</li>
        <li><strong>Sessão:</strong> um código de acesso guardado num cookie do Gomo, que só o nosso servidor lê (o cookie é HttpOnly e não serve para rastrear você). Do nosso lado ele fica só como hash e vale por 60 dias sem uso: cada vez que você volta, o prazo recomeça. Seu navegador também guarda uma marca de que você já entrou, para abrir direto no painel. Sair da conta apaga os dois.</li>
        <li><strong>Segurança:</strong> o endereço IP de quem tenta entrar ou criar conta é usado, apenas na memória do servidor e por no máximo uma hora, para limitar tentativas repetidas. O servidor também mantém registros técnicos de acesso por um período curto, para investigar falhas e abusos.</li>
      </ul>
      <p>Além do cookie de sessão, o Gomo só usa um cookie temporário enquanto você entra com o Google. Não usamos cookies de publicidade nem de rastreamento.</p>
      <Measurement />

      <h2>Para que usamos</h2>
      <ul>
        <li>Manter sua conta e mostrar suas listas, alertas e comparações (execução do serviço que você contratou, art. 7º, V).</li>
        <li>Enviar os e-mails da conta: confirmação de e-mail e redefinição de senha.</li>
        <li>Proteger o serviço contra abuso e acesso indevido (legítimo interesse, art. 7º, IX).</li>
      </ul>
      <p>Não vendemos nem alugamos seus dados e não os usamos para publicidade.</p>

      <h2>Com quem os dados são compartilhados</h2>
      <p>
        Somente com os fornecedores que fazem o Gomo funcionar: a empresa que hospeda o servidor e o banco de dados
        e o serviço de envio de e-mails. Quem entra com o Google é atendido pelo próprio Google no momento do login.
        Quem paga o Premium faz o pagamento na página do Mercado Pago, que trata os dados do pagamento conforme a
        política dele; o Gomo recebe só a confirmação.
        {ANALYTICS ? <> Para medir o uso, o {ANALYTICS_NAME} recebe os dados de visita descritos acima.</> : null}
        {ERROR_REPORTING ? <> Para corrigir erros, o Sentry recebe os relatórios de erro descritos acima.</> : null}
        {" "}Eles tratam os dados apenas para prestar esse serviço. Os preços exibidos vêm dos sites públicos dos
        supermercados; nenhum dado seu é enviado a eles.
      </p>

      <h2>Por quanto tempo</h2>
      <p>
        Enquanto sua conta existir. Ao excluir a conta, apagamos na hora suas listas, alertas, preferências, sessões e
        o registro de uso. Uma conta que nunca confirmou o e-mail e fica 30
        dias sem ser usada é apagada do mesmo jeito, automaticamente. O registro de comparações do plano grátis é
        apagado depois de 7 dias. Cópias de segurança do banco são mantidas por até 14 dias e depois descartadas.
      </p>

      <h2>Seus direitos</h2>
      <p>
        Você pode confirmar quais dados temos, corrigi-los, pedir uma cópia, revogar o consentimento e pedir a
        exclusão (art. 18). O nome se corrige em <Link to="/app/perfil">Perfil</Link>. Lá também estão o botão
        <strong> Baixar meus dados</strong>, que entrega na hora uma cópia de tudo o que guardamos sobre você, e o
        botão <strong>Excluir conta</strong>, que faz a exclusão na hora.
        {CONTACT_EMAIL ? <> Para os outros pedidos, escreva para <a href={`mailto:${CONTACT_EMAIL}`}>{CONTACT_EMAIL}</a>.</> : null}
      </p>

      <h2>Mudanças nesta política</h2>
      <p>Se a forma de tratar seus dados mudar, esta página será atualizada e a data no topo mudará.</p>
    </LegalPage>
  );
}

function Measurement() {
  if (!ANALYTICS && !ERROR_REPORTING) {
    return <p>Não usamos ferramentas de análise de uso nem de relatório de erros de terceiros.</p>;
  }
  return (
    <>
      <h2>O que medimos</h2>
      <ul>
        {ANALYTICS ? (
          <li>
            <strong>Uso do site ({ANALYTICS_NAME}):</strong> qual página foi aberta, de qual site a visita veio, o
            tipo de aparelho e navegador e o país. Sem cookie, sem guardar seu IP e sem criar um perfil seu: as visitas
            são contadas no total e não dá para saber quem é você. O endereço é registrado sem a parte depois do
            &quot;?&quot;, onde ficam os códigos dos links enviados por e-mail.
          </li>
        ) : null}
        {ERROR_REPORTING ? (
          <li>
            <strong>Erros (Sentry):</strong> quando algo quebra, enviamos o tipo do erro, o trecho do código onde
            ele aconteceu, o endereço da página (sem a parte depois do &quot;?&quot;), o navegador e o sistema. Não
            enviamos seu nome, e-mail, IP, senha, cookies nem o que você digitou.
          </li>
        ) : null}
      </ul>
      <p>Usamos esses dados só para entender o uso do Gomo e corrigir falhas (legítimo interesse, art. 7º, IX).</p>
    </>
  );
}

export function TermsPage() {
  return (
    <LegalPage title="Termos de Uso" head={TERMS_HEAD}>
      <p>Ao criar uma conta ou usar o Gomo, você concorda com estes termos.</p>
      <Controller />

      <h2>O que é o Gomo</h2>
      <p>
        O Gomo compara preços de supermercados de Volta Redonda e região a partir das informações que os próprios
        mercados publicam em seus sites. O Gomo não vende produtos, não faz entregas e não tem relação comercial com os
        supermercados comparados.
      </p>

      <h2>Sobre os preços</h2>
      <ul>
        <li>Os preços são coletados várias vezes por dia e cada um mostra quando foi visto. Um mercado pode mudar o preço, encerrar uma promoção ou ficar sem o produto entre uma coleta e outra.</li>
        <li>O preço da loja física pode ser diferente do preço publicado no site do mercado.</li>
        <li>Promoções que dependem de clube, aplicativo ou quantidade mínima aparecem separadas e não entram no total.</li>
        <li>Confira o preço no mercado antes de comprar. O Gomo não se responsabiliza por diferenças entre o preço exibido e o cobrado.</li>
      </ul>

      <h2>Sua conta</h2>
      <ul>
        <li>Use um e-mail seu e uma senha só sua; você responde pelo que for feito com a sua conta.</li>
        <li>Não é permitido usar o Gomo para coletar dados em massa, sobrecarregar o serviço ou contornar os limites do plano.</li>
      </ul>

      <h2>Planos</h2>
      <p>
        O plano grátis tem limites descritos na página de <Link to="/assinar">planos</Link>. O Premium é pago por
        período, 1 mês ou 1 ano, por Pix ou cartão na página do Mercado Pago, sem fidelidade e sem cobrança automática.
        Pagar de novo antes do fim soma um novo período. Quando o período acaba sem renovação, a conta volta ao plano
        grátis, com as listas guardadas. Nos 7 dias seguintes ao pagamento, você pode desistir e pedir o reembolso
        integral pelo suporte (Código de Defesa do Consumidor, art. 49); com o reembolso, o Premium termina.
      </p>

      <h2>Disponibilidade</h2>
      <p>
        Trabalhamos para manter o Gomo no ar e os preços atualizados, mas o serviço pode ficar indisponível ou um
        mercado pode ficar temporariamente sem preços, por exemplo quando muda o próprio site.
      </p>

      <h2>Encerramento</h2>
      <p>Você pode excluir sua conta a qualquer momento em <Link to="/app/perfil">Perfil</Link>. Veja na <Link to="/privacidade">Política de Privacidade</Link> o que acontece com seus dados.</p>

      <h2>Mudanças nestes termos</h2>
      <p>Mudanças importantes serão avisadas no próprio app antes de valer.</p>
    </LegalPage>
  );
}

function Controller() {
  if (!RESPONSIBLE && !CONTACT_EMAIL) return null;
  return (
    <p>
      {RESPONSIBLE ? <>Responsável pelo Gomo e pelo tratamento dos dados: <strong>{RESPONSIBLE}</strong>. </> : null}
      {CONTACT_EMAIL ? <>Contato: <a href={`mailto:${CONTACT_EMAIL}`}>{CONTACT_EMAIL}</a>.</> : null}
    </p>
  );
}

function LegalPage({ title, head, children }: { title: string; head: PageHead; children: ReactNode }) {
  usePageMeta({
    title: head.title,
    description: head.description,
    canonicalPath: head.path,
  });

  return (
    <main className="min-h-screen bg-[#f7f7f8] px-4 py-10 sm:py-16">
      <article className="legal-page surface mx-auto w-full max-w-3xl p-6 sm:p-10">
        <Link to="/" aria-label="Gomo, página inicial"><BrandLogo /></Link>
        <h1 className="mt-8 text-3xl font-extrabold tracking-tight">{title}</h1>
        <p className="mt-2 text-sm text-muted">Atualizado em {UPDATED_AT}.</p>
        <div className="mt-6">{children}</div>
        <nav aria-label="Documentos" className="mt-10 flex flex-wrap gap-4 border-t border-border pt-6 text-sm font-semibold">
          <Link to="/termos" className="text-primary hover:underline">Termos de Uso</Link>
          <Link to="/privacidade" className="text-primary hover:underline">Política de Privacidade</Link>
          <Link to="/" className="text-muted hover:underline">Voltar ao início</Link>
        </nav>
      </article>
    </main>
  );
}
