package io.mchill.day2;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<Character> input = Input.readCharList(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Integer part1(List<Character> input) {
        String pattern = "roygbv";
        Character cur = 'r';
        Integer distance = 0;

        for (Character waypoint : input) {
            distance += (pattern.indexOf(waypoint) - pattern.indexOf(cur) + 5) % pattern.length() + 1;
            cur = waypoint;
        }

        return distance;
    }

    private static Integer part2(List<Character> input) {
        List<Character> newInput = new ArrayList<Character>();

        for (Character waypoint : "rvbgyo".toCharArray()) {
            newInput.addAll(Collections.nCopies(Collections.frequency(input, waypoint), waypoint));
        }

        return part1(newInput);
    }
}
