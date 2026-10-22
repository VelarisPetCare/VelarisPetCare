package br.com.velarescare.model.Model;

public class Profissional extends Pessoa{
    private String cidade;
    private String categoria;
    private double avaliacao;
    private boolean verificado;

    public Profissional(int id, String nome, String email, String telefone, String cidade, String categoria, double avaliacao, boolean verificado){
            super(id,nome, email, telefone);
            this.cidade = cidade;
            this.categoria = categoria;
            this.avaliacao = avaliacao;
            this.verificado = verificado;
    }

    public String getCidade() {
        return cidade;
    }

    public String getCategoria() {
        return categoria;
    }

    public double getAvaliacao() {
        return avaliacao;
    }

    public boolean isVerificado() {
        return verificado;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setAvaliacao(double avaliacao) {
        this.avaliacao = avaliacao;
    }

    public void setVerificado(boolean verificado) {
        this.verificado = verificado;
    }

    @Override
    public String toString(){
        return "Profissional {Id:  " + getId() + "Nome: " + getNome() + "Email: " + getEmail()
                + "Cidade: " + getCidade() + "Categoria: " + getCategoria() + "Avaliação: " + getAvaliacao()
                + "Verificado: " + verificado + "}";

    }
}
