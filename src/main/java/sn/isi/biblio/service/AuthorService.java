package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;

import java.util.List;

public class AuthorService {

    private final AuthorDao authorDao = new AuthorDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();

    public Author add(String lastName, String firstName, String nationality) {
        if (lastName == null || lastName.isBlank()) {
            throw new BusinessRuleException("Le nom est obligatoire");
        }
        return authorDao.save(new Author(lastName.trim(), firstName, nationality));
    }

    public void update(int id, String lastName, String firstName, String nationality) {
        Author a = authorDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable"));
        if (lastName != null && !lastName.isBlank()) a.setLastName(lastName.trim());
        if (firstName != null) a.setFirstName(firstName);
        if (nationality != null) a.setNationality(nationality);
        authorDao.update(a);
    }

    public void delete(int id) {
        if (!bookDao.findByAuthor(id).isEmpty()) {
            throw new BusinessRuleException("Suppression refusée : cet auteur a encore des livres");
        }
        if (!authorDao.deleteById(id)) {
            throw new BusinessRuleException("Auteur introuvable");
        }
    }

    public List<Author> findAll()                { return authorDao.findAll(); }
    public List<Author> search(String keyword)   { return authorDao.findByName(keyword); }
    public List<Book> booksOf(int authorId)      { return bookDao.findByAuthor(authorId); }
}