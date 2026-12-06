package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.util.List;

public class BookService {

    public static final int PAGE_SIZE = 10;

    private final BookDao bookDao = new BookDaoImpl();
    private final AuthorDao authorDao = new AuthorDaoImpl();
    private final CategoryDao categoryDao = new CategoryDaoImpl();

    public Book add(String isbn, String title, int year, String publisher,
                    int pages, int totalCopies, int categoryId, int authorId) {
        if (isbn == null || isbn.isBlank() || title == null || title.isBlank()) {
            throw new BusinessRuleException("ISBN et titre sont obligatoires");
        }
        if (totalCopies < 0 || pages <= 0) {
            throw new BusinessRuleException("Nombre de pages et d'exemplaires invalides");
        }
        if (bookDao.findByIsbn(isbn.trim()).isPresent()) {
            throw new BusinessRuleException("Cet ISBN existe déjà");
        }
        Category category = categoryDao.findById(categoryId)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable"));
        Author author = authorDao.findById(authorId)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable"));

        Book book = new Book(isbn.trim(), title.trim(), year, publisher, pages,
                totalCopies, category, author);
        try {
            return bookDao.save(book);
        } catch (DaoException e) {
            throw new BusinessRuleException("Impossible d'ajouter le livre : " + e.getMessage());
        }
    }

    public void updateTitle(int id, String newTitle) {
        if (newTitle == null || newTitle.isBlank()) {
            throw new BusinessRuleException("Le titre ne peut pas être vide");
        }
        Book b = getById(id);
        b.setTitle(newTitle.trim());
        bookDao.update(b);
    }

    public void updateTotalCopies(int id, int newTotal) {
        Book b = getById(id);
        int borrowed = b.getTotalCopies() - b.getAvailableCopies();
        if (newTotal < borrowed) {
            throw new BusinessRuleException("Impossible : " + borrowed + " exemplaires sont actuellement empruntés");
        }
        b.setTotalCopies(newTotal);
        b.setAvailableCopies(newTotal - borrowed);
        bookDao.update(b);
    }

    public void delete(int id) {
        if (bookDao.hasActiveLoans(id)) {
            throw new BusinessRuleException("Suppression refusée : un emprunt est en cours");
        }
        try {
            if (!bookDao.deleteById(id)) {
                throw new BusinessRuleException("Livre introuvable");
            }
        } catch (DaoException e) {
            throw new BusinessRuleException(
                    "Suppression impossible : ce livre a un historique d'emprunts");
        }
    }

    public Book getById(int id) {
        return bookDao.findById(id).orElseThrow(() -> new BusinessRuleException("Livre introuvable"));
    }

    public List<Book> searchByTitle(String keyword) { return bookDao.findByTitle(keyword); }
    public List<Book> searchByAuthor(int authorId)  { return bookDao.findByAuthor(authorId); }
    public List<Book> searchByCategory(int catId)   { return bookDao.findByCategory(catId); }
    public List<Book> page(int page)                { return bookDao.findPage(page, PAGE_SIZE); }

    public Book searchByIsbn(String isbn) {
        return bookDao.findByIsbn(isbn.trim())
                .orElseThrow(() -> new BusinessRuleException("Aucun livre avec cet ISBN"));
    }
}