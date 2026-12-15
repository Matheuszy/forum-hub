package br.com.forum_hub.domain.usuario;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

   Optional<Usuario> findByEmailIgnoreCaseAndVerificadoTrue(String email);

   Optional<Usuario> findByToken(String token);
   Optional<Usuario> findByNickNameIgnoreCaseAndVerificadoTrueAndAtivoTrue(String nickName);



    Optional<Usuario> findByEmailIgnoreCaseAndVerificadoTrueAndAtivoTrue(String email);
}
