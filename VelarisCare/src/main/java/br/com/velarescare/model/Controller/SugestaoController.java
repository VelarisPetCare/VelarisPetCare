package br.com.velarescare.model.Controller;

/**
 * Controller da tela de sugestão de estabelecimento.
 */
import br.com.velarescare.model.Model.Estabelecimento;
import br.com.velarescare.model.Repository.EstabelecimentoRepository;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class SugestaoController {

    /*
    Criação de um objeto da classe Repository 
    dentro do controller para pegar os métodos 
    publicos da propria classe
     */
    private EstabelecimentoRepository repository = new EstabelecimentoRepository();

    /*
    Aqui validando se os  atributos de Estabelecimento 
    existe e retornando se é true ou false
     */
    public boolean validarEstabelecimento(Estabelecimento estabelecimento) {

        if (estabelecimento == null) {
            return false;
        }

        if (estabelecimento.getNome() == null
                || estabelecimento.getNome().trim().equals("")) {
            return false;
        }

        if (estabelecimento.getCategoria() == null
                || estabelecimento.getCategoria().equals("Selecione")
                || estabelecimento.getCategoria().trim().equals("")) {
            return false;
        }

        if (estabelecimento.getBairro() == null
                || estabelecimento.getBairro().trim().equals("")) {
            return false;
        }

        if (estabelecimento.getEndereco() == null
                || estabelecimento.getEndereco().trim().equals("")) {
            return false;
        }

        if (estabelecimento.getTelefone() == null
                || estabelecimento.getTelefone().trim().equals("")) {
            return false;
        }

        if (estabelecimento.getHorarioFuncionamento() == null
                || estabelecimento.getHorarioFuncionamento().trim().equals("")) {
            return false;
        }

        if (estabelecimento.getDescricao() == null
                || estabelecimento.getDescricao().trim().equals("")) {
            return false;
        }

        return true;
    }

    // Troca o nome do dia pela abreviação usada no horário (Segunda vira seg.)
    public String abreviarDia(String dia) {

        switch (dia) {
            case "Segunda":
                return "seg.";
            case "Terça":
                return "ter.";
            case "Quarta":
                return "qua.";
            case "Quinta":
                return "qui.";
            case "Sexta":
                return "sex.";
            case "Sábado":
                return "sab.";
            case "Domingo":
                return "dom.";
            default:
                return "";
        }
    }

    // Confere se o horário de abertura vem antes do de fechamento.
    // Horários iguais ou invertidos (ex.: 18:00 até 08:00) não passam.
    public boolean horarioValido(String horaInicio, String horaFim) {

        try {

            // Transforma o texto "08:30" em um horário de verdade para comparar
            LocalTime abertura = LocalTime.parse(horaInicio);
            LocalTime fechamento = LocalTime.parse(horaFim);

            if (abertura.isBefore(fechamento)) {
                return true;
            }

        } catch (DateTimeParseException | NullPointerException e) {
            // Texto que não é horário (ex.: "Selecione") cai aqui
            return false;
        }

        return false;
    }

    // Junta os dias e os horários escolhidos para salvar no banco.
    // Exemplo: "seg. à sex. 08:00 - 18:00" ou "seg. 08:00 - 18:00".
    public String montarHorarioFuncionamento(String diaInicio, String diaFim,
            String horaInicio, String horaFim) {

        String dias;

        // Se começa e termina no mesmo dia, mostra o dia uma vez só
        if (diaInicio.equals(diaFim)) {
            dias = abreviarDia(diaInicio);
        } else {
            dias = abreviarDia(diaInicio) + " à " + abreviarDia(diaFim);
        }

        return dias + " " + horaInicio + " - " + horaFim;
    }

    public boolean validarFotografias(Estabelecimento estabelecimento) {

        // Recuperar o array de fotografias do Model
        byte[][] fotos = estabelecimento.getFotografias();

        // Verificar a estrutura do array
        if (fotos == null || fotos.length != 4) {
            return false;
        }

        // Validar cada fotografia
        for (int i = 0; i < fotos.length; i++) {

            if (fotos[i] != null) {

                // Verificar se a fotografia está vazia
                if (fotos[i].length == 0) {
                    return false;
                }

                // Verificar o tamanho máximo permitido
                if (fotos[i].length > 5 * 1024 * 1024) {
                    return false;
                }
            }
        }

        return true;
    }

    public boolean cadastrarEstabelecimento(
            Estabelecimento estabelecimento,
            Connection conexao) throws SQLException {

        // Validar os dados do estabelecimento
        if (validarEstabelecimento(estabelecimento) == false) {
            return false;
        }

        // Validar as fotografias
        if (validarFotografias(estabelecimento) == false) {
            return false;
        }

        // Desativar a confirmação automática do banco.
        // Assim o estabelecimento e as fotos são salvos juntos (transação):
        // ou salva tudo, ou não salva nada.
        conexao.setAutoCommit(false);

        try {

            // Cadastrar o estabelecimento e recuperar o ID
            int id = repository.cadastrarEstabelecimento(
                    estabelecimento, conexao);

            // Cadastrar as fotografias utilizando o ID recuperado
            repository.cadastrarFotografias(
                    id, estabelecimento.getFotografias(), conexao);

            // Confirmar as operações realizadas no banco
            conexao.commit();

            // Atribuir o ID ao Model
            estabelecimento.setIdEstabelecimento(id);

            return true;

        } catch (SQLException e) {

            // Desfazer as operações em caso de erro
            conexao.rollback();

            // Encaminhar o erro para a View
            throw e;

        } finally {

            // Volta a conexão ao normal, dando certo ou errado
            conexao.setAutoCommit(true);
        }
    }
}
