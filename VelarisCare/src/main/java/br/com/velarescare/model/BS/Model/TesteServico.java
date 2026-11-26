/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import javax.swing.JOptionPane;

/**
 *
 * @author Isabel
 */
public class TesteServico {
    public static void main(String[] args) {
        Servicos servico = new BanhoTosa(1, "Pet", "Setor Bueno", "R teste, 100", "(62) 9999-9999", "Cuidados e higiene para animais");
        
        try{
            if(servico.getNome() != null && !servico.getNome().isEmpty()){
                JOptionPane.showMessageDialog(null, servico.exibirDetalhes(),"Detalhes do Servicos", JOptionPane.INFORMATION_MESSAGE);
            }else{
                JOptionPane.showMessageDialog(null, "Servicos sem nome cadastrado.");
            }
        
        }catch(Exception erro){
            JOptionPane.showMessageDialog(null, "Erro: " + erro.getMessage());
        }
    }
}
