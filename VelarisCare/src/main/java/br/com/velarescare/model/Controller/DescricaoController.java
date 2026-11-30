/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.velarescare.model.Controller;

import br.com.velarescare.model.Model.Estabelecimento;
import br.com.velarescare.model.Repository.EstabelecimentoRepository;
import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author arthur
 */
public class DescricaoController {

    /*
    Criação de um objeto da classe Repository 
    dentro do controller para pegar os métodos 
    publicos da propria classe
     */
    private EstabelecimentoRepository repository
            = new EstabelecimentoRepository();

    public Estabelecimento buscarEstabelecimento(
            int idEstabelecimento,
            Connection conexao) throws SQLException {

        // Verificar se o ID informado é válido
        if (idEstabelecimento <= 0) {
            return null;
        }

        // Consultar o estabelecimento no Repository
        return repository.buscarPorId(idEstabelecimento, conexao);
    }
}
