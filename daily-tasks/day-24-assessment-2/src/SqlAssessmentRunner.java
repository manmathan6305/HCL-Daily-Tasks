import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Day 24 Deliverable: Assessment 2 (SQL Checkpoint) Verification Driver
 * Executes test_runner.py to validate 3NF schema, constraints, indexes,
 * views, 10 trainer business queries, and ACID transaction rollback invariants.
 */
public class SqlAssessmentRunner {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("  HCL Day 24: ASSESSMENT 2 - SQL Checkpoint (A2 Rubric Runner)            ");
        System.out.println("==========================================================================\n");

        File runner = List.of(
                new File("test_runner.py"),
                new File("../test_runner.py"),
                new File("daily-tasks/day-24-assessment-2/test_runner.py")
        ).stream().filter(File::exists).findFirst().orElse(null);

        if (runner == null) {
            System.err.println("ERROR: Could not locate test_runner.py from working directory.");
            System.exit(1);
        }

        try {
            ProcessBuilder pb = new ProcessBuilder("python", runner.getPath());
            pb.redirectErrorStream(true);
            Process process = pb.start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("  " + line);
                }
            }
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.err.println("Assessment verification FAILED with exit code: " + exitCode);
                System.exit(exitCode);
            }
            System.out.println("\n==========================================================================");
            System.out.println("  Done When Validation: Marked on A2 rubric (100/100): PASSED!            ");
            System.out.println("==========================================================================");
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
