package com.API_TestSuite.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

public class PerformanceTester {

    private int numberOfThreads;
    private int loopcount;
    private int rampUpPeriod;
    
    private final List<Long> responseTimes = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger successCount = new AtomicInteger(0);
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private long testStartTime;
    private long testEndTime;


    public PerformanceTester(int numberOfThreads, int loopcount, int rampUpPeriod) {
        this.numberOfThreads = numberOfThreads;
        this.loopcount = loopcount;
        this.rampUpPeriod = rampUpPeriod;
    }

    // Pass BiConsumer to handle logging of thread and iteration numbers
    public void runPerformanceTest(BiConsumer<Integer, Integer> testTask) {
        ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
        
        List<Future<?>> futures = new ArrayList<>();
        testStartTime = System.currentTimeMillis();

        // Outer loop for iterations
        for (int iteration = 1; iteration <= loopcount; iteration++) {
            System.out.println("Starting Iteration " + iteration);
//            List<Future<?>> futures = new ArrayList<>();

            // Inner loop for threads
            for (int threadNum = 1; threadNum <= numberOfThreads; threadNum++) {
                int finalThreadNum = threadNum;    // capture final thread number for logging
                int finalIteration = iteration;    // capture final iteration number for logging
                long start = System.nanoTime();
                Future<?> future = null;
				try {
					future = executorService.submit(() -> {
					    // Pass thread and iteration to the test task
					    testTask.accept(finalThreadNum, finalIteration);
					    long end = System.nanoTime();
					    responseTimes.add(TimeUnit.NANOSECONDS.toMillis(end - start));
					    successCount.incrementAndGet();
					});
				} catch (Exception e) {
					long end = System.nanoTime();
                    responseTimes.add(TimeUnit.NANOSECONDS.toMillis(end - start));
                    failureCount.incrementAndGet();
                    e.printStackTrace();
				}
                futures.add(future);

                // Apply ramp-up period between thread submissions
                applyRampUpPeriod();
            }

            // Wait for all tasks of the current iteration to complete before moving to the next iteration
            for (Future<?> future : futures) {
                try {
                    future.get();  // Ensures that all threads in this iteration complete
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            
            testEndTime = System.currentTimeMillis();
            executorService.shutdown();
            printMetrics();

            System.out.println("Iteration " + iteration + " completed.");

        }

        executorService.shutdown();
    }

    public void applyRampUpPeriod() {
        if (rampUpPeriod > 0 && numberOfThreads > 0) {
            try {
                TimeUnit.SECONDS.sleep(rampUpPeriod / numberOfThreads);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Ramp-up period interrupted: " + e.getMessage());
            }
        }
    }
    
    private void printMetrics() {
        System.out.println("\n========== Performance Metrics ==========");
        System.out.println("Total Threads         : " + numberOfThreads);
        System.out.println("Iterations per Thread : " + loopcount);
        System.out.println("Total Requests        : " + (numberOfThreads * loopcount));
        System.out.println("Successful Requests   : " + successCount.get());
        System.out.println("Failed Requests       : " + failureCount.get());

        long totalTime = testEndTime - testStartTime;
        System.out.println("Total Time Taken (ms) : " + totalTime);

        double avgRespTime = getAverageResponseTime();
        System.out.println("Average Response Time : " + String.format("%.2f", avgRespTime) + " ms");

        double p90 = getPercentile(90);
        double p95 = getPercentile(95);
        System.out.println("90th Percentile       : " + String.format("%.2f", p90) + " ms");
        System.out.println("95th Percentile       : " + String.format("%.2f", p95) + " ms");

        double tps = getTPS();
        System.out.println("Throughput (TPS)      : " + String.format("%.2f", tps));
        System.out.println("==========================================\n");
    }

    private double getPercentile(double percentile) {
        List<Long> sorted = new ArrayList<>(responseTimes);
        if (sorted.isEmpty()) return 0;

        Collections.sort(sorted);
        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
        index = Math.min(index, sorted.size() - 1); // prevent out-of-bounds
        return sorted.get(index);
    }

    // Metric accessors
    public List<Long> getResponseTimes() {
        return responseTimes;
    }

    public int getSuccessCount() {
        return successCount.get();
    }

    public int getFailureCount() {
        return failureCount.get();
    }

    public long getTotalTimeTaken() {
        return testEndTime - testStartTime;
    }

    public double getAverageResponseTime() {
        return responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
    }

    public double getTPS() {
        return (numberOfThreads * loopcount) / ((testEndTime - testStartTime) / 1000.0);
    }

    public double getP90() {
        return getPercentile(90);
    }

    public double getP95() {
        return getPercentile(95);
    }
}


//package com.API_TestSuite.utils;
//
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.List;
//import java.util.concurrent.*;
//import java.util.concurrent.atomic.AtomicInteger;
//import java.util.function.BiConsumer;
//
//public class PerformanceTester {
//
//    private final int numberOfThreads;
//    private final int loopCount;
//    private final int rampUpPeriod;
//
//    private final List<Long> responseTimes = Collections.synchronizedList(new ArrayList<>());
//    private final AtomicInteger successCount = new AtomicInteger(0);
//    private final AtomicInteger failureCount = new AtomicInteger(0);
//    private long testStartTime;
//    private long testEndTime;
//
//    public PerformanceTester(int numberOfThreads, int loopCount, int rampUpPeriod) {
//        this.numberOfThreads = numberOfThreads;
//        this.loopCount = loopCount;
//        this.rampUpPeriod = rampUpPeriod;
//    }
//
//    public void runPerformanceTest(BiConsumer<Integer, Integer> testTask) {
//        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
//        List<Future<?>> futures = new ArrayList<>();
//        testStartTime = System.currentTimeMillis();
//
//        for (int threadNum = 1; threadNum <= numberOfThreads; threadNum++) {
//            int finalThreadNum = threadNum;
//            Runnable task = () -> {
//                for (int iteration = 1; iteration <= loopCount; iteration++) {
//                    long start = System.nanoTime();
//                    try {
//                        testTask.accept(finalThreadNum, iteration);
//                        long end = System.nanoTime();
//                        responseTimes.add(TimeUnit.NANOSECONDS.toMillis(end - start));
//                        successCount.incrementAndGet();
//                    } catch (Throwable t) {
//                        long end = System.nanoTime();
//                        responseTimes.add(TimeUnit.NANOSECONDS.toMillis(end - start));
//                        failureCount.incrementAndGet();
//                    }
//                }
//            };
//
//            futures.add(executor.submit(task));
//
//            // Ramp-up delay
//            if (rampUpPeriod > 0) {
//                try {
//                    Thread.sleep((rampUpPeriod * 1000L) / numberOfThreads);
//                } catch (InterruptedException e) {
//                    Thread.currentThread().interrupt();
//                }
//            }
//        }
//
//        for (Future<?> future : futures) {
//            try {
//                future.get();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//
//        testEndTime = System.currentTimeMillis();
//        executor.shutdown();
//        printMetrics();
//    }
//
//    private void printMetrics() {
//        System.out.println("\n========== Performance Metrics ==========");
//        System.out.println("Total Threads         : " + numberOfThreads);
//        System.out.println("Iterations per Thread : " + loopCount);
//        System.out.println("Total Requests        : " + (numberOfThreads * loopCount));
//        System.out.println("Successful Requests   : " + successCount.get());
//        System.out.println("Failed Requests       : " + failureCount.get());
//
//        long totalTime = testEndTime - testStartTime;
//        System.out.println("Total Time Taken (ms) : " + totalTime);
//
//        double avgRespTime = getAverageResponseTime();
//        System.out.println("Average Response Time : " + String.format("%.2f", avgRespTime) + " ms");
//
//        double p90 = getPercentile(90);
//        double p95 = getPercentile(95);
//        System.out.println("90th Percentile       : " + String.format("%.2f", p90) + " ms");
//        System.out.println("95th Percentile       : " + String.format("%.2f", p95) + " ms");
//
//        double tps = getTPS();
//        System.out.println("Throughput (TPS)      : " + String.format("%.2f", tps));
//        System.out.println("==========================================\n");
//    }
//
//    private double getPercentile(double percentile) {
//        List<Long> sorted = new ArrayList<>(responseTimes);
//        if (sorted.isEmpty()) return 0;
//
//        Collections.sort(sorted);
//        int index = (int) Math.ceil((percentile / 100.0) * sorted.size()) - 1;
//        index = Math.min(index, sorted.size() - 1); // prevent out-of-bounds
//        return sorted.get(index);
//    }
//
//    // Metric accessors
//    public List<Long> getResponseTimes() {
//        return responseTimes;
//    }
//
//    public int getSuccessCount() {
//        return successCount.get();
//    }
//
//    public int getFailureCount() {
//        return failureCount.get();
//    }
//
//    public long getTotalTimeTaken() {
//        return testEndTime - testStartTime;
//    }
//
//    public double getAverageResponseTime() {
//        return responseTimes.stream().mapToLong(Long::longValue).average().orElse(0);
//    }
//
//    public double getTPS() {
//        return (numberOfThreads * loopCount) / ((testEndTime - testStartTime) / 1000.0);
//    }
//
//    public double getP90() {
//        return getPercentile(90);
//    }
//
//    public double getP95() {
//        return getPercentile(95);
//    }
//}

