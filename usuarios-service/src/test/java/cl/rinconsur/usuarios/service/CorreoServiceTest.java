package cl.rinconsur.usuarios.service;

import cl.rinconsur.usuarios.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class CorreoServiceTest {

    @Test
    void sinCorreoConfiguradoNoEnviaNada() {
        JavaMailSender enviador = mock(JavaMailSender.class);
        CorreoService servicio = new CorreoService(enviador, "");

        servicio.enviar("ana@correo.cl", "Asunto", "Texto");

        verify(enviador, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void conCorreoConfiguradoEnviaElMensajeConLosDatosCorrectos() {
        JavaMailSender enviador = mock(JavaMailSender.class);
        CorreoService servicio = new CorreoService(enviador, "rincon@correo.cl");

        servicio.enviar("ana@correo.cl", "Asunto", "Texto");

        ArgumentCaptor<SimpleMailMessage> captura = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(enviador).send(captura.capture());
        assertEquals("rincon@correo.cl", captura.getValue().getFrom());
        assertEquals("ana@correo.cl", captura.getValue().getTo()[0]);
        assertEquals("Asunto", captura.getValue().getSubject());
        assertEquals("Texto", captura.getValue().getText());
    }

    @Test
    void siElEnvioFallaLanzaReglaDeNegocio() {
        JavaMailSender enviador = mock(JavaMailSender.class);
        doThrow(new MailSendException("fallo")).when(enviador).send(any(SimpleMailMessage.class));
        CorreoService servicio = new CorreoService(enviador, "rincon@correo.cl");

        assertThrows(ReglaNegocioException.class, () -> servicio.enviar("ana@correo.cl", "A", "T"));
    }
}
