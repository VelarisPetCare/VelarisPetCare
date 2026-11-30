package br.com.velarescare.model.Controller;

import br.com.velarescare.model.Model.Cliente;
import br.com.velarescare.model.Repository.ClienteRepository;

import java.sql.Connection;
import java.sql.SQLException;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Controller dos clientes: cadastro e login.
 *
 * A senha nunca é salva como texto. Ela vira um "hash" com o algoritmo
 * PBKDF2, que é feito para senhas: ele é lento de propósito, o que
 * atrapalha quem tenta adivinhar a senha testando milhões de combinações.
 */
public class ClienteController {

    private ClienteRepository repository
            = new ClienteRepository();

    // Confere nome, e-mail e telefone antes de cadastrar
    public boolean validarCliente(Cliente cliente) {

        if (cliente == null) {
            return false;
        }

        if (cliente.getNome() == null
                || cliente.getNome().trim().isEmpty()
                || cliente.getNome().trim().length() > 100) {
            return false;
        }

        if (cliente.getEmail() == null
                || cliente.getEmail().trim().isEmpty()
                || cliente.getEmail().trim().length() > 150) {
            return false;
        }

        // Expressão regular simples: algo@algo.algo, sem espaços
        if (cliente.getEmail().trim()
                .matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") == false) {
            return false;
        }

        if (cliente.getTelefone() == null
                || cliente.getTelefone().trim().isEmpty()
                || cliente.getTelefone().trim().length() > 20) {
            return false;
        }

        return true;
    }

    // Confere o tamanho da senha e se as duas senhas digitadas são iguais.
    // A senha vem como char[] (e não String) para poder ser apagada depois.
    public boolean validarSenha(char[] senha,
            char[] confirmarSenha) {

        if (senha == null || confirmarSenha == null) {
            return false;
        }

        if (senha.length < 15 || senha.length > 128) {
            return false;
        }

        if (Arrays.equals(senha, confirmarSenha) == false) {
            return false;
        }

        return true;
    }

    // Transforma a senha em um hash usando PBKDF2 com SHA-256.
    // Mesma senha + mesmo salt = sempre o mesmo hash.
    private byte[] calcularHash(char[] senha,
            byte[] salt) throws GeneralSecurityException {

        // 600000 = quantas vezes o cálculo é repetido (deixa lento de propósito)
        // 256 = tamanho do hash em bits
        PBEKeySpec especificacao
                = new PBEKeySpec(senha, salt, 600000, 256);

        try {

            SecretKeyFactory fabrica
                    = SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return fabrica.generateSecret(especificacao)
                    .getEncoded();

        } finally {

            // Apaga a cópia da senha que ficou dentro da especificação
            especificacao.clearPassword();
        }
    }

    // Gera o texto "salt:hash" que vai para a coluna senha_hash
    private String gerarSenhaHash(char[] senha)
            throws GeneralSecurityException {

        // Criar um salt aleatório de 16 bytes.
        // O salt faz duas pessoas com a mesma senha terem hashes diferentes.
        byte[] salt = new byte[16];

        SecureRandom random = new SecureRandom();

        random.nextBytes(salt);

        // Calcular o hash da senha
        byte[] hash = calcularHash(senha, salt);

        // Converter os bytes em Strings.
        // Base64 aqui é só para guardar os bytes como texto, não é proteção.
        String saltTexto
                = Base64.getEncoder().encodeToString(salt);

        String hashTexto
                = Base64.getEncoder().encodeToString(hash);

        // Juntar o salt e o hash
        return saltTexto + ":" + hashTexto;
    }

    // Cadastra o cliente. Retorna o ID criado ou 0 se os dados forem inválidos.
    public int cadastrarCliente(Cliente cliente,
            char[] senha, char[] confirmarSenha,
            Connection conexao)
            throws SQLException, GeneralSecurityException {

        // Validar os dados pessoais
        if (validarCliente(cliente) == false) {
            return 0;
        }

        // Validar as senhas
        if (validarSenha(senha, confirmarSenha) == false) {
            return 0;
        }

        // Proteger a senha
        String senhaHash = gerarSenhaHash(senha);

        // Cadastrar o cliente no banco
        return repository.cadastrarCliente(
                cliente, senhaHash, conexao);
    }

    // Faz o login. Retorna o cliente se a senha estiver certa, ou null.
    public Cliente realizarLogin(String email,
            char[] senha, Connection conexao)
            throws SQLException, GeneralSecurityException {

        // Validar os campos
        if (email == null || email.trim().isEmpty()
                || senha == null || senha.length == 0
                || senha.length > 128) {

            return null;
        }

        // Buscar o cliente pelo e-mail
        Cliente cliente
                = repository.buscarPorEmail(email, conexao);

        if (cliente == null) {
            return null;
        }

        // Recuperar o hash armazenado
        String senhaHash
                = repository.buscarSenhaHashPorId(
                        cliente.getId(), conexao);

        if (senhaHash == null) {
            return null;
        }

        // Separar o salt e o hash
        String[] partes = senhaHash.split(":");

        if (partes.length != 2) {
            return null;
        }

        // Converter as Strings novamente em bytes
        byte[] salt
                = Base64.getDecoder().decode(partes[0]);

        byte[] hashSalvo
                = Base64.getDecoder().decode(partes[1]);

        // Calcular o hash da senha digitada
        byte[] hashDigitado = calcularHash(senha, salt);

        // Comparar os hashes. Se forem iguais, a senha está certa.
        // MessageDigest.isEqual compara sem "entregar" pelo tempo onde difere.
        if (MessageDigest.isEqual(hashSalvo, hashDigitado)) {
            return cliente;
        }

        return null;
    }
}
