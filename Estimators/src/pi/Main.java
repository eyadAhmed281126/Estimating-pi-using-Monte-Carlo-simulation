package pi;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        PiEstimator seq = new SequentialPiEstimator();
        PiEstimator p1 = new ParallelPiEstimator(1, 1);
        PiEstimator p2 = new ParallelPiEstimator(4, 2);
        PiEstimator p3 = new ParallelPiEstimator(8, 4);
        PiEstimator p4 = new ParallelPiEstimator(16, 4);

        System.out.println("Workload Distribution");
        printSplit(1000, 4);
        printSplit(1000, 3);

        System.out.println("\nEstimator tests");
        System.out.println(seq.getName() + ": " + seq.estimatePi(20_000_000));
        System.out.println(p1.getName() + ": " + p1.estimatePi(20_000_000));
        System.out.println(p2.getName() + ": " + p2.estimatePi(20_000_000));
        System.out.println(p3.getName() + ": " + p3.estimatePi(20_000_000));
        System.out.println(p4.getName() + ": " + p4.estimatePi(20_000_000));

        System.out.println("\nError handling");
        try {
            new ParallelPiEstimator(0, 2).estimatePi(1000);
        } catch (IllegalArgumentException e) {
            System.out.println("Caught: " + e.getMessage());
        }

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

                PiEstimator estimator = new ParallelPiEstimator(nTask, nThreads);
                System.out.println("*********************Parallel Execution :*********************");
                System.out.println(estimator.estimatePi(n));
                System.out.println("*********************Sequential Execution :*********************");
                System.out.println(seq.estimatePi(n));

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
                System.out.println("Invalid input, answer again");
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