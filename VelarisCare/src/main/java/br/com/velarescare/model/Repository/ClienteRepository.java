package br.com.velarescare.model.Repository;

import br.com.velarescare.model.Model.Cliente;

import java.util.ArrayList;
import java.util.List;

public class ClienteRepository {

    private final List<Cliente> clientes = new ArrayList<>();

    public void SalvarLista(Cliente cliente){
        clientes.add(cliente);
    }

    public List<Cliente> listartodos(){
        return new ArrayList<>(clientes);
    }

    public Cliente buscarporId(int id){
        for(Cliente cliente : clientes){
            if(cliente.getId() == id){
                return cliente;

            }
        }
        return null;
    }

    public boolean existeId(int id){
        return buscarporId(id) != null;
    }

    public boolean buscarEmail(String email){
        for(Cliente cliente : clientes){
            if(cliente.getEmail().equalsIgnoreCase(email)){
                return true;
            }
        }
        return false;
    }
}
