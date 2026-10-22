package br.com.velarescare.model.Repository;

import br.com.velarescare.model.Model.Profissional;

import java.util.ArrayList;
import java.util.List;

public class ProfissionalRepository {

    private final List<Profissional> profissionais = new ArrayList<>();

    public void Salvar(Profissional profissional){
        profissionais.add(profissional);
    }

    public List<Profissional> listarTodos(){
        return new ArrayList<>(profissionais);
    }

    public Profissional buscarporId(int id){
        for(Profissional profissional : profissionais){
            if(profissional.getId() == id){
                return profissional;

            }
        }
        return null;
    }

    public boolean existeId(int id){
        return buscarporId(id) != null;
    }

    public boolean existeEmail(String email){
        for(Profissional profissional : profissionais){
            if(profissional.getEmail().equalsIgnoreCase(email)){
                return true;

            }
        }
        return false;
    }

}
