package br.com.velarescare.model.Servico;

import br.com.velarescare.model.Model.Profissional;
import br.com.velarescare.model.Repository.ProfissionalRepository;
import com.sun.source.tree.BreakTree;

import java.util.List;

public class ProfissionalService {

    private final ProfissionalRepository repository;

    public ProfissionalService(ProfissionalRepository repository) {
        this.repository = repository;
    }

    public void cadastrar(Profissional profissional) {
        if (profissional == null) {
            throw new IllegalArgumentException("Profissional Obrigatorio");
        }
        if (profissional.getId() <= 0) {
            throw new IllegalArgumentException("ID Invalido");

        }
        if (profissional.getEmail() == null || profissional.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email Invalido");
        }
        if (profissional.getTelefone() == null || profissional.getTelefone().isBlank()) {
            throw new IllegalArgumentException("Telefonico obrigatorio");
        }
        if (profissional.getCidade() == null || profissional.getCidade().isBlank()) {
            throw new IllegalArgumentException("Cidade Obrigatoria");
        }
        if (profissional.getCategoria() == null || profissional.getCategoria().isBlank()) {
            throw new IllegalArgumentException("Categoria Obrigatoria");
        }
        if (profissional.getAvaliacao() < 0 || profissional.getAvaliacao() > 5) {
            throw new IllegalArgumentException("Avaliação deve está entre 0 e 5");
        }
        if (repository.existeId(profissional.getId())) {
            throw new IllegalArgumentException("Id ja cadastrado");

        }
        if (repository.existeEmail(profissional.getEmail())) {
            throw new IllegalArgumentException("Email ja cadastrado");

        }

        repository.Salvar(profissional);

    }

    public List<Profissional> listarTodos() {
        return repository.listarTodos();
    }

    public Profissional buscarporId(int id) {
        Profissional profissional = repository.buscarporId(id);
        if (profissional == null) {
            throw new IllegalArgumentException("Profissional não encontrado");


        }
        return profissional;
    }

}
