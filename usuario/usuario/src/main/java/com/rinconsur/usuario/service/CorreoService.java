package com.rinconsur.usuario.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Envía los correos del microservicio (por ahora, el código de recuperación de clave).
 * Las credenciales SMTP se leen de variables de entorno (ver application.properties).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CorreoService {

    private final JavaMailSender mailSender;

    @Value("${app.correo.remitente:}")
    private String remitente;

    // Solo desarrollo: si tiene valor, todos los códigos llegan a esta casilla
    @Value("${app.correo.destino-pruebas:}")
    private String destinoPruebas;

    public void enviarCodigoRecuperacion(String correoUsuario, String nombre, String codigo, long minutosVigencia) {
        if (remitente == null || remitente.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El envío de correos no está configurado en el servidor");
        }

        boolean modoPruebas = destinoPruebas != null && !destinoPruebas.isBlank();
        String destino = modoPruebas ? destinoPruebas.trim() : correoUsuario;

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destino);
        mensaje.setSubject(modoPruebas
                ? "[PRUEBAS] Código de recuperación para " + correoUsuario
                : "Rincón Sur - Código de recuperación");
        mensaje.setText(armarTexto(nombre, codigo, minutosVigencia));

        try {
            mailSender.send(mensaje);
        } catch (MailException e) {
            log.error("No se pudo enviar el correo de recuperación a {}: {}", destino, e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo enviar el correo. Intenta nuevamente en unos minutos");
        }
    }

    private String armarTexto(String nombre, String codigo, long minutosVigencia) {
        String saludo = (nombre == null || nombre.isBlank()) ? "Hola" : "Hola " + nombre;
        return saludo + ",\n\n"
                + "Recibimos una solicitud para recuperar tu contraseña de Rincón Sur.\n\n"
                + "Tu código de verificación es: " + codigo + "\n\n"
                + "El código vence en " + minutosVigencia + " minutos y sirve una sola vez.\n"
                + "Si no lo solicitaste, ignora este correo: tu contraseña no cambiará.\n\n"
                + "Equipo Rincón Sur";
    }
}
