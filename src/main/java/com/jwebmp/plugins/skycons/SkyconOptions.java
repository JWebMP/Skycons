package com.jwebmp.plugins.skycons;

import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

/**
 * The options of the shared {@code Skycons} instance, read when the first icon of the page is rendered. {@link SkyconFeature}
 * writes them to the constructor as {@code {"color": ..., "resizeClear": ...}}.
 *
 * @param <J>
 * 		Always this type
 */
public class SkyconOptions<J extends SkyconOptions<J>> extends JavaScriptPart<J> {
    private String colour;
    private Boolean resizeClear;

    /**
     * Creates empty options; the page-wide colour of the configurator applies until a colour is set.
     */
    public SkyconOptions() {
        // No config required
    }

    /**
     * Returns the colour used for all skycons in the collection.
     *
     * @return the CSS colour, null when the page-wide configurator colour applies
     */
    public String getColour() {
        return colour;
    }

    /**
     * Sets the colour used for all skycons in the collection (the library's {@code color} option).
     *
     * @param colour
     * 		a CSS colour, null for the configurator default
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setColour(String colour) {
        this.colour = colour;
        return (J) this;
    }

    /**
     * Returns whether the Android resize hack is requested.
     *
     * @return true when set, null when unset
     */
    public Boolean getResizeClear() {
        return resizeClear;
    }

    /**
     * Requests the Android hack ({@code "resizeClear": true}) that clears the canvas by resizing it instead of
     * erasing it.
     *
     * @param resizeClear
     * 		true to enable the hack, null to omit the option
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setResizeClear(Boolean resizeClear) {
        this.resizeClear = resizeClear;
        return (J) this;
    }
}
