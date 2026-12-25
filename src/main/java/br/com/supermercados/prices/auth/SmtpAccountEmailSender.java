package br.com.supermercados.prices.auth;

import br.com.supermercados.prices.seo.SiteAddress;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
class SmtpAccountEmailSender implements AccountEmailSender {

    private static final String EMAIL_VERIFICATION =
            "Falta pouco: confirme seu e-mail para completar sua conta no Gomo.\n\n"
            + "Abra este link:\n%s\n\n"
            + "O link só funciona uma vez e por pouco tempo. Se ele vencer, peça outro no seu perfil.\n"
            + "Se você não criou uma conta no Gomo, pode ignorar esta mensagem.";
    private static final String PASSWORD_RESET =
            "Recebemos um pedido para criar uma nova senha da sua conta no Gomo.\n\n"
            + "Abra este link para escolher a senha:\n%s\n\n"
            + "O link só funciona uma vez e por pouco tempo. Se ele vencer, use \"Esqueci minha senha\" de novo.\n"
            + "Se não foi você, pode ignorar esta mensagem: sua senha continua a mesma.";
    private static final String EXISTING_ACCOUNT_NOTICE =
            "Alguém tentou criar uma conta no Gomo com este e-mail, mas ele já tem uma conta.\n\n"
            + "Se foi você, entre com sua senha ou use \"Esqueci minha senha\" para criar uma nova.\n"
            + "Se não foi você, pode ignorar esta mensagem: nada mudou na sua conta.";

    private final JavaMailSender mailSender;
    private final SiteAddress site;
    private final String sender;

    SmtpAccountEmailSender(
        JavaMailSender mailSender,
        SiteAddress site,
        @Value("${app.mail.from}") String sender) {

        if (!site.configured()) {
            throw new IllegalStateException("SITE_URL is required when MAIL_ENABLED=true: account e-mails link to the site");
        }

        this.mailSender = mailSender;
        this.site = site;
        this.sender = sender;
    }

    @Override
    public void sendEmailVerification(String recipient, String token) {
        send(
            recipient,
            "Confirme seu e-mail no Gomo",
            EMAIL_VERIFICATION.formatted(link("/confirmar-email", token)));
    }

    @Override
    public void sendPasswordReset(String recipient, String token) {
        send(
            recipient,
            "Crie uma nova senha no Gomo",
            PASSWORD_RESET.formatted(link("/redefinir-senha", token)));
    }

    @Override
    public void sendExistingAccountNotice(String recipient) {
        send(recipient, "Tentativa de cadastro com seu e-mail", EXISTING_ACCOUNT_NOTICE);
    }

    private String link(String path, String token) {
        return site.base() + path + "#" + token;
    }

    private void send(String recipient, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }
}
