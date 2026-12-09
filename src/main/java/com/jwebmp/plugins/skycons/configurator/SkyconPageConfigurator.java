package com.jwebmp.plugins.skycons.configurator;

import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;

/**
 * Page configurator for Skycons: registers the global-script build of the Skycons library from npm ({@code @foxythemes/skycons},
 * the canonical {@code skycons} package is a CommonJS module that cannot be loaded as a page script).
 */
@PluginInformation(
        pluginName = "Skycons",
        pluginUniqueName = "skycons",
        pluginDescription = "Skycons — animated weather glyphs rendered on HTML5 Canvas elements.",
        pluginVersion = "1.0.0",
        pluginDependancyUniqueIDs = "",
        pluginCategories = "icons, weather, canvas",
        pluginSubtitle = "Animated weather icons for Canvas",
        pluginGitUrl = "https://github.com/JWebMP/JWebMP",
        pluginSourceUrl = "https://darkskyapp.github.io/skycons/",
        pluginWikiUrl = "https://github.com/JWebMP/JWebMP/wiki",
        pluginOriginalHomepage = "https://darkskyapp.github.io/skycons/",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/skycons",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2026/05/09",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "skycons",
        pluginModuleName = "com.jwebmp.plugins.skycons",
        pluginStatus = PluginStatus.Released)
@TsDependency(value = "@foxythemes/skycons", version = "^1.0.0")
@NgScript("node_modules/@foxythemes/skycons/skycons.js")
@SuppressWarnings("unused")
public class SkyconPageConfigurator implements IPageConfigurator<SkyconPageConfigurator> {
    /**
     * Field colour
     */
    private static String colour = "black";

    /**
     * Creates the configurator; instantiated by the service loader.
     */
    public SkyconPageConfigurator() {
        // No Config Required
    }

    /**
     * Returns the page-wide default colour of the skycons.
     *
     * @return the CSS colour, black unless changed
     */
    public static String getColour() {
        return SkyconPageConfigurator.colour;
    }

    /**
     * Sets the page-wide default colour of the skycons, used when an icon's own options set none.
     *
     * @param colour
     * 		a CSS colour
     */
    public static void setColour(String colour) {
        SkyconPageConfigurator.colour = colour;
    }

    /**
     * Leaves the page untouched; the dependency and script are contributed by the class annotations.
     *
     * @param page the page being configured
     * @return the same page
     */
    @Override
    public IPage<?> configure(IPage<?> page) {
        return page;
    }

    /**
     * Always enabled.
     *
     * @return true
     */
    @Override
    public boolean enabled() {
        return true;
    }
}
