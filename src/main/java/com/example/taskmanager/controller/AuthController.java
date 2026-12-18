package com.example.taskmanager.controller;

import com.example.taskmanager.dto.LoginRequestDTO;
import com.example.taskmanager.dto.LoginResponseDTO;
import com.example.taskmanager.dto.UsuarioRequestDTO;
import com.example.taskmanager.dto.UsuarioResponseDTO;
import com.example.taskmanager.model.Usuario;
import com.example.taskmanager.service.AuthService;
import com.example.taskmanager.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioService usuarioService;
    private final AuthService authService;

    public AuthController(UsuarioService usuarioService, AuthService authService) {
        this.usuarioService = usuarioService;
        this.authService = authService;
    }


    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDTO> cadastrarUsuario(@RequestBody UsuarioRequestDTO dto){

        Usuario user = new Usuario();

        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());

        Usuario usuarioCriado = usuarioService.criarUsuario(user);

        UsuarioResponseDTO response = new UsuarioResponseDTO();
         response.setId(usuarioCriado.getId());
         response.setUsername(usuarioCriado.getUsername());
         response.setRole(usuarioCriado.getRole());


        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO dto){

        String jwt = authService.autenticar(dto.getUsername(), dto.getPassword());

        LoginResponseDTO responseDTO = new LoginResponseDTO();
        responseDTO.setToken(jwt);

        return ResponseEntity.ok(responseDTO);
    }

}
