package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentDaoImpl implements StudentDao {

    private static final String SELECT_BASE =
            "SELECT id, student_number, last_name, first_name, email, program, level FROM student ";

    @Override
    public Student save(Student s) {
        String sql = "INSERT INTO student (student_number, last_name, first_name, email, program, level) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    s.setId(keys.getInt(1));
                }
            }
            return s;

        } catch (SQLException e) {
            throw new DaoException("Impossible d'ajouter l'étudiant (matricule ou email déjà utilisé ?)", e);
        }
    }

    @Override
    public Optional<Student> findById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + "WHERE id = ?")) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Impossible de lire l'étudiant " + id, e);
        }
    }

    @Override
    public List<Student> findAll() {
        List<Student> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + "ORDER BY last_name, first_name");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;

        } catch (SQLException e) {
            throw new DaoException("Impossible de lister les étudiants", e);
        }
    }

    @Override
    public boolean update(Student s) {
        String sql = "UPDATE student SET student_number = ?, last_name = ?, first_name = ?, " +
                "email = ?, program = ?, level = ? WHERE id = ?";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            ps.setString(1, s.getStudentNumber());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getFirstName());
            ps.setString(4, s.getEmail());
            ps.setString(5, s.getProgram());
            ps.setString(6, s.getLevel());
            ps.setInt(7, s.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible de modifier l'étudiant", e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement("DELETE FROM student WHERE id = ?")) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException("Impossible de supprimer l'étudiant (il a peut-être des emprunts)", e);
        }
    }

    @Override
    public Optional<Student> findByStudentNumber(String studentNumber) {
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + "WHERE student_number = ?")) {

            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException("Impossible de chercher l'étudiant", e);
        }
    }

    @Override
    public List<Student> findByName(String keyword) {
        String sql = SELECT_BASE + "WHERE LOWER(last_name) LIKE LOWER(?) " +
                "OR LOWER(first_name) LIKE LOWER(?) ORDER BY last_name";
        List<Student> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;

        } catch (SQLException e) {
            throw new DaoException("Impossible de chercher les étudiants", e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(rs.getInt("id"), rs.getString("student_number"),
                rs.getString("last_name"), rs.getString("first_name"),
                rs.getString("email"), rs.getString("program"), rs.getString("level"));
    }
}