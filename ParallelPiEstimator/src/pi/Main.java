package pi;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ParallelPiEstimator estimator = new ParallelPiEstimator();

        System.out.println("Workload Distribution");
        printSplit(1000, 4);
        printSplit(1000, 3);

        System.out.println("\nTest on my function yasta");
        System.out.println(estimator.estimate(20_000_000, 1, 1));
        System.out.println(estimator.estimate(20_000_000, 4, 2));
        System.out.println(estimator.estimate(20_000_000, 8, 4));
        System.out.println(estimator.estimate(20_000_000, 16, 4));

        System.out.println("\nError handling");
        try {
            estimator.estimate(1000, 0, 2);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }
        System.out.println("Now Its time to test inputs Ya Bashmohandes Abdallah Assem (Editable in case Hana2esh ma3 ghero )");
        System.out.println("Lets test:");
        Scanner s = new Scanner(System.in);
        while (true) {
            try {
                System.out.print("Enter number of Points: ");
                long n = s.nextLong();
                System.out.print("Enter number of Tasks: ");
                int nTask = s.nextInt();
                System.out.print("Enter number of Threads: ");
                int nThreads = s.nextInt();

                System.out.println(estimator.estimate(n, nTask, nThreads));

            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Error: please enter whole numbers only.");
                s.nextLine();
            }

            String answer;
            while (true) {
                System.out.print("Continue? (y/n): ");
                answer = s.next();

                if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("n")) {
                    break;
                }
                System.out.println("Invalid input, answer again ya 2a3ma");
            }

            if (answer.equalsIgnoreCase("n")) {
                break;
            }
        }
        s.close();
    }

    private static void printSplit(long total, int tasks) {
        long[] split = ParallelPiEstimator.splitWorkload(total, tasks);
        long sum = 0;
        StringBuilder sb = new StringBuilder();
        for (long p : split) { sum += p; sb.append(p).append(' '); }
        System.out.println(total + " / " + tasks + " -> [ " + sb + "] sum=" + sum
                + (sum == total ? "  OK" : "  WRONG"));
    }
}
