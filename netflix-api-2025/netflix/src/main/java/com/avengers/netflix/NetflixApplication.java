package com.avengers.netflix;

import com.avengers.netflix.model.Usuario;
import com.avengers.netflix.security.JwtUtil;
import com.avengers.netflix.view.TelaCadastro;
import com.avengers.netflix.view.TelaLogin;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
public class NetflixApplication {

	public static void main(String[] args) {

		SpringApplication.run(NetflixApplication.class, args);

		Map<String, Usuario> repositorio = new ConcurrentHashMap<>();
		Map<String, String> tokens = new ConcurrentHashMap<>();

		TelaCadastro telaCadastro = new TelaCadastro(repositorio, tokens);
		TelaLogin telaLogin = new TelaLogin(repositorio);

		Scanner scanner = new Scanner(System.in);

		while (true) {
			System.out.println("=== Backendflix ===");
			System.out.println("1 - Cadastrar");
			System.out.println("2 - Confirmar conta (cole token)");
			System.out.println("3 - Login e gerar token JWT");
			System.out.println("4 - Validar token JWT");
			System.out.println("0 - Sair");
			System.out.print("Opção: ");
			String op = scanner.nextLine().trim();

			if ("1".equals(op)) {
				telaCadastro.mostrar();

			} else if ("2".equals(op)) {
				System.out.print("Token: ");
				String token = scanner.nextLine().trim();
				String email = tokens.remove(token);

				if (email == null) {
					System.out.println("Token inválido.");
				} else {
					Usuario u = repositorio.get(email);
					if (u != null) {
						u.setConfirmado(true);
						System.out.println("Conta confirmada para " + email);
					} else {
						System.out.println("Usuário não encontrado.");
					}
				}

			} else if ("3".equals(op)) {
				// Login normal
				telaLogin.mostrar();

				// Após o login, gerar token JWT
				System.out.print("Deseja gerar token JWT de acesso? (s/n): ");
				String gerar = scanner.nextLine().trim();

				if (gerar.equalsIgnoreCase("s")) {
					System.out.print("Digite o e-mail novamente para gerar token: ");
					String email = scanner.nextLine().trim();
					Usuario u = repositorio.get(email);

					if (u != null && u.isConfirmado()) {
						String jwt = JwtUtil.gerarToken(email);
						System.out.println("Token JWT gerado com sucesso:");
						System.out.println(jwt);
					} else {
						System.out.println("Usuário não encontrado ou não confirmado!");
					}
				}

			} else if ("4".equals(op)) {
				System.out.print("Cole o token JWT para validar: ");
				String tokenJwt = scanner.nextLine().trim();
				String email = JwtUtil.validarToken(tokenJwt);

				if (email != null) {
					System.out.println("Token válido! Acesso confirmado para: " + email);
				} else {
					System.out.println("Token inválido ou expirado!");
				}

			} else if ("0".equals(op)) {
				System.out.println("Saindo...");
				break;

			} else {
				System.out.println("Opção inválida.");
			}
		}
	}
}
