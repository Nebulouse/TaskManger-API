package com.example.taskmanager.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordEncoderTest {

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void configurarPasswordEncoder(){

        passwordEncoder = new SecurityConfig().passwordEncoder();

    }

    @Test
    void deveGerarHashDiferenteDaSenhaOriginal(){

        String senha = "MinhaSenha123";

        String hash = passwordEncoder.encode(senha);

        assertNotEquals(senha,hash);
    }

    @Test
    void deveRetornarTrueQuandoSenhaCorresponderAoHash(){

        String senha = "MinhaSenha123";

        String hash = passwordEncoder.encode(senha);

        assertTrue(passwordEncoder.matches(senha, hash));

    }
    @Test
    void deveRetornarFalseQuandoSenhaNaoCorresponderAoHash() {

        String senha = "MinhaSenha123";
        String hash = passwordEncoder.encode(senha);

        assertFalse(passwordEncoder.matches("SenhaErrada456", hash));
    }

    @Test
    void deveGerarHashesDiferentesParaMesmaSenha() {

        String senha = "MinhaSenha123";

        String hash1 = passwordEncoder.encode(senha);
        String hash2 = passwordEncoder.encode(senha);

        assertNotEquals(hash1, hash2);

        assertTrue(passwordEncoder.matches(senha, hash1));
        assertTrue(passwordEncoder.matches(senha, hash2));
    }

}
