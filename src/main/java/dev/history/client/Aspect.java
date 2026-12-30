package dev.history.client;

public enum Aspect {
    OFF("Выкл", 0f),
    R4_3("4:3", 4f / 3f),
    R16_10("16:10", 16f / 10f),
    R16_9("16:9", 16f / 9f);

    public static Aspect current = OFF;

    public final String title;
    public final float ratio;

    Aspect(String title, float ratio) {
        this.title = title;
        this.ratio = ratio;
    }

    public static void next() {
        current = values()[(current.ordinal() + 1) % values().length];
    }
}
