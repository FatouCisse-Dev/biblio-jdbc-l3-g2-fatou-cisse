package sn.isi.biblio;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;

public class Main {

    public static void main(String[] args) {
        AuthorDao authorDao = new AuthorDaoImpl();
        StudentDao studentDao = new StudentDaoImpl();
        BookDao bookDao = new BookDaoImpl();

        System.out.println("--- Auteurs contenant 'sem' ---");
        authorDao.findByName("sem").forEach(System.out::println);

        System.out.println("--- Livres de Sembène (auteur 2) ---");
        bookDao.findByAuthor(2).forEach(b -> System.out.println(b.getTitle()));

        System.out.println("--- Étudiant ETU001 ---");
        studentDao.findByStudentNumber("ETU001").ifPresent(System.out::println);

        System.out.println("--- Étudiants contenant 'diop' ---");
        studentDao.findByName("diop").forEach(System.out::println);
    }
}