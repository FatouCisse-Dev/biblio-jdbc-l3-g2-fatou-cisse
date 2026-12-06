package sn.isi.biblio.service;

import sn.isi.biblio.dao.LoanDao;
import sn.isi.biblio.dao.LoanDaoImpl;
import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class StudentService {

    private static final Set<String> LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");

    private final StudentDao studentDao = new StudentDaoImpl();
    private final LoanDao loanDao = new LoanDaoImpl();

    public Student add(String number, String lastName, String firstName,
                       String email, String program, String level) {
        Student s = new Student(number, lastName, firstName, email, program, level);
        validate(s);
        try {
            return studentDao.save(s);
        } catch (DaoException e) {
            throw new BusinessRuleException("Matricule ou email déjà utilisé");
        }
    }

    public void update(Student s) {
        validate(s);
        try {
            studentDao.update(s);
        } catch (DaoException e) {
            throw new BusinessRuleException("Matricule ou email déjà utilisé");
        }
    }

    public void delete(int id) {
        if (!loanDao.findByStudent(id).isEmpty()) {
            throw new BusinessRuleException("Suppression refusée : cet étudiant a des emprunts");
        }
        if (!studentDao.deleteById(id)) {
            throw new BusinessRuleException("Étudiant introuvable");
        }
    }

    public Student getById(int id) {
        return studentDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Étudiant introuvable"));
    }

    public Optional<Student> findByNumber(String number) { return studentDao.findByStudentNumber(number); }
    public List<Student> search(String keyword)          { return studentDao.findByName(keyword); }
    public List<Student> findAll()                       { return studentDao.findAll(); }
    public List<Loan> history(int studentId)             { return loanDao.findByStudent(studentId); }

    private void validate(Student s) {
        if (isBlank(s.getStudentNumber()) || isBlank(s.getLastName())
                || isBlank(s.getFirstName()) || isBlank(s.getEmail())) {
            throw new BusinessRuleException("Matricule, nom, prénom et email sont obligatoires");
        }
        if (!s.getEmail().contains("@")) {
            throw new BusinessRuleException("Email invalide");
        }
        if (s.getLevel() == null || !LEVELS.contains(s.getLevel())) {
            throw new BusinessRuleException("Niveau invalide (L1, L2, L3, M1 ou M2)");
        }
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}