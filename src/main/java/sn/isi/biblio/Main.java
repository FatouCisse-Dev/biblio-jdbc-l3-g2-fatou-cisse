package sn.isi.biblio;

import sn.isi.biblio.ui.CategoryMenu;
import sn.isi.biblio.ui.ConsoleInput;

public class Main {

    public static void main(String[] args) {
        ConsoleInput in = new ConsoleInput();
        CategoryMenu categoryMenu = new CategoryMenu(in);

        boolean quit = false;
        while (!quit) {
            System.out.println("\n===== BIBLIO L3 =====");
            System.out.println("1. Catégories");
            System.out.println("0. Quitter");
            int choice = in.readInt("Votre choix : ");

            switch (choice) {
                case 1 -> categoryMenu.show();
                case 0 -> quit = true;
                default -> System.out.println("Choix invalide.");
            }
        }
        System.out.println("Au revoir.");
    }
}