package sn.isi.biblio.dao;

import sn.isi.biblio.model.StatRow;

import java.util.List;

public interface StatsDao {

    List<StatRow> topBorrowedBooks(int limit);

    List<StatRow> loansPerCategory();

    List<StatRow> topActiveStudents(int limit);

    double occupancyRate();   // en pourcentage
}