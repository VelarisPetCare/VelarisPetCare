package br.com.velarescare.model.Model;

public class BanhoTosa extends Servico {
    private double valor;

    public BanhoTosa(double valor){
        super("Banho e Tosa");
        this.valor = valor;

    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    @Override
    public double calcularValor(){
        return valor;
    }
}
