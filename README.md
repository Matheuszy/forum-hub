# Forum Hub

API REST de um fórum de discussão, desenvolvida para praticar Spring Boot e, principalmente, conceitos de autenticação e autorização com Spring Security. O projeto reúne usuários, cursos, tópicos e respostas como contexto para esse aprendizado.

## Tecnologias

- Java 21 e Maven Wrapper
- Spring Boot 3.3.4, Spring Web, Spring Data JPA, Validation e Spring Security
- MySQL e Flyway para persistência e migrações
- Auth0 Java JWT para tokens e Spring Mail para envio de e-mails

## Segurança em estudo

A configuração utiliza sessões stateless, senhas com BCrypt e um filtro que lê o token no cabeçalho `Authorization: Bearer <token>`. O login autentica com e-mail e senha e retorna um token de acesso e um refresh token. O código define expiração de 30 minutos para o token de acesso e de 480 minutos para o refresh token.

Também há regras de acesso por perfil, uma hierarquia de papéis e um fluxo de verificação de conta por e-mail. Leituras de cursos e tópicos são públicas na configuração atual; as demais operações seguem as regras de `SecurityConfig`.

Este é um projeto de estudo e possui limitações que precisam ser corrigidas antes de considerar os fluxos de segurança funcionais ou usá-lo em produção (veja abaixo).

## Executando localmente

Requisitos: JDK 21, MySQL em execução e uma conta SMTP configurada. O projeto inclui o Maven Wrapper.

1. Configure o acesso ao MySQL em `src/main/resources/application.properties`. A configuração inicial usa `localhost`, banco `forum_hub` e usuário e senha `root`. Ajuste esses valores ao seu ambiente. A URL está configurada para criar o banco se ele não existir e o usuário tiver permissão.
2. Defina `SECRET_KEY`, `EMAIL_USERNAME` e `EMAIL_PASSWORD` como variáveis de ambiente ou em um arquivo `.env` na raiz, no formato de propriedades Java. Para o Gmail, utilize credenciais SMTP adequadas à sua conta.

   ```properties
   SECRET_KEY=sua_chave_secreta
   EMAIL_USERNAME=seu_email
   EMAIL_PASSWORD=sua_senha_smtp
   ```

3. Na raiz do projeto, execute:

   ```bash
   ./mvnw spring-boot:run
   ```

   No Windows, use `mvnw.cmd spring-boot:run`. O Flyway aplica as migrações na inicialização e a API usa a porta 8080 por padrão. Não publique o arquivo `.env` nem credenciais reais.

## Rotas principais

| Método e rota | Operação |
| --- | --- |
| `POST /usuarios` | Cadastrar usuário |
| `GET /verificar-conta?token=...` | Verificar conta |
| `POST /login` | Autenticar e receber tokens |
| `POST /refresh` | Solicitar novos tokens |
| `GET /cursos` | Listar cursos, com filtro opcional por categoria |
| `GET /topicos` | Listar tópicos com paginação e filtros |
| `GET /topicos/{id}` | Detalhar tópico e respostas |
| `POST /topicos` | Criar tópico |
| `PUT /topicos` | Atualizar tópico |
| `PATCH /topicos/{id}` | Fechar tópico |
| `DELETE /topicos/{id}` | Excluir tópico |
| `POST /topicos/{idTopico}/respostas` | Criar resposta |
| `PUT /topicos/{idTopico}/respostas` | Atualizar resposta |
| `PATCH /topicos/{idTopico}/respostas/{id}` | Marcar resposta como solução |
| `DELETE /topicos/{idTopico}/respostas/{id}` | Excluir resposta |
| `PUT /editar-perfil` | Editar perfil do usuário autenticado |
| `PATCH /alterar-senha` | Alterar senha |
| `DELETE /desativar` | Desativar conta |
| `PATCH /adicionar-perfil/{id}` | Adicionar perfil a usuário |

O login recebe, por exemplo:

```json
{
  "email": "pessoa@example.com",
  "senha": "sua-senha"
}
```

Para rotas autenticadas, envie o token de acesso no cabeçalho `Authorization: Bearer <token>`. Consulte os records em `domain` para os demais corpos de requisição e suas validações.

## Limitações atuais

- O cadastro está em `POST /usuarios`, mas a configuração libera publicamente `/cadastrar`. Assim, o cadastro não está liberado para acesso anônimo como se poderia esperar.
- O token é emitido com issuer `forum-hub`, enquanto a verificação exige `Forum Hub`; essa diferença impede a validação dos tokens emitidos.
- O link enviado por e-mail usa o parâmetro `codigo`, mas o endpoint espera `token`.
- A regra para adicionar perfil usa `/adicionar-perfil/`, enquanto a rota contém um ID; além disso, a configuração usa `ADMIN` e o enum define `ADMINISTRADOR`. Essas regras precisam ser alinhadas e testadas.

Esses pontos são oportunidades para continuar a prática e revisar os fluxos de autenticação, autorização e verificação de conta de ponta a ponta.

## Estrutura

O código está organizado em `controller` (rotas HTTP), `domain` (entidades, serviços, repositórios e dados das requisições) e `infra` (segurança, e-mail e tratamento de erros). As migrações SQL ficam em `src/main/resources/db/migration`.
