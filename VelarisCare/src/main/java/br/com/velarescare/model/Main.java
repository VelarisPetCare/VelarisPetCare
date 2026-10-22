package br.com.velarescare.model;


import br.com.velarescare.model.Controller.ProfissionalController;
import br.com.velarescare.model.Model.Profissional;
import br.com.velarescare.model.Repository.ProfissionalRepository;
import br.com.velarescare.model.Servico.ProfissionalService;

public class Main {
    public static void main() {

        ProfissionalRepository profissionalRepository = new ProfissionalRepository();

        ProfissionalController profissionalController = new ProfissionalController(new ProfissionalService(profissionalRepository));

        Profissional profissional1 = new Profissional(
                1,
                "Hilston Bezerra",
                "Hilston022@gmail.com",
                "62-99137-2926",
                "Imperatriz-MA",
                "Banho e tosa",
                4.5,
                true
        );


    }
}
