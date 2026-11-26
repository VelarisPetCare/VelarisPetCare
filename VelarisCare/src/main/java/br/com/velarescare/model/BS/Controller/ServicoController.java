/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.Servicos;
import Persistencia.ServicoDAO;
import java.util.ArrayList;

/**
 *
 * @author Isabel
 */
public class ServicoController {
    private final ServicoDAO dao;
    
    public ServicoController(){
        dao = new ServicoDAO();
    }
    
    public void cadastrar(Servicos servico){
        if(servico == null){
            throw new IllegalArgumentException("Serviços não informado");
        }
        
        if(servico.getNome() == null || servico.getNome().isBlank()){
            throw new IllegalArgumentException("O nome do serviço é obrigatorio.");
        }
        
        for(Servicos item : dao.listar()){
            if(item.getId() == servico.getId()){
                throw new IllegalArgumentException("Já existe um serviço com esse ID.");
            }
        
        }
        
        dao.cadastrar(servico);
    }
    
    public ArrayList<Servicos> listar(){
        return dao.listar();
        
    }
    
    public ArrayList<Servicos> buscar(String nome, String bairro, String categoria){
        return dao.buscar(nome, bairro, categoria);
    }
    
    public ArrayList<Servicos> filtrarCategoria(String categoria, String bairro){
        return dao.buscar("", bairro, categoria);
    }
    
    public Servicos buscarPorId(int id){
        for(Servicos servico : dao.listar()){
            if(servico.getId() == id){
                return servico;
            }
        }
        
        return null;
    }
    
}
