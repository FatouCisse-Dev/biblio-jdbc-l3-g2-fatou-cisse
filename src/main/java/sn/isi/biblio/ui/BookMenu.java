package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.service.BookService;

import java.util.List;

public class BookMenu {

    private final BookService service = new BookService();
    private final ConsoleInput in;

    public BookMenu(ConsoleInput in) { this.in = in; }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== LIVRES ===");
            System.out.println("1. Lister (pagination)");
            System.out.println("2. Ajouter");
            System.out.println("3. Modifier le titre");
            System.out.println("4. Modifier le nombre d'exemplaires");
            System.out.println("5. Supprimer");
            System.out.println("6. Rechercher par titre");
            System.out.println("7. Rechercher par ISBN");
            System.out.println("8. Rechercher par auteur (id)");
            System.out.println("9. Rechercher par catégorie (id)");
            System.out.println("10. Détail d'un livre");
            System.out.println("0. Retour");
            int choice = in.readInt("Votre choix : ");

            try {
                switch (choice) {
                    case 1 -> paginate();
                    case 2 -> {
                        service.add(in.readString("ISBN : "), in.readString("Titre : "),
                                in.readInt("Année : "), in.readOptional("Éditeur : "),
                                in.readInt("Nombre de pages : "), in.readInt("Exemplaires : "),
                                in.readInt("Id catégorie : "), in.readInt("Id auteur : "));
                        System.out.println("Livre ajouté.");
                    }
                    case 3 -> {
                        service.updateTitle(in.readInt("Id du livre : "), in.readString("Nouveau titre : "));
                        System.out.println("Titre modifié.");
                    }
                    case 4 -> {
                        service.updateTotalCopies(in.readInt("Id du livre : "),
                                in.readInt("Nouveau total d'exemplaires : "));
                        System.out.println("Exemplaires modifiés.");
                    }
                    case 5 -> {
                        service.delete(in.readInt("Id du livre : "));
                        System.out.println("Livre supprimé.");
                    }
                    case 6 -> printList(service.searchByTitle(in.readString("Titre (partiel) : ")));
                    case 7 -> printDetail(service.searchByIsbn(in.readString("ISBN : ")));
                    case 8 -> printList(service.searchByAuthor(in.readInt("Id auteur : ")));
                    case 9 -> printList(service.searchByCategory(in.readInt("Id catégorie : ")));
                    case 10 -> printDetail(service.getById(in.readInt("Id du livre : ")));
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

    private void paginate() {
        int page = 1;
        while (true) {
            List<Book> books = service.page(page);
            if (books.isEmpty() && page > 1) {
                System.out.println("Plus de résultats.");
                page--;
            } else {
                System.out.println("--- Page " + page + " ---");
                books.forEach(b -> System.out.println(b.getId() + " - " + b.getTitle()
                        + " (" + b.getAvailableCopies() + "/" + b.getTotalCopies() + ")"));
            }
            String cmd = in.readString("[S]uivant, [P]récédent, [Q]uitter : ").toUpperCase();
            if (cmd.equals("S")) page++;
            else if (cmd.equals("P") && page > 1) page--;
            else if (cmd.equals("Q")) return;
        }
    }

    private void printList(List<Book> books) {
        if (books.isEmpty()) System.out.println("Aucun résultat.");
        books.forEach(b -> System.out.println(b.getId() + " - " + b.getTitle()
                + " | " + b.getAuthor().getLastName()
                + " | " + b.getCategory().getLabel()
                + " | " + b.getAvailableCopies() + "/" + b.getTotalCopies()));
    }

    private void printDetail(Book b) {
        System.out.println("ID         : " + b.getId());
        System.out.println("ISBN       : " + b.getIsbn());
        System.out.println("Titre      : " + b.getTitle());
        System.out.println("Année      : " + b.getPublicationYear());
        System.out.println("Éditeur    : " + b.getPublisher());
        System.out.println("Pages      : " + b.getPageCount());
        System.out.println("Auteur     : " + b.getAuthor().getFirstName() + " " + b.getAuthor().getLastName());
        System.out.println("Catégorie  : " + b.getCategory().getLabel());
        System.out.println("Disponibles: " + b.getAvailableCopies() + " / " + b.getTotalCopies());
    }
}