package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ThemeRepository extends JpaRepository<Theme, String> {
    /**
     * Retrieves a Theme entity from the database based on its name.
     *
     * @param themeName the name of the theme to search for
     * @return an Optional containing the Theme entity if found, or an empty Optional if no theme exists with the given name
     */
    @Query("SELECT theme FROM Theme theme WHERE theme.name = :themeName")
    Optional<Theme> findByName(@Param("themeName") String themeName);

    /**
     * Retrieves a Theme entity from the database based on its ID.
     *
     * @param themeId the ID of the theme to search for
     * @return an Optional containing the Theme entity if found, or an empty Optional if no theme exists with the given ID
     */
    @Query("SELECT theme FROM Theme theme WHERE theme.id = :themeId")
    Optional<Theme> findById(@Param("themeId") Long themeId);
}