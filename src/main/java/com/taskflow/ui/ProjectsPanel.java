package com.taskflow.ui;

import com.taskflow.exception.ServiceException;
import com.taskflow.model.Member;
import com.taskflow.model.Project;
import com.taskflow.model.Role;
import com.taskflow.model.Session;
import com.taskflow.service.ProjectService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Projects management panel following the Tracky Design System.
 * Connected to ProjectService with SwingWorker for non-blocking database operations.
 */
public class ProjectsPanel extends JPanel {

    private final Session session;
    private final ProjectService projectService = new ProjectService();
    private Consumer<String> navigationListener;

    // --- Cached State ---
    private final List<Project> allProjects = new ArrayList<>();
    private final Map<Integer, Integer> projectProgress = new HashMap<>();
    private final Map<Integer, List<Member>> projectMembers = new HashMap<>();

    // --- UI Components ---
    private UITheme.RoundedTextField searchField;
    private JComboBox<String> statusFilterCombo;
    private DefaultTableModel tableModel;
    private JTable projectsTable;
    private JLabel totalValueLabel;
    private JLabel inProgressValueLabel;
    private JLabel completedValueLabel;
    private UITheme.RoundedButton newProjectButton;

    public ProjectsPanel(Session session) {
        this.session = session;
        initComponents();
        refreshData();
    }

    public void setNavigationListener(Consumer<String> navigationListener) {
        this.navigationListener = navigationListener;
    }

    /**
     * Loads projects, member counts, and progress from ProjectService asynchronously.
     */
    public void refreshData() {
        if (session == null) {
            return;
        }
        new SwingWorker<Void, Void>() {
            private List<Project> loadedProjects = List.of();
            private final Map<Integer, Integer> loadedProgress = new HashMap<>();
            private final Map<Integer, List<Member>> loadedMembers = new HashMap<>();
            private String errorMessage = null;

            @Override
            protected Void doInBackground() {
                try {
                    loadedProjects = projectService.listProjects(session);
                    for (Project p : loadedProjects) {
                        loadedProgress.put(p.getId(), projectService.getProjectProgress(session, p.getId()));
                        loadedMembers.put(p.getId(), projectService.listProjectMembers(session, p.getId()));
                    }
                } catch (ServiceException ex) {
                    errorMessage = ex.getMessage();
                }
                return null;
            }

            @Override
            protected void done() {
                if (errorMessage != null) {
                    JOptionPane.showMessageDialog(ProjectsPanel.this, errorMessage, "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                allProjects.clear();
                allProjects.addAll(loadedProjects);
                projectProgress.clear();
                projectProgress.putAll(loadedProgress);
                projectMembers.clear();
                projectMembers.putAll(loadedMembers);
                applyFiltersAndRender();
            }
        }.execute();
    }

    private void applyFiltersAndRender() {
        String query = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        String statusFilter = statusFilterCombo != null ? (String) statusFilterCombo.getSelectedItem() : "Tous";

        tableModel.setRowCount(0);
        int total = allProjects.size();
        int inProgress = 0;
        int completed = 0;

        for (Project p : allProjects) {
            int progress = projectProgress.getOrDefault(p.getId(), 0);
            if (progress >= 100) {
                completed++;
            } else {
                inProgress++;
            }

            if ("En cours".equals(statusFilter) && progress >= 100) {
                continue;
            }
            if ("Terminés".equals(statusFilter) && progress < 100) {
                continue;
            }

            if (!query.isEmpty()) {
                boolean matchesName = p.getName().toLowerCase().contains(query);
                boolean matchesDesc = p.getDescription() != null && p.getDescription().toLowerCase().contains(query);
                if (!matchesName && !matchesDesc) {
                    continue;
                }
            }

            int memberCount = projectMembers.getOrDefault(p.getId(), List.of()).size();
            tableModel.addRow(new Object[]{
                    p.getId(),
                    p.getName(),
                    p.getDescription(),
                    memberCount + " membre(s)",
                    progress,
                    p.getId()
            });
        }

        totalValueLabel.setText(String.valueOf(total));
        inProgressValueLabel.setText(String.valueOf(inProgress));
        completedValueLabel.setText(String.valueOf(completed));
    }

    // --- UI Construction ---
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UITheme.ASH_CANVAS);

        UITheme.SidebarPanel sidebar = new UITheme.SidebarPanel(session, "Projets", item -> {
            if (navigationListener != null) {
                navigationListener.accept(item);
            }
        });
        add(sidebar, BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout(0, UITheme.GAP));
        mainArea.setBackground(UITheme.ASH_CANVAS);
        mainArea.setBorder(new EmptyBorder(24, 28, 24, 28));

        mainArea.add(createHeaderPanel(), BorderLayout.NORTH);
        mainArea.add(createCenterContent(), BorderLayout.CENTER);

        add(mainArea, BorderLayout.CENTER);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(UITheme.GAP, 0));
        header.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel title = new JLabel("Gestion des projets");
        title.setFont(UITheme.displayFont(26));
        title.setForeground(UITheme.INKWELL_NAVY);

        JLabel subtitle = new JLabel("Gérez et suivez vos projets");
        subtitle.setFont(UITheme.bodyRegular(14));
        subtitle.setForeground(UITheme.SLATE);

        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(subtitle);

        newProjectButton = new UITheme.RoundedButton("+ Nouveau projet", UITheme.ButtonVariant.PRIMARY);
        newProjectButton.addActionListener(e -> openProjectFormDialog(null));

        boolean isAdmin = session == null || session.getRole() == Role.ADMIN;
        newProjectButton.setVisible(isAdmin);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        rightActions.setOpaque(false);
        rightActions.add(newProjectButton);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);
        return header;
    }

    private JPanel createCenterContent() {
        JPanel center = new JPanel(new BorderLayout(0, UITheme.GAP));
        center.setOpaque(false);

        JPanel topSection = new JPanel(new BorderLayout(0, UITheme.GAP));
        topSection.setOpaque(false);

        JPanel statsGrid = new JPanel(new GridLayout(1, 3, UITheme.GAP, 0));
        statsGrid.setOpaque(false);

        totalValueLabel = new JLabel("0");
        inProgressValueLabel = new JLabel("0");
        completedValueLabel = new JLabel("0");

        statsGrid.add(createStatCard("Total des projets", totalValueLabel, UITheme.INKWELL_NAVY));
        statsGrid.add(createStatCard("Projets en cours", inProgressValueLabel, UITheme.BUTTER_YELLOW));
        statsGrid.add(createStatCard("Projets terminés", completedValueLabel, UITheme.MINT_PULSE));

        // Search + Status Filter Row
        searchField = new UITheme.RoundedTextField("Rechercher un projet...");
        searchField.setPreferredSize(new Dimension(320, 42));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFiltersAndRender(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFiltersAndRender(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFiltersAndRender(); }
        });

        statusFilterCombo = new JComboBox<>(new String[]{"Tous", "En cours", "Terminés"});
        statusFilterCombo.setFont(UITheme.bodySemiBold(13));
        statusFilterCombo.setPreferredSize(new Dimension(150, 42));
        statusFilterCombo.setBackground(UITheme.PAPER_WHITE);
        statusFilterCombo.addActionListener(e -> applyFiltersAndRender());

        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filterRow.setOpaque(false);
        filterRow.add(searchField);
        filterRow.add(statusFilterCombo);

        topSection.add(statsGrid, BorderLayout.NORTH);
        topSection.add(filterRow, BorderLayout.SOUTH);

        UITheme.RoundedCardPanel tableCard = new UITheme.RoundedCardPanel();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"ID", "Nom du projet", "Description", "Membres", "Progression", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5;
            }
        };

        projectsTable = new JTable(tableModel);
        styleTable(projectsTable);

        JScrollPane scrollPane = new JScrollPane(projectsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(UITheme.PAPER_WHITE);

        tableCard.add(scrollPane, BorderLayout.CENTER);

        center.add(topSection, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);
        return center;
    }

    private UITheme.RoundedCardPanel createStatCard(String labelText, JLabel valueLabel, Color accentColor) {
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

        JLabel title = new JLabel(labelText);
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

    private void styleTable(JTable table) {
        table.setRowHeight(48);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(UITheme.PAPER_WHITE);
        table.setForeground(UITheme.GRAPHITE);
        table.setFont(UITheme.bodyRegular(13));
        table.setSelectionBackground(UITheme.ASH_CANVAS);
        table.setSelectionForeground(UITheme.INKWELL_NAVY);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(UITheme.PAPER_WHITE);
        header.setForeground(UITheme.SLATE);
        header.setFont(UITheme.bodySemiBold(12));
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.WARM_STONE));

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.ASH_CANVAS),
                        new EmptyBorder(0, 10, 0, 10)
                ));
                if (col == 1) {
                    lbl.setFont(UITheme.bodySemiBold(13));
                    lbl.setForeground(UITheme.INKWELL_NAVY);
                } else {
                    lbl.setFont(UITheme.bodyRegular(13));
                    lbl.setForeground(UITheme.GRAPHITE);
                }
                return lbl;
            }
        };

        for (int i = 0; i < 4; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(defaultRenderer);
        }

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
        table.getColumnModel().getColumn(5).setPreferredWidth(230);

        table.getColumnModel().getColumn(4).setCellRenderer(new ProgressCellRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(5).setCellEditor(new ActionCellEditor());
    }

    private static class ProgressCellRenderer extends JPanel implements TableCellRenderer {
        private final UITheme.RoundedProgressBar bar = new UITheme.RoundedProgressBar(0);
        private final JLabel pctLabel = new JLabel("0%");

        ProgressCellRenderer() {
            setLayout(new BorderLayout(8, 0));
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.ASH_CANVAS),
                    new EmptyBorder(0, 10, 0, 10)
            ));
            pctLabel.setFont(UITheme.bodySemiBold(12));
            pctLabel.setForeground(UITheme.INKWELL_NAVY);
            pctLabel.setPreferredSize(new Dimension(38, 20));
            add(bar, BorderLayout.CENTER);
            add(pctLabel, BorderLayout.EAST);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            int progress = value instanceof Integer ? (Integer) value : 0;
            bar.setValue(progress);
            bar.setFillColor(progress >= 100 ? UITheme.MINT_PULSE : UITheme.INKWELL_NAVY);
            pctLabel.setText(progress + "%");
            setBackground(isSelected ? UITheme.ASH_CANVAS : UITheme.PAPER_WHITE);
            return this;
        }
    }

    private JPanel createActionButtonsPanel(int projectId, JTable table) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        panel.setOpaque(true);
        panel.setBackground(UITheme.PAPER_WHITE);
        panel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.ASH_CANVAS));

        boolean isAdmin = session == null || session.getRole() == Role.ADMIN;

        UITheme.RoundedButton membersBtn = new UITheme.RoundedButton("Membres", UITheme.ButtonVariant.SECONDARY);
        membersBtn.setFont(UITheme.bodySemiBold(11));
        membersBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
        membersBtn.addActionListener(e -> {
            stopEditing(table);
            findProjectById(projectId).ifPresent(this::openManageMembersDialog);
        });
        panel.add(membersBtn);

        if (isAdmin) {
            UITheme.RoundedButton editBtn = new UITheme.RoundedButton("Modifier", UITheme.ButtonVariant.SECONDARY);
            editBtn.setFont(UITheme.bodySemiBold(11));
            editBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
            editBtn.addActionListener(e -> {
                stopEditing(table);
                findProjectById(projectId).ifPresent(this::openProjectFormDialog);
            });

            UITheme.RoundedButton deleteBtn = new UITheme.RoundedButton("Supprimer", UITheme.ButtonVariant.DANGER);
            deleteBtn.setFont(UITheme.bodySemiBold(11));
            deleteBtn.setBorder(new EmptyBorder(5, 10, 5, 10));
            deleteBtn.addActionListener(e -> {
                stopEditing(table);
                findProjectById(projectId).ifPresent(this::confirmAndDeleteProject);
            });

            panel.add(editBtn);
            panel.add(deleteBtn);
        }

        return panel;
    }

    private void stopEditing(JTable table) {
        if (table != null && table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
    }

    private class ActionCellRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            int projectId = value instanceof Integer ? (Integer) value : -1;
            JPanel p = createActionButtonsPanel(projectId, table);
            p.setBackground(isSelected ? UITheme.ASH_CANVAS : UITheme.PAPER_WHITE);
            return p;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private int currentProjectId = -1;

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentProjectId = value instanceof Integer ? (Integer) value : -1;
            return createActionButtonsPanel(currentProjectId, table);
        }

        @Override
        public Object getCellEditorValue() {
            return currentProjectId;
        }
    }

    // --- User Actions & Dialogs ---
    private Optional<Project> findProjectById(int id) {
        return allProjects.stream().filter(p -> p.getId() == id).findFirst();
    }

    private void openProjectFormDialog(Project existing) {
        boolean isEdit = existing != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, isEdit ? "Modifier le projet" : "Nouveau projet", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(440, 320);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(UITheme.PAPER_WHITE);
        dialog.setLayout(new BorderLayout(0, 16));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 24, 10, 24));

        JLabel titleLbl = new JLabel(isEdit ? "Modifier le projet" : "Créer un projet");
        titleLbl.setFont(UITheme.displayFont(20));
        titleLbl.setForeground(UITheme.INKWELL_NAVY);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLbl = new JLabel("Nom du projet *");
        nameLbl.setFont(UITheme.bodySemiBold(13));
        nameLbl.setForeground(UITheme.GRAPHITE);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        UITheme.RoundedTextField nameField = new UITheme.RoundedTextField("Ex: Refonte TaskFlow");
        if (isEdit) {
            nameField.setText(existing.getName());
        }
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLbl = new JLabel("Description");
        descLbl.setFont(UITheme.bodySemiBold(13));
        descLbl.setForeground(UITheme.GRAPHITE);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea descArea = new JTextArea(3, 20);
        descArea.setFont(UITheme.bodyRegular(13));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        if (isEdit && existing.getDescription() != null) {
            descArea.setText(existing.getDescription());
        }
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(new UITheme.RoundedBorder(UITheme.WARM_STONE, UITheme.INPUT_RADIUS));
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(titleLbl);
        form.add(Box.createVerticalStrut(14));
        form.add(nameLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(nameField);
        form.add(Box.createVerticalStrut(12));
        form.add(descLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(descScroll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 14));
        actions.setOpaque(false);
        actions.setBorder(new EmptyBorder(0, 14, 6, 14));

        UITheme.RoundedButton cancelBtn = new UITheme.RoundedButton("Annuler", UITheme.ButtonVariant.SECONDARY);
        cancelBtn.addActionListener(e -> dialog.dispose());

        UITheme.RoundedButton saveBtn = new UITheme.RoundedButton(isEdit ? "Enregistrer" : "Créer", UITheme.ButtonVariant.PRIMARY);
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String desc = descArea.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Le nom du projet est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saveBtn.setEnabled(false);
            new SwingWorker<Void, Void>() {
                private String error = null;

                @Override
                protected Void doInBackground() {
                    try {
                        if (isEdit) {
                            projectService.updateProject(session, existing.getId(), name, desc);
                        } else {
                            projectService.createProject(session, name, desc);
                        }
                    } catch (ServiceException ex) {
                        error = ex.getMessage();
                    }
                    return null;
                }

                @Override
                protected void done() {
                    saveBtn.setEnabled(true);
                    if (error != null) {
                        JOptionPane.showMessageDialog(dialog, error, "Erreur", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    dialog.dispose();
                    refreshData();
                }
            }.execute();
        });

        actions.add(cancelBtn);
        actions.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(actions, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void confirmAndDeleteProject(Project project) {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous vraiment supprimer le projet \"" + project.getName() + "\" ?",
                "Confirmation de suppression",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            new SwingWorker<Void, Void>() {
                private String error = null;

                @Override
                protected Void doInBackground() {
                    try {
                        projectService.deleteProject(session, project.getId());
                    } catch (ServiceException ex) {
                        error = ex.getMessage();
                    }
                    return null;
                }

                @Override
                protected void done() {
                    if (error != null) {
                        JOptionPane.showMessageDialog(ProjectsPanel.this, error, "Erreur", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    refreshData();
                }
            }.execute();
        }
    }

    private void openManageMembersDialog(Project project) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Membres — " + project.getName(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(460, 380);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(UITheme.PAPER_WHITE);
        dialog.setLayout(new BorderLayout(0, 12));

        List<Member> assigned = new ArrayList<>(projectMembers.getOrDefault(project.getId(), List.of()));
        boolean isAdmin = session == null || session.getRole() == Role.ADMIN;

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel("Membres affectés (" + assigned.size() + ")");
        title.setFont(UITheme.displayFont(18));
        title.setForeground(UITheme.INKWELL_NAVY);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        Runnable reloadList = () -> {
            listModel.clear();
            for (Member m : assigned) {
                listModel.addElement(m.getFullName() + "  (" + m.getEmail() + ")");
            }
            title.setText("Membres affectés (" + assigned.size() + ")");
        };
        reloadList.run();

        JList<String> memberList = new JList<>(listModel);
        memberList.setFont(UITheme.bodyRegular(13));
        memberList.setFixedCellHeight(34);
        JScrollPane scroll = new JScrollPane(memberList);
        scroll.setBorder(new UITheme.RoundedBorder(UITheme.WARM_STONE, UITheme.INPUT_RADIUS));

        content.add(title, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);

        if (isAdmin) {
            JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            controls.setOpaque(false);

            JComboBox<String> addCombo = new JComboBox<>();
            List<Member> availableMembers = new ArrayList<>();

            try {
                availableMembers.addAll(projectService.listAvailableMembers(session));
                for (Member m : availableMembers) {
                    addCombo.addItem(m.getFullName());
                }
            } catch (ServiceException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }

            UITheme.RoundedButton addBtn = new UITheme.RoundedButton("Ajouter", UITheme.ButtonVariant.PRIMARY);
            addBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
            addBtn.addActionListener(e -> {
                int idx = addCombo.getSelectedIndex();
                if (idx >= 0 && idx < availableMembers.size()) {
                    Member candidate = availableMembers.get(idx);
                    try {
                        projectService.addMemberToProject(session, project.getId(), candidate.getId());
                        assigned.add(candidate);
                        reloadList.run();
                        refreshData();
                    } catch (ServiceException ex) {
                        JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Information", JOptionPane.WARNING_MESSAGE);
                    }
                }
            });

            UITheme.RoundedButton removeBtn = new UITheme.RoundedButton("Retirer", UITheme.ButtonVariant.DANGER);
            removeBtn.setBorder(new EmptyBorder(6, 12, 6, 12));
            removeBtn.addActionListener(e -> {
                int selectedIdx = memberList.getSelectedIndex();
                if (selectedIdx >= 0 && selectedIdx < assigned.size()) {
                    Member target = assigned.get(selectedIdx);
                    try {
                        projectService.removeMemberFromProject(session, project.getId(), target.getId());
                        assigned.remove(selectedIdx);
                        reloadList.run();
                        refreshData();
                    } catch (ServiceException ex) {
                        JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            controls.add(addCombo);
            controls.add(addBtn);
            controls.add(removeBtn);
            content.add(controls, BorderLayout.SOUTH);
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        footer.setOpaque(false);
        UITheme.RoundedButton closeBtn = new UITheme.RoundedButton("Fermer", UITheme.ButtonVariant.SECONDARY);
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(closeBtn);

        dialog.add(content, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
