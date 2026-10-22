package br.com.velarescare.model.Model;

public class Hospedagem extends Servico{
    private double valorDiaria;
    private int quantidade;

    public Hospedagem(double valorDiaria, int quantidade){
        super("Hospedagem");
        this.valorDiaria = valorDiaria;
        this.quantidade = quantidade;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setValorDiaria(double valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public double calcularValor(){
        return (valorDiaria * quantidade);
    }
}
