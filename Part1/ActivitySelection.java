package Part1;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Comparator;
import java.util.StringTokenizer;

public class ActivitySelection {

    private static final String STUDENT_ID = "23010858";

    private static final class Activity {
        final int start;
        final int finish;
        final long weight;

        Activity(int start, int finish, long weight) {
            this.start = start;
            this.finish = finish;
            this.weight = weight;
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar activity_" + STUDENT_ID + ".jar <absolute_path_to_input_file>");
            System.exit(1);
        }

        Path inputPath = Paths.get(args[0]).toAbsolutePath();
        if (!Files.isRegularFile(inputPath)) {
            System.err.println("Input file does not exist: " + inputPath);
            System.exit(1);
        }

        try {
            int n = 0;
            Activity[] activities = new Activity[0];
            int count = 0;

            boolean readCount = false;
            try (BufferedReader reader = Files.newBufferedReader(inputPath, StandardCharsets.UTF_8)) {
                String line;

                while ((line = reader.readLine()) != null) {
                    StringTokenizer st = new StringTokenizer(line);
                    if (!st.hasMoreTokens()) {
                        continue;
                    }
                    if (!readCount) {
                        n = Integer.parseInt(st.nextToken());
                        if (n < 0) {
                            throw new IllegalArgumentException("Number of activities cannot be negative: " + n);
                        }
                        activities = new Activity[n];
                        readCount = true;
                        while (st.hasMoreTokens() && count < n) {
                            int s = Integer.parseInt(st.nextToken());
                            if (!st.hasMoreTokens()) {
                                throw new IllegalArgumentException("Incomplete activity tuple in input.");
                            }
                            int f = Integer.parseInt(st.nextToken());
                            if (!st.hasMoreTokens()) {
                                throw new IllegalArgumentException("Incomplete activity tuple in input.");
                            }
                            long w = Long.parseLong(st.nextToken());
                            activities[count++] = new Activity(s, f, w);
                        }
                    } else {
                        while (st.hasMoreTokens()) {
                            if (count >= n) {
                                throw new IllegalArgumentException("More activities provided than declared n = " + n);
                            }
                            int s = Integer.parseInt(st.nextToken());
                            if (!st.hasMoreTokens()) {
                                throw new IllegalArgumentException("Incomplete activity tuple in input.");
                            }
                            int f = Integer.parseInt(st.nextToken());
                            if (!st.hasMoreTokens()) {
                                throw new IllegalArgumentException("Incomplete activity tuple in input.");
                            }
                            long w = Long.parseLong(st.nextToken());
                            activities[count++] = new Activity(s, f, w);
                        }
                    }
                }
            }

            if (!readCount || count != n) {
                throw new IllegalArgumentException("Expected " + n + " activities, but read " + count);
            }

            long maxWeight = solveWeightedActivitySelection(activities);
            Path outputPath = resolveOutputPath(inputPath, STUDENT_ID);

            try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
                writer.write(Long.toString(maxWeight));
                writer.newLine();
            }

            System.out.println(maxWeight);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static long solveWeightedActivitySelection(Activity[] activities) {
        int n = activities.length;
        if (n == 0) {
            return 0L;
        }

        // Sort activities by finish time ascending: O(n log n)
        Arrays.sort(activities, Comparator.comparingInt(a -> a.finish));

        int[] finishTimes = new int[n];
        for (int i = 0; i < n; i++) {
            finishTimes[i] = activities[i].finish;
        }

        // dp[i + 1] = maximum weight considering activities[0..i]
        long[] dp = new long[n + 1];
        dp[0] = 0L;

        for (int i = 0; i < n; i++) {
            // Find largest index j < i such that activities[j].finish <= activities[i].start
            int latestCompatible = upperBound(finishTimes, i, activities[i].start) - 1;
            long includeWeight = activities[i].weight + (latestCompatible >= 0 ? dp[latestCompatible + 1] : 0L);
            long excludeWeight = dp[i];
            dp[i + 1] = Math.max(includeWeight, excludeWeight);
        }

        return dp[n];
    }

    // Returns the first index in [0, upperExclusive) with value > target
    private static int upperBound(int[] arr, int upperExclusive, int target) {
        int low = 0;
        int high = upperExclusive;
        while (low < high) {
            int mid = low + ((high - low) >>> 1);
            if (arr[mid] <= target) {
                low = mid + 1;
            } else {
                high = mid;
            }
        }
        return low;
    }

    private static Path resolveOutputPath(Path inputPath, String studentId) {
        Path parent = inputPath.getParent();
        String fileName = inputPath.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        String baseName = (dotIndex > 0) ? fileName.substring(0, dotIndex) : fileName;
        String outName = baseName + "_" + studentId + ".out";
        return (parent != null) ? parent.resolve(outName) : Paths.get(outName);
    }
}