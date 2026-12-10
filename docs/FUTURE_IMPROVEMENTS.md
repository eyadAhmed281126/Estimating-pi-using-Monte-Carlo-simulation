# Future Improvements & Extensions

The current implementation provides sequential and parallel Monte Carlo π estimation, configurable experiments, a Swing GUI, CSV export and automated validation. The following ideas are proposed extensions, not implemented features or additional bonus claims.

## 1. Benchmark Reliability

The final benchmark already uses two warm-up runs and five measured runs per configuration. A future version could:

- Evaluate whether additional warm-ups and repetitions improve measurement stability, especially for small workloads.
- Alternate or randomize the execution order to reduce systematic ordering effects.
- Retain individual execution times and report standard deviation, median and confidence intervals alongside the mean.
- Repeat complete benchmarks across JVM sessions and different hardware environments.

These changes would help investigate timing variability without changing the sampling algorithm.

## 2. Thread Pool Lifecycle and Overhead

The current parallel timing includes workload splitting, executor creation, task execution, result collection and shutdown.

- Investigate reusing an `ExecutorService` across runs with explicit lifecycle management.
- Compare end-to-end latency with steady-state computation time using an already initialized pool.
- Measure scheduling, thread creation and result collection costs separately where practical.

The two timing approaches answer different performance questions; they should be reported separately.

## 3. Adaptive Parallel Execution

- Explore automatic task and thread selection based on sample size and available processors.
- Estimate the workload threshold at which parallel execution becomes beneficial on a given machine.
- Evaluate alternative task granularities and scheduling strategies.

Additional threads do not guarantee additional speedup; useful concurrency is also limited by the number of tasks.

## 4. Statistical Analysis and Reproducibility

- Add confidence intervals for the Monte Carlo estimate of π.
- Compare the observed estimator variance with its theoretical variance, `16p(1-p)/N`, where `p = π/4`.
- Explore configurable seeded random generators with independent per-task streams to support repeatable experiments without introducing shared RNG contention.

## 5. Extended Testing

The existing eight JUnit tests include workload distribution checks, invalid inputs, estimation logic and benchmark averaging. Future testing could:

- Add parameterized checks across a wider range of valid sample and task counts, verifying positive assignments, conserved sample totals and balanced workloads.
- Introduce controlled sampling inputs for deterministic hit-count and aggregation tests.
- Exercise interruption and task-failure paths and investigate scalability with larger workloads.

## 6. Visualization and Reporting

- Provide additional interactive filters across sample sizes, task counts and thread counts.
- Display execution-time variability using error bars.
- Export individual measured runs and benchmark metadata (including warm-up and measured-run counts) alongside aggregated results.

## Conclusion

These extensions could improve experimental reproducibility, measurement reliability and performance analysis while preserving the current Strategy-based architecture. They are future work and are not required to reproduce the existing submitted results.
