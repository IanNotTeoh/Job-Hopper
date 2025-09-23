package nz.ac.canterbury.seng302.homehelper.dto;

import nz.ac.canterbury.seng302.homehelper.entity.Theme;

/**
 * A Data Transfer Object to hold all information needed to display a user owned theme
 * <p>
 * Holds the image path for the theme, the theme id, and a boolean for if the theme is the user's current active theme
 */
public class UserThemeDTO {
    private String themeImagePath;
    private Long themeId;
    private Boolean isActive;

    public UserThemeDTO(Theme theme, Theme userActiveTheme) {
        this.themeImagePath = theme != null ? theme.getImagePath() : "/images/Default.png";
        this.themeId = theme != null ? theme.getId() : 1L;
        Long activeThemeId = userActiveTheme != null ? userActiveTheme.getId() : 1L;
        this.isActive = activeThemeId.equals(themeId);
    }

    public String getThemeImagePath() {
        return themeImagePath;
    }

    public Long getThemeId() {
        return themeId;
    }

    public Boolean getActive() {
        return isActive;
    }
}
