package com.example.holeinthewall;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WallShapes {
    private static final List<boolean[][]> EASY_SHAPES = new ArrayList<>();
    private static final List<boolean[][]> HARD_SHAPES = new ArrayList<>();

    static {
        // --- KSZTALTY LATWE (14 wzorow) ---
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "##.##",
            "##.##",
            "##.##"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "..###",
            "..###",
            "..###"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "###..",
            "###..",
            "###.."
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "#...#",
            "#...#"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "##.##",
            "##.##"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "###..",
            "###.."
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "..###",
            "..###"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            ".###.",
            ".###.",
            ".###."
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            ".###.",
            ".###."
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#..##",
            "#..##",
            "#..##"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "##..#",
            "##..#",
            "##..#"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "#..##",
            "#..##"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "##..#",
            "##..#"
        }));
        EASY_SHAPES.add(createPattern(new String[]{
            "#####",
            ".##..",
            ".##..",
            ".##.."
        }));

        // --- KSZTALTY TRUDNE / WŁASNE KOMBINACJE (18 wzorow) ---
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "#####",
            "#...#"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#...#",
            "#...#",
            "#####"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "#.###",
            "#.###"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "###.#",
            "###.#",
            "#####"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "####.",
            "####."
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            ".####",
            ".####"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "##.##",
            "###..",
            "###.."
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "##.##",
            "..###",
            "..###"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#..##",
            "#####",
            "##..#"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "##..#",
            "#####",
            "#..##"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "##.#.",
            "##.#."
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            ".#.##",
            ".#.##"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "####.",
            "#####",
            ".####"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            ".####",
            "#####",
            "####."
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#.#.#",
            "#####",
            "#...#"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "#####",
            "#.#.#",
            "#.#.#"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "###..",
            "###.#",
            "###.#"
        }));
        HARD_SHAPES.add(createPattern(new String[]{
            "#####",
            "..###",
            "#.###",
            "#.###"
        }));
    }

    public static List<boolean[][]> createShuffledDeck(Random random, boolean hardOnly) {
        List<boolean[][]> deck = new ArrayList<>();
        if (hardOnly) {
            deck.addAll(HARD_SHAPES);
        } else {
            deck.addAll(EASY_SHAPES);
            deck.addAll(HARD_SHAPES);
        }
        Collections.shuffle(deck, random);
        return deck;
    }

    public static boolean[][] getRandomShape(Random random, boolean hardOnly) {
        List<boolean[][]> pool = hardOnly ? HARD_SHAPES : new ArrayList<>();
        if (!hardOnly) {
            pool.addAll(EASY_SHAPES);
            pool.addAll(HARD_SHAPES);
        }
        return pool.get(random.nextInt(pool.size()));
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
