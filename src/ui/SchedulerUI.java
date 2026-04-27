package ui;

import model.Process;
import service.Scheduler;
import exception.InvalidProcessException;

// AWT (only required ones)
import java.awt.Frame;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.TextArea;
import java.awt.Button;
import java.awt.Label;
import java.awt.Choice;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Font;

// Events
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Collections
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Comparator;

// Swing popup
import javax.swing.JOptionPane;

public class SchedulerUI extends Frame implements ActionListener {

    TextField pidField, arrivalField, burstField;
    TextArea displayArea;
    Button addBtn, runBtn, clearBtn;
    Choice algoChoice;

    Scheduler scheduler = new Scheduler();

    public SchedulerUI() {
        setTitle("CPU Scheduling Simulator");

        setLayout(new BorderLayout());

        Panel inputPanel = new Panel(new GridLayout(5, 2, 10, 10));

        inputPanel.add(new Label("PID"));
        pidField = new TextField();
        inputPanel.add(pidField);

        inputPanel.add(new Label("Arrival Time"));
        arrivalField = new TextField();
        inputPanel.add(arrivalField);

        inputPanel.add(new Label("Burst Time"));
        burstField = new TextField();
        inputPanel.add(burstField);

        inputPanel.add(new Label("Algorithm"));
        algoChoice = new Choice();
        algoChoice.add("FCFS");
        algoChoice.add("SJF");
        algoChoice.add("SRTF");
        algoChoice.add("ROUND ROBIN");
        inputPanel.add(algoChoice);

        addBtn = new Button("Add Process");
        runBtn = new Button("Run");
        clearBtn = new Button("Clear");

        inputPanel.add(addBtn);
        inputPanel.add(runBtn);

        add(inputPanel, BorderLayout.NORTH);

        displayArea = new TextArea();
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        add(displayArea, BorderLayout.CENTER);

        Panel bottomPanel = new Panel();
        bottomPanel.add(clearBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        runBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setSize(750, 550);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addBtn) {

                int pid = Integer.parseInt(pidField.getText());
                int at = Integer.parseInt(arrivalField.getText());
                int bt = Integer.parseInt(burstField.getText());

                Process p = new Process(pid, at, bt);
                scheduler.addProcess(p);

                displayArea.append("Added: " + p + "\n");

                pidField.setText("");
                arrivalField.setText("");
                burstField.setText("");

            } else if (e.getSource() == runBtn) {

                String algo = algoChoice.getSelectedItem();

                displayArea.append("\n==============================\n");
                displayArea.append("Algorithm: " + algo + "\n");
                displayArea.append("==============================\n");

                List<Integer> timeline;
                List<Process> resultList = null;
                Map<Integer, Process> resultMap = null;

                if (algo.equals("FCFS")) {
                    resultList = scheduler.fcfs();
                    timeline = scheduler.fcfsTimeline();
                }
                else if (algo.equals("SJF")) {
                    resultList = scheduler.sjf();
                    timeline = scheduler.sjfTimeline();
                }
                else if (algo.equals("SRTF")) {
                    timeline = scheduler.srtfTimeline();
                    resultMap = scheduler.computeMetricsFromTimeline(timeline);
                }
                else {
                    int q = Integer.parseInt(JOptionPane.showInputDialog("Enter Quantum"));
                    timeline = scheduler.roundRobinTimeline(q);
                    resultMap = scheduler.computeMetricsFromTimeline(timeline);
                }

                displayArea.append("\nPID  AT  BT  CT  TAT  WT\n");

                double totalWT = 0, totalTAT = 0;
                int size;

                if (resultList != null) {
                    size = resultList.size();
                    for (Process p : resultList) {
                        displayArea.append(String.format("%-4d %-3d %-3d %-3d %-4d %-3d\n",
                                p.getPid(),
                                p.getArrivalTime(),
                                p.getBurstTime(),
                                p.getCompletionTime(),
                                p.getTurnaroundTime(),
                                p.getWaitingTime()));

                        totalWT += p.getWaitingTime();
                        totalTAT += p.getTurnaroundTime();
                    }
                } else {
                    List<Process> sorted = new ArrayList<>(resultMap.values());
                    sorted.sort(Comparator.comparingInt(Process::getPid));
                    size = sorted.size();

                    for (Process p : sorted) {
                        displayArea.append(String.format("%-4d %-3d %-3d %-3d %-4d %-3d\n",
                                p.getPid(),
                                p.getArrivalTime(),
                                p.getBurstTime(),
                                p.getCompletionTime(),
                                p.getTurnaroundTime(),
                                p.getWaitingTime()));

                        totalWT += p.getWaitingTime();
                        totalTAT += p.getTurnaroundTime();
                    }
                }

                displayArea.append("\nAverage WT: " + (totalWT / size));
                displayArea.append("\nAverage TAT: " + (totalTAT / size));

                displayArea.append("\n\nGantt Chart:\n");

                displayArea.append("|");
                for (int p : timeline) {
                    if (p == -1)
                        displayArea.append(" Idle |");
                    else
                        displayArea.append(" P" + p + " |");
                }

                displayArea.append("\n0");
                for (int i = 1; i <= timeline.size(); i++) {
                    displayArea.append(String.format("%6d", i));
                }

                displayArea.append("\n\n------------------------------\n");
            }

            else if (e.getSource() == clearBtn) {
                scheduler.clearProcesses();
                displayArea.setText("");
            }

        } catch (Exception ex) {
            displayArea.append("Error: " + ex.getMessage() + "\n");
        }
    }
}