package sn.isi.biblio.dao;

import java.util.List;
import java.util.Optional;

public interface GenericDao<T, ID> {

    T save(T entity);               // INSERT, renvoie l'entité avec son id généré

    Optional<T> findById(ID id);    // SELECT par id (vide si introuvable)

    List<T> findAll();              // SELECT de toutes les lignes

    boolean update(T entity);       // UPDATE, true si une ligne a été modifiée

    boolean deleteById(ID id);      // DELETE, true si une ligne a été supprimée
}