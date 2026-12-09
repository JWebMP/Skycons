package com.jwebmp.plugins.skycons;

import static com.guicedee.modules.services.jsonrepresentation.json.StaticStrings.*;

/**
 * The actual icon to display
 */
public enum SkyIcon {
    Clear_Day,
    Clear_Night,
    Rain,
    Snow,
    Sleet,
    Wind,
    Fog,
    Cloudy,
    Partly_Cloudy_Day,
    Partly_Cloudy_Night,
    ;

    /**
     * The icon name the Skycons library accepts as a string, for example {@code partly-cloudy-day}; the library maps it
     * to the drawing function of the same name.
     *
     * @return the lower case, dash separated name
     */
    @Override
    public String toString() {
        return name().toLowerCase().replace(CHAR_UNDERSCORE, CHAR_DASH);
    }
}
