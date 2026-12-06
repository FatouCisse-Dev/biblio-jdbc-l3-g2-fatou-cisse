package sn.isi.biblio.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan {

    private int id;
    private Student student;
    private Book book;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private int penalty;

    public Loan() {
    }

    // Nouvel emprunt : date du jour, retour prévu dans 14 jours
    public Loan(Student student, Book book) {
        this.student = student;
        this.book = book;
        this.loanDate = LocalDate.now();
        this.dueDate = this.loanDate.plusDays(14);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }

    public LocalDate getLoanDate() { return loanDate; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public int getPenalty() { return penalty; }
    public void setPenalty(int penalty) { this.penalty = penalty; }

    // Jours de retard : jusqu'à la date de retour, ou jusqu'à aujourd'hui si pas encore rendu
    public long getDaysLate() {
        LocalDate end = (returnDate != null) ? returnDate : LocalDate.now();
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, end));
    }

    @Override
    public String toString() {
        return "Loan{id=" + id
                + ", student=" + (student != null ? student.getStudentNumber() : null)
                + ", book=" + (book != null ? book.getTitle() : null)
                + ", loanDate=" + loanDate + ", dueDate=" + dueDate
                + ", returnDate=" + returnDate + ", penalty=" + penalty + "}";
    }
}