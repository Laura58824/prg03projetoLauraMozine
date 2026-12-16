package br.com.ifba.gestaoanimal.pessoa.service;

import br.com.ifba.gestaoanimal.infrastructure.exception.RecursoNaoEncontradoException;
import br.com.ifba.gestaoanimal.pessoa.entity.Pessoa;
import br.com.ifba.gestaoanimal.pessoa.repository.PessoaIRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PessoaService implements PessoaIService {

    @Autowired
    private PessoaIRepository pessoaRepository;

    @Override
    @Transactional
    public Pessoa save(Pessoa pessoa) {
        if (pessoa == null)
            throw new IllegalArgumentException("Pessoa nao pode ser nula.");
        if (pessoa.getId() != null)
            throw new IllegalArgumentException("Pessoa nova nao deve ter ID.");
        // CPF é único: não deixa cadastrar duas pessoas com o mesmo
        if (pessoaRepository.existsByCpf(pessoa.getCpf()))
            throw new IllegalStateException("Ja existe uma pessoa cadastrada com esse CPF.");
        // O e-mail é usado para entrar no sistema: não pode ter dois iguais
        if (pessoa.getEmail() != null && pessoaRepository.existsByEmailIgnoreCase(pessoa.getEmail()))
            throw new IllegalStateException("Ja existe uma pessoa cadastrada com esse e-mail.");
        pessoa.setAtivo(true);
        if (pessoa.getDataCadastro() == null)
            pessoa.setDataCadastro(LocalDate.now());
        return pessoaRepository.save(pessoa);
    }

    @Override
    @Transactional
    public Pessoa update(Pessoa pessoa) {
        if (pessoa == null)
            throw new IllegalArgumentException("Pessoa nao pode ser nula.");
        if (pessoa.getId() == null)
            throw new IllegalArgumentException("ID e obrigatorio para atualizacao.");
        Pessoa original = pessoaRepository.findById(pessoa.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + pessoa.getId()));
        // Se o CPF mudou, não pode ser o CPF de outra pessoa
        if (pessoa.getCpf() != null && !pessoa.getCpf().equals(original.getCpf())
                && pessoaRepository.existsByCpf(pessoa.getCpf()))
            throw new IllegalStateException("Ja existe uma pessoa cadastrada com esse CPF.");
        if (pessoa.getEmail() != null
                && pessoaRepository.existsByEmailIgnoreCaseAndIdNot(pessoa.getEmail(), original.getId()))
            throw new IllegalStateException("Ja existe uma pessoa cadastrada com esse e-mail.");
        // Copia só os campos editáveis para o registro original.
        // Assim ativo, dataCadastro e statusVoluntario não são apagados na atualização.
        original.setNome(pessoa.getNome());
        original.setCpf(pessoa.getCpf());
        original.setEmail(pessoa.getEmail());
        original.setTelefone(pessoa.getTelefone());
        original.setRua(pessoa.getRua());
        original.setNumero(pessoa.getNumero());
        original.setBairro(pessoa.getBairro());
        original.setCidade(pessoa.getCidade());
        original.setEstado(pessoa.getEstado());
        original.setDataNascimento(pessoa.getDataNascimento());
        return pessoaRepository.save(original);
    }

    @Override
    @Transactional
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
    @Transactional(readOnly = true)
    public Page<Pessoa> findAll(Pageable pageable) {
        // A paginação e a ordenação são feitas pelo banco (LIMIT/OFFSET/ORDER BY)
        return pessoaRepository.findByAtivoTrue(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Pessoa findById(Long id) {
        if (id == null)
            throw new IllegalArgumentException("ID nao pode ser nulo.");
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa nao encontrada com id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pessoa> findByNome(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome para busca nao pode ser vazio.");
        return pessoaRepository.findByNomeContainingIgnoreCase(nome);
    }
}