package dev.deepak.flaky;

import java.io.File;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

/**
 * Reads JUnit XML reports (one per CI run, sorted by file name) and ranks tests
 * by how often their result flips.
 */
public class FlakyTracker {

    static class Stat {
        int runs, fails, flips;
        Boolean last;
    }

    public static Map<String, Stat> analyze(File dir) throws Exception {
        File[] files = dir.listFiles((d, n) -> n.endsWith(".xml"));
        if (files == null || files.length == 0)
            throw new IllegalArgumentException("No .xml files in " + dir);
        Arrays.sort(files);
        Map<String, Stat> stats = new TreeMap<>();
        for (File f : files) {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f);
            NodeList cases = doc.getElementsByTagName("testcase");
            for (int i = 0; i < cases.getLength(); i++) {
                Element tc = (Element) cases.item(i);
                if (tc.getElementsByTagName("skipped").getLength() > 0)
                    continue;
                boolean failed = tc.getElementsByTagName("failure").getLength()
                        + tc.getElementsByTagName("error").getLength() > 0;
                Stat s = stats.computeIfAbsent(tc.getAttribute("classname") + "." + tc.getAttribute("name"),
                        k -> new Stat());
                s.runs++;
                if (failed)
                    s.fails++;
                if (s.last != null && s.last != failed)
                    s.flips++;
                s.last = failed;
            }
        }
        return stats;
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1 && args.length != 3) {
          System.err.println("Usage: FlakyTracker <dir-with-junit-xml-files> [--min-runs N]");
            System.exit(2);
        }
        int minRuns = 0;
        if (args.length == 3) {
            if (!args[1].equals("--min-runs")) {
                System.err.println("Invalid option: " + args[1]);
                System.exit(2);
            }

            try {
                minRuns = Integer.parseInt(args[2]);

                if (minRuns < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                System.err.println("Minimum runs must be a non-negative integer.");
                System.exit(2);
            }
        }
        Map<String, Stat> stats = analyze(new File(args[0]));
        List<Map.Entry<String, Stat>> rows = new ArrayList<>(stats.entrySet());
        rows.sort((a, b) -> b.getValue().flips != a.getValue().flips ? b.getValue().flips - a.getValue().flips
                : b.getValue().fails - a.getValue().fails);
        System.out.println(String.format("%-50s %5s %6s %6s %s", "TEST", "RUNS", "FAILS", "FLIPS", "VERDICT"));
        for (Map.Entry<String, Stat> e : rows) {
            Stat s = e.getValue();
            if (s.runs < minRuns) {
                continue;
            }
            String verdict = s.flips > 0 ? "FLAKY"
                    : (s.fails == s.runs ? "BROKEN" : (s.fails > 0 ? "failing now" : "stable"));
            System.out.println(String.format("%-50s %5d %6d %6d %s", e.getKey(), s.runs, s.fails, s.flips, verdict));
        }
    }
}
