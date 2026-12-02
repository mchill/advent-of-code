package io.mchill.day1;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<Integer> input = Input.readIntegerList(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Integer part1(List<Integer> input) {
        return solve(input, Comparator.reverseOrder());
    }

    private static Integer part2(List<Integer> input) {
        return solve(input, Comparator.naturalOrder());
    }

    private static Integer solve(List<Integer> input, Comparator<Long> comparator) {
        return input.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet()
                .stream()
                .sorted(Entry.comparingByValue(comparator))
                .limit(3)
                .map(Entry::getKey)
                .reduce(1, (Integer a, Integer b) -> a * b);
    }
}
