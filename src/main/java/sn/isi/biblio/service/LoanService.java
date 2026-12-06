package sn.isi.biblio.service;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.dao.BookDao;
import sn.isi.biblio.dao.BookDaoImpl;
import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LoanService {

    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int PENALTY_PER_DAY = 100;   // FCFA

    private final LoanDao loanDao = new LoanDaoImpl();
    private final BookDao bookDao = new BookDaoImpl();
    private final StudentDao studentDao = new StudentDaoImpl();

    // ---------- EMPRUNT ----------
    public Loan borrowBook(int studentId, int bookId) {
        Student student = studentDao.findById(studentId)
                .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable (id " + studentId + ")"));
        Book book = bookDao.findById(bookId)
                .orElseThrow(() -> new BusinessRuleException("Livre introuvable (id " + bookId + ")"));

        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);                       // début de la transaction
            try {
                checkBusinessRules(cnx, student, book);     // peut lever BusinessRuleException

                Loan loan = new Loan(student, book);
                loanDao.save(cnx, loan);                    // INSERT dans loan
                bookDao.decrementAvailableCopies(cnx, bookId); // UPDATE dans book

                cnx.commit();                               // les DEUX opérations sont validées
                return loan;

            } catch (RuntimeException ex) {
                cnx.rollback();                             // les DEUX sont annulées
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Emprunt impossible", ex);
        }
    }

    // ---------- RETOUR ----------
    public Loan returnBook(int loanId) {
        Loan loan = loanDao.findById(loanId)
                .orElseThrow(() -> new BusinessRuleException("Emprunt introuvable (id " + loanId + ")"));

        if (loan.getReturnDate() != null) {
            throw new BusinessRuleException("Ce livre a déjà été rendu le " + loan.getReturnDate());
        }

        LocalDate today = LocalDate.now();
        loan.setReturnDate(today);
        int penalty = (int) (loan.getDaysLate() * PENALTY_PER_DAY);
        loan.setPenalty(penalty);

        try (Connection cnx = DatabaseConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                if (!loanDao.markReturned(cnx, loanId, today, penalty)) {
                    throw new BusinessRuleException("Retour impossible : emprunt déjà clôturé");
                }
                bookDao.incrementAvailableCopies(cnx, loan.getBook().getId());

                cnx.commit();
                return loan;

            } catch (RuntimeException ex) {
                cnx.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DaoException("Retour impossible", ex);
        }
    }

    // ---------- RÈGLES MÉTIER ----------
    private void checkBusinessRules(Connection cnx, Student student, Book book) {
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Aucun exemplaire disponible pour « " + book.getTitle() + " »");
        }
        if (loanDao.countOverdueByStudent(cnx, student.getId()) > 0) {
            throw new BusinessRuleException("L'étudiant a un emprunt en retard : emprunt refusé");
        }
        if (loanDao.countActiveByStudent(cnx, student.getId()) >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException("L'étudiant a déjà " + MAX_ACTIVE_LOANS + " emprunts en cours");
        }
    }

    // ---------- CONSULTATION ----------
    public List<Loan> getCurrentLoans()          { return loanDao.findCurrent(); }
    public List<Loan> getOverdueLoans()          { return loanDao.findOverdue(); }
    public List<Loan> getStudentHistory(int id)  { return loanDao.findByStudent(id); }
}