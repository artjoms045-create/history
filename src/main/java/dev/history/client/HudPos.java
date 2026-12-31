package dev.history.client;

public enum HudPos {
    WATERMARK("Ватермарка", 160, 17),
    COORDS("Координаты", 100, 17),
    ARMOR("Armor HUD", 72, 16),
    TARGET("Target HUD", 140, 44),
    EFFECTS("Список зелий", 110, 28),
    COUNTER("Счётчик", 124, 20);

    public final String title;
    public int width;
    public int height;
    // смещение от стандартного места
    public int dx, dy;

    HudPos(String title, int width, int height) {
        this.title = title;
        this.width = width;
        this.height = height;
    }

    private int baseX(int screenW) {
        return switch (this) {
            case WATERMARK, COORDS, EFFECTS, COUNTER -> 6;
            case ARMOR -> screenW / 2 + 10;
            case TARGET -> screenW / 2 + 20;
        };
    }

    private int baseY(int screenH) {
        return switch (this) {
            case WATERMARK -> 6;
            case COORDS -> 26;
            case ARMOR -> screenH - 72;
            case TARGET -> screenH / 2 + 20;
            case EFFECTS -> 48;
            case COUNTER -> screenH / 2 + 50;
        };
    }

    public int x(int screenW) {
        return Math.max(0, Math.min(baseX(screenW) + dx, screenW - width));
    }

    public int y(int screenH) {
        return Math.max(0, Math.min(baseY(screenH) + dy, screenH - height));
    }

    public void moveTo(int x, int y, int screenW, int screenH) {
        dx = Math.max(0, Math.min(x, screenW - width)) - baseX(screenW);
        dy = Math.max(0, Math.min(y, screenH - height)) - baseY(screenH);
    }
}
