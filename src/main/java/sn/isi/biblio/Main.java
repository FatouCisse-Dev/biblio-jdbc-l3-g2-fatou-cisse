package sn.isi.biblio;

import sn.isi.biblio.ui.AuthorMenu;
import sn.isi.biblio.ui.BookMenu;
import sn.isi.biblio.ui.CategoryMenu;
import sn.isi.biblio.ui.ConsoleInput;
import sn.isi.biblio.ui.LoanMenu;
import sn.isi.biblio.ui.StatsMenu;
import sn.isi.biblio.ui.StudentMenu;

public class Main {

    public static void main(String[] args) {
        ConsoleInput in = new ConsoleInput();
        CategoryMenu categoryMenu = new CategoryMenu(in);
        AuthorMenu authorMenu = new AuthorMenu(in);
        BookMenu bookMenu = new BookMenu(in);
        StudentMenu studentMenu = new StudentMenu(in);
        LoanMenu loanMenu = new LoanMenu(in);
        StatsMenu statsMenu = new StatsMenu();

        boolean quit = false;
        while (!quit) {
            System.out.println("\n===== BIBLIO L3 =====");
            System.out.println("1. Catégories");
            System.out.println("2. Auteurs");
            System.out.println("3. Livres");
            System.out.println("4. Étudiants");
            System.out.println("5. Emprunts");
            System.out.println("6. Statistiques");
            System.out.println("0. Quitter");
            int choice = in.readInt("Votre choix : ");

            switch (choice) {
                case 1 -> categoryMenu.show();
                case 2 -> authorMenu.show();
                case 3 -> bookMenu.show();
                case 4 -> studentMenu.show();
                case 5 -> loanMenu.show();
                case 6 -> statsMenu.show();
                case 0 -> quit = true;
                default -> System.out.println("Choix invalide.");
            }
        }
        System.out.println("Au revoir.");
    }
}