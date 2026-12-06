package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanDaoImpl implements LoanDao {

    // Un seul JOIN charge l'emprunt, l'étudiant et le livre
    private static final String SELECT_BASE =
            "SELECT l.id, l.loan_date, l.due_date, l.return_date, l.penalty, " +
                    "       s.id AS student_id, s.student_number, s.last_name, s.first_name, " +
                    "       s.email, s.program, s.level, " +
                    "       b.id AS book_id, b.isbn, b.title " +
                    "FROM loan l " +
                    "JOIN student s ON l.student_id = s.id " +
                    "JOIN book b ON l.book_id = b.id ";

    @Override
    public Loan save(Loan loan) {
        try (Connection cnx = DatabaseConnection.getConnection()) {
            return save(cnx, loan);
        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'emprunt", e);
        }
    }

    // La Connection est fournie et fermée par l'appelant (le service)
    @Override
    public Loan save(Connection cnx, Loan loan) {
        String sql = "INSERT INTO loan (student_id, book_id, loan_date, due_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, loan.getStudent().getId());
            ps.setInt(2, loan.getBook().getId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    loan.setId(keys.getInt(1));
                }
            }
            return loan;

        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer l'emprunt", e);
        }
    }

    @Override
    public Optional<Loan> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + "WHERE l.id = ?")) {

            ps.setInt(1, id);
            List<Loan> list = readList(ps);
            return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));

        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'emprunt " + id, e);
        }
    }

    @Override
    public List<Loan> findAll() {
        return query(SELECT_BASE + "ORDER BY l.loan_date DESC");
    }

    @Override
    public boolean update(Loan loan) {
        String sql = "UPDATE loan SET due_date = ?, return_date = ?, penalty = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(loan.getDueDate()));
            ps.setDate(2, loan.getReturnDate() == null ? null : Date.valueOf(loan.getReturnDate()));
            ps.setInt(3, loan.getPenalty());
            ps.setInt(4, loan.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'emprunt", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM loan WHERE id = ?")) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'emprunt", e);
        }
    }

    @Override
    public List<Loan> findByStudent(int studentId) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(
                     SELECT_BASE + "WHERE l.student_id = ? ORDER BY l.loan_date DESC")) {

            ps.setInt(1, studentId);
            return readList(ps);

        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'historique de l'étudiant", e);
        }
    }

    @Override
    public List<Loan> findCurrent() {
        return query(SELECT_BASE + "WHERE l.return_date IS NULL ORDER BY l.due_date");
    }

    @Override
    public List<Loan> findOverdue() {
        return query(SELECT_BASE +
                "WHERE l.return_date IS NULL AND l.due_date < CURRENT_DATE ORDER BY l.due_date");
    }

    @Override
    public int countActiveByStudent(Connection cnx, int studentId) {
        return count(cnx, "SELECT COUNT(*) FROM loan WHERE student_id = ? AND return_date IS NULL",
                studentId);
    }

    @Override
    public int countOverdueByStudent(Connection cnx, int studentId) {
        return count(cnx,
                "SELECT COUNT(*) FROM loan WHERE student_id = ? " +
                        "AND return_date IS NULL AND due_date < CURRENT_DATE", studentId);
    }

    @Override
    public boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty) {
        // "return_date IS NULL" empêche de rendre deux fois le même emprunt
        String sql = "UPDATE loan SET return_date = ?, penalty = ? WHERE id = ? AND return_date IS NULL";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(returnDate));
            ps.setInt(2, penalty);
            ps.setInt(3, loanId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible d'enregistrer le retour", e);
        }
    }

    // ---------- méthodes privées ----------

    private int count(Connection cnx, String sql, int studentId) {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DaoException("Impossible de compter les emprunts", e);
        }
    }

    private List<Loan> query(String sql) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            return readList(ps);
        } catch (SQLException e) {
            throw new DaoException("Impossible de lire les emprunts", e);
        }
    }

    private List<Loan> readList(PreparedStatement ps) throws SQLException {
        List<Loan> result = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }
        return result;
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Student student = new Student(rs.getInt("student_id"), rs.getString("student_number"),
                rs.getString("last_name"), rs.getString("first_name"),
                rs.getString("email"), rs.getString("program"), rs.getString("level"));

        Book book = new Book();
        book.setId(rs.getInt("book_id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));

        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setStudent(student);
        loan.setBook(book);
        loan.setLoanDate(rs.getDate("loan_date").toLocalDate());
        loan.setDueDate(rs.getDate("due_date").toLocalDate());
        Date returned = rs.getDate("return_date");          // peut être NULL
        loan.setReturnDate(returned == null ? null : returned.toLocalDate());
        loan.setPenalty(rs.getInt("penalty"));
        return loan;
    }
}