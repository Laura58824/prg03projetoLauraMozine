package br.com.ifba.gestaoanimal.cep.controller;

import br.com.ifba.gestaoanimal.cep.dto.EnderecoResponseDTO;
import br.com.ifba.gestaoanimal.cep.service.CepService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Consulta de endereço pelo CEP (usado no cadastro de pessoas e ocorrências). Qualquer usuário logado pode usar.
@RestController
@RequestMapping("/api/cep")
public class CepController {

    @Autowired
    private CepService cepService;

    // GET /api/cep/44900000
    @GetMapping("/{cep}")
    public ResponseEntity<EnderecoResponseDTO> buscar(@PathVariable String cep) {
        return ResponseEntity.ok(cepService.buscarEndereco(cep));
    }
}
