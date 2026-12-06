package sn.isi.biblio;

import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;

public class Main {

    public static void main(String[] args) {
        BookDao dao = new BookDaoImpl();

        System.out.println("--- Recherche 'systèmes' ---");
        dao.findByTitle("systèmes").forEach(System.out::println);

        System.out.println("--- Page 1 (10 livres) ---");
        dao.findPage(1, 10).forEach(b -> System.out.println(b.getTitle()));

        System.out.println("--- Livre 1 ---");
        dao.findById(1).ifPresent(System.out::println);

        System.out.println("Livre 1 a un emprunt en cours ? " + dao.hasActiveLoans(1));
    }
}