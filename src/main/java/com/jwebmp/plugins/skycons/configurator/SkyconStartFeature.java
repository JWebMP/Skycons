package com.jwebmp.plugins.skycons.configurator;

import com.jwebmp.core.Feature;

/**
 * Starts the animation of every canvas added to the shared {@code Skycons} instance; runs after the icon features.
 */
public class SkyconStartFeature extends Feature {
    /**
     * Creates the feature.
     */
    public SkyconStartFeature() {
        super("StartSkycons");
        setSortOrder(Integer.MIN_VALUE);
    }

    /**
     * Runs after every other feature.
     *
     * @return the highest sort order
     */
    @Override
    public Integer getSortOrder() {
        return Integer.MAX_VALUE;
    }

    @Override
    protected void assignFunctionsToComponent() {
        addQuery("window.skycons.play();");
    }
}
