package persistencia;

import br.com.velarescare.model.Controller.DescricaoController;
import br.com.velarescare.model.Model.Estabelecimento;
import java.sql.Connection;

public class TesteDescricao {

    public static void main(String[] args) {

        DescricaoController controller = new DescricaoController();

        try (Connection conexao = ConexaoDB.getConexao()) {

            Estabelecimento estabelecimento
                    = controller.buscarEstabelecimento(99999, conexao);

            if (estabelecimento != null) {

                System.out.println("ID: " + estabelecimento.getIdEstabelecimento());
                System.out.println("Nome: " + estabelecimento.getNome());
                System.out.println("Categoria: " + estabelecimento.getCategoria());
                System.out.println("Bairro: " + estabelecimento.getBairro());
                System.out.println("Endereco: " + estabelecimento.getEndereco());
                System.out.println("Telefone: " + estabelecimento.getTelefone());
                System.out.println("Horario: " + estabelecimento.getHorarioFuncionamento());
                System.out.println("Descricao: " + estabelecimento.getDescricao());
                System.out.println("Solicitante: " + estabelecimento.getNomeSolicitante());

                byte[][] fotografias = estabelecimento.getFotografias();

                int quantidade = 0;

                for (int i = 0; i < fotografias.length; i++) {

                    if (fotografias[i] != null) {
                        quantidade++;
                    }
                }

                System.out.println("Quantidade de fotos: " + quantidade);

            } else {

                System.out.println("Estabelecimento nao encontrado!");

            }

        } catch (Exception e) {

            System.out.println("Erro: " + e.getMessage());

        }
    }
}
