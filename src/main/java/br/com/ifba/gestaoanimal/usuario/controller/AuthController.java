package br.com.ifba.gestaoanimal.usuario.controller;

import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.usuario.dto.CadastroRequestDTO;
import br.com.ifba.gestaoanimal.usuario.dto.LoginRequestDTO;
import br.com.ifba.gestaoanimal.usuario.dto.UsuarioResponseDTO;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.service.CadastroService;
import br.com.ifba.gestaoanimal.usuario.service.UsuarioIService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

// Tela de login do frontend: confere login e senha e devolve os dados do usuário (com as permissões).
// Depois disso o frontend envia login e senha (HTTP Basic) em todas as outras requisições.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioIService usuarioService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private CadastroService cadastroService;

    @PostMapping("/login")
    public ResponseEntity<UsuarioResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        Usuario usuario = usuarioService.autenticar(dto.getLogin(), dto.getSenha());
        if (usuario == null) {
            // vira 401 Unauthorized
            throw new BadCredentialsException("Login ou senha invalidos.");
        }
        logAuditoriaService.registrar(usuario, "Fez login no sistema");
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(usuario));
    }

    // "Criar conta": a própria pessoa se cadastra e recebe o perfil Pessoa comum (rota pública)
    @PostMapping("/cadastro")
    public ResponseEntity<UsuarioResponseDTO> cadastrar(@Valid @RequestBody CadastroRequestDTO dto) {
        Usuario usuario = cadastroService.cadastrar(dto);
        logAuditoriaService.registrar(usuario, "Criou a própria conta (perfil Pessoa comum)");
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDTO.fromEntity(usuario));
    }
}
