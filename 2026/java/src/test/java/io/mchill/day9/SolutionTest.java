package io.mchill.day9;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.mchill.day9.Solution.Coordinate;
import io.mchill.utils.Input;

public class SolutionTest {
    @Test
    void testFillTraces() throws IOException {
        List<String> input = Input.readStringList(SolutionTest.class, "large.txt");
        List<String> output = Input.readStringList(SolutionTest.class, "large-filled.txt");

        Map<Coordinate, Character> inputBoard = Solution.buildBoard(input);
        Map<Coordinate, Character> outputBoard = Solution.buildBoard(output);

        Solution.fillTraces(inputBoard, false);
        assertEquals(inputBoard, outputBoard);
    }

    @Test
    void testFindChains() throws IOException {
        List<String> input = Input.readStringList(SolutionTest.class, "large.txt");
        Map<Coordinate, Character> board = Solution.buildBoard(input);

        Solution.Chains chains = Solution.findChains(board);

        assertEquals(27, chains.sizes().size());
        assertEquals(true, chains.sameChain(new Coordinate(0, 2), new Coordinate(1, 3)));
        assertEquals(false, chains.sameChain(new Coordinate(0, 2), new Coordinate(4, 2)));
    }

    @Test
    void testGetPrintTime() throws IOException {
        List<String> input = Input.readStringList(SolutionTest.class, "small.txt");
        Map<Coordinate, Character> inputBoard = Solution.buildBoard(input);

        assertEquals(50104, Solution.getPrintTime(inputBoard));
    }
}
