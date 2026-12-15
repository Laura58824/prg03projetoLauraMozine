package br.com.ifba.gestaoanimal.animal.controller;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.service.AnimalIService;
import br.com.ifba.gestaoanimal.config.SecurityConfig;
import br.com.ifba.gestaoanimal.enums.EspecieEnum;
import br.com.ifba.gestaoanimal.enums.SexoEnum;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.logauditoria.service.LogAuditoriaIService;
import br.com.ifba.gestaoanimal.usuario.util.SessaoUsuario;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Testa os endpoints de /api/animais sem banco de dados: o service é substituído por um mock.
// Cobre POST, GET (lista paginada e por id), PUT, DELETE, validações, erros 404 e segurança (401/403).
@WebMvcTest(AnimalController.class)
@Import(SecurityConfig.class)
@WithMockUser(authorities = {"VISUALIZAR_ANIMAL", "CADASTRAR_ANIMAL", "EDITAR_ANIMAL", "DESATIVAR_ANIMAL"})
class AnimalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnimalIService animalService;

    @MockitoBean
    private LogAuditoriaIService logAuditoriaService;

    @MockitoBean
    private SessaoUsuario sessaoUsuario;

    private static final String JSON_VALIDO = """
            {
              "nome": "Thor",
              "especie": "CACHORRO",
              "sexo": "MACHO",
              "idadeEstimada": 3,
              "porte": "MEDIO",
              "status": "DISPONIVEL",
              "dataEntrada": "2026-11-28"
            }
            """;

    private Animal animalSalvo() {
        Animal animal = new Animal();
        animal.setId(1L);
        animal.setNome("Thor");
        animal.setEspecie(EspecieEnum.CACHORRO);
        animal.setSexo(SexoEnum.MACHO);
        animal.setStatus(StatusAnimalEnum.DISPONIVEL);
        animal.setDataEntrada(LocalDate.of(2026, 11, 28));
        animal.setAtivo(true);
        return animal;
    }

    // ---------- POST ----------

    @Test
    void cadastroValidoRetorna201() throws Exception {
        when(animalService.save(any(Animal.class))).thenReturn(animalSalvo());

        mockMvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Thor"))
                .andExpect(jsonPath("$.status").value("DISPONIVEL"));
    }

    @Test
    void cadastroSemCamposObrigatoriosRetorna400ComOsCampos() throws Exception {
        mockMvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content("{\"nome\": \"Sem especie\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagens.especie").exists())
                .andExpect(jsonPath("$.mensagens.sexo").exists())
                .andExpect(jsonPath("$.mensagens.status").exists());

        verify(animalService, never()).save(any(Animal.class));
    }

    @Test
    void cadastroComDadosInvalidosRetorna400() throws Exception {
        String json = """
                {"especie": "CACHORRO", "sexo": "MACHO", "status": "DISPONIVEL",
                 "idadeEstimada": -1, "dataEntrada": "2999-01-01"}
                """;
        mockMvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagens.idadeEstimada").exists())
                .andExpect(jsonPath("$.mensagens.dataEntrada").exists());
    }

    @Test
    void cadastroComEnumInexistenteRetorna400() throws Exception {
        String json = "{\"especie\": \"DINOSSAURO\", \"sexo\": \"MACHO\", \"status\": \"DISPONIVEL\"}";
        mockMvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").exists());
    }

    // ---------- GET ----------

    @Test
    void listagemPaginadaRetornaConteudoEInformacoesDaPagina() throws Exception {
        when(animalService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(animalSalvo()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/animais?page=0&size=10&sort=nome,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nome").value("Thor"))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void ordenacaoPorCampoNaoPermitidoRetorna400() throws Exception {
        mockMvc.perform(get("/api/animais?sort=senha,asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscaPorIdExistenteRetorna200() throws Exception {
        when(animalService.findById(1L)).thenReturn(animalSalvo());

        mockMvc.perform(get("/api/animais/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void buscaPorIdInexistenteRetorna404() throws Exception {
        when(animalService.findById(99L)).thenThrow(new RecursoNaoEncontradoException("Animal nao encontrado com id: 99"));

        mockMvc.perform(get("/api/animais/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem").value("Animal nao encontrado com id: 99"));
    }

    // ---------- PUT ----------

    @Test
    void atualizacaoValidaRetorna200() throws Exception {
        when(animalService.update(any(Animal.class))).thenReturn(animalSalvo());

        mockMvc.perform(put("/api/animais/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Thor"));
    }

    @Test
    void atualizacaoComDadosInvalidosRetorna400() throws Exception {
        mockMvc.perform(put("/api/animais/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagens.especie").exists());
    }

    @Test
    void atualizacaoDeRegistroInexistenteRetorna404() throws Exception {
        when(animalService.update(any(Animal.class))).thenThrow(new RecursoNaoEncontradoException("Animal nao encontrado com id: 99"));

        mockMvc.perform(put("/api/animais/99").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isNotFound());
    }

    // ---------- DELETE ----------

    @Test
    void exclusaoDeRegistroExistenteRetorna204() throws Exception {
        when(animalService.findById(1L)).thenReturn(animalSalvo());

        mockMvc.perform(delete("/api/animais/1"))
                .andExpect(status().isNoContent());

        verify(animalService).delete(1L);
    }

    @Test
    void exclusaoDeRegistroInexistenteRetorna404() throws Exception {
        when(animalService.findById(99L)).thenThrow(new RecursoNaoEncontradoException("Animal nao encontrado com id: 99"));

        mockMvc.perform(delete("/api/animais/99"))
                .andExpect(status().isNotFound());
    }

    // ---------- Segurança ----------

    @Test
    @WithAnonymousUser
    void semLoginRetorna401() throws Exception {
        mockMvc.perform(get("/api/animais"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithMockUser(authorities = "VISUALIZAR_ANIMAL")
    void semPermissaoRetorna403() throws Exception {
        mockMvc.perform(post("/api/animais").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }
}
