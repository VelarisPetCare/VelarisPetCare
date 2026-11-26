/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Persistencia;

import Model.BanhoTosa;
import Model.Servicos;
import java.util.ArrayList;

/**
 *
 * @author Isabel
 */
public class TestePersistencia {
    public static void main(String[] args) {
        try{
            ServicoDAO dao = new ServicoDAO();
            
            Servicos servico = new BanhoTosa(1, "Pet","Setor Bueno", "R Exemplo, 100", "(62) 9999-9999", "Banho e tosa para animais");
            
            boolean existe = false;
            
            for(Servicos item : dao.listar()){
                if(item.getId() == servico.getId()){
                    existe = true;
                    break;
                }
            
            }
            
            if(!existe){
                dao.cadastrar(servico);
                System.out.println("Servicos cadastrados");
            }else{
                System.out.println("Servicos ja cadastrados");
            }
            
            ArrayList<Servicos> resultados = dao.buscar("", "Setor Bueno", "Banho e tosa");
            
            for(Servicos item : resultados){
                System.out.println("-------");
                System.out.println(item.exibirDetalhes());
            }
        }catch(Exception erro){
            System.out.println("Erro: " + erro.getMessage());
        }
    }
}
