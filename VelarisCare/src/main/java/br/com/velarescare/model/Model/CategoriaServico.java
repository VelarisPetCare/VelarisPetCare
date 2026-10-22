package br.com.velarescare.model.Model;

public class CategoriaServico {
    private int id;
    private String nome;
    private String descricao;

    public CategoriaServico(int id, String nome, String descricao){
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString(){
        return "CategoriaServiço {Id: " + id + "Nome: " + nome + "Descrição: " + descricao + "}";
    }
}
