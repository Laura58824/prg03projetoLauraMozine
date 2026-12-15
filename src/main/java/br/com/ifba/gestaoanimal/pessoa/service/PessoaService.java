package br.com.ifba.gestaoanimal.pessoa.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class PessoaService implements PessoaIService {

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Override
    public Pessoa save(Pessoa pessoa) {
        if (pessoa == null)
            throw new IllegalArgumentException("Pessoa nao pode ser nula.");
        if (pessoa.getId() != null)
            throw new IllegalArgumentException("Pessoa nova nao deve ter ID.");
        // CPF é único: não deixa cadastrar duas pessoas com o mesmo
        if (pessoaRepository.existsByCpf(pessoa.getCpf()))
            throw new IllegalStateException("Ja existe uma pessoa cadastrada com esse CPF.");
        pessoa.setAtivo(true);
        if (pessoa.getDataCadastro() == null)
            pessoa.setDataCadastro(LocalDate.now());
        return pessoaRepository.save(pessoa);
    }

    @Override
    public Pessoa update(Pessoa pessoa) {
        if (pessoa == null)
            throw new IllegalArgumentException("Pessoa nao pode ser nula.");
        if (pessoa.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");
        Pessoa original = pessoaRepository.findById(pessoa.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + pessoa.getId()));
        // Mantém a data de cadastro original quando ela não vem no corpo da requisição
        if (pessoa.getDataCadastro() == null)
            pessoa.setDataCadastro(original.getDataCadastro());
        return pessoaRepository.save(pessoa);
    }

    @Override
    public void delete(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        Pessoa pessoa = pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + id));
        if (Boolean.FALSE.equals(pessoa.getAtivo()))
            throw new IllegalStateException("Pessoa ja esta inativa.");
        pessoa.setAtivo(false);
        pessoaRepository.save(pessoa);
    }

    @Override
    public List<Pessoa> findAll() {
        return pessoaRepository.findByAtivoTrue();
    }

    @Override
    public Pessoa findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + id));
    }

    @Override
    public List<Pessoa> findByNome(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome para busca nao pode ser vazio.");
        return pessoaRepository.findByNomeContainingIgnoreCase(nome);
    }
}