package com.example.holeinthewall;

public enum GameModeType {
    KLASYCZNY("Klasyczny", 9, 6, 0, false),
    TURBO("Turbo", 12, 6, 1, false),
    ENDLESS("Przetrwanie (Endless)", -1, 5, 1, false),
    HARDCORE("Hardcore Kształtów", 10, 5, 0, true);

    public final String displayName;
    public final int targetWalls;
    public final int startMoveIntervalTicks;
    public final int speedUpEveryWalls;
    public final boolean hardShapesOnly;

    GameModeType(String displayName, int targetWalls, int startMoveIntervalTicks, int speedUpEveryWalls, boolean hardShapesOnly) {
        this.displayName = displayName;
        this.targetWalls = targetWalls;
        this.startMoveIntervalTicks = startMoveIntervalTicks;
        this.speedUpEveryWalls = speedUpEveryWalls;
        this.hardShapesOnly = hardShapesOnly;
    }

    public static GameModeType fromString(String name) {
        for (GameModeType mode : values()) {
            if (mode.name().equalsIgnoreCase(name)) {
                return mode;
            }
        }
        return KLASYCZNY;
    }
}
