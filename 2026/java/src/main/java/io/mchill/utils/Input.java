package io.mchill.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import io.mchill.day1.Solution;

public class Input {
    public static String readString(String path) throws IOException {
        String fullPath = getFullPath(path);
        return Files.readString(Paths.get(fullPath));
    }

    public static List<String> readStringList(String path) throws IOException {
        String fullPath = getFullPath(path);
        return Files.readAllLines(Paths.get(fullPath));
    }

    public static List<Integer> readIntegerList(String path) throws IOException {
        return readStringList(path).stream().map(Integer::parseInt).collect(Collectors.toList());
    }

    private static String getFullPath(String path) {
        String packagePath = Solution.class.getPackageName().replace('.', '/');
        return Paths.get("src/main/java", packagePath, path).toString();
    }
}
