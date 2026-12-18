package dev.deepak.flaky;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class FlakyTrackerTest {
    public static void main(String[] args) throws Exception {
        Path root = Files.createTempDirectory("flaky-reports");
        Path first = root.resolve("01.xml");
        Path next = Files.createDirectory(root.resolve("02"));
        Path second = next.resolve("z.xml");
        Path last = Files.createDirectory(root.resolve("03"));
        Path third = last.resolve("a.xml");
        Path ignored = last.resolve("debug.txt");
        try {
            try {
                FlakyTracker.analyze(root.toFile());
                throw new AssertionError("Expected an empty directory error");
            } catch (IllegalArgumentException expected) {
                // No reports yet.
            }
            String test = "<testcase classname=\"Auth\" name=\"login\">";
            Files.writeString(third, test + "</testcase>");
            Files.writeString(second, test + "<failure/></testcase>");
            Files.writeString(first, test + "</testcase>");
            Files.writeString(ignored, "not XML");
            Map<String, FlakyTracker.Stat> stats = FlakyTracker.analyze(root.toFile());
            FlakyTracker.Stat login = stats.get("Auth.login");
            if (login.runs != 3 || login.fails != 1 || login.flips != 2) {
                throw new AssertionError("Expected pass, fail, pass in relative path order");
            }
        } finally {
            for (Path path : new Path[]{ignored, third, last, second, next, first, root}) {
                Files.deleteIfExists(path);
            }
        }
    }
}
