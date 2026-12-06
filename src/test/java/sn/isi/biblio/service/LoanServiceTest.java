package sn.isi.biblio.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private final LoanService service = new LoanService();
    private final StudentDao studentDao = new StudentDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();
    private final CategoryDao categoryDao = new CategoryDaoImpl();
    private final AuthorDao authorDao = new AuthorDaoImpl();

    private Student student;
    private Book book;
    private Category category;
    private Author author;

    @BeforeEach
    void setUp() {
        String unique = String.valueOf(System.nanoTime());
        category = categoryDao.save(new Category("TestCat" + unique));
        author = authorDao.save(new Author("TestAuthor", "T", "Test"));
        student = studentDao.save(new Student("T" + unique, "Test", "Eleve",
                unique + "@test.sn", "Test", "L1"));
        // livre avec UN SEUL exemplaire
        book = bookDao.save(new Book("T-" + unique, "Livre test", 2024, "Test", 100, 1,
                category, author));
    }

    @AfterEach
    void tearDown() {
        execute("DELETE FROM loan WHERE student_id = ?", student.getId());
        execute("DELETE FROM book WHERE id = ?", book.getId());
        execute("DELETE FROM student WHERE id = ?", student.getId());
        execute("DELETE FROM author WHERE id = ?", author.getId());
        execute("DELETE FROM category WHERE id = ?", category.getId());
    }

    @Test
    void borrowDecrementsStock() {
        service.borrowBook(student.getId(), book.getId());
        assertEquals(0, availableCopies());
    }

    @Test
    void returnIncrementsStock() {
        Loan loan = service.borrowBook(student.getId(), book.getId());
        service.returnBook(loan.getId());
        assertEquals(1, availableCopies());
    }

    // Test exigé par le sujet : un emprunt refusé ne laisse aucune trace (rollback)
    @Test
    void refusedBorrowLeavesNoTrace() {
        service.borrowBook(student.getId(), book.getId());   // prend l'unique exemplaire

        Student other = studentDao.save(new Student("O" + System.nanoTime(), "Autre", "Eleve",
                System.nanoTime() + "@test.sn", "Test", "L1"));
        try {
            assertThrows(BusinessRuleException.class,
                    () -> service.borrowBook(other.getId(), book.getId()));

            assertEquals(0, availableCopies(), "Le stock ne doit pas avoir changé");
            assertEquals(0, countLoans(other.getId()), "Aucun emprunt ne doit avoir été créé");
        } finally {
            studentDao.deleteById(other.getId());
        }
    }

    @Test
    void cannotBorrowMoreThanThree() {
        Book[] extra = new Book[3];
        try {
            for (int i = 0; i < 3; i++) {
                extra[i] = bookDao.save(new Book("X" + i + "-" + System.nanoTime(), "Extra", 2024,
                        "Test", 50, 1, category, author));
                service.borrowBook(student.getId(), extra[i].getId());
            }
            assertThrows(BusinessRuleException.class,
                    () -> service.borrowBook(student.getId(), book.getId()));
        } finally {
            execute("DELETE FROM loan WHERE student_id = ?", student.getId());
            for (Book b : extra) {
                if (b != null) execute("DELETE FROM book WHERE id = ?", b.getId());
            }
        }
    }

    @Test
    void cannotReturnTwice() {
        Loan loan = service.borrowBook(student.getId(), book.getId());
        service.returnBook(loan.getId());
        assertThrows(BusinessRuleException.class, () -> service.returnBook(loan.getId()));
    }

    // ---------- utilitaires ----------

    private int availableCopies() {
        return bookDao.findById(book.getId()).orElseThrow().getAvailableCopies();
    }

    private int countLoans(int studentId) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("SELECT COUNT(*) FROM loan WHERE student_id = ?")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void execute(String sql, int id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}