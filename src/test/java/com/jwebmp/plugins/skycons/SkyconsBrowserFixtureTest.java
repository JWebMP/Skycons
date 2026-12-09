package com.jwebmp.plugins.skycons;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.skycons.configurator.SkyconPageConfigurator;
import com.jwebmp.testing.BrowserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test). The head loads the script the configurator declares with
 * {@code @NgScript}, the npm dependency is its {@code @TsDependency} package and the page script is the one the plugin's
 * features render.
 */
class SkyconsBrowserFixtureTest {

    static String page(Page<?> page) {
        StringBuilder head = new StringBuilder();
        for (NgScript script : Arrays.stream(SkyconPageConfigurator.class.getAnnotationsByType(NgScript.class))
                .sorted(Comparator.comparingInt(NgScript::sortOrder)).toList()) {
            assertTrue(script.value().startsWith("node_modules/"), script.value());
            head.append("<script src=\"/").append(script.value()).append("\"></script>\n");
        }
        // Page renders an empty head after the body; the scripts must precede the page script, so they get a head of their own up front
        return page.toString(true).replace("<html>", "<html><head>" + head + "</head>")
                .replace("</body>", "<script>" + page.renderJavascript() + "</script></body>");
    }

    static Map<String, String> declaredDependencies() {
        Map<String, String> deps = new TreeMap<>();
        for (TsDependency d : SkyconPageConfigurator.class.getAnnotationsByType(TsDependency.class)) {
            deps.put(d.value(), d.version());
        }
        assertFalse(deps.isEmpty(), "the configurator declares no npm package");
        return deps;
    }

    private static Page<?> newPage() {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        return page;
    }

    @Test
    @DisplayName("Every SkyIcon on one page")
    void everyIcon() {
        Page<?> page = newPage();
        DivSimple<?> all = new DivSimple<>();
        all.setID("all");
        for (SkyIcon icon : SkyIcon.values()) {
            all.add(new Skycon<>("sky-" + icon.name(), 64, icon));
        }
        page.getBody().add(all);
        BrowserFixture.write("skycons-all", page(page), declaredDependencies());
    }

    @Test
    @DisplayName("Icons with their own colours, the page default and an invalid icon")
    void colours() {
        Page<?> page = newPage();
        DivSimple<?> div = new DivSimple<>();
        div.setID("colours");
        Skycon<?> red = new Skycon<>("red", 64, SkyIcon.Rain);
        red.getOptions().setColour("rgb(255, 0, 0)");
        Skycon<?> blue = new Skycon<>("blue", 64, SkyIcon.Snow);
        blue.getOptions().setColour("rgb(0, 0, 255)");
        Skycon<?> byDefault = new Skycon<>("default", 64, SkyIcon.Clear_Day);
        Skycon<?> green = new Skycon<>("green", 64, SkyIcon.Wind);
        green.getOptions().setColour("rgb(0, 128, 0)");
        for (Skycon<?> s : java.util.List.of(red, blue, byDefault, green)) {
            div.add(s);
        }
        page.getBody().add(div);
        BrowserFixture.write("skycons-colours", page(page), declaredDependencies());
    }

    @Test
    @DisplayName("Sizes, resize option, missing icon and accessibility attributes")
    void variants() {
        Page<?> page = newPage();
        DivSimple<?> div = new DivSimple<>();
        div.setID("variants");
        Skycon<?> tiny = new Skycon<>("tiny", 16, SkyIcon.Cloudy);
        tiny.getOptions().setResizeClear(true);
        Skycon<?> large = new Skycon<>("large", 200, SkyIcon.Cloudy);
        Skycon<?> missing = new Skycon<>("missing", 64, null);
        Skycon<?> labelled = new Skycon<>("labelled", 64, SkyIcon.Fog);
        labelled.addAttribute("role", "img");
        labelled.addAttribute("aria-label", "Foggy");
        Skycon<?> decorative = new Skycon<>("decorative", 64, SkyIcon.Fog);
        decorative.addAttribute("aria-hidden", "true");
        for (Skycon<?> s : java.util.List.of(tiny, large, missing, labelled, decorative)) {
            div.add(s);
        }
        page.getBody().add(div);
        BrowserFixture.write("skycons-variants", page(page), declaredDependencies());
    }
}
