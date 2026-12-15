package br.com.forum_hub.domain.auth.github;

public record DadosEmail(
        String email,
        Boolean primary,
        Boolean verified,
        String visibility) {
}
