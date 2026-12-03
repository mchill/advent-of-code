package io.mchill.day3;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<List<Character>> input = Input.read2DCharList(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Integer part1(List<List<Character>> input) {
        return solve(input, true);
    }

    private static Integer part2(List<List<Character>> input) {
        return solve(input, false);
    }

    private static Integer solve(List<List<Character>> input, Boolean orthogonal) {
        HashSet<String> trees = new HashSet<String>();

        for (Integer y = 0; y < input.size(); y++) {
            for (Integer x = 0; x < input.get(y).size(); x++) {
                if (input.get(y).get(x) == '#') {
                    trees.add(x + "," + y);
                }
            }
        }

        Integer squares = 0;

        for (String t1 : trees) {
            for (String t2 : trees) {
                if (t1.equals(t2)) {
                    continue;
                }

                Integer x1 = Integer.parseInt(t1.split(",")[0]);
                Integer y1 = Integer.parseInt(t1.split(",")[1]);
                Integer x2 = Integer.parseInt(t2.split(",")[0]);
                Integer y2 = Integer.parseInt(t2.split(",")[1]);

                Integer xDiff = x2 - x1;
                Integer yDiff = y2 - y1;

                if (orthogonal && xDiff != 0 && yDiff != 0) {
                    continue;
                }

                String t3 = (x1 - yDiff) + "," + (y1 + xDiff);
                String t4 = (x2 - yDiff) + "," + (y2 + xDiff);

                if (trees.contains(t3) && trees.contains(t4)) {
                    squares++;
                }
            }
        }

        return squares / 4;
    }
}
