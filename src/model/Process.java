package model;

import java.io.Serializable;

public class Process implements Serializable {

    private int pid, arrivalTime, burstTime, remainingTime;
    private int completionTime, turnaroundTime, waitingTime;

    public Process(int pid, int at, int bt) {
        this.pid = pid;
        this.arrivalTime = at;
        this.burstTime = bt;
        this.remainingTime = bt;
    }

    public int getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getRemainingTime() { return remainingTime; }

    public void setRemainingTime(int r) { remainingTime = r; }

    public int getCompletionTime() { return completionTime; }
    public void setCompletionTime(int c) { completionTime = c; }

    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int t) { turnaroundTime = t; }

    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int w) { waitingTime = w; }

    public String toString() {
        return "P" + pid + " (AT=" + arrivalTime + ", BT=" + burstTime + ")";
    }
}