package io.mchill.day10;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        String input = Input.readString(Solution.class, args[0]);
        List<Map<Coordinate, Character>> boards = buildBoards(input);

        System.out.println("Part 1: " + part1(boards));
        System.out.println("Part 2: " + part2(boards));
    }

    private static Long part1(List<Map<Coordinate, Character>> boards) {
        Long answer = 1l;

        for (Map<Coordinate, Character> board : boards) {
            Map<Coordinate, Integer> toExit = distancesToExit(board);
            answer *= board.entrySet().stream().filter(e -> e.getValue() == '@')
                    .mapToInt(e -> toExit.get(e.getKey())).sum();
        }

        return answer;
    }

    private static Long part2(List<Map<Coordinate, Character>> boards) {
        Long answer = 1l;

        for (Map<Coordinate, Character> board : boards) {
            answer *= findBroadcastPath(board);
        }

        return answer;
    }

    protected static List<Map<Coordinate, Character>> buildBoards(String input) {
        List<Map<Coordinate, Character>> boards = new ArrayList<Map<Coordinate, Character>>();

        for (String section : input.split("\n\n")) {
            Map<Coordinate, Character> board = new HashMap<Coordinate, Character>();
            boards.add(board);

            List<String> lines = List.of(section.split("\n"));

            for (Integer y = 0; y < lines.size(); y++) {
                for (Integer x = 0; x < lines.get(y).length(); x++) {
                    Character c = lines.get(y).charAt(x);
                    if (c != '#') {
                        board.put(new Coordinate(x, y), lines.get(y).charAt(x));
                    }
                }
            }

        }

        return boards;
    }

    protected static Map<Coordinate, Integer> distancesToExit(Map<Coordinate, Character> board) {
        Queue<Coordinate> open = new LinkedList<Coordinate>();
        Map<Coordinate, Integer> distances = new HashMap<Coordinate, Integer>();

        for (Entry<Coordinate, Character> e : board.entrySet()) {
            if (e.getValue() == 'S') {
                open.add(e.getKey());
                distances.put(e.getKey(), 0);
            }
        }

        while (!open.isEmpty()) {
            Coordinate cur = open.poll();

            for (Coordinate neighbor : List.of(cur.up(), cur.right(), cur.down(), cur.left())) {
                if (board.containsKey(neighbor) && !distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(cur) + 1);
                    open.add(neighbor);
                }
            }
        }

        return distances;
    }

    protected static Integer findBroadcastPath(Map<Coordinate, Character> board) {
        Map<Coordinate, Integer> toExit = distancesToExit(board);
        ToIntFunction<Set<Coordinate>> h = positions -> positions.stream()
                .mapToInt(p -> toExit.getOrDefault(p, Integer.MAX_VALUE / 2)).max().orElse(0);

        Set<Coordinate> start = board.entrySet().stream().filter(e -> e.getValue() == '@').map(Entry::getKey)
                .collect(Collectors.toSet());

        Queue<Node> open = new PriorityQueue<Node>(Comparator.comparingInt(Node::f));
        Map<Set<Coordinate>, Integer> best = new HashMap<Set<Coordinate>, Integer>();
        Set<Set<Coordinate>> closed = new HashSet<Set<Coordinate>>();

        open.add(new Node(start, 0, h.applyAsInt(start)));
        best.put(start, 0);

        while (!open.isEmpty()) {
            Node cur = open.poll();

            if (!closed.add(cur.positions)) {
                continue;
            }

            if (cur.positions.stream().allMatch(p -> board.get(p) == 'S')) {
                return cur.g;
            }

            for (UnaryOperator<Coordinate> move : List.<UnaryOperator<Coordinate>>of(
                    Coordinate::up, Coordinate::right, Coordinate::down, Coordinate::left)) {
                Set<Coordinate> next = cur.positions.stream()
                        .map(p -> board.containsKey(move.apply(p)) ? move.apply(p) : p)
                        .collect(Collectors.toSet());
                int g = cur.g + 1;

                if (!closed.contains(next) && g < best.getOrDefault(next, Integer.MAX_VALUE)) {
                    best.put(next, g);
                    open.add(new Node(next, g, g + h.applyAsInt(next)));
                }
            }
        }

        return -1;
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

    record Node(Set<Coordinate> positions, int g, int f) {
    }
}
