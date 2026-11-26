# Parallel Pi Estimator (Monte Carlo)

Compile & run (Java 17+):

    mkdir out
    javac -d out src/pi/*.java
    java -cp out pi.Main

Benchmark usage:

    PiResult r = new ParallelPiEstimator().estimate(10_000_000, 8, 4);
    System.out.println(r);
