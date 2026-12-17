package dev.zenith.module;

public enum Category {
    MOVEMENT("Movement"),
    VISUALS("Visuals"),
    MISC("Misc"),
    HUD("HUD");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
