package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;
import sn.isi.biblio.model.StatRow;

import java.util.List;

public class StatsService {

    private final StatsDao statsDao = new StatsDaoImpl();

    public List<StatRow> topBooks()          { return statsDao.topBorrowedBooks(5); }
    public List<StatRow> loansPerCategory()  { return statsDao.loansPerCategory(); }
    public List<StatRow> topStudents()       { return statsDao.topActiveStudents(5); }
    public double occupancyRate()            { return statsDao.occupancyRate(); }
}