package sn.isi.biblio.ui;

import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.service.StatsService;

public class StatsMenu {

    private final StatsService service = new StatsService();

    public void show() {
        try {
            System.out.println("\n--- Top 5 des livres les plus empruntés ---");
            service.topBooks().forEach(r -> System.out.println(r.label() + " : " + r.value()));

            System.out.println("\n--- Emprunts par catégorie ---");
            service.loansPerCategory().forEach(r -> System.out.println(r.label() + " : " + r.value()));

            System.out.println("\n--- Top 5 des étudiants les plus actifs ---");
            service.topStudents().forEach(r -> System.out.println(r.label() + " : " + r.value()));

            System.out.printf("%n--- Taux d'occupation du fonds : %.1f %% ---%n", service.occupancyRate());
        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}