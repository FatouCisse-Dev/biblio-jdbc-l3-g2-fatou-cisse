package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

import java.util.List;

public class LoanMenu {

    private final LoanService service = new LoanService();
    private final ConsoleInput in;

    public LoanMenu(ConsoleInput in) { this.in = in; }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== EMPRUNTS ===");
            System.out.println("1. Enregistrer un emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Emprunts en cours");
            System.out.println("4. Emprunts en retard");
            System.out.println("0. Retour");
            int choice = in.readInt("Votre choix : ");

            try {
                switch (choice) {
                    case 1 -> {
                        Loan l = service.borrowBook(in.readInt("Id de l'étudiant : "),
                                in.readInt("Id du livre : "));
                        System.out.println("Emprunt #" + l.getId() + " enregistré. Retour prévu le "
                                + l.getDueDate());
                    }
                    case 2 -> {
                        Loan l = service.returnBook(in.readInt("Id de l'emprunt : "));
                        System.out.println("Retour enregistré le " + l.getReturnDate()
                                + (l.getPenalty() > 0
                                ? ". Pénalité : " + l.getPenalty() + " FCFA"
                                : ". Aucune pénalité."));
                    }
                    case 3 -> printLoans(service.getCurrentLoans());
                    case 4 -> printLoans(service.getOverdueLoans());
                    case 0 -> back = true;
                    default -> System.out.println("Choix invalide.");
                }
            } catch (BusinessRuleException e) {
                System.out.println("Refusé : " + e.getMessage());
            } catch (DaoException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }

    private void printLoans(List<Loan> loans) {
        if (loans.isEmpty()) System.out.println("Aucun emprunt.");
        loans.forEach(l -> System.out.println("#" + l.getId() + " | "
                + l.getStudent().getLastName() + " " + l.getStudent().getFirstName()
                + " | " + l.getBook().getTitle()
                + " | prévu le " + l.getDueDate()
                + (l.getDaysLate() > 0 ? " | " + l.getDaysLate() + " jour(s) de retard" : "")));
    }
}