package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.StudentService;

public class StudentMenu {

    private final StudentService service = new StudentService();
    private final ConsoleInput in;

    public StudentMenu(ConsoleInput in) { this.in = in; }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== ÉTUDIANTS ===");
            System.out.println("1. Lister");
            System.out.println("2. Ajouter");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("5. Rechercher par matricule");
            System.out.println("6. Rechercher par nom");
            System.out.println("7. Historique des emprunts");
            System.out.println("0. Retour");
            int choice = in.readInt("Votre choix : ");

            try {
                switch (choice) {
                    case 1 -> service.findAll().forEach(this::print);
                    case 2 -> {
                        service.add(in.readString("Matricule : "), in.readString("Nom : "),
                                in.readString("Prénom : "), in.readString("Email : "),
                                in.readOptional("Filière : "), in.readString("Niveau (L1..M2) : ").toUpperCase());
                        System.out.println("Étudiant ajouté.");
                    }
                    case 3 -> {
                        Student s = service.getById(in.readInt("Id de l'étudiant : "));
                        System.out.println("Étudiant actuel : " + s.getFirstName() + " " + s.getLastName());
                        System.out.println("(Entrée vide = ne pas modifier)");
                        String v;
                        if (!(v = in.readString("Matricule [" + s.getStudentNumber() + "] : ")).isEmpty()) s.setStudentNumber(v);
                        if (!(v = in.readString("Nom [" + s.getLastName() + "] : ")).isEmpty()) s.setLastName(v);
                        if (!(v = in.readString("Prénom [" + s.getFirstName() + "] : ")).isEmpty()) s.setFirstName(v);
                        if (!(v = in.readString("Email [" + s.getEmail() + "] : ")).isEmpty()) s.setEmail(v);
                        if (!(v = in.readString("Filière [" + s.getProgram() + "] : ")).isEmpty()) s.setProgram(v);
                        if (!(v = in.readString("Niveau [" + s.getLevel() + "] : ")).isEmpty()) s.setLevel(v.toUpperCase());
                        service.update(s);
                        System.out.println("Étudiant modifié.");
                    }
                    case 4 -> {
                        service.delete(in.readInt("Id de l'étudiant : "));
                        System.out.println("Étudiant supprimé.");
                    }
                    case 5 -> {
                        var s = service.findByNumber(in.readString("Matricule : "));
                        if (s.isPresent()) print(s.get()); else System.out.println("Aucun résultat.");
                    }
                    case 6 -> {
                        var list = service.search(in.readString("Nom (partiel) : "));
                        if (list.isEmpty()) System.out.println("Aucun résultat.");
                        list.forEach(this::print);
                    }
                    case 7 -> {
                        var loans = service.history(in.readInt("Id de l'étudiant : "));
                        if (loans.isEmpty()) System.out.println("Aucun emprunt.");
                        loans.forEach(l -> System.out.println(
                                "#" + l.getId() + " " + l.getBook().getTitle()
                                        + " | emprunté le " + l.getLoanDate()
                                        + " | prévu le " + l.getDueDate()
                                        + " | " + (l.getReturnDate() == null
                                        ? "EN COURS" : "rendu le " + l.getReturnDate())
                                        + (l.getPenalty() > 0 ? " | pénalité " + l.getPenalty() + " FCFA" : "")));
                    }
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

    private void print(Student s) {
        System.out.println(s.getId() + " - " + s.getStudentNumber() + " | " + s.getFirstName() + " "
                + s.getLastName() + " | " + s.getEmail() + " | " + s.getProgram() + " | " + s.getLevel());
    }
}