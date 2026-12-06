package sn.isi.biblio;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.service.LoanService;

public class Main {

    public static void main(String[] args) {
        LoanService service = new LoanService();

        System.out.println("--- 1. Emprunt normal (étudiant 1, livre 2) ---");
        Loan loan = service.borrowBook(1, 2);
        System.out.println(loan);

        System.out.println("--- 2. Étudiant 12 en retard : doit être refusé ---");
        try {
            service.borrowBook(12, 5);
        } catch (BusinessRuleException e) {
            System.out.println("Refusé : " + e.getMessage());
        }

        System.out.println("--- 3. Emprunts en retard ---");
        service.getOverdueLoans().forEach(l ->
                System.out.println(l.getStudent().getLastName() + " - " + l.getBook().getTitle()
                        + " : " + l.getDaysLate() + " jours de retard"));

        System.out.println("--- 4. Retour de l'emprunt " + loan.getId() + " ---");
        Loan returned = service.returnBook(loan.getId());
        System.out.println("Rendu le " + returned.getReturnDate() + ", pénalité " + returned.getPenalty());
    }
}