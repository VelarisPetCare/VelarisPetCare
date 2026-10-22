package br.com.velarescare.model.Model;

public abstract class Servico {
    private String nome;

    public Servico(String nome){
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
    public abstract double calcularValor();
}
