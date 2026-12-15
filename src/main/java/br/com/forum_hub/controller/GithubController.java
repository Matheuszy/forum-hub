package br.com.forum_hub.controller;

import br.com.forum_hub.domain.auth.github.LoginGithubService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/github")
public class GithubController {

    private final LoginGithubService loginGithubService;

    public GithubController(LoginGithubService loginGithubService) {
        this.loginGithubService = loginGithubService;
    }

    @GetMapping
    public ResponseEntity<Void> redirectToGithub() {

        var url = loginGithubService.gerarUrl();
        var header = new HttpHeaders();
        header.setLocation(URI.create(url));

        return ResponseEntity.status(302).headers(header).build();
    }

    @GetMapping("/autorizado")
    public ResponseEntity<String> autorizado(@RequestParam String code) {
        var token = loginGithubService.obterToken(code);
        return ResponseEntity.ok(token);
    }
}
