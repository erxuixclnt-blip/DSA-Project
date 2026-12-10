import java.util.ArrayList;
import java.util.List;

public class CpuSchedulingSim {

    public static List<Process> createProcessTable() {
        List<Process> list = new ArrayList<>();

        list.add(new Process("P1", 7));
        list.add(new Process("P2", 4));
        list.add(new Process("P3", 1));
        list.add(new Process("P4", 5));
        list.add(new Process("P5", 3));

        return list;
    }

    public static void runInOrder(List<Process> order) {
        StringBuilder gantt = new StringBuilder("Gantt: 0");
        int time = 0;

        for (Process p : order) {
            p.startTime = time;
            time += p.burst;
            p.finishTime = time;

            gantt.append(" | ")
                    .append(p.id)
                    .append(" | ")
                    .append(time);
        }

        System.out.println(gantt);
        printResults(order);
    }

    public static void printResults(List<Process> list) {
        double totalWait = 0;
        double totalTurn = 0;
        List<Process> byId = new ArrayList<>(list);

        for (int i = 1; i < byId.size(); i++) {
            Process key = byId.get(i);
            int j = i - 1;

            while (j >= 0 && byId.get(j).id.compareTo(key.id) > 0) {
                byId.set(j + 1, byId.get(j));
                j--;
            }

            byId.set(j + 1, key);
        }

        for (Process p : byId) {
            p.turnaround = p.finishTime;
            p.waiting = p.turnaround - p.burst;

            totalWait += p.waiting;
            totalTurn += p.turnaround;

            System.out.println(
                    p.id + " W=" + p.waiting + " T=" + p.turnaround
            );
        }

        int n = byId.size();

        System.out.println(
                "AVG Waiting=" + (totalWait / n)
                + " AVG Turnaround=" + (totalTurn / n)
        );
    }

    public static void main(String[] args) {
        FCFS.run(createProcessTable());
        System.out.println();

        SJF.run(createProcessTable());
        System.out.println();

        RoundRobin.run(createProcessTable());
    }
}


public class Process {

    String id;
    int burst;
    int remaining;
    int startTime;
    int finishTime;
    int turnaround;
    int waiting;

    public Process(String id, int burst) {
        this.id = id;
        this.burst = burst;
        this.remaining = burst;
        this.startTime = -1;
    }
}


import java.util.List;

public class FCFS {

    public static void run(List<Process> list) {
        System.out.println("== FCFS ==");
        CpuSchedulingSim.runInOrder(list);
    }
}

import java.util.ArrayList;
import java.util.List;

public class SJF {

    public static void run(List<Process> table) {
        System.out.println("== SJF (non-preemptive) ==");

        List<Process> sorted = new ArrayList<>(table);

        for (int i = 1; i < sorted.size(); i++) {
            Process key = sorted.get(i);
            int j = i - 1;

            while (j >= 0 && sorted.get(j).burst > key.burst) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            sorted.set(j + 1, key);
        }

        StringBuilder order = new StringBuilder("Order: ");

        for (int i = 0; i < sorted.size(); i++) {
            order.append(sorted.get(i).id);

            if (i < sorted.size() - 1) {
                order.append(", ");
            }
        }

        System.out.println(order);
        CpuSchedulingSim.runInOrder(sorted);
    }
}


import java.util.List;

public class RoundRobin {

    public static void run(List<Process> processes) {
        final int quantum = 2;
        int[] remaining = new int[processes.size()];

        for (int i = 0; i < processes.size(); i++) {
            remaining[i] = processes.get(i).burst;
        }

        StringBuilder gantt = new StringBuilder("Gantt: 0");
        int time = 0;
        int finished = 0;

        while (finished < processes.size()) {
            for (int i = 0; i < processes.size(); i++) {
                if (remaining[i] == 0) {
                    continue;
                }

                Process p = processes.get(i);

                if (p.startTime == -1) {
                    p.startTime = time;
                }

                int slice = Math.min(quantum, remaining[i]);
                remaining[i] -= slice;
                time += slice;

                gantt.append(" | ")
                        .append(p.id)
                        .append(" | ")
                        .append(time);

                if (remaining[i] == 0) {
                    p.finishTime = time;
                    finished++;
                }
            }
        }

        System.out.println("== Round Robin (quantum=" + quantum + ") ==");
        System.out.println(gantt);
        CpuSchedulingSim.printResults(processes);
    }
}

