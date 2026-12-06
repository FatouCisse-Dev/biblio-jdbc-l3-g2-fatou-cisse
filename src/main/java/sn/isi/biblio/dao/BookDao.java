package sn.isi.biblio.dao;

import sn.isi.biblio.model.Book;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public interface BookDao extends GenericDao<Book, Integer> {

    List<Book> findByTitle(String keyword);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAuthor(int authorId);

    List<Book> findByCategory(int categoryId);

    List<Book> findPage(int page, int pageSize);

    boolean hasActiveLoans(int bookId);

    void decrementAvailableCopies(Connection cnx, int bookId);

    void incrementAvailableCopies(Connection cnx, int bookId);
}