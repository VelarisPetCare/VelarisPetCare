package br.com.velarescare.model.Model;

public class Avaliacao {
    private int id;
    private Cliente cliente;
    private Profissional profissional;
    private int nota;
    private String comentario;

    public Avaliacao(int id, Cliente cliente, Profissional profissional, int nota, String comentario){
        this.id = id;
        this.cliente = cliente;
        this.profissional = profissional;
        this.nota = nota;
        this.comentario = comentario;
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

    public int getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }

    @Override
    public String toString(){
        return "Avaliação{id: " + id + ", Cliente: " + cliente.getNome() + ", Profissional: " + profissional.getNome() + ", Nota: "
                + nota + ", Comentario: " + comentario + "}";
    }
}
