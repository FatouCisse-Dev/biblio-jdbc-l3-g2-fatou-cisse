package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Category;

import java.util.List;

public class CategoryService {

    private final CategoryDao categoryDao = new CategoryDaoImpl();

    public Category add(String label) {
        validate(label);
        if (categoryDao.findByLabel(label.trim()).isPresent()) {
            throw new BusinessRuleException("Cette catégorie existe déjà");
        }
        return categoryDao.save(new Category(label.trim()));
    }

    public void rename(int id, String newLabel) {
        validate(newLabel);
        Category c = categoryDao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Catégorie introuvable"));
        c.setLabel(newLabel.trim());
        try {
            categoryDao.update(c);
        } catch (DaoException e) {
            throw new BusinessRuleException("Ce libellé est déjà utilisé");
        }
    }

    public void delete(int id) {
        if (categoryDao.countBooks(id) > 0) {
            throw new BusinessRuleException(
                    "Suppression refusée : cette catégorie contient encore des livres");
        }
        if (!categoryDao.deleteById(id)) {
            throw new BusinessRuleException("Catégorie introuvable");
        }
    }

    public List<Category> findAll() {
        return categoryDao.findAll();
    }

    public int countBooks(int id) {
        return categoryDao.countBooks(id);
    }

    private void validate(String label) {
        if (label == null || label.isBlank()) {
            throw new BusinessRuleException("Le libellé ne peut pas être vide");
        }
    }
}