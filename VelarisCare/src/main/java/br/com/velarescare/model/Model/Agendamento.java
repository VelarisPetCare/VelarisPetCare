package br.com.velarescare.model.Model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Agendamento {

    private int id;
    private Cliente cliente;
    private Estabelecimento estabelecimento;
    private LocalDate data;
    private LocalTime horario;
    private String status;

    // Construtor para recuperar agendamentos do banco
    public Agendamento(int id, Cliente cliente,
            Estabelecimento estabelecimento,
            LocalDate data, LocalTime horario, String status) {

        this.id = id;
        this.cliente = cliente;
        this.estabelecimento = estabelecimento;
        this.data = data;
        this.horario = horario;
        this.status = status;
    }

    // Construtor para novos agendamentos
    public Agendamento(Cliente cliente,
            Estabelecimento estabelecimento,
            LocalDate data, LocalTime horario) {

        this(0, cliente, estabelecimento, data,
                horario, "PENDENTE");
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Estabelecimento getEstabelecimento() {
        return estabelecimento;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}