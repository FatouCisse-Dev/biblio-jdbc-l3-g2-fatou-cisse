package sn.isi.biblio.dao;

import sn.isi.biblio.model.Loan;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

public interface LoanDao extends GenericDao<Loan, Integer> {

    // Version qui reçoit la Connection du service (même transaction)
    Loan save(Connection cnx, Loan loan);

    List<Loan> findByStudent(int studentId);

    List<Loan> findCurrent();     // return_date IS NULL

    List<Loan> findOverdue();     // en cours ET due_date < aujourd'hui

    int countActiveByStudent(Connection cnx, int studentId);

    int countOverdueByStudent(Connection cnx, int studentId);

    boolean markReturned(Connection cnx, int loanId, LocalDate returnDate, int penalty);
}