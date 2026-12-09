package com.wizardon007.refinedsfp.util;

import net.minecraft.core.Direction;

public enum SideMode {
    NONE("None", 0xFF7A7A7A),
    INPUT("Input", 0xFF2B65EC),
    OUTPUT("Output", 0xFFE67E22),
    BOTH("In/Out", 0xFF9B59B6);

    public final String label;
    public final int color;

    SideMode(String label, int color) {
        this.label = label;
        this.color = color;
    }

    public SideMode next() {
        return values()[(this.ordinal() + 1) % values().length];
    }

    public boolean allowsInput() {
        return this == INPUT || this == BOTH;
    }

    public boolean allowsOutput() {
        return this == OUTPUT || this == BOTH;
    }

    public static SideMode byId(int id) {
        SideMode[] vals = values();
        return (id >= 0 && id < vals.length) ? vals[id] : NONE;
    }

    /**
     * Converts a world Direction into a relative side index (0=Front, 1=Back, 2=Left, 3=Right, 4=Top, 5=Bottom)
     * given the machine's horizontal facing direction.
     */
    public static int toRelativeIndex(Direction worldSide, Direction facing) {
        if (worldSide == Direction.UP) return 4;
        if (worldSide == Direction.DOWN) return 5;
        if (worldSide == facing) return 0;
        if (worldSide == facing.getOpposite()) return 1;
        if (worldSide == facing.getClockWise()) return 2; // Machine's left when facing it
        return 3; // Machine's right when facing it
    }

    /**
     * Converts a relative side index (0..5) back into a world Direction.
     */
    public static Direction toWorldDirection(int relIndex, Direction facing) {
        return switch (relIndex) {
            case 0 -> facing;
            case 1 -> facing.getOpposite();
            case 2 -> facing.getClockWise();
            case 3 -> facing.getCounterClockWise();
            case 4 -> Direction.UP;
            case 5 -> Direction.DOWN;
            default -> facing;
        };
    }
}
