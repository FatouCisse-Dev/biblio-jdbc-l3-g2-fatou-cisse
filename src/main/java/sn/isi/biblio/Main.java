package sn.isi.biblio;

import sn.isi.biblio.service.StatsService;

public class Main {

    public static void main(String[] args) {
        StatsService stats = new StatsService();

        System.out.println("--- Top 5 livres ---");
        stats.topBooks().forEach(r -> System.out.println(r.label() + " : " + r.value()));

        System.out.println("--- Emprunts par catégorie ---");
        stats.loansPerCategory().forEach(r -> System.out.println(r.label() + " : " + r.value()));

        System.out.println("--- Top 5 étudiants ---");
        stats.topStudents().forEach(r -> System.out.println(r.label() + " : " + r.value()));

        System.out.printf("--- Taux d'occupation : %.1f %% ---%n", stats.occupancyRate());
    }
}