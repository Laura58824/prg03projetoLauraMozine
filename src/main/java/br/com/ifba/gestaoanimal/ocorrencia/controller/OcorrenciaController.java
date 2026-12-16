package br.com.ifba.gestaoanimal.ocorrencia.controller;

import br.com.ifba.gestaoanimal.enums.StatusOcorrenciaEnum;
import br.com.ifba.gestaoanimal.enums.TipoOcorrenciaEnum;
import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.ocorrencia.dto.OcorrenciaRequestDTO;
import br.com.ifba.gestaoanimal.ocorrencia.dto.OcorrenciaResponseDTO;
import br.com.ifba.gestaoanimal.ocorrencia.entity.Ocorrencia;
import br.com.ifba.gestaoanimal.ocorrencia.service.OcorrenciaIService;
import br.com.ifba.gestaoanimal.usuario.entity.Usuario;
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
@RequestMapping("/api/ocorrencias")
public class OcorrenciaController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "dataRegistro", "dataAtendimento", "tipo", "urgencia", "status", "bairro");

    @Autowired
    private OcorrenciaIService ocorrenciaService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('CADASTRAR_OCORRENCIA')")
    public ResponseEntity<OcorrenciaResponseDTO> save(@Valid @RequestBody OcorrenciaRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        Ocorrencia ocorrencia = dto.toEntity();
        ocorrencia.setRegistradaPor(usuario.getPessoa()); // quem registrou é sempre o usuário logado
        Ocorrencia salva = ocorrenciaService.save(ocorrencia);
        logAuditoriaService.registrar(usuario,
                "Registrou ocorrência (ID " + salva.getId() + ") - tipo: " + salva.getTipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(OcorrenciaResponseDTO.fromEntity(salva));
    }

    // Denúncia feita pela pessoa comum: ela só informa o que aconteceu e onde.
    // Status, voluntário e data de atendimento são da equipe, então são ignorados aqui.
    @PostMapping("/denuncia")
    @PreAuthorize("hasAuthority('REGISTRAR_PROPRIA_OCORRENCIA')")
    public ResponseEntity<OcorrenciaResponseDTO> denunciar(@Valid @RequestBody OcorrenciaRequestDTO dto) {
        if (dto.getEspecieAnimal() == null)
            throw new IllegalArgumentException("Informe qual é o animal (cachorro, gato...).");
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        Ocorrencia ocorrencia = dto.toEntity();
        ocorrencia.setStatus(null);          // o service coloca ABERTA
        ocorrencia.setVoluntario(null);
        ocorrencia.setDataAtendimento(null);
        ocorrencia.setRegistradaPor(usuario.getPessoa());
        Ocorrencia salva = ocorrenciaService.save(ocorrencia);
        logAuditoriaService.registrar(usuario,
                "Registrou ocorrência pelo site (ID " + salva.getId() + ") - tipo: " + salva.getTipo());
        return ResponseEntity.status(HttpStatus.CREATED).body(OcorrenciaResponseDTO.fromEntity(salva));
    }

    // Ocorrências que a pessoa logada registrou
    @GetMapping("/registradas-por-mim")
    @PreAuthorize("hasAuthority('REGISTRAR_PROPRIA_OCORRENCIA')")
    public ResponseEntity<List<OcorrenciaResponseDTO>> registradasPorMim() {
        Long pessoaId = sessaoUsuario.getUsuarioLogado().getPessoa().getId();
        return ResponseEntity.ok(ocorrenciaService.findByRegistradaPor(pessoaId).stream()
                .map(OcorrenciaResponseDTO::fromEntity)
                .toList());
    }

    // GET ?page=0&size=10&sort=dataRegistro,desc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('VISUALIZAR_OCORRENCIA')")
    public ResponseEntity<PaginaResponseDTO<OcorrenciaResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "dataRegistro", direction = Sort.Direction.DESC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<OcorrenciaResponseDTO> pagina = ocorrenciaService.findAll(pageable).map(OcorrenciaResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VISUALIZAR_OCORRENCIA')")
    public ResponseEntity<OcorrenciaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(OcorrenciaResponseDTO.fromEntity(ocorrenciaService.findById(id)));
    }

    // Ocorrências atribuídas ao usuário logado (tela do voluntário)
    @GetMapping("/minhas")
    @PreAuthorize("hasAuthority('ATUALIZAR_OCORRENCIA_ATRIBUIDA')")
    public ResponseEntity<List<OcorrenciaResponseDTO>> minhas() {
        Long pessoaId = sessaoUsuario.getUsuarioLogado().getPessoa().getId();
        return ResponseEntity.ok(converter(ocorrenciaService.findByVoluntario(pessoaId)));
    }

    // GET /api/ocorrencias/status/ABERTA
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('VISUALIZAR_OCORRENCIA')")
    public ResponseEntity<List<OcorrenciaResponseDTO>> findByStatus(@PathVariable StatusOcorrenciaEnum status) {
        return ResponseEntity.ok(converter(ocorrenciaService.findByStatus(status)));
    }

    // GET /api/ocorrencias/tipo/ABANDONO
    @GetMapping("/tipo/{tipo}")
    @PreAuthorize("hasAuthority('VISUALIZAR_OCORRENCIA')")
    public ResponseEntity<List<OcorrenciaResponseDTO>> findByTipo(@PathVariable TipoOcorrenciaEnum tipo) {
        return ResponseEntity.ok(converter(ocorrenciaService.findByTipo(tipo)));
    }

    // Admin edita qualquer ocorrência; voluntário só a que está atribuída a ele (status e descrição)
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('EDITAR_OCORRENCIA', 'ATUALIZAR_OCORRENCIA_ATRIBUIDA')")
    public ResponseEntity<OcorrenciaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody OcorrenciaRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        Ocorrencia dados = dto.toEntity();
        dados.setId(id);

        Ocorrencia atualizada;
        if (sessaoUsuario.temPermissao("EDITAR_OCORRENCIA")) {
            atualizada = ocorrenciaService.update(dados);
        } else {
            atualizada = ocorrenciaService.atualizarOcorrenciaAtribuida(dados, usuario.getPessoa().getId());
        }
        logAuditoriaService.registrar(usuario,
                "Editou ocorrência (ID " + atualizada.getId() + ") - status: " + atualizada.getStatus());
        return ResponseEntity.ok(OcorrenciaResponseDTO.fromEntity(atualizada));
    }

    // POST /api/ocorrencias/3/atendimento -> o usuário logado assume o atendimento da ocorrência
    @PostMapping("/{id}/atendimento")
    @PreAuthorize("hasAuthority('ATENDER_OCORRENCIA')")
    public ResponseEntity<OcorrenciaResponseDTO> registrarAtendimento(@PathVariable Long id) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        Ocorrencia ocorrencia = ocorrenciaService.registrarAtendimento(id, usuario.getPessoa());
        logAuditoriaService.registrar(usuario, "Registrou atendimento da ocorrência (ID " + id + ")");
        return ResponseEntity.ok(OcorrenciaResponseDTO.fromEntity(ocorrencia));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DESATIVAR_OCORRENCIA')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ocorrenciaService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Excluiu ocorrência (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }

    private List<OcorrenciaResponseDTO> converter(List<Ocorrencia> ocorrencias) {
        return ocorrencias.stream().map(OcorrenciaResponseDTO::fromEntity).toList();
    }
}
