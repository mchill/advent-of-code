package io.mchill.day4;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<String> input = Input.readStringList(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Integer part1(List<String> input) {
        Integer instructions = 0;
        for (String barcode : input) {
            instructions += solve(barcode);
        }
        return instructions;
    }

    private static Integer part2(List<String> input) {
        String barcode = String.join("", input);
        return solve(barcode);
    }

    private static Integer solve(String barcode) {
        loop: for (Integer patternLength = 1; patternLength <= barcode.length(); patternLength++) {
            for (Integer pos = 0; pos < patternLength; pos++) {
                Set<Character> characters = new HashSet<Character>();
                for (Integer offset = 0; pos + offset < barcode.length(); offset += patternLength) {
                    characters.add(barcode.charAt(pos + offset));
                }
                characters.remove('?');
                if (characters.size() > 1) {
                    continue loop;
                }
            }
            return patternLength;
        }
        return 0;
    }
}
