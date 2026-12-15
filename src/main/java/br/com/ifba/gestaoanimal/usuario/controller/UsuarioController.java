package br.com.ifba.gestaoanimal.usuario.controller;

import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.usuario.dto.AlterarSenhaRequestDTO;
import br.com.ifba.gestaoanimal.usuario.dto.UsuarioRequestDTO;
import br.com.ifba.gestaoanimal.usuario.dto.UsuarioResponseDTO;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
import br.com.ifba.gestaoanimal.usuario.service.UsuarioIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "login", "ultimoAcesso");

    @Autowired
    private UsuarioIService usuarioService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    // Dados do próprio usuário logado (qualquer usuário logado pode ver os seus)
    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDTO> me() {
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(sessaoUsuario.getUsuarioLogado()));
    }

    // O próprio usuário troca a senha (qualquer usuário logado)
    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarMinhaSenha(@Valid @RequestBody AlterarSenhaRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        usuarioService.alterarSenha(usuario.getId(), dto.getSenhaAtual(), dto.getNovaSenha());
        logAuditoriaService.registrar(usuario, "Alterou a propria senha");
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    @PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
    public ResponseEntity<UsuarioResponseDTO> save(@Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario salvo = usuarioService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Cadastrou usuario: " + salvo.getLogin() + " (ID " + salvo.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDTO.fromEntity(salvo));
    }

    // GET ?page=0&size=10&sort=login,asc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
    public ResponseEntity<PaginaResponseDTO<UsuarioResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "login", direction = Sort.Direction.ASC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<UsuarioResponseDTO> pagina = usuarioService.findAll(pageable).map(UsuarioResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/ativos")
    @PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
    public ResponseEntity<List<UsuarioResponseDTO>> findAtivos() {
        return ResponseEntity.ok(converter(usuarioService.findByAtivoTrue()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
    public ResponseEntity<UsuarioResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(usuarioService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
    public ResponseEntity<UsuarioResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario usuario = dto.toEntity();
        usuario.setId(id);
        Usuario atualizado = usuarioService.update(usuario);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou usuario: " + atualizado.getLogin() + " (ID " + atualizado.getId() + ")");
        return ResponseEntity.ok(UsuarioResponseDTO.fromEntity(atualizado));
    }

    // Exclusão lógica (usuário fica inativo)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        usuarioService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Desativou usuario (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }

    private List<UsuarioResponseDTO> converter(List<Usuario> usuarios) {
        return usuarios.stream().map(UsuarioResponseDTO::fromEntity).toList();
    }
}
