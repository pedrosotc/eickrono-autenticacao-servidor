package com.eickrono.api.identidade.adaptador.saida.email;

import com.eickrono.api.identidade.aplicacao.servico.CanalEnvioCodigo;
import com.eickrono.api.identidade.dominio.modelo.CanalVerificacao;
import com.eickrono.api.identidade.dominio.modelo.RegistroDispositivo;
import com.eickrono.api.identidade.aplicacao.modelo.ConfiguracaoCadastroEmail;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

/** Envia por SMTP o código de confirmação do registro de dispositivo. */
public class CanalEnvioCodigoEmailSmtp implements CanalEnvioCodigo {

    private static final Logger LOGGER = LoggerFactory.getLogger(CanalEnvioCodigoEmailSmtp.class);

    private final JavaMailSender javaMailSender;
    private final ConfiguracaoCadastroEmail cadastroEmailProperties;

    public CanalEnvioCodigoEmailSmtp(
            final JavaMailSender javaMailSender,
            final ConfiguracaoCadastroEmail cadastroEmailProperties) {
        this.javaMailSender = Objects.requireNonNull(javaMailSender, "javaMailSender e obrigatorio");
        this.cadastroEmailProperties = Objects.requireNonNull(
                cadastroEmailProperties, "cadastroEmailProperties e obrigatorio");
    }

    @Override
    public CanalVerificacao canal() {
        return CanalVerificacao.EMAIL;
    }

    @Override
    public void enviar(final RegistroDispositivo registro, final String destino, final String codigo) {
        RegistroDispositivo registroValidado = Objects.requireNonNull(registro, "registro e obrigatorio");
        String destinatario = Objects.requireNonNull(destino, "destino e obrigatorio").trim();
        String codigoVerificacao = Objects.requireNonNull(codigo, "codigo e obrigatorio").trim();
        if (destinatario.isBlank() || codigoVerificacao.isBlank()) {
            throw new IllegalArgumentException("destino e codigo sao obrigatorios");
        }

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setTo(destinatario);
        mensagem.setFrom(cadastroEmailProperties.getRemetente());
        if (cadastroEmailProperties.getResponderPara() != null
                && !cadastroEmailProperties.getResponderPara().isBlank()) {
            mensagem.setReplyTo(cadastroEmailProperties.getResponderPara());
        }
        mensagem.setSubject("Código de verificação do dispositivo - " + cadastroEmailProperties.getNomeAplicacao());
        mensagem.setText(String.join(System.lineSeparator(),
                "Olá,",
                "",
                "Você solicitou o registro de um dispositivo no %s.",
                "",
                "Código de verificação: %s",
                "Válido até: %s",
                "",
                "Se você não reconhece esta solicitação, ignore esta mensagem.",
                ""
        ).formatted(
                cadastroEmailProperties.getNomeAplicacao(),
                codigoVerificacao,
                registroValidado.getExpiraEm()
        ));

        try {
            javaMailSender.send(mensagem);
            LOGGER.info("Código de verificação de dispositivo enviado por SMTP.");
        } catch (MailException ex) {
            throw new IllegalStateException("Falha ao enviar o código de verificação do dispositivo por SMTP.", ex);
        }
    }
}
