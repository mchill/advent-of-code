package io.mchill.day11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.LongUnaryOperator;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<String> input = Input.readStringList(Solution.class, args[0]);

        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Long part1(List<String> input) {
        return findOutput(input, 2026l);
    }

    private static Long part2(List<String> input) {
        return findInputs(input, 2026l);
    }

    private static Long findOutput(List<String> instructions, Long input) {
        Long acc = input;

        for (String line : instructions) {
            Instruction instruction = Instruction.parse(line);
            acc = instruction.apply(acc);
        }

        return acc;
    }

    private static Long findInputs(List<String> instructions, Long output) {
        Map<Range, Long> counts = new HashMap<Range, Long>();
        counts.put(new Range(Long.MIN_VALUE / 2, Long.MAX_VALUE / 2), 1l);

        for (String line : instructions) {
            Instruction instruction = Instruction.parse(line);
            TreeMap<Long, Long> changes = new TreeMap<>();

            for (Map.Entry<Range, Long> entry : counts.entrySet()) {
                for (Range range : instruction.apply(entry.getKey())) {
                    changes.merge(range.from(), entry.getValue(), Long::sum);
                    changes.merge(range.to() + 1, -entry.getValue(), Long::sum);
                }
            }

            counts = merge(changes);
        }

        for (Range range : counts.keySet()) {
            if (range.contains(output)) {
                return counts.get(range);
            }
        }
        return 0l;
    }

    private static Map<Range, Long> merge(TreeMap<Long, Long> changes) {
        Map<Range, Long> counts = new HashMap<Range, Long>();
        Long start = null;
        Long count = 0l;

        for (Map.Entry<Long, Long> change : changes.entrySet()) {
            if (change.getValue() == 0) {
                continue;
            }
            if (count != 0) {
                counts.put(new Range(start, change.getKey() - 1), count);
            }
            start = change.getKey();
            count += change.getValue();
        }

        return counts;
    }

    record Range(Long from, Long to) {
        static final long MIN = Long.MIN_VALUE / 2;
        static final long MAX = Long.MAX_VALUE / 2;
        static final Range ALL = new Range(MIN, MAX);

        Boolean contains(Long value) {
            return value >= from && value <= to;
        }

        Range intersect(Range other) {
            if (other == null)
                return null;
            Long from = Math.max(this.from, other.from);
            Long to = Math.min(this.to, other.to);
            return from <= to ? new Range(from, to) : null;
        }

    }

    record Instruction(LongUnaryOperator op, Range fires, Range skips) {
        static Instruction parse(String line) {
            String[] p = line.split(" ");
            Long value = Long.parseLong(p[3].equals("+") ? p[4] : p[2]);
            LongUnaryOperator op = p[3].equals("+") ? acc -> acc + value : acc -> value - acc;

            if (p.length <= 5) {
                return new Instruction(op, Range.ALL, null);
            }

            Long t = Long.parseLong(p[8]);
            return p[7].equals(">")
                    ? new Instruction(op, new Range(t + 1, Range.MAX), new Range(Range.MIN, t))
                    : new Instruction(op, new Range(Range.MIN, t - 1), new Range(t, Range.MAX));
        }

        Long apply(Long acc) {
            return fires.contains(acc) ? op.applyAsLong(acc) : acc;
        }

        List<Range> apply(Range range) {
            List<Range> result = new ArrayList<>();

            Range fired = range.intersect(fires);
            if (fired != null) {
                Long a = op.applyAsLong(fired.from());
                Long b = op.applyAsLong(fired.to());
                result.add(new Range(Math.min(a, b), Math.max(a, b)));
            }

            Range skipped = range.intersect(skips);
            if (skipped != null) {
                result.add(skipped);
            }

            return result;
        }
    }
}
