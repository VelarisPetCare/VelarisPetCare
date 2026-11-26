/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author Isabel
 */
public class Servicos {

    private int id;
    private String nome;
    private String categoria;
    private String bairro;
    private String endereco;
    private String telefone;
    private String descricao;

    public Servicos(int id, String nome, String categoria, String bairro, String endereco, String telefone, String descricao) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        this.bairro = bairro;
        this.endereco = endereco;
        this.telefone = telefone;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getBairro() {
        return bairro;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return nome + " - " + categoria + " - " + bairro;
    }

    public String exibirDetalhes() {
        return "Nome: " + nome + "\nCategoria: " + categoria + "\nBairro: " + bairro + "\nEndereco: " + endereco + "\nTelefone: " + telefone + "\nDescricao: " + descricao;
    }
}
