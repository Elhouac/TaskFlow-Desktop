package com.taskflow.ui;

import com.taskflow.exception.ServiceException;
import com.taskflow.model.Member;
import com.taskflow.model.Project;
import com.taskflow.model.Role;
import com.taskflow.model.Session;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.ProjectService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Dashboard panel following the Tracky Design System.
 * Connected to ProjectService with SwingWorker for non-blocking database statistics.
 */
public class DashboardPanel extends JPanel {

    private final Session session;
    private final ProjectService projectService = new ProjectService();
    private Consumer<String> navigationListener;

    // --- Dynamic Data ---
    private int totalProjects;
    private int totalMembers;
    private int totalTasks;
    private int completedTasks;
    private final Map<String, Integer> projectProgressMap = new LinkedHashMap<>();
    private final Map<TaskStatus, Integer> taskDistribution = new EnumMap<>(TaskStatus.class);
    private List<ActivityItem> recentActivities = new ArrayList<>();

    // --- UI Components ---
    private JLabel projectsCountLabel;
    private JLabel membersCountLabel;
    private JLabel tasksCountLabel;
    private JLabel doneTasksCountLabel;
    private JPanel progressListPanel;
    private JPanel activityListPanel;
    private TaskChartPanel taskChartPanel;

    private record ActivityItem(String title, String detail, String badgeText, Color badgeBg, Color badgeFg) {}

    public DashboardPanel(Session session) {
        this.session = session;
        for (TaskStatus status : TaskStatus.values()) {
            taskDistribution.put(status, 0);
        }
        initComponents();
        refreshData();
    }

    public void setNavigationListener(Consumer<String> navigationListener) {
        this.navigationListener = navigationListener;
    }

    /**
     * Refreshes dashboard statistics, progress bars, activities, and chart from ProjectService.
     */
    public void refreshData() {
        if (session == null || session.getRole() == Role.MEMBER) {
            return;
        }
        new SwingWorker<Void, Void>() {
            private int loadedProjectsCount;
            private int loadedMembersCount;
            private int loadedTotalTasks;
            private int loadedDoneTasks;
            private final Map<String, Integer> loadedProgress = new LinkedHashMap<>();
            private Map<TaskStatus, Integer> loadedDistribution = new EnumMap<>(TaskStatus.class);
            private final List<ActivityItem> loadedActivities = new ArrayList<>();
            private String errorMessage = null;

            @Override
            protected Void doInBackground() {
                try {
                    List<Project> projects = projectService.listProjects(session);
                    List<Member> members = projectService.listAvailableMembers(session);
                    loadedDistribution = projectService.getTaskDistribution(session);

                    loadedProjectsCount = projects.size();
                    loadedMembersCount = members.size();

                    int todo = loadedDistribution.getOrDefault(TaskStatus.TODO, 0);
                    int doing = loadedDistribution.getOrDefault(TaskStatus.DOING, 0);
                    int done = loadedDistribution.getOrDefault(TaskStatus.DONE, 0);
                    loadedTotalTasks = todo + doing + done;
                    loadedDoneTasks = done;

                    for (Project p : projects) {
                        int prog = projectService.getProjectProgress(session, p.getId());
                        loadedProgress.put(p.getName(), prog);
                        if (loadedActivities.size() < 4) {
                            String badge = prog >= 100 ? "Terminé" : "En cours";
                            Color bg = prog >= 100 ? UITheme.MINT_PULSE : UITheme.BUTTER_YELLOW;
                            loadedActivities.add(new ActivityItem(
                                    p.getName(),
                                    "Progression actuelle : " + prog + "%",
                                    badge,
                                    bg,
                                    UITheme.INKWELL_NAVY
                            ));
                        }
                    }
                } catch (ServiceException ex) {
                    errorMessage = ex.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(DashboardPanel.this, errorMessage, "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                totalProjects = loadedProjectsCount;
                totalMembers = loadedMembersCount;
                totalTasks = loadedTotalTasks;
                completedTasks = loadedDoneTasks;

                projectProgressMap.clear();
                projectProgressMap.putAll(loadedProgress);

                taskDistribution.clear();
                taskDistribution.putAll(loadedDistribution);

                recentActivities = loadedActivities;
                renderDashboard();
            }
        }.execute();
    }

    private void renderDashboard() {
        projectsCountLabel.setText(String.valueOf(totalProjects));
        membersCountLabel.setText(String.valueOf(totalMembers));
        tasksCountLabel.setText(String.valueOf(totalTasks));
        doneTasksCountLabel.setText(String.valueOf(completedTasks));

        progressListPanel.removeAll();
        if (projectProgressMap.isEmpty()) {
            JLabel empty = new JLabel("Aucun projet disponible.");
            empty.setFont(UITheme.bodyRegular(13));
            empty.setForeground(UITheme.SLATE);
            progressListPanel.add(empty);
        } else {
            for (Map.Entry<String, Integer> entry : projectProgressMap.entrySet()) {
                progressListPanel.add(createProgressRow(entry.getKey(), entry.getValue()));
                progressListPanel.add(Box.createVerticalStrut(12));
            }
        }
        progressListPanel.revalidate();
        progressListPanel.repaint();

        activityListPanel.removeAll();
        if (recentActivities.isEmpty()) {
            JLabel empty = new JLabel("Aucune activité récente.");
            empty.setFont(UITheme.bodyRegular(13));
            empty.setForeground(UITheme.SLATE);
            activityListPanel.add(empty);
        } else {
            for (ActivityItem item : recentActivities) {
                activityListPanel.add(createActivityRow(item));
                activityListPanel.add(Box.createVerticalStrut(10));
            }
        }
        activityListPanel.revalidate();
        activityListPanel.repaint();

        taskChartPanel.repaint();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.ASH_CANVAS);

        UITheme.SidebarPanel sidebar = new UITheme.SidebarPanel(session, "Dashboard", item -> {
            if (navigationListener != null) {
                navigationListener.accept(item);
            }
        });
        add(sidebar, BorderLayout.WEST);

        if (session != null && session.getRole() == Role.MEMBER) {
            add(createRestrictedPanel(), BorderLayout.CENTER);
            return;
        }

        JPanel mainArea = new JPanel(new BorderLayout(0, UITheme.GAP));
        mainArea.setBackground(UITheme.ASH_CANVAS);
        mainArea.setBorder(new EmptyBorder(24, 28, 24, 28));

        mainArea.add(createHeaderPanel(), BorderLayout.NORTH);
        mainArea.add(createBodyPanel(), BorderLayout.CENTER);

        add(mainArea, BorderLayout.CENTER);
    }

    private JPanel createRestrictedPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(UITheme.ASH_CANVAS);

        UITheme.RoundedCardPanel card = new UITheme.RoundedCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420, 170));

        JLabel title = new JLabel("Accès réservé aux administrateurs");
        title.setFont(UITheme.displayFont(20));
        title.setForeground(UITheme.INKWELL_NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("Le tableau de bord administrateur n'est pas disponible pour le rôle Membre.");
        desc.setFont(UITheme.bodyRegular(13));
        desc.setForeground(UITheme.SLATE);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(desc);
        card.add(Box.createVerticalGlue());

        wrapper.add(card);
        return wrapper;
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);

        JLabel title = new JLabel("Tableau de bord");
        title.setFont(UITheme.displayFont(26));
        title.setForeground(UITheme.INKWELL_NAVY);

        JLabel subtitle = new JLabel("Vue générale de votre activité");
        subtitle.setFont(UITheme.bodyRegular(14));
        subtitle.setForeground(UITheme.SLATE);

        left.add(title);
        left.add(Box.createVerticalStrut(4));
        left.add(subtitle);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH);
        String formattedDate = LocalDate.now().format(fmt);
        formattedDate = formattedDate.substring(0, 1).toUpperCase() + formattedDate.substring(1);

        UITheme.StatusBadge dateBadge = new UITheme.StatusBadge(formattedDate, UITheme.PAPER_WHITE, UITheme.INKWELL_NAVY);
        dateBadge.setBorder(new EmptyBorder(8, 14, 8, 14));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        right.setOpaque(false);
        right.add(dateBadge);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel createBodyPanel() {
        JPanel body = new JPanel(new BorderLayout(0, UITheme.GAP));
        body.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, UITheme.GAP, 0));
        statsGrid.setOpaque(false);

        projectsCountLabel = new JLabel("0");
        membersCountLabel = new JLabel("0");
        tasksCountLabel = new JLabel("0");
        doneTasksCountLabel = new JLabel("0");

        statsGrid.add(createHighlightStatCard("Total projets", projectsCountLabel));
        statsGrid.add(createStatCard("Total membres", membersCountLabel, UITheme.BUTTER_YELLOW));
        statsGrid.add(createStatCard("Total tâches", tasksCountLabel, UITheme.INKWELL_NAVY));
        statsGrid.add(createStatCard("Tâches terminées", doneTasksCountLabel, UITheme.MINT_PULSE));

        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, UITheme.GAP, 0));
        lowerGrid.setOpaque(false);

        JPanel leftColumn = new JPanel(new GridLayout(2, 1, 0, UITheme.GAP));
        leftColumn.setOpaque(false);

        UITheme.RoundedCardPanel progressCard = new UITheme.RoundedCardPanel();
        progressCard.setLayout(new BorderLayout(0, 12));
        JLabel progTitle = new JLabel("Progression des projets");
        progTitle.setFont(UITheme.displayFont(17));
        progTitle.setForeground(UITheme.INKWELL_NAVY);

        progressListPanel = new JPanel();
        progressListPanel.setLayout(new BoxLayout(progressListPanel, BoxLayout.Y_AXIS));
        progressListPanel.setOpaque(false);

        progressCard.add(progTitle, BorderLayout.NORTH);
        progressCard.add(progressListPanel, BorderLayout.CENTER);

        UITheme.RoundedCardPanel activityCard = new UITheme.RoundedCardPanel();
        activityCard.setLayout(new BorderLayout(0, 12));
        JLabel actTitle = new JLabel("Activité récente");
        actTitle.setFont(UITheme.displayFont(17));
        actTitle.setForeground(UITheme.INKWELL_NAVY);

        activityListPanel = new JPanel();
        activityListPanel.setLayout(new BoxLayout(activityListPanel, BoxLayout.Y_AXIS));
        activityListPanel.setOpaque(false);

        activityCard.add(actTitle, BorderLayout.NORTH);
        activityCard.add(activityListPanel, BorderLayout.CENTER);

        leftColumn.add(progressCard);
        leftColumn.add(activityCard);

        UITheme.RoundedCardPanel chartCard = new UITheme.RoundedCardPanel();
        chartCard.setLayout(new BorderLayout(0, 12));
        JLabel chartTitle = new JLabel("Répartition des tâches");
        chartTitle.setFont(UITheme.displayFont(17));
        chartTitle.setForeground(UITheme.INKWELL_NAVY);

        taskChartPanel = new TaskChartPanel();
        chartCard.add(chartTitle, BorderLayout.NORTH);
        chartCard.add(taskChartPanel, BorderLayout.CENTER);

        lowerGrid.add(leftColumn);
        lowerGrid.add(chartCard);

        body.add(statsGrid, BorderLayout.NORTH);
        body.add(lowerGrid, BorderLayout.CENTER);
        return body;
    }

    private UITheme.RoundedCardPanel createHighlightStatCard(String titleText, JLabel valueLabel) {
        UITheme.RoundedCardPanel card = new UITheme.RoundedCardPanel(
                UITheme.HIGHLIGHT_RADIUS, UITheme.INKWELL_NAVY, null
        );
        card.setLayout(new BorderLayout(0, 8));

        JLabel title = new JLabel(titleText);
        title.setFont(UITheme.bodySemiBold(13));
        title.setForeground(UITheme.MINT_PULSE);

        valueLabel.setFont(UITheme.displayFont(30));
        valueLabel.setForeground(UITheme.PAPER_WHITE);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private UITheme.RoundedCardPanel createStatCard(String titleText, JLabel valueLabel, Color accentColor) {
        UITheme.RoundedCardPanel card = new UITheme.RoundedCardPanel();
        card.setLayout(new BorderLayout(0, 8));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);

        JPanel dot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fillOval(0, 2, 10, 10);
                g2.dispose();
            }
        };
        dot.setPreferredSize(new Dimension(10, 14));
        dot.setOpaque(false);

        JLabel title = new JLabel(titleText);
        title.setFont(UITheme.bodySemiBold(13));
        title.setForeground(UITheme.SLATE);

        topRow.add(dot);
        topRow.add(title);

        valueLabel.setFont(UITheme.displayFont(28));
        valueLabel.setForeground(UITheme.INKWELL_NAVY);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createProgressRow(String projectName, int progress) {
        JPanel row = new JPanel(new BorderLayout(0, 6));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JPanel labelRow = new JPanel(new BorderLayout());
        labelRow.setOpaque(false);

        JLabel nameLbl = new JLabel(projectName);
        nameLbl.setFont(UITheme.bodySemiBold(13));
        nameLbl.setForeground(UITheme.INKWELL_NAVY);

        JLabel pctLbl = new JLabel(progress + "%");
        pctLbl.setFont(UITheme.bodySemiBold(12));
        pctLbl.setForeground(UITheme.SLATE);

        labelRow.add(nameLbl, BorderLayout.WEST);
        labelRow.add(pctLbl, BorderLayout.EAST);

        UITheme.RoundedProgressBar bar = new UITheme.RoundedProgressBar(progress);
        bar.setFillColor(progress >= 100 ? UITheme.MINT_PULSE : UITheme.INKWELL_NAVY);

        row.add(labelRow, BorderLayout.NORTH);
        row.add(bar, BorderLayout.SOUTH);
        return row;
    }

    private JPanel createActivityRow(ActivityItem item) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel titleLbl = new JLabel(item.title());
        titleLbl.setFont(UITheme.bodySemiBold(13));
        titleLbl.setForeground(UITheme.INKWELL_NAVY);

        JLabel detailLbl = new JLabel(item.detail());
        detailLbl.setFont(UITheme.bodyRegular(12));
        detailLbl.setForeground(UITheme.SLATE);

        textCol.add(titleLbl);
        textCol.add(detailLbl);

        UITheme.StatusBadge badge = new UITheme.StatusBadge(item.badgeText(), item.badgeBg(), item.badgeFg());

        row.add(textCol, BorderLayout.CENTER);
        row.add(badge, BorderLayout.EAST);
        return row;
    }

    private class TaskChartPanel extends JPanel {
        TaskChartPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int todo = taskDistribution.getOrDefault(TaskStatus.TODO, 0);
            int doing = taskDistribution.getOrDefault(TaskStatus.DOING, 0);
            int done = taskDistribution.getOrDefault(TaskStatus.DONE, 0);
            int total = todo + doing + done;
            int sum = Math.max(1, total);

            int size = Math.min(getWidth() - 40, getHeight() - 90);
            size = Math.max(120, Math.min(size, 220));
            int x = (getWidth() - size) / 2;
            int y = 16;

            g2.setStroke(new BasicStroke(24f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));

            if (total == 0) {
                g2.setColor(UITheme.ASH_CANVAS);
                g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));
            } else {
                double startAngle = 90;
                double todoAngle = -(todo * 360.0 / sum);
                double doingAngle = -(doing * 360.0 / sum);
                double doneAngle = -(done * 360.0 / sum);

                g2.setColor(UITheme.BUTTER_YELLOW);
                g2.draw(new Arc2D.Double(x, y, size, size, startAngle, todoAngle, Arc2D.OPEN));
                startAngle += todoAngle;

                g2.setColor(UITheme.INKWELL_NAVY);
                g2.draw(new Arc2D.Double(x, y, size, size, startAngle, doingAngle, Arc2D.OPEN));
                startAngle += doingAngle;

                g2.setColor(UITheme.MINT_PULSE);
                g2.draw(new Arc2D.Double(x, y, size, size, startAngle, doneAngle, Arc2D.OPEN));
            }

            g2.setColor(UITheme.INKWELL_NAVY);
            g2.setFont(UITheme.displayFont(26));
            String centerStr = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(centerStr, x + (size - fm.stringWidth(centerStr)) / 2, y + size / 2 + 6);

            g2.setColor(UITheme.SLATE);
            g2.setFont(UITheme.bodyRegular(12));
            String sub = "Tâches";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(sub, x + (size - fmSub.stringWidth(sub)) / 2, y + size / 2 + 24);

            int legendY = y + size + 36;
            drawLegendItem(g2, getWidth() / 2 - 130, legendY, UITheme.BUTTER_YELLOW, "TODO (" + todo + ")");
            drawLegendItem(g2, getWidth() / 2 - 30, legendY, UITheme.INKWELL_NAVY, "DOING (" + doing + ")");
            drawLegendItem(g2, getWidth() / 2 + 75, legendY, UITheme.MINT_PULSE, "DONE (" + done + ")");

            g2.dispose();
        }

        private void drawLegendItem(Graphics2D g2, int x, int y, Color color, String text) {
            g2.setColor(color);
            g2.fillOval(x, y - 9, 10, 10);
            g2.setColor(UITheme.GRAPHITE);
            g2.setFont(UITheme.bodySemiBold(12));
            g2.drawString(text, x + 15, y);
        }
    }
}
