package com.example.estudiantes.service;

import com.example.estudiantes.entity.Curso;
import com.example.estudiantes.entity.Estudiante;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CorreoService {

    private final JavaMailSender javaMailSender;

    @Value("${spring.mail.username}")
    private String correoRemitente;

    public CorreoService(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    public void enviarCorreoAsignacion(
            Estudiante estudiante
    ) {
        try {
            MimeMessage mensaje =
                    javaMailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(
                            mensaje,
                            false,
                            "UTF-8"
                    );

            helper.setFrom(correoRemitente);
            helper.setTo(estudiante.getCorreo());
            helper.setSubject(
                    "Asignación de carreras y cursos"
            );

            helper.setText(
                    construirCorreoHtml(estudiante),
                    true
            );

            javaMailSender.send(mensaje);

            System.out.println(
                    "Correo enviado correctamente a: "
                            + estudiante.getCorreo()
            );

        } catch (MessagingException error) {

            throw new IllegalStateException(
                    "No se pudo construir el correo.",
                    error
            );
        }
    }

    private String construirCorreoHtml(
            Estudiante estudiante
    ) {
        Map<String, List<Curso>> cursosPorCarrera =
                estudiante.getCursos()
                        .stream()
                        .collect(
                                Collectors.groupingBy(
                                        curso ->
                                                curso.getCarrera()
                                                        .getNombre(),
                                        LinkedHashMap::new,
                                        Collectors.toList()
                                )
                        );

        StringBuilder filas =
                new StringBuilder();

        cursosPorCarrera.forEach(
                (nombreCarrera, cursos) -> {

                    filas.append("""
                            <tr>
                                <td style="
                                    padding:14px;
                                    border:1px solid #dddddd;
                                    font-weight:bold;
                                    color:#198754;
                                    vertical-align:top;
                                ">
                            """);

                    filas.append(escapar(nombreCarrera));

                    filas.append("""
                                </td>
                                <td style="
                                    padding:14px;
                                    border:1px solid #dddddd;
                                    vertical-align:top;
                                ">
                            """);

                    for (Curso curso : cursos) {
                        filas.append(
                                "<div style='margin-bottom:6px;'>"
                                        + "&#10003; "
                                        + escapar(curso.getNombre())
                                        + "</div>"
                        );
                    }

                    filas.append("""
                                </td>
                            </tr>
                            """);
                }
        );

        return """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                    <meta charset="UTF-8">
                </head>

                <body style="
                    margin:0;
                    padding:0;
                    background:#f4f4f4;
                    font-family:Arial, sans-serif;
                    color:#333333;
                ">

                    <div style="
                        max-width:650px;
                        margin:30px auto;
                        background:#ffffff;
                        border-radius:10px;
                        overflow:hidden;
                        box-shadow:0 4px 12px rgba(0,0,0,0.10);
                    ">

                        <div style="
                            background:#198754;
                            color:#ffffff;
                            text-align:center;
                            padding:25px;
                        ">
                            <h1 style="
                                margin:0;
                                font-size:25px;
                            ">
                                Asignación académica
                            </h1>

                            <p style="
                                margin:8px 0 0;
                                font-size:15px;
                            ">
                                Sistema de Estudiantes
                            </p>
                        </div>

                        <div style="padding:30px;">

                            <h2 style="
                                margin-top:0;
                                color:#198754;
                            ">
                                Estimado %s %s:
                            </h2>

                            <p style="
                                font-size:16px;
                                line-height:1.6;
                            ">
                                Su registro fue realizado correctamente.
                                A continuación se muestran las carreras
                                y cursos que fueron seleccionados.
                            </p>

                            <div style="
                                background:#e7f1ff;
                                color:#084298;
                                padding:12px;
                                border-radius:5px;
                                margin:20px 0;
                            ">
                                <strong>Semestre:</strong> %s
                            </div>

                            <table style="
                                width:100%%;
                                border-collapse:collapse;
                                margin-top:20px;
                            ">

                                <thead>
                                    <tr>
                                        <th style="
                                            background:#198754;
                                            color:white;
                                            padding:14px;
                                            border:1px solid #157347;
                                            text-align:left;
                                        ">
                                            Carrera
                                        </th>

                                        <th style="
                                            background:#198754;
                                            color:white;
                                            padding:14px;
                                            border:1px solid #157347;
                                            text-align:left;
                                        ">
                                            Cursos seleccionados
                                        </th>
                                    </tr>
                                </thead>

                                <tbody>
                                    %s
                                </tbody>

                            </table>

                            <div style="
                                margin-top:25px;
                                padding:15px;
                                background:#d1e7dd;
                                color:#0f5132;
                                border-radius:5px;
                                text-align:center;
                            ">
                                Su asignación quedó registrada
                                correctamente.
                            </div>

                            <p style="
                                margin-top:30px;
                                line-height:1.5;
                            ">
                                Saludos cordiales,<br>
                                <strong>
                                    Sistema de Estudiantes
                                </strong>
                            </p>

                        </div>

                        <div style="
                            background:#eeeeee;
                            color:#666666;
                            text-align:center;
                            padding:15px;
                            font-size:12px;
                        ">
                            Este correo fue generado automáticamente.
                        </div>

                    </div>

                </body>
                </html>
                """.formatted(
                escapar(estudiante.getNombre()),
                escapar(estudiante.getApellido()),
                estudiante.getSemestre(),
                filas.toString()
        );
    }

    private String escapar(String texto) {

        if (texto == null) {
            return "";
        }

        return HtmlUtils.htmlEscape(texto);
    }
}