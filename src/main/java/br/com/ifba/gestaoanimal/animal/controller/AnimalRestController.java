package br.com.ifba.gestaoanimal.animal.controller;

import br.com.ifba.gestaoanimal.animal.entity.Animal;
import br.com.ifba.gestaoanimal.animal.service.AnimalIService;
import br.com.ifba.gestaoanimal.enums.StatusAnimalEnum;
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

// Controller REST: expõe os dados de animal em JSON para clientes HTTP (Postman, front-end)
@RestController
// Todas as rotas deste controller começam com /api/animais
@RequestMapping("/api/animais")
public class AnimalRestController {

    // Chama o service direto (e não o controller do Swing), pois o log de auditoria
    // depende do usuário logado na tela, que não existe numa requisição HTTP
    @Autowired
    private AnimalIService animalService;

    // GET /api/animais -> lista todos os animais ativos (200)
    @GetMapping
    public ResponseEntity<List<Animal>> findAll() {
        return ResponseEntity.ok(animalService.findAll());
    }

    // GET /api/animais/{id} -> busca pelo id (200) ou 404 se não existir
    @GetMapping("/{id}")
    public ResponseEntity<Animal> findById(@PathVariable Long id) {
        return ResponseEntity.ok(animalService.findById(id));
    }

    // GET /api/animais/buscar?nome=... -> busca por parte do nome (200)
    @GetMapping("/buscar")
    public ResponseEntity<List<Animal>> findByNome(@RequestParam String nome) {
        return ResponseEntity.ok(animalService.findByNome(nome));
    }

    // GET /api/animais/status/DISPONIVEL -> filtra pelo status do enum (200)
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Animal>> findByStatus(@PathVariable StatusAnimalEnum status) {
        return ResponseEntity.ok(animalService.findByStatus(status));
    }

    // POST /api/animais -> cadastra e responde 201 Created com o endereço do novo registro
    @PostMapping
    public ResponseEntity<Animal> save(@RequestBody Animal animal) {
        Animal salvo = animalService.save(animal);
        return ResponseEntity.created(URI.create("/api/animais/" + salvo.getId())).body(salvo);
    }

    // PUT /api/animais/{id} -> atualiza; o id vem da URL e sobrescreve o do corpo (200)
    @PutMapping("/{id}")
    public ResponseEntity<Animal> update(@PathVariable Long id, @RequestBody Animal animal) {
        animal.setId(id);
        return ResponseEntity.ok(animalService.update(animal));
    }

    // DELETE /api/animais/{id} -> exclusão lógica (ativo = false), responde 204 sem corpo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        animalService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
