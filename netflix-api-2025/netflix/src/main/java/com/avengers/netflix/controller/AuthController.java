package com.avengers.netflix.controller;

import com.avengers.netflix.model.Usuario;
import com.avengers.netflix.security.JwtUtil;
import com.avengers.netflix.utils.CriptografiaUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final Map<String, Usuario> usuarios = new ConcurrentHashMap<>();

    @PostMapping("/register")
    public String register(@RequestBody Usuario novo) {
        if (usuarios.containsKey(novo.getEmail())) {
            return "E-mail já cadastrado!";
        }
        novo.setSenhaHash(CriptografiaUtils.sha256(novo.getSenhaHash()));
        novo.setConfirmado(true); // para simplificar
        usuarios.put(novo.getEmail(), novo);
        return "Usuário cadastrado com sucesso!";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String senha) {
        Usuario u = usuarios.get(email);
        if (u == null || !u.isConfirmado()) {
            return "Usuário não encontrado ou não confirmado.";
        }
        String hash = CriptografiaUtils.sha256(senha);
        if (!hash.equals(u.getSenhaHash())) {
            return "Senha incorreta.";
        }
        return JwtUtil.gerarToken(email);
    }

    @GetMapping("/validar")
    public String validar(@RequestParam String token) {
        String email = JwtUtil.validarToken(token);
        return email != null ? "Token válido para: " + email : "Token inválido.";
    }
}
