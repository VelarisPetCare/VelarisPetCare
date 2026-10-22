package br.com.velarescare.model.Controller;

import br.com.velarescare.model.Model.Profissional;
import br.com.velarescare.model.Servico.ProfissionalService;

import java.util.List;

public class ProfissionalController {

    private final ProfissionalService service;

    public ProfissionalController(ProfissionalService service){
        this.service = service;
    }

    public void cadastrar(Profissional profissional){
        service.cadastrar(profissional);
    }
    public List<Profissional> ListarTodos(){
        return service.listarTodos();
    }
    public Profissional buscarporId(int id){
        return service.buscarporId(id);
    }

}
