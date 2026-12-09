package io.mchill.day9;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<String> input = Input.readStringList(Solution.class, args[0]);
        Map<Coordinate, Character> board = buildBoard(input);

        System.out.println("Part 1: " + part1(board));
        System.out.println("Part 2: " + part2(board));
    }

    private static Long part1(Map<Coordinate, Character> board) {
        fillTraces(board, false);
        return getPrintTime(board);
    }

    private static Long part2(Map<Coordinate, Character> board) {
        fillTraces(board, true);
        return getPrintTime(board);
    }

    protected static Map<Coordinate, Character> buildBoard(List<String> input) {
        Map<Coordinate, Character> board = new HashMap<Coordinate, Character>();

        Integer width = input.get(0).length();
        Integer height = input.size();

        for (Integer y = 0; y < height; y++) {
            for (Integer x = 0; x < width; x++) {
                Character c = input.get(y).charAt(x);
                if (c != '#') {
                    board.put(new Coordinate(x, y), input.get(y).charAt(x));
                }
            }
        }

        return board;
    }

    protected static void fillTraces(Map<Coordinate, Character> board, Boolean preventLoops) {
        Integer filled = 1;

        while (filled > 0) {
            filled = 0;
            Chains chains = preventLoops ? findChains(board) : null;

            for (Entry<Coordinate, Character> entry : board.entrySet()) {
                Coordinate coordinate = entry.getKey();
                Character position = entry.getValue();
                if (position != '.') {
                    continue;
                }

                Set<Character> validTraces = getValidTraces(board, chains, coordinate);
                if (validTraces.size() == 1) {
                    board.put(coordinate, validTraces.iterator().next());
                    filled++;
                }
            }
        }
    }

    protected static Set<Character> getValidTraces(Map<Coordinate, Character> board, Chains chains, Coordinate position)
            throws IllegalArgumentException {
        Character cur = board.get(position);

        if (cur == null) {
            return new HashSet<Character>();
        } else if (cur != '.') {
            return Set.of(cur);
        }

        Set<Character> traces = new HashSet<Character>();
        for (Character trace : List.of('|', '-', 'F', '7', 'L', 'J')) {
            if (isValidTrace(board, chains, position, trace)) {
                traces.add(trace);
            }
        }
        return traces;
    }

    private static Boolean isValidTrace(Map<Coordinate, Character> board, Chains chains, Coordinate position,
            Character trace) {
        Set<Coordinate> connections = getValidCoordinates(position, trace);

        for (Coordinate neighbor : List.of(position.up(), position.right(), position.down(), position.left())) {
            Boolean pointsBack = pointsAt(board, neighbor, position);
            Boolean connects = connections.contains(neighbor);
            Boolean empty = Character.valueOf('.').equals(board.get(neighbor));

            if (pointsBack && !connects) {
                return false;
            }
            if (connects && !pointsBack && !empty) {
                return false;
            }
            if (chains != null && connects && !pointsBack && chains.sameChain(position, neighbor)
                    && !chains.coversBoard(position)) {
                return false;
            }
        }
        return true;
    }

    private static Boolean pointsAt(Map<Coordinate, Character> board, Coordinate from, Coordinate to) {
        Character trace = board.get(from);
        return trace != null && trace != '.' && getValidCoordinates(from, trace).contains(to);
    }

    protected static Set<Coordinate> getValidCoordinates(Coordinate position, Character trace) {
        if (trace == '|') {
            return new HashSet<Coordinate>(Set.of(position.up(), position.down()));
        } else if (trace == '-') {
            return new HashSet<Coordinate>(Set.of(position.right(), position.left()));
        } else if (trace == 'F') {
            return new HashSet<Coordinate>(Set.of(position.right(), position.down()));
        } else if (trace == '7') {
            return new HashSet<Coordinate>(Set.of(position.down(), position.left()));
        } else if (trace == 'L') {
            return new HashSet<Coordinate>(Set.of(position.up(), position.right()));
        } else if (trace == 'J') {
            return new HashSet<Coordinate>(Set.of(position.left(), position.up()));
        }

        throw new IllegalArgumentException("invalid trace");
    }

    protected static Chains findChains(Map<Coordinate, Character> board) {
        Map<Coordinate, Integer> ids = new HashMap<Coordinate, Integer>();
        Map<Integer, Integer> sizes = new HashMap<Integer, Integer>();

        for (Coordinate start : board.keySet()) {
            if (ids.containsKey(start)) {
                continue;
            }

            Integer id = sizes.size();
            Integer size = 0;
            Deque<Coordinate> queue = new ArrayDeque<Coordinate>(List.of(start));
            ids.put(start, id);

            while (!queue.isEmpty()) {
                Coordinate cell = queue.poll();
                size++;

                for (Coordinate neighbor : List.of(cell.up(), cell.right(), cell.down(), cell.left())) {
                    Boolean linked = pointsAt(board, cell, neighbor) || pointsAt(board, neighbor, cell);
                    if (linked && board.containsKey(neighbor) && !ids.containsKey(neighbor)) {
                        ids.put(neighbor, id);
                        queue.add(neighbor);
                    }
                }
            }

            sizes.put(id, size);
        }

        return new Chains(ids, sizes);
    }

    protected static Long getPrintTime(Map<Coordinate, Character> board) {
        return board.entrySet().stream().mapToLong(entry -> {
            Coordinate position = entry.getKey();
            Character trace = entry.getValue();
            return (1 + position.y + 1000 * position.x) * switch (trace) {
                case '|' -> 2;
                case '-' -> 3;
                case 'F' -> 5;
                case '7' -> 7;
                case 'L' -> 11;
                case 'J' -> 13;
                default -> 0;
            };
        }).sum();
    }

    record Coordinate(Integer x, Integer y) {
        public Coordinate up() {
            return new Coordinate(this.x, this.y - 1);
        }

        public Coordinate right() {
            return new Coordinate(this.x + 1, this.y);
        }

        public Coordinate down() {
            return new Coordinate(this.x, this.y + 1);
        }

        public Coordinate left() {
            return new Coordinate(this.x - 1, this.y);
        }
    }

    record Chains(Map<Coordinate, Integer> ids, Map<Integer, Integer> sizes) {
        Boolean sameChain(Coordinate a, Coordinate b) {
            return ids.get(a).equals(ids.get(b));
        }

        Boolean coversBoard(Coordinate cell) {
            return sizes.get(ids.get(cell)).equals(ids.size());
        }
    }

}
