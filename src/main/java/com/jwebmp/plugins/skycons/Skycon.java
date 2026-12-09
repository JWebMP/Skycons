package com.jwebmp.plugins.skycons;

import com.jwebmp.core.base.html.Canvas;
import com.jwebmp.plugins.skycons.configurator.SkyconStartFeature;

/**
 * An animated Skycons weather glyph: a {@code canvas} element (<a href="https://html.spec.whatwg.org/multipage/canvas.html#the-canvas-element">WHATWG
 * HTML, the canvas element</a>) with the features that draw the chosen {@link SkyIcon} on it and start the animation.
 *
 * @param <J>
 * 		Always this type
 * @see <a href="https://darkskyapp.github.io/skycons/">Skycons</a>
 */
public class Skycon<J extends Skycon<J>> extends Canvas<J> {
    private SkyIcon icon;
    private SkyconFeature feature;
    private SkyconStartFeature startFeature;

    /**
     * Creates a square canvas that animates the given icon.
     *
     * @param id
     * 		The id of the canvas, which the client script uses to find it
     * @param widthHeight
     * 		Width and height of the canvas in pixels
     * @param skycon
     * 		The icon to draw
     */
    public Skycon(String id, int widthHeight, SkyIcon skycon) {
        setID(id);
        addAttribute("width", Integer.toString(widthHeight));
        addAttribute("height", Integer.toString(widthHeight));
        this.icon = skycon;
        feature = new SkyconFeature(this);
        startFeature = new SkyconStartFeature();
    }

    /**
     * Attaches the features when the component is configured for rendering, not at construction. Adding a feature
     * renders it immediately, so doing it here lets the icon and options be changed after construction.
     */
    @Override
    public void preConfigure() {
        if (!isConfigured()) {
            if (feature != null) {
                addFeature(feature);
            }
            if (startFeature != null) {
                addFeature(startFeature);
            }
        }
        super.preConfigure();
    }

    /**
     * Returns the icon drawn on the canvas.
     *
     * @return The icon
     */
    public SkyIcon getIcon() {
        return icon;
    }

    /**
     * Sets the icon drawn on the canvas; read when the client script is rendered.
     *
     * @param icon
     * 		The icon
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setIcon(SkyIcon icon) {
        this.icon = icon;
        return (J) this;
    }

    /**
     * The options of the skycon feature (colour and resize hack).
     *
     * @return The options, never null while the default feature is in place
     */
    @Override
    public SkyconOptions<?> getOptions() {
        return feature.getOptions();
    }

    /**
     * Returns the feature that draws the icon.
     *
     * @return The feature
     */
    public SkyconFeature getFeature() {
        return feature;
    }

    /**
     * Replaces the feature that draws the icon; the previous feature is removed from the canvas so only one draws. Takes effect when the component is configured for rendering.
     *
     * @param feature
     * 		The new feature
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setFeature(SkyconFeature feature) {
        if (this.feature != null) {
            getFeatures().remove(this.feature);
        }
        this.feature = feature;
        return (J) this;
    }

    /**
     * Returns the feature that starts the animation.
     *
     * @return The start feature
     */
    public SkyconStartFeature getStartFeature() {
        return startFeature;
    }

    /**
     * Replaces the feature that starts the animation; the previous feature is removed from the canvas. Takes effect when the component is configured for rendering.
     *
     * @param startFeature
     * 		The new start feature
     *
     * @return Always this object
     */
    @SuppressWarnings("unchecked")
    public J setStartFeature(SkyconStartFeature startFeature) {
        if (this.startFeature != null) {
            getFeatures().remove(this.startFeature);
        }
        this.startFeature = startFeature;
        return (J) this;
    }
}
