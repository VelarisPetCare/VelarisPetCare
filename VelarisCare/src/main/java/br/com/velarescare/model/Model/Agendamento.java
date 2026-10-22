package br.com.velarescare.model.Model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Agendamento {
    private int id;
    private Cliente cliente;
    private Profissional profissional;
    private Servico servico;
    private LocalDate data;
    private LocalTime horario;
    private String status;

    public Agendamento(int id, Cliente cliente, Profissional profissional, Servico servico, LocalDate data, LocalTime horario, String status){
        this.id = id;
        this.cliente = cliente;
        this.profissional = profissional;
        this.servico = servico;
        this.data = data;
        this.horario = horario;
        this.status = "PENDENTE";
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public Servico getServico() {
        return servico;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString(){
        return "Agendamento{id: " + id + ", Cliente: " + cliente.getNome() + ", profissional: " + profissional.getNome() + ", servico?: "
                + servico.getNome() + ", data: " + data + ", horario: " + horario + ", status: " + status + ", " + servico.calcularValor() + "}";
    }
}
