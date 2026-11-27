# Guia de estudo do VelarisPetCare (MVC)

Este guia explica, com o código real do projeto, como o sistema funciona.
A ideia é você conseguir abrir qualquer classe e explicar para o professor
o que ela faz, por que existe e com quem ela conversa.

## Resumo de tudo que foi feito (e onde estudar cada parte)

| O que mudou | Arquivos principais | Seção deste guia |
|---|---|---|
| Login, cadastro de cliente e sessão | `ClienteController`, `SessaoCliente`, `TelaLogin` | 7, 8, 9, 10 |
| Botão **Sair** (encerra a sessão e volta ao login) | `Inicio` | 10 |
| Nova aparência da tela **Início** | `Inicio.java` / `Inicio.form` | 10 |
| Busca do Hilston ligada ao banco e ao "Ver Detalhes" | `ServicoController`, `BuscarServicos` | 13 |
| Cadastro de estabelecimento com fotos (transação) | `SugestaoController`, `TelaCadastroEstabelecimento` | 11 |
| Horário de funcionamento com 4 JComboBoxes | `SugestaoController`, `TelaCadastroEstabelecimento` | 11.1 |
| Janela do cadastro com ~900 px (sem rolagem lateral) | `TelaCadastroEstabelecimento.form` | 11.1 |
| Agendamento (data, horário, sem duplicar) | `AgendamentoController`, `TelaAgendamento` | 14, 15 |
| Meus Agendamentos (tabela, cancelar, avaliar) | `TelaMeusAgendamentos` | 16 |
| Avaliações, média e estrelas (atualizam sozinhas) | `AvaliacaoController`, `TelaDescricaoPetshop` | 17, 18 |
| Senha do banco fora do GitHub (`db.properties`) | `ConexaoDB`, `db.properties.exemplo` | 4 |
| Tabela nova no banco: `avaliacao` | `sql/cadastro_avaliacao.sql` | 17, 19 |
| Teste automático com o banco | `persistencia/TesteIntegracao` | 22 |

O relatório técnico com a lista de arquivos e os resultados dos testes está em
`docs/RELATORIO_IMPLEMENTACAO.txt`.

---

## 1. O que é MVC

MVC é uma forma de **separar o programa em partes**, cada uma com um trabalho:

| Parte | O que faz | No projeto |
|---|---|---|
| **Model** | Representa os "dados" do sistema (cliente, agendamento...) | pacote `model.Model` |
| **View** | A tela que o usuário vê e clica | pacote `view` (JFrames do NetBeans) |
| **Controller** | Confere as regras antes de salvar ou buscar | pacote `model.Controller` |
| **Repository** | Fala com o banco usando SQL | pacote `model.Repository` |

O Repository não faz parte do "MVC clássico", mas é comum separar ele para
**nenhum SQL ficar dentro das telas**.

O caminho sempre é:

```
Tela (View)  ->  Controller  ->  Repository  ->  PostgreSQL
```

E a resposta volta pelo mesmo caminho.

---

## 2. O que cada classe faz

### Model (os dados)
- `Pessoa` – nome, e-mail e telefone. É a classe "mãe".
- `Cliente extends Pessoa` – um cliente **é uma** pessoa (herança).
- `Estabelecimento` – nome, categoria, endereço, bairro, horário, descrição e até 4 fotos (`byte[][]`).
- `Agendamento` – **tem um** `Cliente` e **tem um** `Estabelecimento` (associação), mais data, horário e status.
- `Avaliacao` – **tem um** `Agendamento`, mais nota, comentário e data.

### Controller (as regras)
- `ClienteController` – valida o cadastro, cria o hash da senha e faz o login.
- `SugestaoController` – valida e cadastra o estabelecimento com as fotos (em transação).
- `DescricaoController` – busca um estabelecimento pelo ID.
- `ServicoController` – busca e filtros da tela do Hilston (nome, bairro, categoria).
- `AgendamentoController` – regras do agendamento (login, data no futuro, sem duplicar, cancelar).
- `AvaliacaoController` – regras da avaliação (só concluído, só o dono, nota 1 a 5, só uma vez).

### Repository (o SQL)
- `ClienteRepository`, `EstabelecimentoRepository`, `AgendamentoRepository`, `AvaliacaoRepository`.

### Sessão
- `SessaoCliente` – guarda o cliente que fez login enquanto o programa está aberto.

### View (as telas)
- `TelaLogin`, `TelaCadastroCliente` – entrar e criar conta.
- `Inicio` – menu depois do login (tela do Hilston): Buscar serviços, Cadastrar estabelecimento, Meus agendamentos e Sair.
- `BuscarServicos` – busca e filtros (tela do Hilston).
- `TelaDescricaoPetshop` – detalhes, fotos, estrelas e avaliações do estabelecimento.
- `TelaAgendamento` – escolher data e horário.
- `TelaMeusAgendamentos` – lista dos agendamentos do cliente (JTable), cancelar e avaliar.
- `TelaAvaliacao` – dar nota e comentário.
- `TelaCadastroEstabelecimento` – cadastrar um estabelecimento com fotos.

### Outros
- `ConexaoDB` – abre a conexão com o PostgreSQL.
- `Main` – começa o programa abrindo a `TelaLogin`.
- `persistencia/TesteIntegracao` – teste automático com o banco.

---

## 3. Model, View, Controller e Repository com exemplo real

**Model** – só guarda os dados, com atributos `private` e getters/setters:

```java
public class Cliente extends Pessoa {

    // Construtor para recuperar clientes do banco
    public Cliente(int id, String nome, String email, String telefone) {
        super(id, nome, email, telefone);
    }
}
```

`super(...)` chama o construtor da classe mãe (`Pessoa`).

**View** – pega o que o usuário digitou e chama o Controller.
Ela **não** tem SQL:

```java
// TelaAgendamento.btnConfirmarActionPerformed
Agendamento agendamento = new Agendamento(cliente, estabelecimento, data, horario);

try (Connection conexao = ConexaoDB.getConexao()) {
    resultado = controller.cadastrarAgendamento(agendamento, conexao);
}
```

**Controller** – confere as regras:

```java
// Não deixa agendar no passado
if (dataHorarioNoFuturo(agendamento.getData(), agendamento.getHorario()) == false) {
    return false;
}
```

**Repository** – executa o SQL:

```java
String sql = "INSERT INTO agendamento "
        + "(id_cliente, id_estabelecimento, data, horario, status) "
        + "VALUES (?, ?, ?, ?, ?) "
        + "RETURNING id_agendamento";
```

---

## 4. Conexão com o PostgreSQL

A classe `ConexaoDB` tem um método `getConexao()`. Ele usa o driver do
PostgreSQL (dependência no `pom.xml`) e o `DriverManager` para abrir a conexão
com o banco `velariscare`.

O endereço, o usuário e a senha ficam no arquivo `VelarisCare/db.properties`,
que está no `.gitignore` e por isso **não vai para o GitHub**. Cada integrante
copia o `db.properties.exemplo`, renomeia para `db.properties` e coloca a sua senha.

```java
if (conexao == null || conexao.isClosed()) {
    Class.forName(driver);
    conexao = DriverManager.getConnection(url, user, password);
}
```

- Se a conexão ainda não existe ou foi fechada, abre uma nova.
- As telas usam `try (Connection conexao = ConexaoDB.getConexao()) { ... }`.
  Esse `try` com parênteses fecha a conexão sozinho no fim do bloco.
- **Cuidado que tomamos:** uma tela só abre a próxima tela **depois** que o
  bloco `try` terminou. Assim a próxima tela pode abrir a conexão dela sem
  a anterior fechar a conexão no meio do caminho. Exemplo no `TelaLogin`:

```java
// Só abre a próxima tela depois que a conexão já foi fechada.
if (clienteLogado != null) {
    Inicio tela = new Inicio();
    tela.setVisible(true);
    dispose();
}
```

---

## 5. PreparedStatement, ResultSet e SQLException

**PreparedStatement** é um comando SQL "com buracos" (`?`). Cada `?` é trocado
por um valor com `setInt`, `setString`, `setDate`...

```java
String sql = "SELECT 1 FROM agendamento "
        + "WHERE id_cliente = ? AND id_estabelecimento = ? "
        + "AND status IN ('PENDENTE', 'CONFIRMADO')";

stmt.setInt(1, idCliente);         // primeiro ?
stmt.setInt(2, idEstabelecimento); // segundo ?
```

Por que usar? Porque o valor **nunca vira parte do comando SQL**. Isso evita o
**SQL Injection** (quando alguém digita um pedaço de SQL num campo para enganar o banco).

**ResultSet** é o resultado de um `SELECT`. Ele funciona como um cursor:
`rs.next()` vai para a próxima linha e devolve `false` quando acabou.

```java
try (ResultSet rs = stmt.executeQuery()) {
    // Se encontrar algum agendamento ativo, retorna true
    if (rs.next()) {
        return true;
    }
}
```

Para várias linhas usamos `while (rs.next())` (ex.: `listarPorCliente`).

**SQLException** é o erro que o banco devolve. Ele tem um código (`getSQLState()`):

| Código | Significado | Onde usamos |
|---|---|---|
| `23505` | valor duplicado (UNIQUE) | e-mail, nome de estabelecimento, agendamento ativo, avaliação |
| `23503` | chave estrangeira inválida | agendar em estabelecimento que não existe |
| `23514` | CHECK violado | nota fora de 1 a 5 |

---

## 6. try, catch e finally

```java
try {
    // tenta fazer algo que pode dar erro
} catch (SQLException e) {
    // se der erro do banco, cai aqui
} finally {
    // roda SEMPRE, dando certo ou errado
}
```

Exemplo real no `SugestaoController` (cadastro com fotos):

```java
conexao.setAutoCommit(false);   // começa uma transação
try {
    int id = repository.cadastrarEstabelecimento(estabelecimento, conexao);
    repository.cadastrarFotografias(id, estabelecimento.getFotografias(), conexao);
    conexao.commit();           // deu tudo certo: salva
    ...
} catch (SQLException e) {
    conexao.rollback();         // deu erro: desfaz tudo
    throw e;
} finally {
    conexao.setAutoCommit(true); // volta ao normal
}
```

---

## 7. Cadastro de clientes

1. `TelaCadastroCliente` monta um `Cliente` com o que foi digitado.
2. `ClienteController.validarCliente` confere nome, e-mail (formato `algo@algo.algo`) e telefone.
3. `validarSenha` confere o tamanho (15 a 128) e se as duas senhas são iguais.
4. `gerarSenhaHash` transforma a senha em `salt:hash`.
5. `ClienteRepository.cadastrarCliente` faz o `INSERT`.
6. Se o e-mail já existe, o banco devolve `23505` e a tela mostra "Este e-mail já está cadastrado!".

O índice `uq_email_cliente` usa `LOWER(TRIM(email))`, então `Ana@X.com ` e `ana@x.com`
são considerados o mesmo e-mail.

---

## 8. Login

1. `TelaLogin` pega o e-mail e a senha (`char[]`).
2. `ClienteController.realizarLogin`:
   - busca o cliente pelo e-mail (`LOWER(TRIM(email)) = LOWER(TRIM(?))`);
   - pega o `senha_hash` salvo;
   - separa o salt e o hash;
   - calcula o hash da senha digitada **com o mesmo salt**;
   - compara os dois.
3. Se forem iguais, devolve o `Cliente`; se não, devolve `null`.
4. A tela chama `SessaoCliente.iniciarSessao(cliente)` e abre a tela de Início.

---

## 9. Hash da senha e salt

- **Hash** é uma "impressão digital" da senha. Da senha dá para chegar no hash,
  mas do hash **não** dá para voltar para a senha.
- Usamos **PBKDF2WithHmacSHA256** com **600000 repetições**. Ele é lento de
  propósito, para atrapalhar quem tenta adivinhar senhas.
- **Salt** são 16 bytes aleatórios gerados com `SecureRandom` para cada cliente.
  Ele faz duas pessoas com a mesma senha terem hashes diferentes.
- O banco guarda `salt:hash` em Base64. **Base64 não protege nada**, ele só
  transforma bytes em texto para caber numa coluna `VARCHAR`.

```java
byte[] salt = new byte[16];
SecureRandom random = new SecureRandom();
random.nextBytes(salt);

byte[] hash = calcularHash(senha, salt);
return saltTexto + ":" + hashTexto;
```

Por que não MD5 ou SHA-256 simples? Porque são rápidos demais: um computador
testa bilhões de senhas por segundo com eles.

---

## 10. SessaoCliente

```java
public class SessaoCliente {
    private static Cliente clienteLogado;

    public static void iniciarSessao(Cliente cliente) { clienteLogado = cliente; }
    public static Cliente getCliente() { return clienteLogado; }
    public static boolean estaLogado() { return clienteLogado != null; }
    public static void encerrarSessao() { clienteLogado = null; }
}
```

- `static` quer dizer que existe **um só** valor para o programa inteiro.
  Por isso todas as telas enxergam o mesmo cliente logado.
- Só funciona porque todas as telas rodam **no mesmo programa Java**.
- Regra importante: o ID do cliente para agendar, listar, cancelar ou avaliar
  vem **sempre da sessão**, nunca de um campo da tela. Assim ninguém troca o ID
  para mexer nos dados de outra pessoa.

### Tela Início e o botão Sair

A tela Início é a do Hilston. Só a aparência mudou: título centralizado, uma
mensagem "Bem-vindo, nome!" e os botões `BotaoArredondado` um embaixo do outro.
O nome vem da sessão:

```java
if (SessaoCliente.estaLogado()) {
    lblBoasVindas.setText("Bem-vindo, " + SessaoCliente.getCliente().getNome() + "!");
}
```

O botão **Sair** pergunta se o cliente quer sair, esquece o cliente logado e
fecha **todas** as janelas abertas, deixando só o login:

```java
SessaoCliente.encerrarSessao();

TelaLogin login = new TelaLogin();

for (java.awt.Window janela : java.awt.Window.getWindows()) {
    if (janela != login) {
        janela.dispose();
    }
}

login.setVisible(true);
```

O login é criado **antes** de fechar as outras janelas: se o programa ficasse
um instante sem nenhuma janela aberta, o Java poderia encerrar.

---

## 11. Cadastro de estabelecimentos e fotografias

1. `TelaCadastroEstabelecimento` monta o `Estabelecimento` e guarda até 4 fotos em `byte[][]`.
2. `SugestaoController` valida os campos e as fotos (máximo 5 MB cada).
3. Em **transação**: `INSERT` do estabelecimento (com `RETURNING id_estabelecimento`)
   e depois `INSERT` das fotos com esse ID.
4. Se a gravação das fotos falhar, o `rollback` desfaz o estabelecimento também.

As fotos ficam na tabela `fotografia_estabelecimento`, numa coluna `BYTEA[]`
(um array de 4 posições de bytes). Posição sem foto fica `NULL`.

```sql
VALUES (?, ARRAY[?::bytea, ?::bytea, ?::bytea, ?::bytea])
```

O `CHECK (cardinality(fotografias) = 4)` garante que o array sempre tem 4 posições.

### 11.1 Horário de funcionamento com 4 JComboBoxes

Antes o horário era digitado livremente. Agora o cliente escolhe em quatro combos
(`cmbDiaInicio`, `cmbDiaFim`, `cmbHoraInicio`, `cmbHoraFim`) dentro do painel
`pnlHorarioFuncionamento`. Os dias estão no Designer; as horas são criadas por um `for`:

```java
for (int hora = 0; hora < 24; hora++) {
    String horaTexto = String.format("%02d", hora); // 8 vira "08"
    cmbHoraInicio.addItem(horaTexto + ":00");
    cmbHoraInicio.addItem(horaTexto + ":30");
    ...
}
```

Na hora de cadastrar:

1. A tela confere se nenhum combo ficou em "Selecione".
2. `SugestaoController.horarioValido` compara os horários com `LocalTime`:
   a abertura precisa ser **antes** do fechamento (iguais ou invertidos não passam).
3. `montarHorarioFuncionamento` junta tudo em um texto só, usando `abreviarDia`
   (um `switch` que troca "Segunda" por "seg.", "Sexta" por "sex." etc.):

```java
if (diaInicio.equals(diaFim)) {
    dias = abreviarDia(diaInicio);            // "seg."
} else {
    dias = abreviarDia(diaInicio) + " à " + abreviarDia(diaFim); // "seg. à sex."
}
return dias + " " + horaInicio + " - " + horaFim;  // "seg. à sex. 08:00 - 18:00"
```

O texto vai para a mesma coluna `horario_funcionamento` de sempre. **O banco não
mudou.** A descrição só mostra o texto que veio do banco, então os estabelecimentos
antigos continuam aparecendo do jeito que foram cadastrados.

Depois de um cadastro com sucesso, os quatro combos voltam para "Selecione"
(`setSelectedIndex(0)`).

A janela do cadastro também ficou mais larga (cerca de 900 px): o número da
largura do `scrPrincipal` mudou de 700 para 880, no `.form` e no `initComponents`,
para a coluna da direita não ficar cortada.

---

## 12. Consulta por ID (tela de descrição)

`EstabelecimentoRepository.buscarPorId` usa um `LEFT JOIN` para trazer o
estabelecimento **mesmo que ele não tenha fotos**:

```sql
SELECT e.*, f.fotografias[1] AS foto_principal, ...
FROM estabelecimento e
LEFT JOIN fotografia_estabelecimento f
ON e.id_estabelecimento = f.id_estabelecimento
WHERE e.id_estabelecimento = ?
```

Na tela, os bytes viram imagem com `ImageIO.read(new ByteArrayInputStream(bytes))`.

---

## 13. Busca e filtros (tela do Hilston)

O botão **Ver Detalhes** pega a linha escolhida na tabela, encontra o
`Estabelecimento` dela na lista `servicosExibidos` e abre:

```java
TelaDescricaoPetshop tela = new TelaDescricaoPetshop(servico.getIdEstabelecimento());
```

A busca usa um SQL só, onde o filtro vazio é ignorado:

```sql
WHERE LOWER(nome) LIKE LOWER(?)
AND (? = '' OR LOWER(TRIM(bairro)) = LOWER(TRIM(?)))
AND (? = '' OR categoria = ?)
```

`LIKE '%texto%'` procura o texto em qualquer parte do nome.

---

## 14. Agendamento

1. Na descrição, o botão **Agendar Serviço**:
   - confere se tem estabelecimento e se o cliente está logado;
   - pergunta ao Controller se já existe agendamento ativo ali;
   - se não existe, abre a `TelaAgendamento` passando o `Estabelecimento`.
2. A `TelaAgendamento` mostra o nome do cliente (bloqueado), o estabelecimento e a foto.
3. A data tem máscara `##/##/####`. Para validar:

```java
DateTimeFormatter formato = DateTimeFormatter
        .ofPattern("dd/MM/uuuu")
        .withResolverStyle(ResolverStyle.STRICT);
```

   O `STRICT` faz `31/02/2027` dar erro em vez de "virar" 03/03/2027.
4. O horário precisa ser escolhido no combo (os horários são provisórios;
   o estabelecimento ainda confirma depois).
5. O Controller confere: logado, cliente da sessão, estabelecimento válido,
   data e hora no futuro, e se já existe ativo.
6. O agendamento é salvo como **PENDENTE** e a janela fecha.

### Status

| Status | Ativo? | Pode cancelar? | Pode avaliar? |
|---|---|---|---|
| PENDENTE | sim | sim | não |
| CONFIRMADO | sim | sim | não |
| CONCLUIDO | não | não | **sim** (uma vez) |
| CANCELADO | não | não | não |

O cliente **não** consegue confirmar nem concluir. Ainda não existe login para o
estabelecimento, então para testar esses status no banco de desenvolvimento use:

```sql
UPDATE agendamento SET status = 'CONCLUIDO' WHERE id_agendamento = 1;
```

---

## 15. Como o sistema impede agendamentos duplicados

São **duas camadas**:

1. **Controller** (para a mensagem ficar amigável):
   `existeAgendamentoAtivo` faz um `SELECT` antes do `INSERT`.
2. **Banco** (garantia de verdade): um índice único "condicional":

```sql
CREATE UNIQUE INDEX uq_agendamento_ativo
ON agendamento (id_cliente, id_estabelecimento)
WHERE status IN ('PENDENTE', 'CONFIRMADO');
```

Ele só vale para os ativos. Por isso, depois de CONCLUIDO ou CANCELADO,
o cliente pode agendar de novo no mesmo lugar. E em estabelecimentos
diferentes ele pode ter vários ativos.

---

## 16. Meus Agendamentos e cancelamento

- `listarPorCliente` usa `INNER JOIN` para trazer o nome do estabelecimento.
- O ID vem da sessão: o cliente só vê os próprios agendamentos.
- O cancelamento é um `UPDATE` que já confere o dono e o status:

```sql
UPDATE agendamento SET status = 'CANCELADO'
WHERE id_agendamento = ? AND id_cliente = ?
AND status IN ('PENDENTE', 'CONFIRMADO')
```

`executeUpdate()` devolve quantas linhas mudaram. Se for 0, não cancelou.
O histórico é preservado: nada é apagado, só o status muda.

---

## 17. Avaliação

Regras conferidas no `AvaliacaoController`, **consultando o banco**
(não confia só no objeto que a tela mandou):

1. Cliente logado.
2. Nota entre 1 e 5.
3. O agendamento existe e é do cliente logado.
4. O status é CONCLUIDO.
5. Ainda não foi avaliado.

A tabela `avaliacao` guarda só o `id_agendamento`. O cliente e o estabelecimento
são descobertos pelo agendamento (assim não repetimos dados).
O `UNIQUE` em `id_agendamento` impede duas avaliações do mesmo atendimento, e o
`CHECK (nota BETWEEN 1 AND 5)` impede notas erradas mesmo fora do sistema.

---

## 18. Como a média das estrelas é calculada

Não existe uma coluna "média" fixa. Ela é calculada na hora pelo banco:

```sql
SELECT COALESCE(AVG(av.nota), 0) AS media
FROM avaliacao av
INNER JOIN agendamento a ON av.id_agendamento = a.id_agendamento
WHERE a.id_estabelecimento = ?
```

- `AVG` faz a média, `COUNT(*)` conta as avaliações.
- `COALESCE(..., 0)` troca o `NULL` (sem avaliações) por 0.
- Na tela: `estrelasNota.setNota(media)` pinta as estrelas (aceita meia estrela).
- Sem avaliações, aparece **"Sem avaliações"** e o cartão de exemplo some.
- Com uma avaliação aparece "(1 avaliação)"; com mais, "(2 avaliações)" etc.

**Atualização automática:** quando a `TelaAvaliacao` fecha, a descrição busca as
avaliações de novo. Isso é feito com um `WindowAdapter` (um "ouvinte" que avisa
quando a janela fechou):

```java
tela.addWindowListener(new java.awt.event.WindowAdapter() {
    @Override
    public void windowClosed(java.awt.event.WindowEvent e) {
        atualizarAvaliacoes();
    }
});
```

---

## 19. Como as tabelas se relacionam

```
estabelecimento 1 ---- 0..1 fotografia_estabelecimento
cliente         1 ---- N    agendamento
estabelecimento 1 ---- N    agendamento
agendamento     1 ---- 0..1 avaliacao
```

- `PRIMARY KEY` identifica cada linha.
- `FOREIGN KEY` liga uma tabela na outra (ex.: `agendamento.id_cliente` aponta para `cliente`).
- Scripts na pasta `VelarisCare/sql`. Em banco novo, rode `velariscare.sql`
  (ou os arquivos na ordem: estabelecimento, cliente, agendamento, avaliação).

---

## 20. Caminho completo de um dado (da tela até o banco)

Exemplo: o cliente confirma um agendamento.

```
TelaAgendamento (View)
  pega data e horário, monta new Agendamento(...)
      |
      v
AgendamentoController
  logado? é o cliente da sessão? data no futuro? já existe ativo?
      |
      v
AgendamentoRepository
  INSERT INTO agendamento ... RETURNING id_agendamento
      |
      v
PostgreSQL
  confere FOREIGN KEY, CHECK do status e o índice uq_agendamento_ativo
      |
      v
volta o ID -> Controller -> Tela mostra "Agendamento realizado!"
```

Fluxo das telas:

```
Main -> TelaLogin -> (SessaoCliente) -> Inicio
                                         |-> BuscarServicos -> TelaDescricaoPetshop
                                         |                      |-> TelaAgendamento
                                         |                      |-> TelaAvaliacao
                                         |-> TelaMeusAgendamentos -> TelaAvaliacao
                                         |-> TelaCadastroEstabelecimento
```

---

## 21. Perguntas que o professor pode fazer

**Por que separar em Model, View, Controller e Repository?**
Cada parte tem um trabalho. Se mudar o banco, mexe no Repository; se mudar a tela, mexe na View.

**Por que não tem SQL nas telas?**
Para a tela só cuidar da interface. As regras ficam no Controller e o SQL no Repository.

**O que é herança no projeto?**
`Cliente extends Pessoa`: o cliente herda nome, e-mail e telefone.

**E associação?**
`Agendamento` tem um `Cliente` e um `Estabelecimento`; `Avaliacao` tem um `Agendamento`.

**O que é PreparedStatement e por que usar?**
É o SQL com `?`. Os valores são enviados separados, então evita SQL Injection.

**Para que serve o ResultSet?**
Para ler as linhas que o `SELECT` devolveu, uma por vez com `rs.next()`.

**Por que a senha não é salva direto?**
Se o banco vazar, ninguém descobre a senha. Guardamos só o hash com salt (PBKDF2).

**O que é salt?**
Bytes aleatórios misturados na senha antes do hash. Senhas iguais geram hashes diferentes.

**Como o sistema sabe quem está logado?**
Pela `SessaoCliente`, que guarda o `Cliente` num atributo `static`.

**Como impedem dois agendamentos ativos?**
O Controller consulta antes (mensagem amigável) e o índice único condicional do banco garante.

**Por que a data 31/02/2027 não é aceita?**
Por causa do `ResolverStyle.STRICT` no `DateTimeFormatter`.

**O que é uma transação?**
Um grupo de comandos que salva tudo junto ou desfaz tudo (`commit` / `rollback`).
Usamos no cadastro do estabelecimento com fotos.

**Como a média de estrelas é calculada?**
Com `AVG(nota)` no SQL, juntando avaliação e agendamento pelo `INNER JOIN`.

**Um cliente consegue cancelar o agendamento de outro?**
Não. O `UPDATE` tem `WHERE id_cliente = ?` com o ID da sessão.

**Por que o cliente não pode confirmar o próprio agendamento?**
Quem confirma é o estabelecimento. Ainda não existe login para ele, então isso fica para depois.

**O que acontece se der erro no banco?**
O `catch` pega a `SQLException` e a tela mostra uma mensagem com `JOptionPane`.

**Por que a senha do banco não está no código?**
Ela fica no `db.properties`, que está no `.gitignore`. Assim não vai para o GitHub.

**O que o botão Sair faz?**
Chama `SessaoCliente.encerrarSessao()`, fecha todas as janelas e abre o login.

**Como o horário de funcionamento é salvo?**
Os 4 combos viram um texto só, como `seg. à sex. 08:00 - 18:00`, salvo na coluna
`horario_funcionamento`. O banco não precisou mudar.

**Por que comparar o horário com LocalTime e não com texto?**
`LocalTime` entende horas de verdade, então `isBefore` diz certinho se a abertura é antes do fechamento.

---

## 22. Como os testes foram feitos

- `persistencia/TesteIntegracao.java` roda no PostgreSQL de desenvolvimento.
  Ele cria dados de mentira (nome começando com `TESTE_AUTO`), confere 88 regras
  (cadastros, login, sessão, agendamentos, avaliações e horário) e no final
  apaga **só** o que ele criou.
- Para rodar: botão direito no arquivo no NetBeans → **Run File**.
- Tudo que depende de clicar (abrir o Designer, navegar pelas telas) está no
  checklist manual do `docs/RELATORIO_IMPLEMENTACAO.txt`.
