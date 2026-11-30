package br.com.velarescare.model.Model;

import java.time.LocalDate;

public class Avaliacao {

    private int id;
    private Agendamento agendamento;
    private int nota;
    private String comentario;
    private LocalDate dataAvaliacao;

    // Construtor para recuperar avaliações do banco
    public Avaliacao(int id, Agendamento agendamento,
            int nota, String comentario,
            LocalDate dataAvaliacao) {

        this.id = id;
        this.agendamento = agendamento;
        this.nota = nota;
        this.comentario = comentario;
        this.dataAvaliacao = dataAvaliacao;
    }

    // Construtor para novas avaliações
    public Avaliacao(Agendamento agendamento,
            int nota, String comentario) {

        this(0, agendamento, nota,
                comentario, LocalDate.now());
    }

    public int getId() {
        return id;
    }

    public Agendamento getAgendamento() {
        return agendamento;
    }

    public int getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }

    public LocalDate getDataAvaliacao() {
        return dataAvaliacao;
    }
}