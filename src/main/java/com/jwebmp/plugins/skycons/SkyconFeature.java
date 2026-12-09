package com.jwebmp.plugins.skycons;

import com.jwebmp.core.Feature;
import com.jwebmp.plugins.skycons.configurator.SkyconPageConfigurator;

/**
 * The client feature of a {@link Skycon}: makes sure the page-wide {@code Skycons} instance exists (created with the
 * colour and resize options of the first icon rendered) and adds the icon's canvas to it.
 * <p>
 * The instance is shared through {@code window.skycons}; its {@code color} option comes from this feature's
 * {@link SkyconOptions#getColour() options}, falling back to {@link SkyconPageConfigurator#getColour()}. An icon whose
 * colour differs from the shared instance's is drawn in its own colour; the {@code resizeClear} option is a property of the
 * shared instance and follows the first icon rendered.
 */
public class SkyconFeature extends Feature<SkyconFeature, SkyconOptions<?>, SkyconFeature> {

    /**
     * Creates the feature for a canvas with empty options.
     *
     * @param component The canvas the icon is drawn on
     */
    public SkyconFeature(Skycon<?> component) {
        super("SkyconFeature", component);
        setSortOrder(Integer.MAX_VALUE - 100);
        setOptions(new SkyconOptions<>());
    }

    /**
     * The constructor options of the shared {@code Skycons} instance, in the form the library reads
     * ({@code color} and, when set, {@code resizeClear}).
     *
     * @return a JavaScript object literal
     */
    String clientOptions() {
        SkyconOptions<?> options = getOptions();
        StringBuilder sb = new StringBuilder("{\"color\": \"").append(escape(effectiveColour())).append('"');
        if (options != null && options.getResizeClear() != null) {
            sb.append(", \"resizeClear\": ").append(options.getResizeClear());
        }
        return sb.append('}').toString();
    }

    /**
     * The colour this canvas is drawn in: its own option, otherwise the page-wide default.
     */
    private String effectiveColour() {
        SkyconOptions<?> options = getOptions();
        return options == null || options.getColour() == null ? SkyconPageConfigurator.getColour() : options.getColour();
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /**
     * Creates the shared instance when absent and adds this canvas to it with the configured icon.
     * <p>
     * A {@code Skycons} instance draws every canvas in one colour. When this canvas wants a colour other than the one the
     * shared instance was created with (an earlier icon had a different colour option), the canvas is given a drawing
     * function of its own in the wanted colour; without that the colour option of every icon after the first would be
     * silently ignored.
     */
    @Override
    protected void assignFunctionsToComponent() {
        String id = getComponent().asBase().getID();
        addQuery("window.skycons = window.skycons || new Skycons(" + clientOptions() + ");");
        addQuery("window.skycons.add(\"" + id + "\", '" + getComponent().getIcon() + "');");
        if (getComponent().getIcon() != null) {
            String colour = escape(effectiveColour());
            String drawing = "Skycons." + getComponent().getIcon().name().toUpperCase();
            addQuery("if (window.skycons.color !== \"" + colour + "\" && typeof " + drawing + " === 'function') { window.skycons.set(\""
                    + id + "\", function (ctx, t) { " + drawing + "(ctx, t, \"" + colour + "\"); }); }");
        }
    }

    /**
     * The canvas this feature draws on.
     *
     * @return the owning skycon
     */
    @Override
    public Skycon<?> getComponent() {
        return (Skycon<?>) super.getComponent();
    }

    /**
     * Sets the canvas this feature draws on.
     *
     * @param component The canvas
     * @return this feature
     */
    public SkyconFeature setComponent(Skycon<?> component) {
        return super.setComponent(component);
    }
}
