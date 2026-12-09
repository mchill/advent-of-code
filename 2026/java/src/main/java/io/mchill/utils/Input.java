package io.mchill.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

public class Input {
    public static String readString(Class<?> day, String file) throws IOException {
        String fullPath = getFullPath(day, file);
        return Files.readString(Paths.get(fullPath)).strip();
    }

    public static List<Character> readCharList(Class<?> day, String file) throws IOException {
        return stringToCharList(readString(day, file));
    }

    public static List<String> readStringList(Class<?> day, String file) throws IOException {
        String fullPath = getFullPath(day, file);
        return Files.readAllLines(Paths.get(fullPath));
    }

    public static List<Integer> readIntegerList(Class<?> day, String file) throws IOException {
        return readStringList(day, file).stream().map(Integer::parseInt).collect(Collectors.toList());
    }

    public static List<List<Character>> read2DCharList(Class<?> day, String file) throws IOException {
        return readStringList(day, file).stream()
                .map(Input::stringToCharList)
                .collect(Collectors.toList());
    }

    private static String getFullPath(Class<?> day, String file) {
        String packagePath = day.getPackageName().replace('.', '/');
        String sourceRoot = isTestRun() ? "src/test/java" : "src/main/java";
        return Paths.get(sourceRoot, packagePath, file).toString();
    }

    private static boolean isTestRun() {
        return StackWalker.getInstance()
                .walk(frames -> frames.anyMatch(frame -> frame.getClassName().startsWith("org.junit.")));
    }

    private static List<Character> stringToCharList(String input) {
        return input.chars().mapToObj(c -> (char) c).collect(Collectors.toList());
    }
}
