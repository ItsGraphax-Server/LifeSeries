package de.itsgraphax.lifeSeries.misc.text;

import net.kyori.adventure.text.Component;

import static de.itsgraphax.lifeSeries.LifeSeries.lsp;

public class Notifs {
    public static Component create(NotifType type, Component text) {
        return create(type.getColor(), type.getIcon(), lsp.rt.serialize(text));
    }

    public static Component create(NotifType type, String text) {
        return create(type.getColor(), type.getIcon(), text);
    }

    public static Component create(String color, String icon, String text) {
        return lsp.rt.parse(String.format("%s%s %s", color, icon, text));
    }
}
