package br.com.velarescare.model.Model;

public class Cliente extends Pessoa {

    // Construtor para recuperar clientes do banco
    public Cliente(int id, String nome, String email,
            String telefone) {

        super(id, nome, email, telefone);
    }

    // Construtor para cadastrar novos clientes
    public Cliente(String nome, String email,
            String telefone) {

        super(0, nome, email, telefone);
    }
}