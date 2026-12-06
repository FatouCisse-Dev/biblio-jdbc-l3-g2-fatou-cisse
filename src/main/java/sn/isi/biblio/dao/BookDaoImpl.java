package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDaoImpl implements BookDao {

    // Requête de base réutilisée partout : un seul JOIN pour tout charger
    private static final String SELECT_BASE =
            "SELECT b.id, b.isbn, b.title, b.publication_year, b.publisher, b.page_count, " +
                    "       b.total_copies, b.available_copies, " +
                    "       c.id AS category_id, c.label, " +
                    "       a.id AS author_id, a.last_name, a.first_name, a.nationality " +
                    "FROM book b " +
                    "JOIN category c ON b.category_id = c.id " +
                    "JOIN author a ON b.author_id = a.id ";

    @Override
    public Book save(Book book) {
        String sql = "INSERT INTO book (isbn, title, publication_year, publisher, page_count, " +
                "total_copies, available_copies, category_id, author_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setInt(3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            ps.setInt(5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    book.setId(keys.getInt(1));
                }
            }
            return book;

        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter le livre", e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        String sql = SELECT_BASE + "WHERE b.id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Impossible de lire le livre " + id, e);
        }
    }

    @Override
    public List<Book> findAll() {
        return queryList(SELECT_BASE + "ORDER BY b.title");
    }

    @Override
    public boolean update(Book book) {
        String sql = "UPDATE book SET isbn = ?, title = ?, publication_year = ?, publisher = ?, " +
                "page_count = ?, total_copies = ?, available_copies = ?, " +
                "category_id = ?, author_id = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, book.getIsbn());
            ps.setString(2, book.getTitle());
            ps.setInt(3, book.getPublicationYear());
            ps.setString(4, book.getPublisher());
            ps.setInt(5, book.getPageCount());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getCategory().getId());
            ps.setInt(9, book.getAuthor().getId());
            ps.setInt(10, book.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier le livre", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer le livre", e);
        }
    }

    @Override
    public List<Book> findByTitle(String keyword) {
        // Recherche partielle, insensible à la casse. Le % est ajouté
        // dans la valeur du paramètre, jamais dans le SQL.
        return queryList(SELECT_BASE + "WHERE LOWER(b.title) LIKE LOWER(?) ORDER BY b.title",
                "%" + keyword + "%");
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        List<Book> list = queryList(SELECT_BASE + "WHERE b.isbn = ?", isbn);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    @Override
    public List<Book> findByAuthor(int authorId) {
        String sql = SELECT_BASE + "WHERE b.author_id = ? ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, authorId);
            return readList(ps);

        } catch (SQLException e) {
            throw new DaoException("Impossible de chercher les livres de l'auteur", e);
        }
    }

    @Override
    public List<Book> findByCategory(int categoryId) {
        String sql = SELECT_BASE + "WHERE b.category_id = ? ORDER BY b.title";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            return readList(ps);

        } catch (SQLException e) {
            throw new DaoException("Impossible de chercher les livres de la catégorie", e);
        }
    }

    @Override
    public List<Book> findPage(int page, int pageSize) {
        String sql = SELECT_BASE + "ORDER BY b.title LIMIT ? OFFSET ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, pageSize);
            ps.setInt(2, (page - 1) * pageSize);
            return readList(ps);

        } catch (SQLException e) {
            throw new DaoException("Impossible de paginer les livres", e);
        }
    }

    @Override
    public boolean hasActiveLoans(int bookId) {
        String sql = "SELECT COUNT(*) FROM loan WHERE book_id = ? AND return_date IS NULL";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DaoException("Impossible de vérifier les emprunts du livre", e);
        }
    }

    @Override
    public void decrementAvailableCopies(Connection cnx, int bookId) {
        // La condition "available_copies > 0" évite de passer sous zéro
        String sql = "UPDATE book SET available_copies = available_copies - 1 " +
                "WHERE id = ? AND available_copies > 0";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            if (ps.executeUpdate() == 0) {
                throw new DaoException("Aucun exemplaire disponible pour le livre " + bookId);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de décrémenter le stock", e);
        }
    }

    @Override
    public void incrementAvailableCopies(Connection cnx, int bookId) {
        String sql = "UPDATE book SET available_copies = available_copies + 1 " +
                "WHERE id = ? AND available_copies < total_copies";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DaoException("Impossible de réincrémenter le stock", e);
        }
    }

    // ---------- méthodes privées ----------

    // Exécute une requête avec des paramètres texte et renvoie la liste
    private List<Book> queryList(String sql, String... params) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            return readList(ps);

        } catch (SQLException e) {
            throw new DaoException("Impossible de lire les livres", e);
        }
    }

    private List<Book> readList(PreparedStatement ps) throws SQLException {
        List<Book> result = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    // Transforme une ligne du JOIN en Book + Category + Author
    private Book mapRow(ResultSet rs) throws SQLException {
        Category category = new Category(rs.getInt("category_id"), rs.getString("label"));
        Author author = new Author(rs.getInt("author_id"), rs.getString("last_name"),
                rs.getString("first_name"), rs.getString("nationality"));

        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setPublisher(rs.getString("publisher"));
        book.setPageCount(rs.getInt("page_count"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setCategory(category);
        book.setAuthor(author);
        return book;
    }
}