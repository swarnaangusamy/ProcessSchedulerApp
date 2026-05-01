package ui;

import model.Process;
import service.*;
import exception.InvalidProcessException;


// AWT (specific imports only)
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
import java.awt.Color;
import java.awt.Canvas;
import java.awt.Graphics;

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

// Others
import javax.swing.JOptionPane;
import java.sql.ResultSet;

public class SchedulerUI extends Frame implements ActionListener {

    TextField pidField, arrivalField, burstField;
    TextArea displayArea;
    Button addBtn, runBtn, clearBtn;
    Button saveBtn, loadBtn, dbBtn, viewDBBtn;
    Choice algoChoice;

    Scheduler scheduler = new Scheduler();
    FileService fileService = new FileService();
    DBService dbService = new DBService();

    double avgWT = 0, avgTAT = 0;

    public SchedulerUI() {

        setTitle("CPU Scheduling Simulator");
        setLayout(new BorderLayout());

        Panel inputPanel = new Panel(new GridLayout(5, 2));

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

        addBtn = new Button("Add");
        runBtn = new Button("Run");
        clearBtn = new Button("Clear");

        inputPanel.add(addBtn);
        inputPanel.add(runBtn);

        add(inputPanel, BorderLayout.NORTH);

        displayArea = new TextArea();
        displayArea.setFont(new Font("Monospaced", Font.BOLD, 14));
        displayArea.setBackground(Color.BLACK);
        displayArea.setForeground(Color.GREEN);
        add(displayArea, BorderLayout.CENTER);

        Panel bottom = new Panel();

        saveBtn = new Button("Save Session");
        loadBtn = new Button("Load Session");
        dbBtn = new Button("Save Result");
        viewDBBtn = new Button("View History");

        bottom.add(clearBtn);
        bottom.add(saveBtn);
        bottom.add(loadBtn);
        bottom.add(dbBtn);
        bottom.add(viewDBBtn);

        add(bottom, BorderLayout.SOUTH);

        addBtn.addActionListener(this);
        runBtn.addActionListener(this);
        clearBtn.addActionListener(this);
        saveBtn.addActionListener(this);
        loadBtn.addActionListener(this);
        dbBtn.addActionListener(this);
        viewDBBtn.addActionListener(this);

        try {
            dbService.createTable();
        } catch (Exception e) {}

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                dispose();
            }
        });

        setSize(800, 600);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {

        try {

            if (e.getSource() == addBtn) {

                int pid = Integer.parseInt(pidField.getText());
                int at = Integer.parseInt(arrivalField.getText());
                int bt = Integer.parseInt(burstField.getText());

                scheduler.addProcess(new Process(pid, at, bt));

                displayArea.append("Added: P" + pid + "\n");

                pidField.setText("");
                arrivalField.setText("");
                burstField.setText("");
            }

            else if (e.getSource() == runBtn) {

                String algo = algoChoice.getSelectedItem();

                displayArea.append("\n====================\n");
                displayArea.append("Algorithm: " + algo + "\n");
                displayArea.append("====================\n");

                List<Integer> timeline;
                List<Process> resultList = null;
                Map<Integer, Process> resultMap = null;

                if (algo.equals("FCFS")) {
                    resultList = scheduler.fcfs();
                    timeline = scheduler.fcfsTimeline();
                } else if (algo.equals("SJF")) {
                    resultList = scheduler.sjf();
                    timeline = scheduler.sjfTimeline();
                } else if (algo.equals("SRTF")) {
                    timeline = scheduler.srtfTimeline();
                    resultMap = scheduler.computeMetricsFromTimeline(timeline);
                } else {
                    int q = Integer.parseInt(JOptionPane.showInputDialog("Quantum"));
                    timeline = scheduler.roundRobinTimeline(q);
                    resultMap = scheduler.computeMetricsFromTimeline(timeline);
                }

                displayArea.append("\n--- Process Table ---\n");
                displayArea.append("PID  AT  BT  CT  TAT  WT\n");

                double totalWT = 0, totalTAT = 0;
                int size;

                if (resultList != null) {
                    size = resultList.size();
                    for (Process p : resultList) {
                        displayArea.append(String.format("%-4d %-3d %-3d %-3d %-4d %-3d\n",
                                p.getPid(), p.getArrivalTime(), p.getBurstTime(),
                                p.getCompletionTime(), p.getTurnaroundTime(), p.getWaitingTime()));
                        totalWT += p.getWaitingTime();
                        totalTAT += p.getTurnaroundTime();
                    }
                } else {
                    List<Process> sorted = new ArrayList<>(resultMap.values());
                    sorted.sort(Comparator.comparingInt(Process::getPid));
                    size = sorted.size();

                    for (Process p : sorted) {
                        displayArea.append(String.format("%-4d %-3d %-3d %-3d %-4d %-3d\n",
                                p.getPid(), p.getArrivalTime(), p.getBurstTime(),
                                p.getCompletionTime(), p.getTurnaroundTime(), p.getWaitingTime()));
                        totalWT += p.getWaitingTime();
                        totalTAT += p.getTurnaroundTime();
                    }
                }

                avgWT = totalWT / size;
                avgTAT = totalTAT / size;

                displayArea.append("\nAvg WT: " + avgWT);
                displayArea.append("\nAvg TAT: " + avgTAT);

                displayArea.append("\n\n--- Gantt Chart ---\n|");

                for (int p : timeline) {
                    if (p == -1) displayArea.append(" Idle |");
                    else displayArea.append(" P" + p + " |");
                }

                displayArea.append("\n0");
                for (int i = 1; i <= timeline.size(); i++) {
                    displayArea.append(String.format("%5d", i));
                }

                displayArea.append("\n");

                drawGantt(timeline);
            }

            else if (e.getSource() == saveBtn) {
                fileService.save(scheduler.getProcesses());
                displayArea.append("\nSession saved\n");
            }

            else if (e.getSource() == loadBtn) {

                scheduler.clearProcesses();
                List<Process> list = fileService.load();

                displayArea.append("\n--- Loaded Processes ---\n");

                for (Process p : list) {
                    scheduler.addProcess(p);
                    displayArea.append(p.toString() + "\n");
                }
            }

            else if (e.getSource() == dbBtn) {
                dbService.saveResult(algoChoice.getSelectedItem(), avgWT, avgTAT);
                displayArea.append("\nSaved to DB\n");
            }

            else if (e.getSource() == viewDBBtn) {

                ResultSet rs = dbService.getResults();

                displayArea.append("\n--- DB HISTORY ---\n");

                while (rs.next()) {
                    displayArea.append(
                            rs.getString("algorithm") +
                                    "  WT:" + rs.getDouble("avg_wt") +
                                    "  TAT:" + rs.getDouble("avg_tat") + "\n"
                    );
                }
            }

            else if (e.getSource() == clearBtn) {
                scheduler.clearProcesses();
                displayArea.setText("");
            }

        } catch (Exception ex) {
            displayArea.append("\nError\n");
        }
    }

    // GRAPHICAL GANTT
    public void drawGantt(List<Integer> timeline) {

        Frame f = new Frame("Gantt Chart");
        f.setSize(800, 200);

        f.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e){
                f.dispose();
            }
        });


        Canvas canvas = new Canvas() {
            public void paint(Graphics g) {

                int x = 50;
                int y = 80;

                for (int i = 0; i < timeline.size(); i++) {

                    int p = timeline.get(i);

                    if (p == -1) g.setColor(Color.GRAY);
                    else g.setColor(Color.CYAN);

                    g.fillRect(x, y, 40, 40);
                    g.setColor(Color.BLACK);

                    if (p == -1) g.drawString("Idle", x + 5, y + 25);
                    else g.drawString("P" + p, x + 10, y + 25);

                    g.drawRect(x, y, 40, 40);
                    g.drawString(String.valueOf(i), x, y + 60);

                    x += 40;
                }

                g.drawString(String.valueOf(timeline.size()), x, y + 60);
            }
        };

        f.add(canvas);
        f.setVisible(true);
    }
}