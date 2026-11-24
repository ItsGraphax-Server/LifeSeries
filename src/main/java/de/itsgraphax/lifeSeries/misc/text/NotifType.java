package de.itsgraphax.lifeSeries.misc.text;

public enum NotifType {
    COMMAND_SUCCESS("<✔>", "<green>"),
    COMMAND_ERROR("<✖>", "<red>"),
    PAUSE_STATUS("[⌛]", "<yellow>"),
    LOCKED("(\uD83D)", "<red>"),
    MINING("(⛏)", "<yellow>");


    private final String icon;
    private final String color;

    NotifType(String icon, String color) {
        this.icon = icon;
        this.color = color;
    }

    public String getIcon() {
        return icon;
    }

    public String getColor() {
        return color;
    }
}
