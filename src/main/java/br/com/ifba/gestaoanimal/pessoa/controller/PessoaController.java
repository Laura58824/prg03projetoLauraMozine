package br.com.ifba.gestaoanimal.pessoa.controller;

import br.com.ifba.gestaoanimal.infrastructure.dto.PaginaResponseDTO;
import br.com.ifba.gestaoanimal.infrastructure.util.PaginacaoUtil;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.pessoa.dto.MeusDadosRequestDTO;
import br.com.ifba.gestaoanimal.pessoa.dto.PessoaRequestDTO;
import br.com.ifba.gestaoanimal.pessoa.dto.PessoaResponseDTO;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.service.PessoaIService;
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
@RequestMapping("/api/pessoas")
public class PessoaController {

    // Campos que podem ser usados no ?sort= da listagem
    private static final Set<String> CAMPOS_ORDENACAO = Set.of("id", "nome", "cpf", "email", "dataCadastro");

    @Autowired
    private PessoaIService pessoaService;

    @Autowired
    private LogAuditoriaIService logAuditoriaService;

    @Autowired
    private SessaoUsuario sessaoUsuario;

    @PostMapping
    @PreAuthorize("hasAuthority('CADASTRAR_PESSOA')")
    public ResponseEntity<PessoaResponseDTO> save(@Valid @RequestBody PessoaRequestDTO dto) {
        Pessoa salva = pessoaService.save(dto.toEntity());
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Cadastrou pessoa: " + salva.getNome() + " (ID " + salva.getId() + ")");
        return ResponseEntity.status(HttpStatus.CREATED).body(PessoaResponseDTO.fromEntity(salva));
    }

    // GET ?page=0&size=10&sort=nome,asc  (página começa em 0; no máximo 50 registros por página)
    @GetMapping
    @PreAuthorize("hasAuthority('VISUALIZAR_PESSOA')")
    public ResponseEntity<PaginaResponseDTO<PessoaResponseDTO>> findAll(
            @PageableDefault(size = 10, sort = "nome", direction = Sort.Direction.ASC) Pageable pageable) {
        PaginacaoUtil.validarOrdenacao(pageable, CAMPOS_ORDENACAO);
        Page<PessoaResponseDTO> pagina = pessoaService.findAll(pageable).map(PessoaResponseDTO::fromEntity);
        return ResponseEntity.ok(PaginaResponseDTO.of(pagina));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VISUALIZAR_PESSOA')")
    public ResponseEntity<PessoaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(PessoaResponseDTO.fromEntity(pessoaService.findById(id)));
    }

    // GET /api/pessoas/buscar?nome=maria
    @GetMapping("/buscar")
    @PreAuthorize("hasAuthority('VISUALIZAR_PESSOA')")
    public ResponseEntity<List<PessoaResponseDTO>> findByNome(@RequestParam String nome) {
        List<PessoaResponseDTO> lista = pessoaService.findByNome(nome).stream()
                .map(PessoaResponseDTO::fromEntity)
                .toList();
        return ResponseEntity.ok(lista);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EDITAR_PESSOA')")
    public ResponseEntity<PessoaResponseDTO> update(@PathVariable Long id, @Valid @RequestBody PessoaRequestDTO dto) {
        Pessoa pessoa = dto.toEntity();
        pessoa.setId(id); // o id vem da URL, nunca do corpo
        Pessoa atualizada = pessoaService.update(pessoa);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Editou pessoa: " + atualizada.getNome() + " (ID " + atualizada.getId() + ")");
        return ResponseEntity.ok(PessoaResponseDTO.fromEntity(atualizada));
    }

    // Exclusão lógica (a pessoa fica com ativo = false)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DESATIVAR_PESSOA')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Pessoa pessoa = pessoaService.findById(id);
        pessoaService.delete(id);
        logAuditoriaService.registrar(sessaoUsuario.getUsuarioLogado(),
                "Desativou pessoa: " + pessoa.getNome() + " (ID " + id + ")");
        return ResponseEntity.noContent().build();
    }

    // ---------- Dados da própria pessoa logada (usado pelo voluntário) ----------

    @GetMapping("/me")
    public ResponseEntity<PessoaResponseDTO> meusDados() {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        return ResponseEntity.ok(PessoaResponseDTO.fromEntity(usuario.getPessoa()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasAuthority('EDITAR_PROPRIOS_DADOS')")
    public ResponseEntity<PessoaResponseDTO> atualizarMeusDados(@Valid @RequestBody MeusDadosRequestDTO dto) {
        Usuario usuario = sessaoUsuario.getUsuarioLogado();
        Pessoa pessoa = dto.toEntity();
        pessoa.setId(usuario.getPessoa().getId()); // só consegue editar a própria pessoa
        pessoa.setCpf(usuario.getPessoa().getCpf()); // o CPF não muda por aqui
        Pessoa atualizada = pessoaService.update(pessoa);
        logAuditoriaService.registrar(usuario, "Atualizou os proprios dados (pessoa ID " + atualizada.getId() + ")");
        return ResponseEntity.ok(PessoaResponseDTO.fromEntity(atualizada));
    }
}