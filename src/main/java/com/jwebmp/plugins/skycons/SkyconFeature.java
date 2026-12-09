package com.jwebmp.plugins.skycons;

import com.jwebmp.core.Feature;
import com.jwebmp.plugins.skycons.configurator.SkyconPageConfigurator;

/**
 * The client feature of a {@link Skycon}: makes sure the page-wide {@code Skycons} instance exists (created with the
 * colour and resize options of the first icon rendered) and adds the icon's canvas to it.
 * <p>
 * The instance is shared through {@code window.skycons}; its {@code color} option comes from this feature's
 * {@link SkyconOptions#getColour() options}, falling back to {@link SkyconPageConfigurator#getColour()}.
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
        String colour = options == null || options.getColour() == null
                ? SkyconPageConfigurator.getColour()
                : options.getColour();
        StringBuilder sb = new StringBuilder("{\"color\": \"").append(colour.replace("\\", "\\\\").replace("\"", "\\\"")).append('"');
        if (options != null && options.getResizeClear() != null) {
            sb.append(", \"resizeClear\": ").append(options.getResizeClear());
        }
        return sb.append('}').toString();
    }

    /**
     * Creates the shared instance when absent and adds this canvas to it with the configured icon.
     */
    @Override
    protected void assignFunctionsToComponent() {
        addQuery("window.skycons = window.skycons || new Skycons(" + clientOptions() + ");");
        addQuery("window.skycons.add(\"" + getComponent().asBase().getID() + "\", '" + getComponent().getIcon() + "');");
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
