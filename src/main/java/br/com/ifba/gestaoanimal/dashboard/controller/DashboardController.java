package br.com.ifba.gestaoanimal.dashboard.controller;

import br.com.ifba.gestaoanimal.dashboard.dto.DashboardResponseDTO;
import br.com.ifba.gestaoanimal.dashboard.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Indicadores da tela inicial. Qualquer usuário logado pode chamar;
// o service só preenche os números que o perfil dele pode ver.
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping
    public ResponseEntity<DashboardResponseDTO> resumo() {
        return ResponseEntity.ok(dashboardService.gerarResumo());
    }
}
