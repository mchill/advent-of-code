package io.mchill.day7;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.microsoft.z3.BoolExpr;
import com.microsoft.z3.Context;
import com.microsoft.z3.IntExpr;
import com.microsoft.z3.IntNum;
import com.microsoft.z3.Model;
import com.microsoft.z3.Solver;
import com.microsoft.z3.Status;

import io.mchill.utils.Input;

public class Solution {
    public static void main(String[] args) throws IOException {
        List<String> input = Input.readStringList(Solution.class, args[0]);
        System.out.println("Part 1: " + part1(input));
        System.out.println("Part 2: " + part2(input));
    }

    private static String part1(List<String> input) {
        Map<String, String> instructions = new HashMap<String, String>();

        for (String line : input) {
            String[] parts = line.split(" ", 2);
            instructions.put(parts[0], parts[1]);
        }

        return findLocation(instructions, "SHOVEL").toString();
    }

    private static String part2(List<String> input) {
        try (Context ctx = new Context()) {
            List<BoolExpr> constraints = new ArrayList<BoolExpr>();
            Map<String, IntExpr[]> variables = new HashMap<String, IntExpr[]>();
            Function<String, IntExpr[]> variable = name -> variables.computeIfAbsent(name,
                    n -> new IntExpr[] { ctx.mkIntConst(n + ".x"), ctx.mkIntConst(n + ".y") });

            for (String line : input) {
                String[] parts = line.split(" ");
                IntExpr[] l1 = variable.apply(parts[0]);

                if (line.contains("is at")) {
                    Coordinates coordinates = new Coordinates(parts[3]);
                    constraints.add(ctx.mkEq(l1[0], ctx.mkInt(coordinates.x)));
                    constraints.add(ctx.mkEq(l1[1], ctx.mkInt(coordinates.y)));
                } else if (line.contains("is between")) {
                    IntExpr[] l2 = variable.apply(parts[3]);
                    IntExpr[] l3 = variable.apply(parts[5]);
                    for (int axis = 0; axis < 2; axis++) {
                        constraints.add(ctx.mkEq(ctx.mkMul(ctx.mkInt(2), l1[axis]), ctx.mkAdd(l2[axis], l3[axis])));
                    }
                } else {
                    IntExpr[] l2 = variable.apply(parts[4]);
                    Coordinates offset = new Coordinates(parts[2]);
                    constraints.add(ctx.mkEq(l1[0], ctx.mkAdd(l2[0], ctx.mkInt(offset.x))));
                    constraints.add(ctx.mkEq(l1[1], ctx.mkAdd(l2[1], ctx.mkInt(offset.y))));
                }
            }

            Solver solver = ctx.mkSolver();
            solver.add(constraints.toArray(new BoolExpr[0]));
            if (solver.check() != Status.SATISFIABLE) {
                throw new IllegalStateException("No solution: " + solver.check());
            }

            Model model = solver.getModel();
            IntExpr[] x = variable.apply("X");
            return new Coordinates(((IntNum) model.eval(x[0], false)).getInt(),
                    ((IntNum) model.eval(x[1], false)).getInt()).toString();
        }
    }

    private static Coordinates findLocation(Map<String, String> instructions, String location) {
        String instruction = instructions.get(location);
        String[] parts = instruction.split(" ");

        if (instruction.contains("is at")) {
            return new Coordinates(parts[2]);
        } else if (instruction.contains("is between")) {
            Coordinates firstLocation = findLocation(instructions, parts[2]);
            Coordinates secondLocation = findLocation(instructions, parts[4]);
            return new Coordinates((firstLocation.x + secondLocation.x) / 2, (firstLocation.y + secondLocation.y) / 2);
        } else {
            Coordinates offset = new Coordinates(parts[1]);
            Coordinates otherLocation = findLocation(instructions, parts[3]);
            return new Coordinates(otherLocation.x + offset.x, otherLocation.y + offset.y);
        }
    }

    public static class Coordinates {
        public Integer x;
        public Integer y;

        public Coordinates(Integer x, Integer y) {
            this.x = x;
            this.y = y;
        }

        public Coordinates(String coordinates) {
            this.x = Integer.parseInt(coordinates.split(",")[0]);
            this.y = Integer.parseInt(coordinates.split(",")[1]);
        }

        public String toString() {
            return String.format("%d,%d", this.x, this.y);
        }
    }
}
