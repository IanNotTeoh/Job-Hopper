package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.dto.UserThemeDTO;
import nz.ac.canterbury.seng302.homehelper.entity.Theme;
import nz.ac.canterbury.seng302.homehelper.entity.UserProfile;
import nz.ac.canterbury.seng302.homehelper.repository.ThemeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing and interacting with themes.
 * Provides methods to retrieve, save, and fetch all themes
 * from the repository.
 */
@Service
public class ThemeService {

    private final ThemeRepository themeRepository;

    @Autowired
    public ThemeService(ThemeRepository themeRepository) {
        this.themeRepository = themeRepository;
    }

    /**
     * Retrieves a theme by its name.
     *
     * @param name the name of the theme to search for
     * @return an Optional containing the Theme if found, otherwise an empty Optional
     */
    public Optional<Theme> getThemeByName(String name) {
        return themeRepository.findByName(name);
    }

    /**
     * Retrieves a theme by its ID.
     *
     * @param id the ID of the theme to search for
     * @return an Optional containing the Theme if found, otherwise an empty Optional
     */
    public Optional<Theme> getThemeById(Long id) {
        return themeRepository.findById(id);
    }

    /**
     * Saves the provided theme to the repository.
     *
     * @param theme the Theme object to be saved
     */
    public void saveTheme(Theme theme) {
        themeRepository.save(theme);
    }

    /**
     * Retrieves all themes from the repository.
     *
     * @return a list of all Theme objects
     */
    public List<Theme> getAllThemes() {
        return themeRepository.findAll();
    }

    /**
     * Checks to see if the user owns the given theme
     *
     * @param userProfile the user
     * @param theme       the theme we are checking for
     * @return true if the user owns the theme
     */
    public boolean doesUserOwnTheme(UserProfile userProfile, Theme theme) {
        if (userProfile == null || theme == null) {
            return false;
        } else {
            return userProfile.getThemes().contains(theme);
        }
    }

    /**
     * Returns a list of user owned themes in the form of {@link UserThemeDTO} for ease of display for model attributes
     *
     * @param userProfile the user
     * @return a list of {@link UserThemeDTO} for the user owned themes
     */
    public List<UserThemeDTO> getUserThemeDTOs(UserProfile userProfile) {
        if (userProfile == null) {
            return null;
        } else {
            List<Theme> themes = userProfile.getThemes();
            List<UserThemeDTO> dtos = themes.stream()
                    .map(theme -> new UserThemeDTO(theme, userProfile.getActiveTheme()))
                    .toList();
            return dtos;
        }
    }
}
