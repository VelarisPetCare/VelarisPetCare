/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author Isabel
 */
public class BanhoTosa extends Servicos {
    
    public BanhoTosa(int id, String nome, String bairro, String endereco, String telefone, String descricao){
        super(id, nome, "Banho e Tosa", bairro,endereco,telefone,descricao);
        
    }
    @Override
    public String exibirDetalhes(){
        return super.exibirDetalhes() + "\n\nServicos oferecidos:" + "\n- Banho" + "\n- Tosa" + "\n- Higenizacão";
    }
}
