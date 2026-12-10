import java.util.Scanner;

public class ParallelSum {

    public static long sumSequential(long N) {
        long total = 0;
        for (long i  = 1; i <= N; i++) {
           
     total += i;
        }
        return total;

    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter N: ");
        long N = scanner.nextLong();
        System.out.print("Enter number of threads: ");
        int numThreads = scanner.nextInt();
        if (numThreads < 1) {
            numThreads = 1;

        }
        System.out.println();

        long sequentialTotal = sumSequential(N);
        System.out.println("Sequential Total: " + sequentialTotal);
        SumWorker[] workers = new SumWorker[numThreads];
        long chunk = N / numThreads;

        for (int i = 0; i < numThreads; i++) {
            long start = (i * chunk) + 1;
            long end = (i == numThreads - 1) ? N : (i + 1) * chunk;

            workers[i] = new SumWorker(start, end);
            workers[i].start();

        }
        long parallelTotal = 0;
        try {
            for (int i = 0; i < numThreads; i++) {
                workers[i].join();
                parallelTotal += workers[i].getPartialSum();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        }
        System.out.println("Parallel Total: " + parallelTotal);
        if (sequentialTotal == parallelTotal) {
            System.out.println("Verification: Totals match");
        } else {
            System.out.println("Verification: Totals do not match");
        }
        scanner.close();
    }
}

public class SumWorker extends Thread {

    private long start;
    private long end;
    private long partialSum;

    public SumWorker(long start, long end) {

        this.start = start;

        this.end = end;

        this.partialSum = 0;
    }

    public void run() {
        for (long i = start; i <= end; i++) {
            partialSum += i;
        }
    }

    public long getPartialSum() {
        return partialSum;
    }
}

