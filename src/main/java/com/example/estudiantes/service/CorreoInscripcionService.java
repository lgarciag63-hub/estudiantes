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
public class CorreoInscripcionService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String correoRemitente;

    public CorreoInscripcionService(
            JavaMailSender mailSender
    ) {
        this.mailSender = mailSender;
    }

    public void enviarConfirmacion(
            Estudiante estudiante
    ) throws MessagingException {

        MimeMessage mensaje =
                mailSender.createMimeMessage();

        MimeMessageHelper helper =
                new MimeMessageHelper(
                        mensaje,
                        true,
                        "UTF-8"
                );

        helper.setFrom(correoRemitente);
        helper.setTo(estudiante.getCorreo());
        helper.setSubject(
                "Confirmación de inscripción de cursos"
        );

        helper.setText(
                construirCorreo(estudiante),
                true
        );

        mailSender.send(mensaje);
    }

    private String construirCorreo(
            Estudiante estudiante
    ) {
        String nombre = HtmlUtils.htmlEscape(
                estudiante.getNombre()
        );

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

        StringBuilder filas = new StringBuilder();

        cursosPorCarrera.forEach(
                (carrera, cursos) -> {

                    for (int i = 0; i < cursos.size(); i++) {

                        Curso curso = cursos.get(i);

                        filas.append("<tr>");

                        if (i == 0) {
                            filas.append("<td rowspan='")
                                    .append(cursos.size())
                                    .append("' style='")
                                    .append("padding:12px;")
                                    .append("border:1px solid #dee2e6;")
                                    .append("font-weight:bold;")
                                    .append("color:#198754;'>")
                                    .append(
                                            HtmlUtils.htmlEscape(
                                                    carrera
                                            )
                                    )
                                    .append("</td>");
                        }

                        filas.append(
                                        "<td style='padding:12px;"
                                                + "border:1px solid #dee2e6;'>"
                                )
                                .append(
                                        HtmlUtils.htmlEscape(
                                                curso.getNombre()
                                        )
                                )
                                .append("</td>");

                        filas.append("</tr>");
                    }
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
                    padding:25px;
                    background-color:#f4f6f8;
                    font-family:Arial,sans-serif;">

                    <div style="
                        max-width:650px;
                        margin:auto;
                        background-color:white;
                        border-radius:12px;
                        overflow:hidden;
                        box-shadow:0 5px 18px rgba(0,0,0,0.12);">

                        <div style="
                            padding:25px;
                            background:linear-gradient(
                                135deg,
                                #198754,
                                #0d6efd
                            );
                            color:white;
                            text-align:center;">

                            <h1 style="margin:0;">
                                Inscripción confirmada
                            </h1>

                        </div>

                        <div style="padding:30px;">

                            <h2>
                                Estimado/a %s:
                            </h2>

                            <p style="
                                color:#495057;
                                line-height:1.6;">

                                Su inscripción fue realizada
                                correctamente. Se le asignaron
                                los siguientes cursos:

                            </p>

                            <table style="
                                width:100%%;
                                border-collapse:collapse;
                                margin-top:20px;">

                                <thead>
                                    <tr>
                                        <th style="
                                            padding:12px;
                                            background-color:#212529;
                                            color:white;
                                            border:1px solid #212529;">
                                            Carrera
                                        </th>

                                        <th style="
                                            padding:12px;
                                            background-color:#212529;
                                            color:white;
                                            border:1px solid #212529;">
                                            Curso
                                        </th>
                                    </tr>
                                </thead>

                                <tbody>
                                    %s
                                </tbody>

                            </table>

                            <p style="
                                margin-top:25px;
                                color:#6c757d;">

                                Puede consultar su inscripción
                                iniciando sesión en el portal
                                del estudiante.

                            </p>

                        </div>

                        <div style="
                            padding:18px;
                            background-color:#212529;
                            color:white;
                            text-align:center;
                            font-size:13px;">

                            Sistema de Gestión de Estudiantes

                        </div>

                    </div>

                </body>
                </html>
                """.formatted(nombre, filas);
    }
}