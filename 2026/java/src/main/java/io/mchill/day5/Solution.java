package io.mchill.day5;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        String input = Input.readString(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Integer part1(String input) {
        List<String> buttons = Arrays.asList(input.strip().replaceAll("\\[|\\]", "").split("\\s+"));
        Set<Integer> values = new HashSet<Integer>();

        for (String b1 : buttons) {
            Integer v1 = pressButton(0, b1);
            values.add(v1);

            for (String b2 : buttons) {
                Integer v2 = pressButton(v1, b2);
                values.add(v2);

                for (String b3 : buttons) {
                    values.add(pressButton(v2, b3));
                }
            }
        }

        return values.stream().reduce(0, (a, b) -> a + b);
    }

    private static Integer part2(String input) {
        List<String> buttons = Arrays.asList(input.strip().replaceAll("\\[|\\]", "").split("\\s+"));
        Set<Integer> values = new HashSet<Integer>();

        pressAnotherButton(0, buttons, values);

        return values.stream().reduce(0, (a, b) -> a + b);
    }

    private static void pressAnotherButton(Integer input, List<String> buttons, Set<Integer> values) {
        for (String button : buttons) {
            Integer output = pressButton(input, button);

            if (output.toString().length() > 4 || !values.add(output)) {
                continue;
            }

            pressAnotherButton(output, buttons, values);
        }
    }

    private static Integer pressButton(Integer input, String button) {
        if (button.equals("oct")) {
            return Integer.parseInt(Integer.toOctalString(input));
        } else if (button.equals("bksp")) {
            String stringInput = input.toString();
            String output = stringInput.substring(0, stringInput.length() - 1);
            return output.length() == 0 ? 0 : Integer.parseInt(output);
        } else if (button.contains("->")) {
            String stringInput = input.toString();
            String from = button.split("->")[0];
            String to = button.split("->")[1];
            return Integer.parseInt(stringInput.replace(from, to));
        } else if (button.startsWith("*")) {
            return input * Integer.parseInt(button.substring(1));
        } else if (button.startsWith("/")) {
            return input / Integer.parseInt(button.substring(1));
        } else {
            return Integer.parseInt(input.toString() + button);
        }
    }
}
