/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package br.com.velarescare.model.Model;

/**
 *
 * @author arthur
 */
public class Estabelecimento {
    
    //Private para proteger os atributos da classe contra alterações diretas feitas por outras classes.
    private int idEstabelecimento;
    private String nome;
    private String categoria;
    private String bairro;
    private String endereco;
    private String telefone;
    private String horarioFuncionamento;
    private String descricao;
    private String nomeSolicitante;
    private byte[][] fotografias = new byte[4][];

    
    public Estabelecimento() {}

    public Estabelecimento(String nome, String categoria, String bairro, String endereco, String telefone, String horarioFuncionamento, String descricao,
            String nomeSolicitante) {

        this.nome = nome;
        this.categoria = categoria;
        this.bairro = bairro;
        this.endereco = endereco;
        this.telefone = telefone;
        this.horarioFuncionamento = horarioFuncionamento;
        this.descricao = descricao;
        this.nomeSolicitante = nomeSolicitante;
    }
    
    
    //Getters e Setters
    public byte[][] getFotografias() {
        return fotografias;
    }

    public void setFotografias(byte[][] fotografias) {
        this.fotografias = fotografias;
    }
    
    public int getIdEstabelecimento() {
        return idEstabelecimento;
    }

    public void setIdEstabelecimento(int idEstabelecimento) {
        this.idEstabelecimento = idEstabelecimento;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    public void setHorarioFuncionamento(String horarioFuncionamento) {
        this.horarioFuncionamento = horarioFuncionamento;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getNomeSolicitante() {
        return nomeSolicitante;
    }

    public void setNomeSolicitante(String nomeSolicitante) {
        this.nomeSolicitante = nomeSolicitante;
    }
    
        
}