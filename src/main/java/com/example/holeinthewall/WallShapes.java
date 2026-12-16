package com.example.holeinthewall;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WallShapes {
    public static boolean[][] getRandomShape(Random random, boolean hardOnly) {
        List<boolean[][]> easyShapes = new ArrayList<>();
        List<boolean[][]> hardShapes = new ArrayList<>();

        easyShapes.add(createPattern(new String[]{
            "#####",
            "##.##",
            "##.##",
            "##.##"
        }));

        easyShapes.add(createPattern(new String[]{
            "#####",
            "..###",
            "..###",
            "..###"
        }));

        easyShapes.add(createPattern(new String[]{
            "#####",
            "###..",
            "###..",
            "###.."
        }));

        hardShapes.add(createPattern(new String[]{
            "#####",
            "#####",
            "#####",
            "#...#"
        }));

        hardShapes.add(createPattern(new String[]{
            "#####",
            "#...#",
            "#...#",
            "#####"
        }));

        hardShapes.add(createPattern(new String[]{
            "#####",
            "#####",
            "#.###",
            "#.###"
        }));

        hardShapes.add(createPattern(new String[]{
            "#####",
            "###.#",
            "###.#",
            "#####"
        }));

        if (hardOnly) {
            return hardShapes.get(random.nextInt(hardShapes.size()));
        }

        List<boolean[][]> all = new ArrayList<>(easyShapes);
        all.addAll(hardShapes);
        return all.get(random.nextInt(all.size()));
    }

    private static boolean[][] createPattern(String[] rowsTopToBottom) {
        boolean[][] grid = new boolean[5][4];
        for (int row = 0; row < 4; row++) {
            int y = 3 - row;
            String line = rowsTopToBottom[row];
            for (int x = 0; x < 5; x++) {
                grid[x][y] = line.charAt(x) == '#';
            }
        }
        return grid;
    }
}
