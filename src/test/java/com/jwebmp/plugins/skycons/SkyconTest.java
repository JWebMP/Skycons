package com.jwebmp.plugins.skycons;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.skycons.configurator.SkyconPageConfigurator;
import com.jwebmp.plugins.skycons.configurator.SkyconSetupFeature;
import com.jwebmp.plugins.skycons.configurator.SkyconStartFeature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the plugin against the skycons npm package it declares. The fixture {@code skycons-icons.txt} is produced by
 * {@code src/tools/extract_skycons_icons.py} from that package and records its drawing functions and whether its script
 * registers the global {@code Skycons} (the Angular build loads it as a classic script).
 */
class SkyconTest {

    private static final Set<String> drawings = new HashSet<>();
    private static String fixturePackage;
    private static boolean globalScript;

    private final String defaultColour = SkyconPageConfigurator.getColour();

    @AfterEach
    void restoreColour() {
        SkyconPageConfigurator.setColour(defaultColour);
    }

    @BeforeAll
    static void loadFixture() {
        try (var in = SkyconTest.class.getResourceAsStream("/skycons-icons.txt")) {
            assertNotNull(in, "skycons-icons.txt fixture is missing; run src/tools/extract_skycons_icons.py");
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (line.startsWith("# package ")) {
                    fixturePackage = line.substring("# package ".length()).trim();
                } else if (line.startsWith("# global-script ")) {
                    globalScript = Boolean.parseBoolean(line.substring("# global-script ".length()).trim());
                } else if (!line.isBlank() && !line.startsWith("#")) {
                    drawings.add(line.trim());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String html(Skycon<?> icon) {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        page.add(new DivSimple<>().add(icon));
        return page.toString(true);
    }

    @Test
    void declaresTheNpmPackageAndScriptTheFixtureWasGeneratedFrom() {
        TsDependency dependency = SkyconPageConfigurator.class.getAnnotation(TsDependency.class);
        NgScript script = SkyconPageConfigurator.class.getAnnotation(NgScript.class);
        assertEquals(dependency.value() + " 1.0.0", fixturePackage);
        assertEquals("^1.0.0", dependency.version());
        assertEquals("node_modules/" + dependency.value() + "/skycons.js", script.value());
        assertTrue(globalScript, "the declared script is loaded as a classic script, so it must register the global Skycons"
                + " (the CommonJS 'skycons' package does not)");
    }

    @Test
    void everyIconIsADrawingFunctionOfThePackageAndEveryDrawingHasAnIcon() {
        Set<String> mapped = new HashSet<>();
        for (SkyIcon icon : SkyIcon.values()) {
            // the library resolves a string by upper casing it and turning dashes into underscores
            String drawing = icon.toString().toUpperCase().replace('-', '_');
            assertTrue(drawings.contains(drawing), icon + " has no drawing function in " + fixturePackage);
            mapped.add(drawing);
        }
        assertEquals(drawings, mapped);
        assertEquals("partly-cloudy-day", SkyIcon.Partly_Cloudy_Day.toString());
    }

    @Test
    void aSkyconRendersACanvasAndItsClientScript() {
        Skycon<?> icon = new Skycon<>("icon1", 60, SkyIcon.Partly_Cloudy_Day);
        String html = html(icon);
        assertTrue(html.contains("<canvas"), html);
        assertTrue(html.contains("id=\"icon1\""), html);
        assertTrue(html.contains("width=\"60\""), html);
        assertTrue(html.contains("height=\"60\""), html);

        String js = icon.renderJavascript().toString();
        assertTrue(js.contains("window.skycons = window.skycons || new Skycons({\"color\": \"black\"});"), js);
        assertTrue(js.contains("window.skycons.add(\"icon1\", 'partly-cloudy-day');"), js);
        assertTrue(js.contains("window.skycons.play();"), js);
        assertTrue(js.indexOf("new Skycons(") < js.indexOf(".add(") && js.indexOf(".add(") < js.indexOf(".play()"),
                "the instance must exist before icons are added and the animation starts last: " + js);
    }

    @Test
    void changingTheIconChangesTheEmittedName() {
        Skycon<?> icon = new Skycon<>("icon2", 40, SkyIcon.Clear_Day);
        assertSame(icon, icon.setIcon(SkyIcon.Rain));
        assertEquals(SkyIcon.Rain, icon.getIcon());
        String js = icon.renderJavascript().toString();
        assertTrue(js.contains("window.skycons.add(\"icon2\", 'rain');"), js);
        assertFalse(js.contains("clear-day"), js);
    }

    @Test
    void theColourComesFromTheOptionsOrThePageWideDefault() {
        SkyconPageConfigurator.setColour("steelblue");
        assertEquals("steelblue", SkyconPageConfigurator.getColour());
        Skycon<?> byDefault = new Skycon<>("a", 30, SkyIcon.Snow);
        assertTrue(byDefault.renderJavascript().toString().contains("{\"color\": \"steelblue\"}"));

        Skycon<?> own = new Skycon<>("b", 30, SkyIcon.Snow);
        assertSame(own.getOptions(), own.getOptions());
        own.getOptions().setColour("pink").setResizeClear(true);
        assertEquals("pink", own.getOptions().getColour());
        assertEquals(Boolean.TRUE, own.getOptions().getResizeClear());
        String js = own.renderJavascript().toString();
        assertTrue(js.contains("new Skycons({\"color\": \"pink\", \"resizeClear\": true});"), js);
        assertFalse(js.contains("steelblue"), js);
    }

    @Test
    void aColourWithQuotesCannotBreakOutOfTheScriptString() {
        Skycon<?> icon = new Skycon<>("c", 30, SkyIcon.Fog);
        icon.getOptions().setColour("red\"});alert(1);//");
        String js = icon.renderJavascript().toString();
        assertTrue(js.contains("\"color\": \"red\\\"});alert(1);//\""), js);
    }

    @Test
    void featuresCanBeReplacedWithoutLeavingTheOldOneRendering() {
        Skycon<?> icon = new Skycon<>("d", 30, SkyIcon.Wind);
        SkyconFeature replacement = new SkyconFeature(icon);
        replacement.getOptions().setColour("gold");
        assertSame(icon, icon.setFeature(replacement));
        assertSame(replacement, icon.getFeature());
        SkyconStartFeature start = new SkyconStartFeature();
        assertSame(icon, icon.setStartFeature(start));
        assertSame(start, icon.getStartFeature());

        String js = icon.renderJavascript().toString();
        assertTrue(js.contains("\"color\": \"gold\""), js);
        assertEquals(1, js.split("window.skycons.add\\(", -1).length - 1, js);
        assertEquals(1, js.split("window.skycons.play\\(", -1).length - 1, js);
    }

    @Test
    void theSetupFeatureCreatesTheInstanceWithThePageColour() {
        SkyconPageConfigurator.setColour("tomato");
        var feature = new SkyconSetupFeature();
        Skycon<?> icon = new Skycon<>("e", 30, SkyIcon.Cloudy);
        icon.addFeature(feature);
        String js = icon.renderJavascript().toString();
        assertTrue(js.contains("new Skycons({\"color\": \"tomato\"})"), js);
        assertEquals(Integer.MIN_VALUE, feature.getSortOrder());
    }

    @Test
    void theConfiguratorIsProvidedByTheModuleAndLeavesThePageAlone() {
        SkyconPageConfigurator configurator = new SkyconPageConfigurator();
        Page<?> page = new Page<>();
        assertSame(page, configurator.configure(page));
        assertTrue(configurator.enabled());
        var descriptor = SkyconPageConfigurator.class.getModule().getDescriptor();
        assertNotNull(descriptor, "the plugin must run as a named JPMS module");
        assertTrue(descriptor.provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .anyMatch(p -> p.providers().contains(SkyconPageConfigurator.class.getName())));
    }
}
