package br.com.ifba.gestaoanimal.perfilusuario.controller;

import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.perfilusuario.dto.PerfilUsuarioRequestDTO;
import br.com.ifba.gestaoanimal.perfilusuario.dto.PerfilUsuarioResponseDTO;
import br.com.ifba.gestaoanimal.perfilusuario.entity.PerfilUsuario;
import br.com.ifba.gestaoanimal.perfilusuario.service.PerfilUsuarioIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import jakarta.validation.Valid;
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

// Perfis fazem parte do gerenciamento de usuários (só o administrador)
@RestController
@RequestMapping("/api/perfis")
@PreAuthorize("hasAuthority('GERENCIAR_USUARIO')")
public class PerfilUsuarioController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "descricao");

    @Autowired
    private PerfilUsuarioIService perfilUsuarioService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    public ResponseEntity<PerfilUsuarioResponseDTO> save(@Valid @RequestBody PerfilUsuarioRequestDTO dto) {
        PerfilUsuario salvo = perfilUsuarioService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Cadastrou perfil: " + salvo.getDescricao() + " (ID " + salvo.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(PerfilUsuarioResponseDTO.fromEntity(salvo));
    }

    // GET ?page=0&size=10&sort=descricao,asc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    public ResponseEntity<PaginaResponseDTO<PerfilUsuarioResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "descricao", direction = Sort.Direction.ASC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<PerfilUsuarioResponseDTO> pagina = perfilUsuarioService.findAll(pageable).map(PerfilUsuarioResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PerfilUsuarioResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(PerfilUsuarioResponseDTO.fromEntity(perfilUsuarioService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerfilUsuarioResponseDTO> update(@PathVariable Long id, @Valid @RequestBody PerfilUsuarioRequestDTO dto) {
        PerfilUsuario perfil = dto.toEntity();
        perfil.setId(id);
        PerfilUsuario atualizado = perfilUsuarioService.update(perfil);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou perfil: " + atualizado.getDescricao() + " (ID " + atualizado.getId() + ")");
        return ResponseEntity.ok(PerfilUsuarioResponseDTO.fromEntity(atualizado));
    }

    // Exclusão física. Se algum usuário usar o perfil, o banco impede (erro de integridade)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        perfilUsuarioService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(), "Excluiu perfil (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }
}
