package br.com.velarescare.model.Controller;

import br.com.velarescare.model.Model.Estabelecimento;
import br.com.velarescare.model.Repository.EstabelecimentoRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Controller da tela de busca e filtros (BuscarServicos).
 *
 * Antes os serviços eram lidos de um arquivo CSV. Agora a busca usa
 * a mesma tabela estabelecimento do PostgreSQL, assim o botão
 * "Ver Detalhes" consegue abrir a TelaDescricaoPetshop pelo ID real.
 *
 * @author Isabel
 */
public class ServicoController {

    private EstabelecimentoRepository repository
            = new EstabelecimentoRepository();

    // Lista todos os estabelecimentos, sem nenhum filtro.
    public ArrayList<Estabelecimento> listar(Connection conexao)
            throws SQLException {

        return repository.buscar("", "", "", conexao);
    }

    // Busca pelo nome, bairro e categoria escolhidos na tela.
    public ArrayList<Estabelecimento> buscar(String nome, String bairro,
            String categoria, Connection conexao) throws SQLException {

        if (nome == null) {
            nome = "";
        }

        // "Todos os bairros" significa que o bairro não deve filtrar nada.
        if (bairro == null || bairro.equalsIgnoreCase("Todos os bairros")) {
            bairro = "";
        }

        // O mesmo vale para "Todas as categorias".
        if (categoria == null
                || categoria.equalsIgnoreCase("Todas as categorias")) {
            categoria = "";
        }

        return repository.buscar(nome, bairro, categoria, conexao);
    }

    // Usado pelos botões de filtro rápido (Banho e Tosa, Hotel Pet...).
    public ArrayList<Estabelecimento> filtrarCategoria(String categoria,
            String bairro, Connection conexao) throws SQLException {

        return buscar("", bairro, categoria, conexao);
    }
}
