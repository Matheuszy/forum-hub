package br.com.forum_hub.domain.usuario;
import br.com.forum_hub.domain.perfil.Perfil;
import br.com.forum_hub.domain.perfil.PerfilNome;
import br.com.forum_hub.infra.exception.RegraDeNegocioException;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="usuarios")
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nomeCompleto;
    private String nickName;
    private String biografia;
    private String destaques;
    private String email;
    private String senha;
    private boolean verificado;
    private String token;
    private LocalDateTime expiracaoToken;
    private Boolean ativo;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuarios_perfis",
    joinColumns = @JoinColumn(name = "usuario_id"), inverseJoinColumns = @JoinColumn(name = "perfil_id"))
    private List<Perfil> perfil = new ArrayList<>();

    public  Usuario() {

    }

    public Usuario(@Valid DadosCadastroUsuario dados, String senhaCriptografada, Perfil perfil) {
        this.email = dados.email();
        this.senha = senhaCriptografada;
        this.nomeCompleto = dados.nomeCompleto();
        this.nickName = dados.nickName();
        this.biografia = dados.biografia();
        this.destaques = dados.destaques();
        this.verificado = false;
        this.token = UUID.randomUUID().toString();
        this.expiracaoToken = LocalDateTime.now().plusMinutes(30);
        this.ativo = false;
        this.perfil.add(perfil);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        return perfil;
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getNickName() {
        return nickName;
    }

    public String getBiografia() {
        return biografia;
    }
    public String getDestaques() {
        return destaques;
    }
    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }


    public void verificar() {
        if (expiracaoToken.isBefore(LocalDateTime.now())) {
            throw new RegraDeNegocioException("Link de verificacao expirou");
        }
        this.verificado = true;
        this.token = null;
        this.expiracaoToken = null;
    }

    @Override
    public boolean isEnabled() {
        return ativo;
    }

    public void desativar() {
        this.ativo = false;
    }

    public Usuario alterarDados(DadosEdicaoUsuario dados) {
        if(dados.nomeUsuario() != null){
            this.nickName = dados.nomeUsuario();
        }
        if(dados.miniBiografia() != null){
            this.destaques = dados.miniBiografia();
        }
        if(dados.biografia() != null){
            this.biografia = dados.biografia();
        }
        return this;
    }

    public void alterarSenha(String senhaCriptografada) {
        this.senha = senhaCriptografada;
    }

    public void adicionarPerfil(Perfil perfil) {
        if (this.perfil.contains(perfil)) {
            throw new RegraDeNegocioException("O usuário já possui esse perfil!");
        }
        this.perfil.add(perfil);
    }
}