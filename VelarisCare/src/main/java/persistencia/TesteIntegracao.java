package persistencia;

import br.com.velarescare.model.Controller.AgendamentoController;
import br.com.velarescare.model.Controller.AvaliacaoController;
import br.com.velarescare.model.Controller.ClienteController;
import br.com.velarescare.model.Controller.DescricaoController;
import br.com.velarescare.model.Controller.ServicoController;
import br.com.velarescare.model.Controller.SugestaoController;
import br.com.velarescare.model.Model.Agendamento;
import br.com.velarescare.model.Model.Avaliacao;
import br.com.velarescare.model.Model.Cliente;
import br.com.velarescare.model.Model.Estabelecimento;
import br.com.velarescare.model.Sessao.SessaoCliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;

/**
 * Teste de integração com o PostgreSQL de desenvolvimento.
 *
 * Ele cria clientes, estabelecimentos, agendamentos e avaliações
 * FICTÍCIOS (o nome de todos começa com "TESTE_AUTO") e, no final,
 * apaga somente o que ele mesmo criou. Os dados reais não são mexidos.
 *
 * Como rodar: clique com o botão direito neste arquivo no NetBeans
 * e escolha "Run File". O resultado aparece na aba Output.
 */
public class TesteIntegracao {

    private static int passou = 0;
    private static int falhou = 0;

    // IDs criados pelo teste, para apagar no final
    private static ArrayList<Integer> clientesCriados = new ArrayList<>();
    private static ArrayList<Integer> estabelecimentosCriados = new ArrayList<>();

    // Mostra o resultado de cada verificação
    private static void verificar(String nome, boolean condicao) {

        if (condicao) {
            passou++;
            System.out.println("[PASSOU] " + nome);
        } else {
            falhou++;
            System.out.println("[FALHOU] " + nome);
        }
    }

    // Executa um SQL e devolve o código de erro do PostgreSQL (ou "OK")
    private static String executarSql(Connection conexao, String sql) {

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            return e.getSQLState();
        }
    }

    // Muda o status direto no banco (simula o estabelecimento confirmando)
    private static void mudarStatus(Connection conexao, int idAgendamento,
            String status) throws SQLException {

        String sql = "UPDATE agendamento SET status = ? WHERE id_agendamento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, idAgendamento);
            stmt.executeUpdate();
        }
    }

    private static String lerStatus(Connection conexao, int idAgendamento)
            throws SQLException {

        String sql = "SELECT status FROM agendamento WHERE id_agendamento = ?";

        try (PreparedStatement stmt = conexao.prepareStatement(sql)) {
            stmt.setInt(1, idAgendamento);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("status");
                }
            }
        }

        return null;
    }

    private static Estabelecimento novoEstabelecimento(String nome) {
        return new Estabelecimento(nome, "Banho e Tosa", "Bairro Teste Auto",
                "Rua dos Testes, 1", "(62) 90000-0000", "Seg a Sex: 8h às 18h",
                "Estabelecimento criado pelo teste automático.", "Teste");
    }

    // Cria uma imagem PNG pequena só para testar o armazenamento
    private static byte[] criarImagemPng(int cor) throws Exception {

        java.awt.image.BufferedImage imagem = new java.awt.image.BufferedImage(
                4, 4, java.awt.image.BufferedImage.TYPE_INT_RGB);
        imagem.setRGB(0, 0, cor);

        java.io.ByteArrayOutputStream saida = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(imagem, "png", saida);

        return saida.toByteArray();
    }

    public static void main(String[] args) {

        // Um nome diferente a cada execução, para não colidir com testes antigos
        String marca = "TESTE_AUTO_" + System.currentTimeMillis();

        try (Connection conexao = ConexaoDB.getConexao()) {

            try {
                testarEstabelecimentos(conexao, marca);
                testarClientesELogin(conexao, marca);
                testarAgendamentosEAvaliacoes(conexao, marca);
            } finally {
                SessaoCliente.encerrarSessao();
                limparDadosDeTeste(conexao);
            }

        } catch (Exception e) {

            falhou++;
            System.out.println("[ERRO] " + e);
            e.printStackTrace();
        }

        System.out.println();
        System.out.println("Resultado: " + passou + " passaram, "
                + falhou + " falharam.");

        if (falhou > 0) {
            System.exit(1);
        }
    }

    // ==========================================================
    // ESTABELECIMENTOS
    // ==========================================================
    private static void testarEstabelecimentos(Connection conexao,
            String marca) throws Exception {

        System.out.println("\n--- Cadastro de estabelecimentos ---");

        SugestaoController controller = new SugestaoController();
        DescricaoController descricao = new DescricaoController();

        // Cadastro válido sem fotografias
        Estabelecimento semFoto = novoEstabelecimento(marca + " Sem Foto");
        boolean cadastrou = controller.cadastrarEstabelecimento(semFoto, conexao);
        estabelecimentosCriados.add(semFoto.getIdEstabelecimento());
        verificar("Cadastro válido (sem fotografias)",
                cadastrou && semFoto.getIdEstabelecimento() > 0);

        Estabelecimento lido = descricao.buscarEstabelecimento(
                semFoto.getIdEstabelecimento(), conexao);
        boolean todasNulas = lido != null;
        for (int i = 0; lido != null && i < 4; i++) {
            if (lido.getFotografias()[i] != null) {
                todasNulas = false;
            }
        }
        verificar("Sem fotografias: as 4 posições voltam vazias", todasNulas);

        // Campos obrigatórios vazios
        Estabelecimento vazio = novoEstabelecimento("   ");
        verificar("Campos obrigatórios vazios são recusados",
                controller.cadastrarEstabelecimento(vazio, conexao) == false);

        Estabelecimento semCategoria = novoEstabelecimento(marca + " X");
        semCategoria.setCategoria("Selecione");
        verificar("Categoria 'Selecione' é recusada",
                controller.validarEstabelecimento(semCategoria) == false);

        // Nome duplicado
        String codigo = "";
        try {
            controller.cadastrarEstabelecimento(
                    novoEstabelecimento(marca + " Sem Foto"), conexao);
        } catch (SQLException e) {
            codigo = e.getSQLState();
        }
        verificar("Nome duplicado é bloqueado (23505)", codigo.equals("23505"));

        // Nome duplicado com maiúsculas e espaços
        codigo = "";
        try {
            controller.cadastrarEstabelecimento(novoEstabelecimento(
                    "   " + (marca + " Sem Foto").toUpperCase() + "  "), conexao);
        } catch (SQLException e) {
            codigo = e.getSQLState();
        }
        verificar("Nome duplicado com maiúsculas e espaços é bloqueado",
                codigo.equals("23505"));

        // Uma fotografia
        byte[] foto1 = criarImagemPng(0xFF0000);
        Estabelecimento umaFoto = novoEstabelecimento(marca + " Uma Foto");
        umaFoto.getFotografias()[0] = foto1;
        controller.cadastrarEstabelecimento(umaFoto, conexao);
        estabelecimentosCriados.add(umaFoto.getIdEstabelecimento());
        lido = descricao.buscarEstabelecimento(umaFoto.getIdEstabelecimento(), conexao);
        verificar("Cadastro com uma fotografia",
                lido != null && Arrays.equals(lido.getFotografias()[0], foto1)
                && lido.getFotografias()[1] == null);

        // Quatro fotografias
        byte[][] quatro = new byte[4][];
        for (int i = 0; i < 4; i++) {
            quatro[i] = criarImagemPng(0x100000 * (i + 1));
        }
        Estabelecimento quatroFotos = novoEstabelecimento(marca + " Quatro Fotos");
        quatroFotos.setFotografias(quatro);
        controller.cadastrarEstabelecimento(quatroFotos, conexao);
        estabelecimentosCriados.add(quatroFotos.getIdEstabelecimento());
        lido = descricao.buscarEstabelecimento(
                quatroFotos.getIdEstabelecimento(), conexao);
        boolean iguais = lido != null;
        for (int i = 0; lido != null && i < 4; i++) {
            if (Arrays.equals(lido.getFotografias()[i], quatro[i]) == false) {
                iguais = false;
            }
        }
        verificar("Cadastro e recuperação de quatro fotografias", iguais);
        verificar("Fotografias ficam ligadas ao estabelecimento certo",
                lido != null && lido.getNome().equals(marca + " Quatro Fotos"));

        // Rollback: simula um erro na hora de gravar as fotos.
        // Usamos uma "conexão de mentira" que repassa tudo para a real,
        // mas dá erro quando o SQL for o das fotografias.
        Connection conexaoComFalha = (Connection) java.lang.reflect.Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, metodo, argumentos) -> {
                    if (metodo.getName().equals("prepareStatement")
                            && argumentos[0].toString().contains("fotografia_estabelecimento")) {
                        throw new SQLException("Falha simulada nas fotos");
                    }
                    try {
                        return metodo.invoke(conexao, argumentos);
                    } catch (java.lang.reflect.InvocationTargetException e) {
                        throw e.getCause();
                    }
                });

        boolean lancouErro = false;
        try {
            controller.cadastrarEstabelecimento(
                    novoEstabelecimento(marca + " Rollback"), conexaoComFalha);
        } catch (SQLException e) {
            lancouErro = true;
        }
        int sobrou = contar(conexao, "SELECT COUNT(*) FROM estabelecimento "
                + "WHERE nome = '" + marca + " Rollback'");
        verificar("Rollback: erro nas fotos não deixa o estabelecimento salvo",
                lancouErro && sobrou == 0);
        verificar("Depois do rollback a conexão volta ao autoCommit normal",
                conexao.getAutoCommit());

        // Horário de funcionamento montado a partir dos 4 combos
        String[][] casos = {
            {"Segunda", "Sexta", "08:00", "18:00", "seg. à sex. 08:00 - 18:00"},
            {"Sábado", "Domingo", "18:00", "20:00", "sab. à dom. 18:00 - 20:00"},
            {"Terça", "Quinta", "09:00", "17:30", "ter. à qui. 09:00 - 17:30"},
            {"Segunda", "Segunda", "08:00", "18:00", "seg. 08:00 - 18:00"},
            {"Sexta", "Segunda", "07:00", "22:00", "sex. à seg. 07:00 - 22:00"}
        };
        for (int i = 0; i < casos.length; i++) {
            String horario = controller.montarHorarioFuncionamento(
                    casos[i][0], casos[i][1], casos[i][2], casos[i][3]);
            Estabelecimento comHorario = novoEstabelecimento(marca + " Horario " + i);
            comHorario.setHorarioFuncionamento(horario);
            comHorario.getFotografias()[0] = foto1;
            controller.cadastrarEstabelecimento(comHorario, conexao);
            estabelecimentosCriados.add(comHorario.getIdEstabelecimento());
            lido = descricao.buscarEstabelecimento(comHorario.getIdEstabelecimento(), conexao);
            verificar("Horário " + casos[i][0] + " até " + casos[i][1]
                    + " salvo como '" + casos[i][4] + "' (com foto)",
                    lido != null && casos[i][4].equals(lido.getHorarioFuncionamento())
                    && Arrays.equals(lido.getFotografias()[0], foto1));
        }
        verificar("Horários iguais são recusados",
                controller.horarioValido("08:00", "08:00") == false);
        verificar("Horário invertido é recusado",
                controller.horarioValido("18:00", "08:00") == false);
        verificar("Horário não selecionado é recusado",
                controller.horarioValido("Selecione", "18:00") == false);
        verificar("Horário 23:00 até 23:30 é aceito",
                controller.horarioValido("23:00", "23:30"));
        verificar("Estabelecimento antigo mantém o horário em texto livre",
                descricao.buscarEstabelecimento(1, conexao) == null
                || descricao.buscarEstabelecimento(1, conexao).getHorarioFuncionamento() != null);

        // Busca da tela de filtros (ServicoController)
        ServicoController servico = new ServicoController();
        ArrayList<Estabelecimento> achados = servico.buscar(
                marca.toLowerCase(), "Todos os bairros", "Todas as Categorias", conexao);
        verificar("Busca pelo nome (sem diferenciar maiúsculas) acha os 8 de teste",
                achados.size() == 8);
        achados = servico.filtrarCategoria("Banho e Tosa", "Bairro Teste Auto", conexao);
        boolean soDoBairro = achados.size() >= 3;
        for (Estabelecimento e : achados) {
            if (e.getBairro().equals("Bairro Teste Auto") == false) {
                soDoBairro = false;
            }
        }
        verificar("Filtro por categoria e bairro", soDoBairro);
        achados = servico.filtrarCategoria("Hotel Pet", "Bairro Teste Auto", conexao);
        verificar("Filtro de categoria sem resultados devolve lista vazia",
                achados.isEmpty());
    }

    private static int contar(Connection conexao, String sql) throws SQLException {

        try (PreparedStatement stmt = conexao.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ==========================================================
    // CLIENTES, LOGIN E SESSÃO
    // ==========================================================
    private static void testarClientesELogin(Connection conexao, String marca)
            throws Exception {

        System.out.println("\n--- Cadastro de clientes e login ---");

        ClienteController controller = new ClienteController();
        String email = marca.toLowerCase() + "@teste.com";
        char[] senha = "SenhaDeTeste12345".toCharArray();

        int id = controller.cadastrarCliente(
                new Cliente(marca + " Cliente", email, "62900000000"),
                senha, senha, conexao);
        if (id > 0) {
            clientesCriados.add(id);
        }
        verificar("Cadastro válido de cliente", id > 0);

        verificar("Nome vazio é recusado", controller.cadastrarCliente(
                new Cliente("  ", "a" + email, "62900000000"),
                senha, senha, conexao) == 0);

        verificar("E-mail inválido é recusado", controller.cadastrarCliente(
                new Cliente("Nome", "email-sem-arroba", "62900000000"),
                senha, senha, conexao) == 0);

        String codigo = "";
        try {
            controller.cadastrarCliente(new Cliente("Outro", email, "629"),
                    senha, senha, conexao);
        } catch (SQLException e) {
            codigo = e.getSQLState();
        }
        verificar("E-mail duplicado é bloqueado (23505)", codigo.equals("23505"));

        codigo = "";
        try {
            controller.cadastrarCliente(new Cliente("Outro",
                    "  " + email.toUpperCase() + " ", "629"),
                    senha, senha, conexao);
        } catch (SQLException e) {
            codigo = e.getSQLState();
        }
        verificar("E-mail duplicado com maiúsculas e espaços é bloqueado",
                codigo.equals("23505"));

        verificar("Senhas diferentes são recusadas", controller.validarSenha(
                senha, "OutraSenhaQualquer1".toCharArray()) == false);

        verificar("Senha abaixo de 15 caracteres é recusada",
                controller.validarSenha("curta".toCharArray(),
                        "curta".toCharArray()) == false);

        // A senha precisa estar guardada como "salt:hash", nunca em texto
        String guardado = "";
        try (PreparedStatement stmt = conexao.prepareStatement(
                "SELECT senha_hash FROM cliente WHERE id_cliente = ?")) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    guardado = rs.getString(1);
                }
            }
        }
        String[] partes = guardado.split(":");
        verificar("Senha armazenada como hash com salt (não em texto puro)",
                guardado.contains("SenhaDeTeste") == false && partes.length == 2
                && Base64.getDecoder().decode(partes[0]).length == 16
                && Base64.getDecoder().decode(partes[1]).length == 32);

        // Login
        Cliente logado = controller.realizarLogin(email, senha, conexao);
        verificar("Login com credenciais corretas", logado != null && logado.getId() == id);

        verificar("Login com senha incorreta",
                controller.realizarLogin(email, "SenhaErrada123456".toCharArray(), conexao) == null);

        verificar("Login com e-mail inexistente",
                controller.realizarLogin("nao" + email, senha, conexao) == null);

        verificar("Login com campos vazios",
                controller.realizarLogin("", new char[0], conexao) == null);

        verificar("Login com e-mail em maiúsculas",
                controller.realizarLogin(email.toUpperCase(), senha, conexao) != null);

        verificar("Login com espaços nas extremidades do e-mail",
                controller.realizarLogin("   " + email + "  ", senha, conexao) != null);

        // Sessão
        System.out.println("\n--- Sessão do cliente ---");

        SessaoCliente.encerrarSessao();
        controller.realizarLogin(email, "SenhaErrada123456".toCharArray(), conexao);
        verificar("Login inválido não cria sessão", SessaoCliente.estaLogado() == false);

        SessaoCliente.iniciarSessao(logado);
        verificar("Iniciar sessão", SessaoCliente.estaLogado());
        verificar("Sessão guarda o ID e o nome do cliente",
                SessaoCliente.getCliente().getId() == id
                && SessaoCliente.getCliente().getNome().equals(marca + " Cliente"));

        SessaoCliente.encerrarSessao();
        verificar("Encerrar sessão", SessaoCliente.estaLogado() == false
                && SessaoCliente.getCliente() == null);

        Agendamento semLogin = new Agendamento(logado, novoEstabelecimento("x"),
                LocalDate.now().plusDays(3), LocalTime.of(10, 0));
        semLogin.getEstabelecimento().setIdEstabelecimento(estabelecimentosCriados.get(0));
        verificar("Depois de sair, não consegue agendar",
                new AgendamentoController().cadastrarAgendamento(semLogin, conexao) == 0);
        verificar("Depois de sair, não vê agendamentos",
                new AgendamentoController().listarMeusAgendamentos(conexao).isEmpty());

        Arrays.fill(senha, '\0');
    }

    // ==========================================================
    // AGENDAMENTOS E AVALIAÇÕES
    // ==========================================================
    private static void testarAgendamentosEAvaliacoes(Connection conexao,
            String marca) throws Exception {

        System.out.println("\n--- Agendamentos ---");

        ClienteController clientes = new ClienteController();
        AgendamentoController agendamentos = new AgendamentoController();
        AvaliacaoController avaliacoes = new AvaliacaoController();

        // Dois clientes de teste: A e B
        char[] senha = "SenhaDeTeste12345".toCharArray();
        Cliente clienteA = new Cliente(
                clientesCriados.get(0), marca + " Cliente", "a", "1");

        int idB = clientes.cadastrarCliente(new Cliente(marca + " Cliente B",
                marca.toLowerCase() + "b@teste.com", "62911111111"),
                senha, senha, conexao);
        clientesCriados.add(idB);
        Cliente clienteB = new Cliente(idB, marca + " Cliente B", "b", "1");

        Estabelecimento e1 = new Estabelecimento();
        e1.setIdEstabelecimento(estabelecimentosCriados.get(0));
        Estabelecimento e2 = new Estabelecimento();
        e2.setIdEstabelecimento(estabelecimentosCriados.get(1));

        LocalDate amanha = LocalDate.now().plusDays(1);

        // Sem autenticação
        SessaoCliente.encerrarSessao();
        verificar("Agendar sem autenticação é recusado",
                agendamentos.cadastrarAgendamento(
                        new Agendamento(clienteA, e1, amanha, LocalTime.of(9, 0)),
                        conexao) == 0);

        SessaoCliente.iniciarSessao(clienteA);

        // Cadastro válido
        int ag1 = agendamentos.cadastrarAgendamento(
                new Agendamento(clienteA, e1, amanha, LocalTime.of(9, 0)), conexao);
        verificar("Agendamento válido", ag1 > 0);
        verificar("Novo agendamento começa como PENDENTE",
                "PENDENTE".equals(lerStatus(conexao, ag1)));

        Agendamento salvo = new br.com.velarescare.model.Repository
                .AgendamentoRepository().buscarPorId(ag1, conexao);
        verificar("Dados do agendamento persistidos corretamente",
                salvo != null && salvo.getData().equals(amanha)
                && salvo.getHorario().equals(LocalTime.of(9, 0))
                && salvo.getCliente().getId() == clienteA.getId());

        Estabelecimento invalido = new Estabelecimento();
        verificar("Estabelecimento inválido (ID 0) é recusado",
                agendamentos.cadastrarAgendamento(
                        new Agendamento(clienteA, invalido, amanha, LocalTime.of(9, 0)),
                        conexao) == 0);
        invalido.setIdEstabelecimento(Integer.MAX_VALUE);
        verificar("Estabelecimento que não existe é recusado",
                agendamentos.cadastrarAgendamento(
                        new Agendamento(clienteA, invalido, amanha, LocalTime.of(9, 0)),
                        conexao) == 0);

        verificar("Agendar usando outro cliente é recusado",
                agendamentos.cadastrarAgendamento(
                        new Agendamento(clienteB, e2, amanha, LocalTime.of(9, 0)),
                        conexao) == 0);

        // Mesmo formatador usado na TelaAgendamento
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                .withResolverStyle(ResolverStyle.STRICT);
        boolean recusou = false;
        try {
            LocalDate.parse("31/02/2027", formato);
        } catch (DateTimeParseException e) {
            recusou = true;
        }
        verificar("Data inexistente (31/02/2027) é recusada", recusou);
        verificar("Data válida (29/02/2028) é aceita",
                LocalDate.parse("29/02/2028", formato).getDayOfMonth() == 29);

        verificar("Data passada é recusada",
                agendamentos.cadastrarAgendamento(new Agendamento(clienteA, e2,
                        LocalDate.now().minusDays(1), LocalTime.of(9, 0)), conexao) == 0);

        verificar("Horário que já passou hoje é recusado",
                agendamentos.dataHorarioNoFuturo(LocalDate.now(),
                        LocalTime.now().minusMinutes(1)) == false
                || LocalTime.now().isBefore(LocalTime.of(0, 2)));

        verificar("Horário não selecionado é recusado",
                agendamentos.cadastrarAgendamento(
                        new Agendamento(clienteA, e2, amanha, null), conexao) == 0);

        // Duplicidade
        verificar("Segundo agendamento ativo (PENDENTE) é bloqueado",
                agendamentos.cadastrarAgendamento(new Agendamento(
                        clienteA, e1, amanha, LocalTime.of(15, 0)), conexao) == -1);

        mudarStatus(conexao, ag1, "CONFIRMADO");
        verificar("Bloqueio também com status CONFIRMADO",
                agendamentos.cadastrarAgendamento(new Agendamento(
                        clienteA, e1, amanha, LocalTime.of(15, 0)), conexao) == -1);

        // Teste direto da restrição do banco, sem passar pelo Controller
        String codigo = executarSql(conexao, "INSERT INTO agendamento "
                + "(id_cliente, id_estabelecimento, data, horario) VALUES ("
                + clienteA.getId() + ", " + e1.getIdEstabelecimento()
                + ", CURRENT_DATE + 5, '10:00')");
        verificar("Índice do banco bloqueia ativo duplicado sem o Controller",
                codigo.equals("23505"));

        // Concluir pelo banco (não existe tela para isso) e agendar de novo
        mudarStatus(conexao, ag1, "CONCLUIDO");
        int ag2 = agendamentos.cadastrarAgendamento(new Agendamento(
                clienteA, e1, amanha, LocalTime.of(16, 0)), conexao);
        verificar("Novo agendamento depois de CONCLUIDO", ag2 > 0);

        verificar("Cancelamento válido",
                agendamentos.cancelarAgendamento(ag2, conexao)
                && "CANCELADO".equals(lerStatus(conexao, ag2)));

        int ag3 = agendamentos.cadastrarAgendamento(new Agendamento(
                clienteA, e1, amanha, LocalTime.of(17, 0)), conexao);
        verificar("Novo agendamento depois de CANCELADO", ag3 > 0);

        int ag4 = agendamentos.cadastrarAgendamento(new Agendamento(
                clienteA, e2, amanha, LocalTime.of(9, 30)), conexao);
        verificar("Agendamento ativo em outro estabelecimento é permitido", ag4 > 0);

        verificar("Cancelar um agendamento já CANCELADO não faz nada",
                agendamentos.cancelarAgendamento(ag2, conexao) == false);
        verificar("Cliente não consegue mudar CONCLUIDO (cancelar não reativa)",
                agendamentos.cancelarAgendamento(ag1, conexao) == false
                && "CONCLUIDO".equals(lerStatus(conexao, ag1)));

        // Agendamento do cliente B
        SessaoCliente.iniciarSessao(clienteB);
        int agB = agendamentos.cadastrarAgendamento(new Agendamento(
                clienteB, e1, amanha, LocalTime.of(11, 0)), conexao);
        verificar("Cliente B agenda no mesmo estabelecimento", agB > 0);

        SessaoCliente.iniciarSessao(clienteA);
        verificar("Tentativa de cancelar agendamento de outro cliente é bloqueada",
                agendamentos.cancelarAgendamento(agB, conexao) == false
                && "PENDENTE".equals(lerStatus(conexao, agB)));

        ArrayList<Agendamento> meus = agendamentos.listarMeusAgendamentos(conexao);
        boolean soMeus = meus.size() == 4;
        for (Agendamento a : meus) {
            if (a.getCliente().getId() != clienteA.getId()) {
                soMeus = false;
            }
        }
        verificar("Consulta mostra somente os agendamentos do cliente logado", soMeus);
        verificar("Consulta traz o nome do estabelecimento (INNER JOIN)",
                meus.isEmpty() == false && meus.get(0).getEstabelecimento().getNome() != null);

        // ======================================================
        System.out.println("\n--- Avaliações ---");

        verificar("Estabelecimento sem avaliações: quantidade 0 e média 0",
                avaliacoes.contarAvaliacoes(e2.getIdEstabelecimento(), conexao) == 0
                && avaliacoes.calcularMedia(e2.getIdEstabelecimento(), conexao) == 0);

        SessaoCliente.encerrarSessao();
        verificar("Avaliação sem autenticação é recusada",
                avaliacoes.cadastrarAvaliacao(ag1, 5, "x", conexao)
                == AvaliacaoController.DADOS_INVALIDOS);
        SessaoCliente.iniciarSessao(clienteA);

        verificar("Nota menor que 1 é recusada",
                avaliacoes.cadastrarAvaliacao(ag1, 0, null, conexao)
                == AvaliacaoController.DADOS_INVALIDOS);
        verificar("Nota maior que 5 é recusada",
                avaliacoes.cadastrarAvaliacao(ag1, 6, null, conexao)
                == AvaliacaoController.DADOS_INVALIDOS);

        verificar("Avaliar agendamento PENDENTE é recusado",
                avaliacoes.cadastrarAvaliacao(ag4, 5, null, conexao)
                == AvaliacaoController.AGENDAMENTO_NAO_CONCLUIDO);
        mudarStatus(conexao, ag4, "CONFIRMADO");
        verificar("Avaliar agendamento CONFIRMADO (não concluído) é recusado",
                avaliacoes.cadastrarAvaliacao(ag4, 5, null, conexao)
                == AvaliacaoController.AGENDAMENTO_NAO_CONCLUIDO);
        verificar("Avaliar agendamento CANCELADO é recusado",
                avaliacoes.cadastrarAvaliacao(ag2, 5, null, conexao)
                == AvaliacaoController.AGENDAMENTO_NAO_CONCLUIDO);
        verificar("Avaliar agendamento de outro cliente é recusado",
                avaliacoes.cadastrarAvaliacao(agB, 5, null, conexao)
                == AvaliacaoController.AGENDAMENTO_DE_OUTRO_CLIENTE);

        Agendamento paraAvaliar = avaliacoes.buscarAgendamentoParaAvaliar(
                e1.getIdEstabelecimento(), conexao);
        verificar("Botão Avaliar encontra o agendamento concluído sem avaliação",
                paraAvaliar != null && paraAvaliar.getId() == ag1);

        int av1 = avaliacoes.cadastrarAvaliacao(ag1, 5, "Ótimo atendimento (teste)", conexao);
        verificar("Avaliação válida", av1 > 0);

        verificar("Segunda avaliação do mesmo agendamento é recusada",
                avaliacoes.cadastrarAvaliacao(ag1, 4, null, conexao)
                == AvaliacaoController.JA_AVALIADO);
        codigo = executarSql(conexao, "INSERT INTO avaliacao (id_agendamento, nota) "
                + "VALUES (" + ag1 + ", 3)");
        verificar("UNIQUE do banco bloqueia avaliação duplicada sem o Controller",
                codigo.equals("23505"));
        codigo = executarSql(conexao, "INSERT INTO avaliacao (id_agendamento, nota) "
                + "VALUES (" + agB + ", 9)");
        verificar("CHECK do banco bloqueia nota fora de 1 a 5", codigo.equals("23514"));

        verificar("Depois de avaliar, não sobra agendamento para avaliar",
                avaliacoes.buscarAgendamentoParaAvaliar(
                        e1.getIdEstabelecimento(), conexao) == null);

        // Segunda avaliação no mesmo estabelecimento, pelo cliente B
        mudarStatus(conexao, agB, "CONCLUIDO");
        SessaoCliente.iniciarSessao(clienteB);
        int av2 = avaliacoes.cadastrarAvaliacao(agB, 4, "   ", conexao);
        verificar("Cliente B avalia o próprio atendimento (comentário em branco)", av2 > 0);

        int quantidade = avaliacoes.contarAvaliacoes(e1.getIdEstabelecimento(), conexao);
        double media = avaliacoes.calcularMedia(e1.getIdEstabelecimento(), conexao);
        verificar("Quantidade de avaliações correta (2)", quantidade == 2);
        verificar("Média correta ((5 + 4) / 2 = 4.5)", Math.abs(media - 4.5) < 0.001);

        ArrayList<Avaliacao> lista = avaliacoes.listarAvaliacoes(
                e1.getIdEstabelecimento(), conexao);
        boolean temComentarioReal = false;
        boolean temNome = lista.size() == 2;
        for (Avaliacao a : lista) {
            if ("Ótimo atendimento (teste)".equals(a.getComentario())) {
                temComentarioReal = true;
            }
            if (a.getAgendamento().getCliente().getNome().startsWith(marca) == false) {
                temNome = false;
            }
        }
        verificar("Lista traz o comentário real e o nome de quem avaliou",
                temComentarioReal && temNome);
        verificar("Comentário em branco é salvo como vazio (NULL)",
                lista.size() == 2 && (lista.get(0).getComentario() == null
                || lista.get(1).getComentario() == null));

        SessaoCliente.encerrarSessao();
        Arrays.fill(senha, '\0');
    }

    // Apaga SOMENTE os registros criados por este teste
    private static void limparDadosDeTeste(Connection conexao) {

        System.out.println("\n--- Limpando os dados de teste ---");

        try {
            conexao.setAutoCommit(true);

            for (int idCliente : clientesCriados) {

                try (PreparedStatement stmt = conexao.prepareStatement(
                        "DELETE FROM avaliacao WHERE id_agendamento IN "
                        + "(SELECT id_agendamento FROM agendamento WHERE id_cliente = ?)")) {
                    stmt.setInt(1, idCliente);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conexao.prepareStatement(
                        "DELETE FROM agendamento WHERE id_cliente = ?")) {
                    stmt.setInt(1, idCliente);
                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt = conexao.prepareStatement(
                        "DELETE FROM cliente WHERE id_cliente = ? AND nome LIKE 'TESTE_AUTO_%'")) {
                    stmt.setInt(1, idCliente);
                    stmt.executeUpdate();
                }
            }

            for (int idEstabelecimento : estabelecimentosCriados) {

                // As fotos são apagadas junto (ON DELETE CASCADE)
                try (PreparedStatement stmt = conexao.prepareStatement(
                        "DELETE FROM estabelecimento WHERE id_estabelecimento = ? "
                        + "AND nome LIKE 'TESTE_AUTO_%'")) {
                    stmt.setInt(1, idEstabelecimento);
                    stmt.executeUpdate();
                }
            }

            System.out.println("Dados de teste removidos.");

        } catch (SQLException e) {
            System.out.println("Não foi possível limpar tudo: " + e.getMessage());
        }
    }
}
