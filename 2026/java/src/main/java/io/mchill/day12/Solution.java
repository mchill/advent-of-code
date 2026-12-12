package io.mchill.day12;

import java.io.IOException;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        String input = Input.readString(Solution.class, args[0]);

        System.out.println("Part 1: " + part1(input));
    }

    private static Long part1(String input) {
        Map<Character, Room> rooms = parseRooms(input);
        Map<Character, DoorDistances> current = new HashMap<Character, DoorDistances>();

        current.put('#', new DoorDistances());
        DoorDistances dot = new DoorDistances();
        dot.set(Door.WEST, Door.NORTH, 0l);
        dot.set(Door.WEST, Door.EAST, 0l);
        dot.set(Door.WEST, Door.SOUTH, 0l);
        dot.set(Door.NORTH, Door.EAST, 0l);
        dot.set(Door.NORTH, Door.SOUTH, 0l);
        dot.set(Door.EAST, Door.SOUTH, 0l);
        current.put('.', dot);

        for (Integer level = 1; level <= 10; level++) {
            Map<Character, DoorDistances> previous = current;
            current = new HashMap<Character, DoorDistances>();

            for (Room room : rooms.values()) {
                Map<Coordinate, Character> grid = level == 1 ? room.mundane : room.recursive;
                current.put(room.id, doorDistances(grid, previous));
            }
        }

        return current.get('T').distances.get(Door.WEST).get(Door.EAST);
    }

    protected static Map<Character, Room> parseRooms(String input) {
        Map<Character, Room> rooms = new HashMap<Character, Room>();

        for (String room : input.split("\n\n\n")) {
            String[] parts = room.split("\n\n");

            Character id = parts[0].charAt(6);

            Map<Coordinate, Character> recursive = new HashMap<Coordinate, Character>();
            String[] chunk = parts[1].split("\n");

            for (Integer y = 0; y < chunk.length; y++) {
                for (Integer x = 0; x < chunk[y].length(); x++) {
                    recursive.put(new Coordinate(x, y), chunk[y].charAt(x));
                }
            }

            Map<Coordinate, Character> mundane = new HashMap<Coordinate, Character>();
            chunk = parts[2].split("\n");

            for (Integer y = 0; y < chunk.length; y++) {
                for (Integer x = 0; x < chunk[y].length(); x++) {
                    mundane.put(new Coordinate(x, y), chunk[y].charAt(x));
                }
            }

            rooms.put(id, new Room(id, recursive, mundane));
        }

        return rooms;
    }

    protected static DoorDistances doorDistances(Map<Coordinate, Character> grid,
            Map<Character, DoorDistances> previous) {
        DoorDistances distances = new DoorDistances();

        distances.set(Door.WEST, Door.NORTH, findShortestPath(grid, previous, Door.WEST, Door.NORTH));
        distances.set(Door.WEST, Door.EAST, findShortestPath(grid, previous, Door.WEST, Door.EAST));
        distances.set(Door.WEST, Door.SOUTH, findShortestPath(grid, previous, Door.WEST, Door.SOUTH));
        distances.set(Door.NORTH, Door.EAST, findShortestPath(grid, previous, Door.NORTH, Door.EAST));
        distances.set(Door.NORTH, Door.SOUTH, findShortestPath(grid, previous, Door.NORTH, Door.SOUTH));
        distances.set(Door.EAST, Door.SOUTH, findShortestPath(grid, previous, Door.EAST, Door.SOUTH));

        return distances;
    }

    protected static Long findShortestPath(Map<Coordinate, Character> grid, Map<Character, DoorDistances> previous,
            Door startDoor, Door endDoor) {
        Queue<Node> open = new PriorityQueue<Node>(Comparator.comparingLong(Node::distance));
        Set<Location> closed = new HashSet<Location>();

        Integer size = (int) Math.sqrt(grid.size());
        Location start = new Location(doorway(startDoor, size), startDoor);
        Location end = new Location(doorway(endDoor, size), endDoor);

        open.add(new Node(start, 0l));

        while (!open.isEmpty()) {
            Node cur = open.poll();

            if (!closed.add(cur.location())) {
                continue;
            }

            if (cur.location().equals(end)) {
                return cur.distance;
            }

            Coordinate pos = cur.location().pos();
            Door door = cur.location().door();

            Character child = grid.get(pos);
            Map<Door, Long> exits = previous.get(child).distances().getOrDefault(door, Map.of());

            for (Map.Entry<Door, Long> exit : exits.entrySet()) {
                open.add(new Node(new Location(pos, exit.getKey()), cur.distance() + exit.getValue()));
            }

            Coordinate neighbour = switch (door) {
                case NORTH -> new Coordinate(pos.x(), pos.y() - 1);
                case SOUTH -> new Coordinate(pos.x(), pos.y() + 1);
                case WEST -> new Coordinate(pos.x() - 1, pos.y());
                case EAST -> new Coordinate(pos.x() + 1, pos.y());
            };

            if (grid.containsKey(neighbour)) {
                open.add(new Node(new Location(neighbour, door.opposite()), cur.distance() + 1));
            }
        }

        return null;
    }

    static Coordinate doorway(Door door, Integer size) {
        Integer middle = size / 2;

        return switch (door) {
            case NORTH -> new Coordinate(middle, 0);
            case SOUTH -> new Coordinate(middle, size - 1);
            case WEST -> new Coordinate(0, middle);
            case EAST -> new Coordinate(size - 1, middle);
        };
    }

    enum Door {
        NORTH, SOUTH, WEST, EAST;

        Door opposite() {
            return switch (this) {
                case NORTH -> SOUTH;
                case SOUTH -> NORTH;
                case WEST -> EAST;
                case EAST -> WEST;
            };
        }
    }

    public static class Room {
        Character id;
        Map<Coordinate, Character> recursive;
        Map<Coordinate, Character> mundane;

        public Room(Character id, Map<Coordinate, Character> recursive, Map<Coordinate, Character> mundane) {
            this.id = id;
            this.recursive = recursive;
            this.mundane = mundane;
        }
    }

    record Coordinate(Integer x, Integer y) {
    }

    record DoorDistances(Map<Door, Map<Door, Long>> distances) {
        DoorDistances() {
            this(new EnumMap<>(Door.class));
        }

        void set(Door from, Door to, Long distance) {
            if (distance == null) {
                return;
            }
            distances.computeIfAbsent(from, d -> new EnumMap<>(Door.class)).put(to, distance);
            distances.computeIfAbsent(to, d -> new EnumMap<>(Door.class)).put(from, distance);
        }
    }

    record Location(Coordinate pos, Door door) {
    }

    record Node(Location location, Long distance) {
    }
}
