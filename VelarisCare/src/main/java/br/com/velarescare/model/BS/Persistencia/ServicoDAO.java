/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Persistencia;

import Model.BanhoTosa;
import Model.Servicos;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

/**
 *
 * @author Isabel
 */
public class ServicoDAO {

    private final Path arquivo = Paths.get("dados", "servicos.csv");

    public ServicoDAO() {
        try {
            Files.createDirectories(arquivo.getParent());

            if (Files.notExists(arquivo)) {
                Files.writeString(arquivo, "id;nome;categoria;bairro;endereco;telefone;descricao\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            }
        } catch (IOException erro) {
            throw new RuntimeException("Erro ao criar arquivo de serviços.", erro);
        }

    }

    public void cadastrar(Servicos servico) {
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8, StandardOpenOption.APPEND)) {
            String linha = servico.getId() + ";" + servico.getNome() + ";" + servico.getCategoria() + ";" + servico.getBairro() + ";"
                    + servico.getEndereco() + ";" + servico.getTelefone() + ";" + servico.getDescricao();

            escritor.write(linha);
           
        } catch (IOException erro) {
            throw new RuntimeException("Erro ao cadastrar Serviço.", erro);
        }
    }

    public ArrayList<Servicos> listar() {

        ArrayList<Servicos> lista = new ArrayList<>();

        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            String linha = leitor.readLine();

            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }

                String[] dados = linha.split(";", -1);

                if (dados.length != 7) {
                    continue;
                }

                int id = Integer.parseInt(dados[0]);
                String nome = dados[1];
                String categoria = dados[2];
                String bairro = dados[3];
                String endereco = dados[4];
                String telefone = dados[5];
                String descricao = dados[6];

        Servicos servico = switch (categoria) {
            
            case "Banho e Tosa" ->  new BanhoTosa(id, nome, bairro, endereco, telefone, descricao);
            default -> new Servicos(id, nome, categoria, bairro, endereco, telefone, descricao);
        };

                lista.add(servico);
            }
        } catch (IOException | NumberFormatException erro) {
            throw new RuntimeException("Erro ao listar serviços.", erro);
        }

        return lista;
    }

    public ArrayList<Servicos> buscar(String nome, String bairro, String categoria) {
        ArrayList<Servicos> encontrados = new ArrayList<>();

        for (Servicos servico : listar()) {
            boolean nomeValido = nome == null || nome.isBlank() || servico.getNome().toLowerCase().contains(nome.toLowerCase());
            boolean bairroValido = bairro == null || bairro.equals("Todos os bairros") || servico.getBairro().equalsIgnoreCase(bairro);
            boolean categoriaValida = categoria == null || categoria.equals("Todas as categorias") || servico.getCategoria().equalsIgnoreCase(categoria);

            if (nomeValido && bairroValido && categoriaValida) {
                encontrados.add(servico);

            }
        }
        return encontrados;
    }

}
