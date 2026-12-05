package cl.rinconsur.usuarios.service;

import cl.rinconsur.usuarios.exception.ReglaNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// Este servicio se encarga solo de mandar correos, asi el resto del codigo no sabe nada de SMTP
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final JavaMailSender enviador;
    private final String remitente;

    public CorreoService(JavaMailSender enviador, @Value("${app.correo.remitente:}") String remitente) {
        this.enviador = enviador;
        this.remitente = remitente;
    }

    public void enviar(String para, String asunto, String texto) {
        // si no hay correo configurado (MAIL_USUARIO vacio) no se manda nada, solo se muestra en consola
        // lo deje asi para poder probar en el computador sin cuenta de gmail
        if (remitente == null || remitente.isBlank()) {
            log.warn(">>> CORREO NO CONFIGURADO. Mensaje para {} | {} | {}", para, asunto, texto);
            return;
        }
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setFrom(remitente);
            mensaje.setTo(para);
            mensaje.setSubject(asunto);
            mensaje.setText(texto);
            enviador.send(mensaje);
        } catch (MailException e) {
            // si el correo falla avisamos con un mensaje claro en vez de un error raro del servidor
            throw new ReglaNegocioException("No se pudo enviar el correo. Revisa que el correo exista y la configuración del servidor");
        }
    }
}
