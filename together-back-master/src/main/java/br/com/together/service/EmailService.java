package br.com.together.service;

import br.com.together.exception.RegraNegocioException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarEmailConfirmacao(String nome, String para, String codigo) {
        EmailConfig cfg = new EmailConfig(
                "Confirmação de email - TogetHER",
                "Confirme seu email",
                "#fff0f7", "#c0195e", "#f5b8d8",
                "#ff0d84", "#45047f",
                "Seja bem-vinda ao TogetHER.",
                "Estamos juntas com você. Para confirmar seu email e ativar sua conta, insira o código abaixo no aplicativo:",
                "Se você não criou uma conta no TogetHER, ignore este email com segurança."
        );
        enviarEmailComCodigo(nome, para, codigo, cfg);
    }

    public void enviarEmailRecuperacaoSenha(String nome, String para, String codigo) {
        EmailConfig cfg = new EmailConfig(
                "Recuperação de senha - TogetHER",
                "Redefinição de senha",
                "#f3eeff", "#6b2fa0", "#d4b3f5",
                "#9b4fd4", "#6b2fa0",
                null,
                "Recebemos um pedido para redefinir a senha da sua conta. Utilize o código abaixo no aplicativo para criar uma nova senha:",
                "Se você não solicitou a redefinição de senha, ignore este email com segurança. Sua conta continua protegida."
        );
        enviarEmailComCodigo(nome, para, codigo, cfg);
    }

    private void enviarEmailComCodigo(String nome, String para, String codigo, EmailConfig cfg) {
        try {
            String primeiroNome = nome != null ? nome.trim().split("\\s+")[0] : "";
            String saudacao = cfg.complementoGreeting != null
                    ? "Olá, " + primeiroNome + "! " + cfg.complementoGreeting
                    : "Olá, " + primeiroNome + "!";

            String[] digitos = codigo.split("");
            String blocoDigitos = digitosTd(digitos, cfg.digitoColor, cfg.digitoBorder);

            String html = buildHtml(saudacao, codigo, blocoDigitos, cfg);

            MimeMessage mensagem = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, true, "UTF-8");
            helper.setTo(para);
            helper.setSubject(cfg.assunto);
            helper.setText(html, true);
            mailSender.send(mensagem);

        } catch (Exception e) {
            throw new RegraNegocioException("Erro ao enviar email");
        }
    }

    private String buildHtml(String saudacao, String codigo, String blocoDigitos, EmailConfig cfg) {
        return "<!DOCTYPE html>"
                + "<html lang=\"pt-BR\">"
                + "<head>"
                + "<meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1.0\">"
                + "<style>"
                + "body,table,td,p,a{-webkit-text-size-adjust:100%;-ms-text-size-adjust:100%;}"
                + "table,td{mso-table-lspace:0pt;mso-table-rspace:0pt;}"
                + "img{border:0;height:auto;line-height:100%;outline:none;text-decoration:none;}"
                + "body{margin:0;padding:0;background-color:#e8e8e8;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;}"
                + "@media (prefers-color-scheme:dark){"
                + "body,.outer{background-color:#111!important;}"
                + ".card{background-color:#1a1a2e!important;}"
                + ".body-td{background-color:#1a1a2e!important;}"
                + ".footer-td{background-color:#13131f!important;}"
                + ".footer-txt{color:#444!important;}"
                + ".badge-el{background-color:rgba(69,4,127,0.35)!important;color:#c89aff!important;border-color:rgba(160,80,255,0.4)!important;}"
                + ".greeting{color:#c89aff!important;}"
                + ".body-txt{color:#999!important;}"
                + ".code-box{background-color:rgba(255,13,132,0.06)!important;border-color:rgba(255,13,132,0.45)!important;}"
                + ".digit{background-color:#231830!important;border-color:rgba(160,80,255,0.25)!important;color:#c89aff!important;}"
                + ".copy-hint{color:#888!important;}"
                + ".copy-code{color:#c89aff!important;letter-spacing:6px!important;}"
                + ".divider-td{border-color:rgba(255,255,255,0.07)!important;}"
                + ".note{color:#555!important;}"
                + "}"
                + "</style>"
                + "</head>"
                + "<body style=\"margin:0;padding:0;background-color:#e8e8e8;\">"

                + "<table class=\"outer\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\"background-color:#e8e8e8;\">"
                + "<tr><td align=\"center\" style=\"padding:36px 16px;\">"

                + "<table class=\"card\" width=\"540\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" "
                + "style=\"max-width:540px;width:100%;background-color:#ffffff;border-radius:16px;overflow:hidden;\">"

                + "<tr>"
                + "<td style=\"background:linear-gradient(135deg,#45047f 0%,#c0195e 55%,#ff0d84 100%);padding:0;border-radius:16px 16px 0 0;\">"
                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\">"
                + "<tr><td align=\"center\" style=\"padding:38px 24px 32px;\">"
                + "<p style=\"font-size:30px;font-weight:800;color:#ffffff;letter-spacing:-0.5px;margin:0 0 5px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">TogetHER</p>"
                + "<p style=\"font-size:12px;color:rgba(255,255,255,0.6);margin:0;letter-spacing:0.5px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">Juntas em cada jornada</p>"
                + "</td></tr>"
                + "</table>"
                + "</td>"
                + "</tr>"

                + "<tr>"
                + "<td class=\"body-td\" style=\"background-color:#ffffff;padding:36px 32px 28px;\">"

                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\">"
                + "<tr><td align=\"center\" style=\"padding-bottom:22px;\">"
                + "<span class=\"badge-el\" style=\"display:inline-block;padding:5px 18px;border-radius:20px;font-size:11.5px;font-weight:600;letter-spacing:0.3px;"
                + "background-color:" + cfg.badgeBg + ";color:" + cfg.badgeColor + ";border:1px solid " + cfg.badgeBorder + ";font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">"
                + cfg.badge + "</span>"
                + "</td></tr>"
                + "</table>"

                + "<p class=\"greeting\" style=\"font-size:17px;font-weight:700;color:#45047f;margin:0 0 10px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">" + saudacao + "</p>"
                + "<p class=\"body-txt\" style=\"font-size:13.5px;color:#555;line-height:1.85;margin:0 0 28px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">" + cfg.texto + "</p>"

                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\">"
                + "<tr><td align=\"center\" style=\"padding-bottom:14px;\">"
                + "<table cellpadding=\"0\" cellspacing=\"0\" border=\"0\">"
                + "<tr><td class=\"code-box\" style=\"padding:18px 24px;background-color:#fdf6ff;border:2px dashed " + cfg.dashBorder + ";border-radius:12px;\">"
                + "<table cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr>"
                + blocoDigitos
                + "</tr></table>"
                + "</td></tr>"
                + "</table>"
                + "</td></tr>"

                + "<tr><td align=\"center\" style=\"padding-bottom:4px;\">"
                + "<p class=\"copy-hint\" style=\"font-size:11.5px;color:#999;margin:0 0 6px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">Selecione e copie o código abaixo:</p>"
                + "<p class=\"copy-code\" style=\"font-size:22px;font-weight:700;color:" + cfg.digitoColor + ";letter-spacing:8px;margin:0;font-family:'Courier New',monospace;\">" + codigo + "</p>"
                + "</td></tr>"
                + "</table>"

                + "<table width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" style=\"margin:22px 0;\">"
                + "<tr><td class=\"divider-td\" style=\"border-top:1px solid #eee;font-size:0;line-height:0;\">&nbsp;</td></tr>"
                + "</table>"

                + "<p class=\"note\" style=\"font-size:11.5px;color:#888;line-height:1.7;text-align:center;margin:0 0 6px;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">"
                + "<strong>Atenção:</strong> este código expira em 10 minutos.</p>"
                + "<p class=\"note\" style=\"font-size:11.5px;color:#888;line-height:1.7;text-align:center;margin:0;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">" + cfg.notaFinal + "</p>"

                + "</td>"
                + "</tr>"

                + "<tr>"
                + "<td class=\"footer-td\" style=\"background-color:#f7f7f7;padding:16px 24px;text-align:center;border-radius:0 0 16px 16px;\">"
                + "<p class=\"footer-txt\" style=\"font-size:10.5px;color:#bbb;margin:0;font-family:'Segoe UI',Tahoma,Geneva,Verdana,sans-serif;\">"
                + "Este é um email automático, por favor não responda &nbsp;&middot;&nbsp; &copy; 2025 TogetHER</p>"
                + "</td>"
                + "</tr>"

                + "</table>"
                + "</td></tr>"
                + "</table>"
                + "</body></html>";
    }

    private String digitosTd(String[] digitos, String cor, String borderColor) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < digitos.length; i++) {
            sb.append(digitoTd(digitos[i], cor, borderColor));
            if (i < digitos.length - 1) {
                sb.append("<td style=\"width:8px;\"></td>");
            }
        }
        return sb.toString();
    }

    private String digitoTd(String digito, String cor, String borderColor) {
        return "<td class=\"digit\" style=\"width:44px;height:54px;text-align:center;vertical-align:middle;"
                + "background-color:#ffffff;border:1px solid " + borderColor + ";border-radius:8px;"
                + "font-size:26px;font-weight:700;color:" + cor + ";font-family:'Courier New',monospace;\">"
                + digito + "</td>";
    }

    private static class EmailConfig {
        final String assunto;
        final String badge;
        final String badgeBg;
        final String badgeColor;
        final String badgeBorder;
        final String dashBorder;
        final String digitoColor;
        final String digitoBorder;
        final String complementoGreeting;
        final String texto;
        final String notaFinal;

        EmailConfig(String assunto, String badge,
                    String badgeBg, String badgeColor, String badgeBorder,
                    String dashBorder, String digitoColor,
                    String complementoGreeting, String texto, String notaFinal) {
            this.assunto = assunto;
            this.badge = badge;
            this.badgeBg = badgeBg;
            this.badgeColor = badgeColor;
            this.badgeBorder = badgeBorder;
            this.dashBorder = dashBorder;
            this.digitoColor = digitoColor;
            this.digitoBorder = badgeBorder;
            this.complementoGreeting = complementoGreeting;
            this.texto = texto;
            this.notaFinal = notaFinal;
        }
    }
}