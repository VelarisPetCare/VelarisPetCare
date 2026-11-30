package br.com.velarescare.model.Controller;

import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Model.Avaliacao;
import br.com.velarescare.model.Repository.AgendamentoRepository;
import br.com.velarescare.model.Repository.AvaliacaoRepository;
import br.com.velarescare.model.Sessao.SessaoCliente;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Controller das avaliações.
 *
 * Antes de salvar, ele confere NO BANCO se o agendamento é mesmo do
 * cliente logado e se já foi concluído. Não confia só no que a tela mandou.
 */
public class AvaliacaoController {

    // Códigos de resposta do método cadastrarAvaliacao.
    // Ficam com nome para a tela não precisar decorar números.
    public static final int DADOS_INVALIDOS = 0;
    public static final int AGENDAMENTO_DE_OUTRO_CLIENTE = -1;
    public static final int AGENDAMENTO_NAO_CONCLUIDO = -2;
    public static final int JA_AVALIADO = -3;

    private AvaliacaoRepository repository = new AvaliacaoRepository();

    private AgendamentoRepository agendamentoRepository
            = new AgendamentoRepository();

    // Cadastra a avaliação de um agendamento.
    // Retorna o ID da avaliação ou um dos códigos acima.
    public int cadastrarAvaliacao(int idAgendamento, int nota,
            String comentario, Connection conexao) throws SQLException {

        // Somente clientes logados podem avaliar
        if (SessaoCliente.estaLogado() == false) {
            return DADOS_INVALIDOS;
        }

        // A nota precisa estar entre 1 e 5 estrelas
        if (nota < 1 || nota > 5) {
            return DADOS_INVALIDOS;
        }

        // Comentário em branco vira NULL no banco
        if (comentario != null) {
            comentario = comentario.trim();

            if (comentario.isEmpty()) {
                comentario = null;
            }
        }

        // Limite simples para ninguém mandar um texto gigante
        if (comentario != null && comentario.length() > 500) {
            return DADOS_INVALIDOS;
        }

        // Busca o agendamento de verdade no banco
        Agendamento agendamento
                = agendamentoRepository.buscarPorId(idAgendamento, conexao);

        int idClienteLogado = SessaoCliente.getCliente().getId();

        // Se não existe, ou se é de outra pessoa, não pode avaliar
        if (agendamento == null
                || agendamento.getCliente().getId() != idClienteLogado) {

            return AGENDAMENTO_DE_OUTRO_CLIENTE;
        }

        // Só pode avaliar depois que o atendimento foi concluído.
        // PENDENTE, CONFIRMADO e CANCELADO são barrados aqui.
        if (agendamento.getStatus().equals("CONCLUIDO") == false) {
            return AGENDAMENTO_NAO_CONCLUIDO;
        }

        // Cada agendamento só pode ter uma avaliação
        if (repository.existeAvaliacao(idAgendamento, conexao)) {
            return JA_AVALIADO;
        }

        Avaliacao avaliacao = new Avaliacao(agendamento, nota, comentario);

        try {

            return repository.cadastrarAvaliacao(avaliacao, conexao);

        } catch (SQLException e) {

            // O UNIQUE do banco também barra a segunda avaliação
            if ("23505".equals(e.getSQLState())) {
                return JA_AVALIADO;
            }

            throw e;
        }
    }

    // Procura um agendamento concluído e ainda não avaliado do cliente
    // logado neste estabelecimento. Retorna null se não houver.
    public Agendamento buscarAgendamentoParaAvaliar(int idEstabelecimento,
            Connection conexao) throws SQLException {

        if (SessaoCliente.estaLogado() == false) {
            return null;
        }

        int idCliente = SessaoCliente.getCliente().getId();

        int idAgendamento = agendamentoRepository.buscarConcluidoSemAvaliacao(
                idCliente, idEstabelecimento, conexao);

        if (idAgendamento == 0) {
            return null;
        }

        return agendamentoRepository.buscarPorId(idAgendamento, conexao);
    }

    // Nota média do estabelecimento (0 quando não tem avaliações)
    public double calcularMedia(int idEstabelecimento,
            Connection conexao) throws SQLException {

        return repository.calcularMedia(idEstabelecimento, conexao);
    }

    // Quantidade de avaliações do estabelecimento
    public int contarAvaliacoes(int idEstabelecimento,
            Connection conexao) throws SQLException {

        return repository.contarAvaliacoes(idEstabelecimento, conexao);
    }

    // Lista das avaliações do estabelecimento
    public ArrayList<Avaliacao> listarAvaliacoes(int idEstabelecimento,
            Connection conexao) throws SQLException {

        return repository.listarPorEstabelecimento(idEstabelecimento, conexao);
    }
}
