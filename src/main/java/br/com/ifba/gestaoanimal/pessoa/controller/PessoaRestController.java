package br.com.ifba.gestaoanimal.pessoa.controller;

import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.service.PessoaIService;
import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Controller REST: expõe os dados de pessoa em JSON para clientes HTTP (Postman, front-end)
@RestController
// Todas as rotas deste controller começam com /api/pessoas
@RequestMapping("/api/pessoas")
public class PessoaRestController {

    // Chama o service direto (e não o controller do Swing), pois o log de auditoria
    // depende do usuário logado na tela, que não existe numa requisição HTTP
    @Autowired
    private PessoaIService pessoaService;

    // GET /api/pessoas -> lista todas as pessoas ativas (200)
    @GetMapping
    public ResponseEntity<List<Pessoa>> findAll() {
        return ResponseEntity.ok(pessoaService.findAll());
    }

    // GET /api/pessoas/{id} -> busca pelo id (200) ou 404 se não existir
    @GetMapping("/{id}")
    public ResponseEntity<Pessoa> findById(@PathVariable Long id) {
        return ResponseEntity.ok(pessoaService.findById(id));
    }

    // GET /api/pessoas/buscar?nome=... -> busca por parte do nome (200)
    @GetMapping("/buscar")
    public ResponseEntity<List<Pessoa>> findByNome(@RequestParam String nome) {
        return ResponseEntity.ok(pessoaService.findByNome(nome));
    }

    // POST /api/pessoas -> cadastra e responde 201 Created com o endereço do novo registro
    @PostMapping
    public ResponseEntity<Pessoa> save(@RequestBody Pessoa pessoa) {
        Pessoa salva = pessoaService.save(pessoa);
        return ResponseEntity.created(URI.create("/api/pessoas/" + salva.getId())).body(salva);
    }

    // PUT /api/pessoas/{id} -> atualiza; o id vem da URL e sobrescreve o do corpo (200)
    @PutMapping("/{id}")
    public ResponseEntity<Pessoa> update(@PathVariable Long id, @RequestBody Pessoa pessoa) {
        pessoa.setId(id);
        return ResponseEntity.ok(pessoaService.update(pessoa));
    }

    // DELETE /api/pessoas/{id} -> exclusão lógica (ativo = false), responde 204 sem corpo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pessoaService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
