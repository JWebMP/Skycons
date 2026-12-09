package com.jwebmp.plugins.skycons.configurator;

import com.jwebmp.core.Feature;

/**
 * Creates the shared {@code Skycons} instance with the page-wide colour ahead of any icon. {@link com.jwebmp.plugins.skycons.Skycon}
 * does not need it because its own feature creates the instance on demand; it is for pages that add canvases by script.
 */
public class SkyconSetupFeature extends Feature {
    /**
     * Creates the feature, ordered before all other features.
     */
    public SkyconSetupFeature() {
        super("SetupSkycons");
        setSortOrder(Integer.MIN_VALUE);
    }

    /**
     * Runs before every other feature.
     *
     * @return the lowest sort order
     */
    @Override
    public Integer getSortOrder() {
        return Integer.MIN_VALUE;
    }

    @Override
    protected void assignFunctionsToComponent() {
        addQuery("window.skycons = window.skycons || new Skycons({\"color\": \"" + SkyconPageConfigurator.getColour() + "\"});");
    }
}
