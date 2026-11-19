package de.itsgraphax.hiddenLife.misc.text;

import net.kyori.adventure.text.Component;

import static de.itsgraphax.hiddenLife.HiddenLife.hlp;

public class Notifs {
    public static Component makeNotif(NotifType type, Component text) {
        return makeNotif(type.getColor(), type.getIcon(), hlp.rt.serialize(text));
    }

    public static Component makeNotif(NotifType type, String text) {
        return makeNotif(type.getColor(), type.getIcon(), text);
    }

    public static Component makeNotif(String color, String icon, String text) {
        return hlp.rt.parse(String.format("%s%s %s", color, icon, text));
    }
}
