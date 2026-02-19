package com.example.gestioneventos.service;

import com.example.gestioneventos.security.model.Usuario;
import com.example.gestioneventos.security.repo.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // ENVIAR EMAIL INDIVIDUAL
    public void enviarCorreo(String to, String subject, String content) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(content);
        mailSender.send(message);
    }

    // ENVIAR EMAIL A TODOS LOS USUARIOS
    public void enviarATodos(String subject, String content) {
        List<Usuario> usuarios = usuarioRepository.findAll();
        String[] destinatarios = usuarios.stream()
                .map(Usuario::getEmail)
                .toArray(String[]::new);

        if (destinatarios.length > 0) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(destinatarios);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
        }
    }

}
