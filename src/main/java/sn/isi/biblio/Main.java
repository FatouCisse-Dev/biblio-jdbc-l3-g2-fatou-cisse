package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        String sql = "SELECT id, label FROM category ORDER BY id";

        try (Connection cnx = DatabaseConnection.getConnection();
             PreparedStatement ps = cnx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Connexion OK");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + " - " + rs.getString("label"));
            }

        } catch (SQLException e) {
            System.out.println("Erreur SQL : " + e.getMessage());
        }
    }
}