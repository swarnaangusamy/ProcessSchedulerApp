package service;

import model.Process;
import exception.InvalidProcessException;

import java.util.*;

public class Scheduler {

    private List<Process> processes = new ArrayList<>();

    public void addProcess(Process p) throws InvalidProcessException {
        if (p.getBurstTime() <= 0 || p.getArrivalTime() < 0) {
            throw new InvalidProcessException("Invalid process data");
        }

        for (Process existing : processes) {
            if (existing.getPid() == p.getPid()) {
                throw new InvalidProcessException("Duplicate PID not allowed");
            }
        }

        processes.add(p);
    }

    public void clearProcesses() {
        processes.clear();
    }

    public List<Process> getProcesses() {
        return processes;
    }

    // ================= FCFS =================
    public List<Process> fcfs() {
        List<Process> list = new ArrayList<>(processes);
        list.sort(Comparator.comparingInt(Process::getArrivalTime));

        int time = 0;

        for (Process p : list) {
            if (time < p.getArrivalTime()) {
                time = p.getArrivalTime();
            }

            time += p.getBurstTime();
            p.setCompletionTime(time);

            p.setTurnaroundTime(p.getCompletionTime() - p.getArrivalTime());
            p.setWaitingTime(p.getTurnaroundTime() - p.getBurstTime());
        }

        return list;
    }

    // ================= SJF =================
    public List<Process> sjf() {
        List<Process> list = new ArrayList<>(processes);
        List<Process> result = new ArrayList<>();

        int time = 0;

        while (!list.isEmpty()) {
            Process shortest = null;

            for (Process p : list) {
                if (p.getArrivalTime() <= time) {
                    if (shortest == null || p.getBurstTime() < shortest.getBurstTime()) {
                        shortest = p;
                    }
                }
            }

            if (shortest == null) {
                time++;
                continue;
            }

            time += shortest.getBurstTime();
            shortest.setCompletionTime(time);

            shortest.setTurnaroundTime(shortest.getCompletionTime() - shortest.getArrivalTime());
            shortest.setWaitingTime(shortest.getTurnaroundTime() - shortest.getBurstTime());

            result.add(shortest);
            list.remove(shortest);
        }

        return result;
    }

    // ================= FCFS Timeline =================
    public List<Integer> fcfsTimeline() {
        List<Process> list = new ArrayList<>(processes);
        list.sort(Comparator.comparingInt(Process::getArrivalTime));

        List<Integer> timeline = new ArrayList<>();
        int time = 0;

        for (Process p : list) {
            while (time < p.getArrivalTime()) {
                timeline.add(-1);
                time++;
            }

            for (int i = 0; i < p.getBurstTime(); i++) {
                timeline.add(p.getPid());
                time++;
            }
        }

        return timeline;
    }

    // ================= SJF Timeline =================
    public List<Integer> sjfTimeline() {
        List<Process> list = new ArrayList<>(processes);
        List<Integer> timeline = new ArrayList<>();

        int time = 0;

        while (!list.isEmpty()) {
            Process shortest = null;

            for (Process p : list) {
                if (p.getArrivalTime() <= time) {
                    if (shortest == null || p.getBurstTime() < shortest.getBurstTime()) {
                        shortest = p;
                    }
                }
            }

            if (shortest == null) {
                timeline.add(-1);
                time++;
                continue;
            }

            for (int i = 0; i < shortest.getBurstTime(); i++) {
                timeline.add(shortest.getPid());
                time++;
            }

            list.remove(shortest);
        }

        return timeline;
    }

    // ================= SRTF =================
    public List<Integer> srtfTimeline() {
        List<Process> list = new ArrayList<>();
        for (Process p : processes) {
            list.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime()));
        }

        List<Integer> timeline = new ArrayList<>();
        int time = 0;

        while (!list.isEmpty()) {
            Process shortest = null;

            for (Process p : list) {
                if (p.getArrivalTime() <= time && p.getRemainingTime() > 0) {
                    if (shortest == null || p.getRemainingTime() < shortest.getRemainingTime()) {
                        shortest = p;
                    }
                }
            }

            if (shortest == null) {
                timeline.add(-1);
                time++;
                continue;
            }

            timeline.add(shortest.getPid());
            shortest.setRemainingTime(shortest.getRemainingTime() - 1);

            if (shortest.getRemainingTime() == 0) {
                shortest.setCompletionTime(time + 1);
                list.remove(shortest);
            }

            time++;
        }

        return timeline;
    }

    // ================= Round Robin =================
    public List<Integer> roundRobinTimeline(int quantum) {

        Queue<Process> queue = new LinkedList<>();
        List<Integer> timeline = new ArrayList<>();

        List<Process> list = new ArrayList<>();
        for (Process p : processes) {
            list.add(new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime()));
        }

        int time = 0;

        while (!list.isEmpty() || !queue.isEmpty()) {

            Iterator<Process> it = list.iterator();
            while (it.hasNext()) {
                Process p = it.next();
                if (p.getArrivalTime() <= time) {
                    queue.add(p);
                    it.remove();
                }
            }

            if (queue.isEmpty()) {
                timeline.add(-1);
                time++;
                continue;
            }

            Process current = queue.poll();
            int exec = Math.min(quantum, current.getRemainingTime());

            for (int i = 0; i < exec; i++) {
                timeline.add(current.getPid());
                time++;
            }

            current.setRemainingTime(current.getRemainingTime() - exec);

            if (current.getRemainingTime() > 0) {
                queue.add(current);
            }
        }

        return timeline;
    }

    // ================= Metrics =================
    public Map<Integer, Process> computeMetricsFromTimeline(List<Integer> timeline) {

        Map<Integer, Process> map = new LinkedHashMap<>();

        for (Process p : processes) {
            map.put(p.getPid(), new Process(p.getPid(), p.getArrivalTime(), p.getBurstTime()));
        }

        int time = 0;

        for (int pid : timeline) {
            if (pid == -1) {
                time++;
                continue;
            }

            Process p = map.get(pid);
            p.setRemainingTime(p.getRemainingTime() - 1);

            if (p.getRemainingTime() == 0) {
                p.setCompletionTime(time + 1);
            }

            time++;
        }

        for (Process p : map.values()) {
            p.setTurnaroundTime(p.getCompletionTime() - p.getArrivalTime());
            p.setWaitingTime(p.getTurnaroundTime() - p.getBurstTime());
        }

        return map;
    }
}