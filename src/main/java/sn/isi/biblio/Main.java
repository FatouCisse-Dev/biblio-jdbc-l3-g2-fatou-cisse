package sn.isi.biblio;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.model.Category;

public class Main {

    public static void main(String[] args) {
        CategoryDao dao = new CategoryDaoImpl();

        Category c = dao.save(new Category("Test"));
        System.out.println("Ajoutée : " + c);

        c.setLabel("Test modifié");
        System.out.println("Modifiée : " + dao.update(c));

        dao.findAll().forEach(cat ->
                System.out.println(cat + " -> " + dao.countBooks(cat.getId()) + " livres"));

        System.out.println("Supprimée : " + dao.deleteById(c.getId()));
    }
}