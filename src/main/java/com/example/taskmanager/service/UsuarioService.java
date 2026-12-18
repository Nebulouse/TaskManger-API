package com.example.taskmanager.service;

import com.example.taskmanager.model.Usuario;
import com.example.taskmanager.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public Usuario criarUsuario(Usuario usuario){

        if (usuarioRepository.findByUsername(usuario.getUsername()).isPresent()){

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username já cadastrado"
            );

        }

        String hash = passwordEncoder.encode(usuario.getPassword());

        usuario.setPassword(hash);
        usuario.setRole("USER");

        return usuarioRepository.save(usuario);
    }

}
