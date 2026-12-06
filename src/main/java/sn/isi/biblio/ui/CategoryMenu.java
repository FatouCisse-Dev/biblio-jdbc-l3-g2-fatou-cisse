package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.service.CategoryService;

public class CategoryMenu {

    private final CategoryService service = new CategoryService();
    private final ConsoleInput in;

    public CategoryMenu(ConsoleInput in) {
        this.in = in;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== CATÉGORIES ===");
            System.out.println("1. Lister (avec nombre de livres)");
            System.out.println("2. Ajouter");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("0. Retour");
            int choice = in.readInt("Votre choix : ");

            try {
                switch (choice) {
                    case 1 -> service.findAll().forEach(c ->
                            System.out.println(c.getId() + " - " + c.getLabel()
                                    + " (" + service.countBooks(c.getId()) + " livres)"));
                    case 2 -> {
                        service.add(in.readString("Libellé : "));
                        System.out.println("Catégorie ajoutée.");
                    }
                    case 3 -> {
                        int id = in.readInt("Id de la catégorie : ");
                        service.rename(id, in.readString("Nouveau libellé : "));
                        System.out.println("Catégorie modifiée.");
                    }
                    case 4 -> {
                        service.delete(in.readInt("Id de la catégorie : "));
                        System.out.println("Catégorie supprimée.");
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
}