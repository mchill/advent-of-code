package io.mchill.day8;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<String> input = Input.readStringList(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static String part1(List<String> input) {
        String seed = input.get(0).split(": ")[1];
        Integer start = Integer.parseInt(input.get(1).split(": ")[1]);
        Integer length = Integer.parseInt(input.get(2).split(": ")[1]);

        for (Integer n = 1; seed.length() < start + length - 1; n++) {
            seed += new StringBuilder(seed.substring(n - 1, 2 * n - 1)).reverse().toString();
        }

        return seed.substring(start - 1, start + length - 1);
    }

    private static String part2(List<String> input) {
        String seed = input.get(0).split(": ")[1];
        Long start = 100000000000000l + Integer.parseInt(input.get(1).split(": ")[1]);
        Integer length = Integer.parseInt(input.get(2).split(": ")[1]);

        Long seedLength = (long) seed.length();
        Integer n = 0;
        while (seedLength < start + length - 1) {
            n++;
            seedLength += n;
        }

        seedLength -= n;

        Map<Long, Integer> indexMap = new HashMap<Long, Integer>();
        for (Integer i = 0; i < n; i++) {
            indexMap.put(seedLength + i + 1, n + (n - i - 1));
        }

        for (Integer i = 1; seed.length() < 2 * n; i++) {
            seed += new StringBuilder(seed.substring(i - 1, 2 * i - 1)).reverse().toString();
        }

        final String finalSeed = seed;

        String password = IntStream.rangeClosed(1, length)
                .mapToObj(i -> String.valueOf(finalSeed.charAt(indexMap.get(start + i))))
                .collect(Collectors.joining());

        return password;
    }
}
