package model;

public class Process {
    private int pid;
    private int arrivalTime;
    private int burstTime;
    private int remainingTime;

    private int completionTime;
    private int turnaroundTime;
    private int waitingTime;

    public Process(int pid, int arrivalTime, int burstTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }

    public int getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getBurstTime() { return burstTime; }
    public int getRemainingTime() { return remainingTime; }

    public void setRemainingTime(int rt) { this.remainingTime = rt; }

    public int getCompletionTime() { return completionTime; }
    public void setCompletionTime(int ct) { this.completionTime = ct; }

    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int tat) { this.turnaroundTime = tat; }

    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int wt) { this.waitingTime = wt; }

    @Override
    public String toString() {
        return "P" + pid + " (AT=" + arrivalTime + ", BT=" + burstTime + ")";
    }
}