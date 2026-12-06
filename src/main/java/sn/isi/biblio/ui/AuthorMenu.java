package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.service.AuthorService;

public class AuthorMenu {

    private final AuthorService service = new AuthorService();
    private final ConsoleInput in;

    public AuthorMenu(ConsoleInput in) { this.in = in; }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== AUTEURS ===");
            System.out.println("1. Lister");
            System.out.println("2. Ajouter");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("5. Rechercher par nom");
            System.out.println("6. Livres d'un auteur");
            System.out.println("0. Retour");
            int choice = in.readInt("Votre choix : ");

            try {
                switch (choice) {
                    case 1 -> service.findAll().forEach(a -> System.out.println(
                            a.getId() + " - " + a.getLastName() + " " + nullToEmpty(a.getFirstName())
                                    + " (" + nullToEmpty(a.getNationality()) + ")"));
                    case 2 -> {
                        service.add(in.readString("Nom : "), in.readOptional("Prénom : "),
                                in.readOptional("Nationalité : "));
                        System.out.println("Auteur ajouté.");
                    }
                    case 3 -> {
                        int id = in.readInt("Id de l'auteur : ");
                        System.out.println("(Entrée vide = ne pas modifier)");
                        service.update(id, in.readString("Nouveau nom : "),
                                in.readOptional("Nouveau prénom : "),
                                in.readOptional("Nouvelle nationalité : "));
                        System.out.println("Auteur modifié.");
                    }
                    case 4 -> {
                        service.delete(in.readInt("Id de l'auteur : "));
                        System.out.println("Auteur supprimé.");
                    }
                    case 5 -> {
                        var list = service.search(in.readString("Nom (partiel) : "));
                        if (list.isEmpty()) System.out.println("Aucun résultat.");
                        list.forEach(a -> System.out.println(
                                a.getId() + " - " + a.getLastName() + " " + nullToEmpty(a.getFirstName())));
                    }
                    case 6 -> {
                        var books = service.booksOf(in.readInt("Id de l'auteur : "));
                        if (books.isEmpty()) System.out.println("Aucun livre.");
                        books.forEach(b -> System.out.println(
                                b.getId() + " - " + b.getTitle() + " (" + b.getPublicationYear() + ")"));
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

    private String nullToEmpty(String s) { return s == null ? "" : s; }
}