package br.com.ifba.gestaoanimal.adocao.controller;

import br.com.ifba.gestaoanimal.adocao.dto.AdocaoRequestDTO;
import br.com.ifba.gestaoanimal.adocao.dto.AdocaoResponseDTO;
import br.com.ifba.gestaoanimal.adocao.entity.Adocao;
import br.com.ifba.gestaoanimal.adocao.service.AdocaoIService;
import br.com.ifba.gestaoanimal.enums.StatusAdocaoEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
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
@RequestMapping("/api/adocoes")
public class AdocaoController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "dataAbertura", "dataConclusao", "status");

    @Autowired
    private AdocaoIService adocaoService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('CADASTRAR_ADOCAO')")
    public ResponseEntity<AdocaoResponseDTO> save(@Valid @RequestBody AdocaoRequestDTO dto) {
        Adocao salva = adocaoService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Cadastrou adoção (ID " + salva.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(AdocaoResponseDTO.fromEntity(salva));
    }

    // GET ?page=0&size=10&sort=dataAbertura,desc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('VISUALIZAR_ADOCAO')")
    public ResponseEntity<PaginaResponseDTO<AdocaoResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "dataAbertura", direction = Sort.Direction.DESC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<AdocaoResponseDTO> pagina = adocaoService.findAll(pageable).map(AdocaoResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VISUALIZAR_ADOCAO')")
    public ResponseEntity<AdocaoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(AdocaoResponseDTO.fromEntity(adocaoService.findById(id)));
    }

    // GET /api/adocoes/status/PENDENTE
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('VISUALIZAR_ADOCAO')")
    public ResponseEntity<List<AdocaoResponseDTO>> findByStatus(@PathVariable StatusAdocaoEnum status) {
        return ResponseEntity.ok(adocaoService.findByStatus(status).stream()
                .map(AdocaoResponseDTO::fromEntity)
                .toList());
    }

    // A aprovação/conclusão da adoção é feita aqui, mudando o status (CONCLUIDA marca o animal como ADOTADO)
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EDITAR_ADOCAO')")
    public ResponseEntity<AdocaoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody AdocaoRequestDTO dto) {
        Adocao adocao = dto.toEntity();
        adocao.setId(id);
        Adocao atualizada = adocaoService.update(adocao);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou adoção (ID " + atualizada.getId() + ") - status: " + atualizada.getStatus());
        return ResponseEntity.ok(AdocaoResponseDTO.fromEntity(atualizada));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DESATIVAR_ADOCAO')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        adocaoService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Excluiu adoção (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }
}
