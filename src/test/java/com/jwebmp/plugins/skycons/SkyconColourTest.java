package com.jwebmp.plugins.skycons;

import com.jwebmp.plugins.skycons.configurator.SkyconPageConfigurator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One {@code Skycons} instance draws every canvas in one colour, so an icon with a colour of its own needs a drawing function of
 * its own. The browser spec {@code skycons.spec.mjs} proves in Chrome that every icon is drawn in its colour; these tests keep
 * the emitted script.
 */
class SkyconColourTest {

    private final String defaultColour = SkyconPageConfigurator.getColour();

    @AfterEach
    void restoreColour() {
        SkyconPageConfigurator.setColour(defaultColour);
    }

    @Test
    void anIconWithItsOwnColourIsGivenADrawingFunctionInThatColour() {
        Skycon<?> icon = new Skycon<>("red", 30, SkyIcon.Partly_Cloudy_Day);
        icon.getOptions().setColour("red");
        String js = icon.renderJavascript().toString();
        assertTrue(js.contains("window.skycons.add(\"red\", 'partly-cloudy-day');"), js);
        assertTrue(js.contains("window.skycons.color !== \"red\""), js);
        assertTrue(js.contains("window.skycons.set(\"red\", function (ctx, t) { Skycons.PARTLY_CLOUDY_DAY(ctx, t, \"red\"); });"), js);
    }

    @Test
    void theGuardUsesThePageColourWhenTheIconHasNoOptionOfItsOwn() {
        SkyconPageConfigurator.setColour("tomato");
        String js = new Skycon<>("page", 30, SkyIcon.Snow).renderJavascript().toString();
        assertTrue(js.contains("window.skycons.color !== \"tomato\""), js);
        assertTrue(js.contains("Skycons.SNOW(ctx, t, \"tomato\")"), js);
    }

    @Test
    void anIconWithoutAnIconGetsNoDrawingFunction() {
        String js = new Skycon<>("none", 30, null).renderJavascript().toString();
        assertFalse(js.contains("function (ctx, t)"), js);
        assertFalse(js.contains("Skycons.NULL"), js);
    }

    @Test
    void theColourInTheGuardIsEscapedLikeTheOneInTheOptions() {
        Skycon<?> icon = new Skycon<>("q", 30, SkyIcon.Fog);
        icon.getOptions().setColour("red\"});alert(1);//");
        String js = icon.renderJavascript().toString();
        assertFalse(js.contains("\"red\"});alert"), js);
    }
}
