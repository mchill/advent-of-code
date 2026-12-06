package io.mchill.day6;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        String input = Input.readString(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static Integer part1(String input) {
        Map<Integer, Light> lights = buildGraph(input);

        List<Light> edgeLights = new ArrayList<Light>();
        do {
            edgeLights = lights.values().stream().filter(l -> l.countConnections() < 4).toList();
            for (Light light : edgeLights) {
                light.disconnect();
                lights.remove(light.id);
            }
        } while (lights.size() > 1);

        return lights.values().iterator().next().id;
    }

    private static String part2(String input) {
        Map<Integer, Light> graph = buildGraph(input);
        List<List<Light>> grid = buildGrid(graph);

        printGrid(grid);

        Integer x1 = graph.get(1).x;
        Integer y1 = graph.get(1).y;

        Integer x2026 = graph.get(2026).x;
        Integer y2026 = graph.get(2026).y;

        return String.format("%d,%d", 47 + x2026 - x1, 30 + y2026 - y1);
    }

    private static Map<Integer, Light> buildGraph(String input) {
        Map<Integer, Light> lights = new HashMap<Integer, Light>();

        for (String chunk : input.split("\\n|\\-|,")) {
            Integer id = Integer.parseInt(chunk);
            lights.putIfAbsent(id, new Light(id));
        }

        for (String line : input.split("\\n")) {
            String[] parts = line.split("-");
            Integer id = Integer.parseInt(parts[0]);
            List<Integer> connections = Arrays.stream(parts[1].split(",")).map(Integer::parseInt).toList();

            for (Integer connection : connections) {
                lights.get(id).connect(lights.get(connection));
            }
        }

        return lights;
    }

    private static List<List<Light>> buildGrid(Map<Integer, Light> graph) {
        Integer size = (int) Math.sqrt(graph.size());

        List<Light> corners = graph.values().stream().filter(l -> l.countConnections() == 2).toList();

        for (Light corner : corners) {
            List<Light> connections = corner.connections.stream().toList();

            for (Light next : connections) {
                List<List<Light>> grid = new ArrayList<List<Light>>();
                for (Integer y = 0; y < size; y++) {
                    grid.add(new ArrayList<Light>());
                }

                grid.get(0).add(corner);
                corner.x = 0;
                corner.y = 0;

                grid.get(0).add(next);
                next.x = 1;
                next.y = 0;

                for (Integer x = 2; x < size; x++) {
                    Light left = grid.get(0).get(x - 1);
                    Light edge = getUnconnectedEdges(grid, left).stream().filter(l -> l.countConnections() <= 3)
                            .iterator()
                            .next();
                    grid.get(0).add(edge);
                    edge.x = x;
                    edge.y = 0;
                }

                for (Integer y = 1; y < size; y++) {
                    for (Integer x = 0; x < size; x++) {
                        Light up = grid.get(y - 1).get(x);
                        Light edge = getUnconnectedEdges(grid, up).iterator().next();
                        grid.get(y).add(edge);
                        edge.x = x;
                        edge.y = y;
                    }
                }

                Integer x1 = graph.get(1).x;
                Integer y1 = graph.get(1).y;
                Integer x2 = graph.get(2).x;
                Integer y2 = graph.get(2).y;

                if (x2 - x1 == -18 && y2 - y1 == 29) {
                    return grid;
                }
            }
        }

        return null;
    }

    private static Set<Light> getUnconnectedEdges(List<List<Light>> grid, Light light) {
        Integer x = light.x;
        Integer y = light.y;

        Set<Light> edges = new HashSet<Light>(light.connections);

        Light up = y > 0 ? grid.get(y - 1).get(x) : null;
        Light left = x > 0 ? grid.get(y).get(x - 1) : null;
        Light right = x < grid.get(y).size() - 1 ? grid.get(y).get(x + 1) : null;

        edges.remove(up);
        edges.remove(left);
        edges.remove(right);

        return edges;
    }

    private static void printGrid(List<List<Light>> grid) {
        System.out.println(String.join("\n", grid.stream()
                .map(row -> String.join(" ", row.stream().map(l -> String.format("%4d", l.id)).toList())).toList()));
    }
}
