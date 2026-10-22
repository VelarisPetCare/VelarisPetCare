package br.com.velarescare.model.Model;

public class Cliente extends Pessoa {

    public Cliente(int id, String nome, String email, String telefone) {
        super(id, nome, email, telefone);
    }

    @Override
    public String toString() {
        return "Cliente {Id: " + getId() + "Nome: " + getNome() + "Email: " + getEmail() + "Telefone: " + getTelefone() + "}";
    }
}