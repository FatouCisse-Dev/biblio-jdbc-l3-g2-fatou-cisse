package sn.isi.biblio.dao;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.StatRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatsDaoImpl implements StatsDao {

    @Override
    public List<StatRow> topBorrowedBooks(int limit) {
        String sql = "SELECT b.title AS label, COUNT(l.id) AS total " +
                "FROM book b JOIN loan l ON l.book_id = b.id " +
                "GROUP BY b.id, b.title " +
                "ORDER BY total DESC, b.title " +
                "LIMIT ?";
        return query(sql, limit);
    }

    @Override
    public List<StatRow> loansPerCategory() {
        // LEFT JOIN : on garde aussi les catégories sans aucun emprunt (total = 0)
        String sql = "SELECT c.label AS label, COUNT(l.id) AS total " +
                "FROM category c " +
                "LEFT JOIN book b ON b.category_id = c.id " +
                "LEFT JOIN loan l ON l.book_id = b.id " +
                "GROUP BY c.id, c.label " +
                "ORDER BY total DESC, c.label";
        return query(sql);
    }

    @Override
    public List<StatRow> topActiveStudents(int limit) {
        String sql = "SELECT CONCAT(s.first_name, ' ', s.last_name) AS label, COUNT(l.id) AS total " +
                "FROM student s JOIN loan l ON l.student_id = s.id " +
                "GROUP BY s.id, s.first_name, s.last_name " +
                "ORDER BY total DESC, s.last_name " +
                "LIMIT ?";
        return query(sql, limit);
    }

    @Override
    public double occupancyRate() {
        // exemplaires empruntés / exemplaires total, en %
        String sql = "SELECT 100.0 * SUM(total_copies - available_copies) / NULLIF(SUM(total_copies), 0) " +
                "FROM book";
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getDouble(1);   // renvoie 0 si la valeur est NULL

        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer le taux d'occupation", e);
        }
    }

    // Exécute une requête de statistiques ; "limit" est un paramètre optionnel
    private List<StatRow> query(String sql, Integer... limit) {
        List<StatRow> result = new ArrayList<>();
        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql)) {

            if (limit.length > 0) {
                ps.setInt(1, limit[0]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new StatRow(rs.getString("label"), rs.getLong("total")));
                }
            }
            return result;

        } catch (SQLException e) {
            throw new DaoException("Impossible de calculer les statistiques", e);
        }
    }
}