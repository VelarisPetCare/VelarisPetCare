package br.com.velarescare.model.Model;

public class ClinicaVeterinaria extends Servico{

    private double valor;

    public ClinicaVeterinaria(double valor){
        super("Clinica Veterinaria");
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
