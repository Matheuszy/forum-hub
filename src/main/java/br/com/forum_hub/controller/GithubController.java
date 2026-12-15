package br.com.forum_hub.controller;

import br.com.forum_hub.domain.auth.TokenDados;
import br.com.forum_hub.domain.auth.github.LoginGithubService;
import br.com.forum_hub.domain.usuario.TokenService;
import br.com.forum_hub.domain.usuario.UsuarioRepository;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/github")
public class GithubController {

    private final LoginGithubService loginGithubService;

    private final UsuarioRepository usuarioRepository;

    public GithubController(LoginGithubService loginGithubService, UsuarioRepository usuarioRepository, TokenService tokenService) {
        this.loginGithubService = loginGithubService;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
    }

    @GetMapping
    public ResponseEntity<Void> redirectToGithub() {

        var url = loginGithubService.gerarUrl();
        var header = new HttpHeaders();
        header.setLocation(URI.create(url));

        return ResponseEntity.status(302).headers(header).build();
    }
    private final TokenService tokenService;

    @GetMapping("/autorizado")
    public ResponseEntity<TokenDados> autorizado(@RequestParam String code) {
        var email = loginGithubService.obterEmail(code);
        var usuario = usuarioRepository.findByEmailIgnoreCaseAndVerificadoTrueAndAtivoTrue(email).
                orElseThrow();
        var authentication = new UsernamePasswordAuthenticationToken(
                usuario,
                null,
                usuario.getAuthorities()
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = tokenService.generateToken(usuario);
        String refreshToken = tokenService.generateRefreshToken(usuario);
        return ResponseEntity.ok(new TokenDados(token, refreshToken));
    }
}
