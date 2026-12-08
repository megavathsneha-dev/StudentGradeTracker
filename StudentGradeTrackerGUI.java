import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentGradeTrackerGUI extends JFrame {
    private static final Color NAVY = new Color(20, 31, 56);
    private static final Color NAVY_LIGHT = new Color(31, 46, 78);
    private static final Color BLUE = new Color(65, 105, 225);
    private static final Color PURPLE = new Color(126, 87, 194);
    private static final Color BG = new Color(245, 247, 252);
    private static final Color TEXT = new Color(39, 49, 68);
    private static final Color MUTED = new Color(119, 130, 151);
    private static final String[] SUBJECTS = { "Java", "Python", "DBMS", "OS", "Networks" };

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final JLabel pageTitle = new JLabel("Overview");
    private final JLabel status = new JLabel("Ready");
    private final List<JButton> navButtons = new ArrayList<>();
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> tableSorter;
    private JTextField tableSearch;

    public StudentGradeTrackerGUI() {
        super("Student Grade Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(buildSidebar(), BorderLayout.WEST);
        add(buildWorkspace(), BorderLayout.CENTER);

        showPage("Dashboard");
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(238, 0));
        sidebar.setBackground(NAVY);

        JPanel brand = new JPanel();
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(28, 22, 28, 15));
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));

        JLabel mark = new JLabel("SG");
        mark.setOpaque(true);
        mark.setBackground(new Color(70, 96, 180));
        mark.setForeground(Color.WHITE);
        mark.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setPreferredSize(new Dimension(46, 46));
        mark.setMaximumSize(new Dimension(46, 46));
        mark.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel name = new JLabel("Student Tracker");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setBorder(new EmptyBorder(15, 0, 4, 0));

        JLabel sub = new JLabel("ACADEMIC MANAGEMENT");
        sub.setForeground(new Color(153, 169, 198));
        sub.setFont(new Font("Segoe UI", Font.BOLD, 9));

        brand.add(mark);
        brand.add(name);
        brand.add(sub);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(8, 12, 12, 12));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        addNav(menu, "▦", "Dashboard", "Dashboard");
        addNav(menu, "＋", "Add Student", "Add Student");
        addNav(menu, "▤", "View Students", "View Students");
        addNav(menu, "⌕", "Search Student", "Search Student");
        addNav(menu, "✎", "Update Student", "Update Student");
        addNav(menu, "×", "Delete Student", "Delete Student");
        addNav(menu, "▧", "Reports & Export", "Reports");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(10, 12, 18, 12));
        JButton exit = navButton("⇥", "Exit");
        exit.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Close Student Grade Tracker?", "Exit",
                    JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION)
                dispose();
        });
        bottom.add(exit, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNav(JPanel menu, String icon, String label, String page) {
        JButton button = navButton(icon, label);
        button.addActionListener(e -> {
            if ("Add Student".equals(page))
                showAddStudent();
            else if ("Update Student".equals(page))
                chooseStudentToUpdate();
            else if ("Delete Student".equals(page))
                chooseStudentToDelete();
            else if ("Search Student".equals(page))
                showSearch();
            else
                showPage(page);
            setActive(button);
        });
        navButtons.add(button);
        menu.add(button);
        menu.add(Box.createVerticalStrut(6));
    }

    private JButton navButton(String icon, String label) {

        JButton b = new JButton(label);

        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(NAVY);
        b.setBorder(new EmptyBorder(13, 20, 13, 10));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return b;
    }

    private void setActive(JButton active) {

        for (JButton b : navButtons) {
            b.setBackground(NAVY);
            b.setForeground(new Color(218, 226, 241));
        }

        active.setBackground(NAVY_LIGHT);
        active.setForeground(Color.WHITE);
    }

    private JPanel buildWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout());
        workspace.setBackground(BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(new EmptyBorder(18, 28, 18, 28));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 23));
        pageTitle.setForeground(TEXT);
        JLabel subtitle = new JLabel("Manage student records and academic performance");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);
        titles.add(pageTitle);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);

        JLabel badge = new JLabel("  ●  LOCAL DATA  ");
        badge.setOpaque(true);
        badge.setBackground(new Color(231, 247, 239));
        badge.setForeground(new Color(35, 135, 87));
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setBorder(new EmptyBorder(8, 10, 8, 10));

        top.add(titles, BorderLayout.WEST);
        top.add(badge, BorderLayout.EAST);

        content.setBackground(BG);
        content.setBorder(new EmptyBorder(24, 28, 24, 28));
        content.add(buildDashboard(), "Dashboard");
        content.add(buildStudentsPage(), "View Students");
        content.add(buildReportsPage(), "Reports");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);
        bottom.setBorder(new EmptyBorder(5, 28, 12, 28));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        status.setForeground(MUTED);
        bottom.add(status, BorderLayout.WEST);
        workspace.add(top, BorderLayout.NORTH);
        // Add scrolling support to dashboard and other pages
        JScrollPane contentScroll = new JScrollPane(content);
        contentScroll.setBorder(null);
        contentScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
            );
            contentScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
                contentScroll.getVerticalScrollBar().setUnitIncrement(20);
                contentScroll.getViewport().setBackground(BG);
                workspace.add(contentScroll, BorderLayout.CENTER);
                workspace.add(bottom, BorderLayout.SOUTH);
             return workspace;
    }

    private void showPage(String page) {
        pageTitle.setText(page.equals("Reports") ? "Reports & Export" : page);
        if (page.equals("Dashboard"))
            refreshDashboard();
        if (page.equals("View Students"))
            refreshStudentTable();
        if (page.equals("Reports"))
            refreshReports();
        cardLayout.show(content, page);
        status.setText("Loaded " + page + "  •  " + GradeTracker.students.size() + " student record(s)");
    }

    private JPanel buildDashboard() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setName("Dashboard");
        page.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 14));
        cards.setOpaque(false);
        cards.add(statCard("TOTAL STUDENTS", "0", "Registered records", BLUE));
        cards.add(statCard("CLASS AVERAGE", "0.00", "Average percentage", PURPLE));
        cards.add(statCard("HIGHEST SCORER", "—", "Top total marks", new Color(26, 155, 128)));
        cards.add(statCard("GRADE A / A+", "0", "High achievers", new Color(222, 145, 45)));
        cards.setName("statCards");

        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 14));
        charts.setOpaque(false);
        charts.add(chartCard("Subject performance", new SubjectChart()));
        charts.add(chartCard("Grade distribution", new GradeChart()));

        JPanel recent = whitePanel();
        recent.setLayout(new BorderLayout(10, 10));
        JLabel recentTitle = sectionTitle("Recent student registrations");
        recent.add(recentTitle, BorderLayout.NORTH);
        JTable recentTable = new JTable(new DefaultTableModel(
                new Object[] { "Student ID", "Student Name", "Average", "Grade" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        });
        styleTable(recentTable);
        recentTable.setName("recentTable");
        recent.add(new JScrollPane(recentTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(charts, BorderLayout.NORTH);
        center.add(recent, BorderLayout.CENTER);

        JButton add = primaryButton("+  Add Student");
        add.addActionListener(e -> showAddStudent());
        JButton view = secondaryButton("View all students");
        view.addActionListener(e -> showPage("View Students"));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(add);
        actions.add(view);

        JPanel north = new JPanel(new BorderLayout(0, 14));
        north.setOpaque(false);
        north.add(cards, BorderLayout.NORTH);
        north.add(actions, BorderLayout.SOUTH);

        page.add(north, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel statCard(String title, String value, String caption, Color accent) {
        JPanel card = whitePanel();
        card.setLayout(new BorderLayout(0, 9));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(15, 16, 15, 16)));
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 10));
        t.setForeground(MUTED);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 25));
        v.setForeground(TEXT);
        v.setName("statValue");
        JLabel c = new JLabel(caption);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        c.setForeground(MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(t);
        text.add(Box.createVerticalStrut(5));
        text.add(v);
        text.add(Box.createVerticalStrut(3));
        text.add(c);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel chartCard(String title, JComponent chart) {
        JPanel p = whitePanel();
        p.setLayout(new BorderLayout(8, 8));
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        p.add(sectionTitle(title), BorderLayout.NORTH);
        p.add(chart, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStudentsPage() {
        JPanel page = whitePanel();
        page.setLayout(new BorderLayout(12, 14));
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        JLabel heading = sectionTitle("Student directory");
        tableSearch = new JTextField();
        tableSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tableSearch.setToolTipText("Search by ID, name or grade");
        tableSearch.setPreferredSize(new Dimension(260, 36));
        tableSearch.putClientProperty("JTextField.placeholderText", "Search students...");
        tableSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filterTable();
            }
        });
        toolbar.add(heading, BorderLayout.WEST);
        toolbar.add(tableSearch, BorderLayout.EAST);

        String[] columns = { "Student ID", "Name", "Java", "Python", "DBMS",
                "OS", "Networks", "Total", "Average", "Grade" };
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        styleTable(studentTable);
        tableSorter = new TableRowSorter<>(tableModel);
        studentTable.setRowSorter(tableSorter);

        JButton refresh = secondaryButton("Refresh");
        refresh.addActionListener(e -> refreshStudentTable());
        JButton update = secondaryButton("Update selected");
        update.addActionListener(e -> updateSelectedStudent());
        JButton delete = dangerButton("Delete selected");
        delete.addActionListener(e -> deleteSelectedStudent());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(refresh);
        buttons.add(update);
        buttons.add(delete);

        page.setBorder(new EmptyBorder(18, 18, 18, 18));
        page.add(toolbar, BorderLayout.NORTH);
        page.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildReportsPage() {
        JPanel page = whitePanel();
        page.setName("Reports");
        page.setLayout(new BorderLayout(12, 14));
        page.setBorder(new EmptyBorder(20, 20, 20, 20));
        JLabel intro = sectionTitle("Academic performance report");
        JTextArea description = new JTextArea(
                "Review individual student results and the overall class performance. "
                        + "Export the complete student register to CSV or PDF for sharing and submission.");
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        description.setForeground(MUTED);

        JTextArea summary = new JTextArea();
        summary.setEditable(false);
        summary.setFont(new Font("Consolas", Font.PLAIN, 13));
        summary.setBackground(new Color(248, 250, 254));
        summary.setBorder(new EmptyBorder(14, 14, 14, 14));
        summary.setName("reportSummary");

        JButton csv = primaryButton("Export CSV");
        csv.addActionListener(e -> exportReport(false));
        JButton pdf = secondaryButton("Export PDF");
        pdf.addActionListener(e -> exportReport(true));
        JButton refresh = secondaryButton("Refresh report");
        refresh.addActionListener(e -> refreshReports());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(csv);
        actions.add(pdf);
        actions.add(refresh);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        north.add(intro, BorderLayout.NORTH);
        north.add(description, BorderLayout.CENTER);

        page.add(north, BorderLayout.NORTH);
        page.add(new JScrollPane(summary), BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);
        return page;
    }

    private void refreshDashboard() {
        JPanel dashboard = (JPanel) findCard("Dashboard");
        if (dashboard == null)
            return;

        JPanel cards = findNamedPanel(dashboard, "statCards");
        if (cards != null) {
            int count = GradeTracker.students.size();
            double average = 0;
            int gradeA = 0;
            Student top = null;
            for (Student s : GradeTracker.students) {
                average += s.calculateAverage();
                if (s.calculateGrade().equals("A") || s.calculateGrade().equals("A+"))
                    gradeA++;
                if (top == null || s.calculateTotal() > top.calculateTotal())
                    top = s;
            }
            if (count > 0)
                average /= count;

            setStatValue(cards, 0, Integer.toString(count));
            setStatValue(cards, 1, String.format(Locale.US, "%.2f%%", average));
            setStatValue(cards, 2, top == null ? "—" : top.getName());
            setStatValue(cards, 3, Integer.toString(gradeA));
        }

        for (Component c : dashboard.getComponents()) {
            if (c instanceof JPanel) {
                updateChartsAndRecent((JPanel) c);
            }
        }
        dashboard.revalidate();
        dashboard.repaint();
    }

    private void updateChartsAndRecent(JPanel panel) {
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel) {
                JPanel child = (JPanel) c;
                for (Component inner : child.getComponents()) {
                    if (inner instanceof SubjectChart)
                        inner.repaint();
                    if (inner instanceof GradeChart)
                        inner.repaint();
                    if (inner instanceof JScrollPane) {
                        Component view = ((JScrollPane) inner).getViewport().getView();
                        if (view instanceof JTable && "recentTable".equals(view.getName())) {
                            DefaultTableModel m = (DefaultTableModel) ((JTable) view).getModel();
                            m.setRowCount(0);
                            int start = Math.max(0, GradeTracker.students.size() - 5);
                            for (int i = GradeTracker.students.size() - 1; i >= start; i--) {
                                Student s = GradeTracker.students.get(i);
                                m.addRow(new Object[] { s.getId(), s.getName(),
                                        String.format(Locale.US, "%.2f", s.calculateAverage()),
                                        s.calculateGrade() });
                            }
                        }
                    }
                }
            }
        }
    }

    private JPanel findCard(String name) {
        for (Component c : content.getComponents()) {
            if (c instanceof JPanel && name.equals(c.getName()))
                return (JPanel) c;
        }
        return null;
    }

    private JPanel findNamedPanel(Container parent, String name) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JPanel) {
                if (name.equals(c.getName()))
                    return (JPanel) c;
                JPanel found = findNamedPanel((JPanel) c, name);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private void setStatValue(JPanel cards, int cardIndex, String value) {
        JPanel card = (JPanel) cards.getComponent(cardIndex);
        JLabel label = findLabel(card, "statValue");
        if (label != null)
            label.setText(value);
    }

    private JLabel findLabel(Container parent, String name) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JLabel && name.equals(c.getName()))
                return (JLabel) c;
            if (c instanceof Container) {
                JLabel found = findLabel((Container) c, name);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private void refreshStudentTable() {
        if (tableModel == null)
            return;
        tableModel.setRowCount(0);
        for (Student s : GradeTracker.students) {
            tableModel.addRow(new Object[] { s.getId(), s.getName(),
                    s.getMark(0), s.getMark(1), s.getMark(2), s.getMark(3), s.getMark(4),
                    s.calculateTotal(), String.format(Locale.US, "%.2f", s.calculateAverage()),
                    s.calculateGrade() });
        }
        status.setText("Showing " + GradeTracker.students.size() + " student record(s)");
    }

    private void filterTable() {
        if (tableSorter == null || tableSearch == null)
            return;
        String query = tableSearch.getText().trim();
        if (query.isEmpty())
            tableSorter.setRowFilter(null);
        else
            tableSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
    }

    private void showAddStudent() {
        StudentForm form = new StudentForm(this, null);
        Student student = form.showDialog();
        if (student == null)
            return;

        try {
            GradeTracker.addStudent(student);
            afterDataChange("Student added successfully.");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void chooseStudentToUpdate() {
        String id = JOptionPane.showInputDialog(this, "Enter the student ID to update:");
        if (id == null || id.trim().isEmpty())
            return;
        Student student = GradeTracker.searchStudent(id);
        if (student == null) {
            showError("No student found with ID " + id.trim() + ".");
            return;
        }
        StudentForm form = new StudentForm(this, student);
        Student updated = form.showDialog();
        if (updated == null)
            return;
        try {
            GradeTracker.updateStudent(id.trim(), updated.getName(), updated.getMarks());
            afterDataChange("Student details updated successfully.");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            showError("Select a student row first.");
            return;
        }
        int modelRow = studentTable.convertRowIndexToModel(row);
        String id = String.valueOf(tableModel.getValueAt(modelRow, 0));
        Student old = GradeTracker.searchStudent(id);
        StudentForm form = new StudentForm(this, old);
        Student updated = form.showDialog();
        if (updated == null)
            return;
        try {
            GradeTracker.updateStudent(id, updated.getName(), updated.getMarks());
            afterDataChange("Student details updated successfully.");
            showPage("View Students");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void chooseStudentToDelete() {
        String id = JOptionPane.showInputDialog(this, "Enter the student ID to delete:");
        if (id == null || id.trim().isEmpty())
            return;
        deleteById(id.trim());
    }

    private void deleteSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            showError("Select a student row first.");
            return;
        }
        int modelRow = studentTable.convertRowIndexToModel(row);
        deleteById(String.valueOf(tableModel.getValueAt(modelRow, 0)));
    }

    private void deleteById(String id) {
        Student student = GradeTracker.searchStudent(id);
        if (student == null) {
            showError("No student found with ID " + id + ".");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete " + student.getName() + " (" + student.getId() + ")?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION)
            return;
        try {
            GradeTracker.deleteStudent(id);
            afterDataChange("Student deleted successfully.");
        } catch (RuntimeException ex) {
            showError(ex.getMessage());
        }
    }

    private void showSearch() {
        String id = JOptionPane.showInputDialog(this, "Enter student ID or name to search:");
        if (id == null || id.trim().isEmpty())
            return;
        String query = id.trim().toLowerCase(Locale.ROOT);
        List<Student> matches = new ArrayList<>();
        for (Student s : GradeTracker.students) {
            if (s.getId().toLowerCase(Locale.ROOT).contains(query)
                    || s.getName().toLowerCase(Locale.ROOT).contains(query))
                matches.add(s);
        }
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matching student was found.",
                    "Search results", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Student s : matches) {
            text.append("ID: ").append(s.getId())
                    .append("\nName: ").append(s.getName())
                    .append("\nTotal: ").append(s.calculateTotal())
                    .append("\nAverage: ").append(String.format(Locale.US, "%.2f", s.calculateAverage()))
                    .append("\nGrade: ").append(s.calculateGrade())
                    .append("\n\n");
        }
        JTextArea area = new JTextArea(text.toString(), Math.min(18, matches.size() * 7), 35);
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Search results (" + matches.size() + ")", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshReports() {
        JPanel reports = (JPanel) findCard("Reports");
        if (reports == null)
            return;
        JTextArea area = findTextArea(reports, "reportSummary");
        if (area == null)
            return;

        StringBuilder out = new StringBuilder();
        out.append("STUDENT PERFORMANCE SUMMARY\n");
        out.append("============================================\n\n");
        if (GradeTracker.students.isEmpty()) {
            out.append("No student records are available yet.\n");
        } else {
            double classAverage = 0;
            Student top = null;
            for (Student s : GradeTracker.students) {
                classAverage += s.calculateAverage();
                if (top == null || s.calculateTotal() > top.calculateTotal())
                    top = s;
                out.append("Student: ").append(s.getName()).append("  (").append(s.getId()).append(")\n");
                for (int i = 0; i < SUBJECTS.length; i++) {
                    out.append(String.format("  %-18s %3d / 100%n", SUBJECTS[i], s.getMark(i)));
                }
                out.append("  Total: ").append(s.calculateTotal()).append(" / 500\n");
                out.append(String.format(Locale.US, "  Average: %.2f%%%n", s.calculateAverage()));
                out.append("  Grade: ").append(s.calculateGrade()).append("\n");
                out.append("--------------------------------------------\n");
            }
            classAverage /= GradeTracker.students.size();
            out.append("\nTOTAL STUDENTS: ").append(GradeTracker.students.size());
            out.append(String.format(Locale.US, "\nCLASS AVERAGE: %.2f%%", classAverage));
            out.append("\nHIGHEST SCORER: ").append(top.getName())
                    .append(" (").append(top.calculateTotal()).append("/500)");
        }
        area.setText(out.toString());
        area.setCaretPosition(0);
    }

    private JTextArea findTextArea(Container parent, String name) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JTextArea && name.equals(c.getName()))
                return (JTextArea) c;
            if (c instanceof Container) {
                JTextArea found = findTextArea((Container) c, name);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private void exportReport(boolean pdf) {
        if (GradeTracker.students.isEmpty()) {
            showError("There are no student records to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(pdf ? "Save PDF report" : "Save CSV report");
        chooser.setSelectedFile(new File(pdf ? "student_report.pdf" : "student_report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();
        String lower = file.getName().toLowerCase(Locale.ROOT);
        if (pdf && !lower.endsWith(".pdf"))
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        if (!pdf && !lower.endsWith(".csv"))
            file = new File(file.getParentFile(), file.getName() + ".csv");

        try {
            if (pdf)
                ReportExporter.exportPdf(file, GradeTracker.students);
            else
                ReportExporter.exportCsv(file, GradeTracker.students);
            JOptionPane.showMessageDialog(this, "Report exported successfully:\n" + file.getAbsolutePath(),
                    "Export complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Could not export report: " + ex.getMessage());
        }
    }

    private void afterDataChange(String message) {
        status.setText(message);
        refreshDashboard();
        refreshStudentTable();
        refreshReports();
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Student Grade Tracker",
                JOptionPane.ERROR_MESSAGE);
    }

    private JPanel whitePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(new Color(229, 233, 241)));
        return panel;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(TEXT);
        return label;
    }

    private JButton primaryButton(String text) {

        JButton b = new JButton(text);

        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(BLUE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return b;
    }

    private JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(TEXT);
        b.setBackground(new Color(239, 243, 250));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        return b;
    }

    private JButton dangerButton(String text) {
        JButton b = secondaryButton(text);
        b.setForeground(new Color(180, 55, 65));
        b.setBackground(new Color(255, 239, 240));
        return b;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setForeground(TEXT);
        table.setGridColor(new Color(235, 238, 244));
        table.setSelectionBackground(new Color(224, 234, 255));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(242, 245, 250));
        table.getTableHeader().setForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    }

    private class SubjectChart extends JPanel {
        SubjectChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 170));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int n = SUBJECTS.length;
            int left = 28, bottom = getHeight() - 28, top = 12;
            int chartH = Math.max(30, bottom - top);
            int barW = Math.max(18, (getWidth() - 65) / (n * 2));
            for (int i = 0; i < n; i++) {
                double avg = 0;
                if (!GradeTracker.students.isEmpty()) {
                    for (Student s : GradeTracker.students)
                        avg += s.getMark(i);
                    avg /= GradeTracker.students.size();
                }
                int x = left + i * (barW * 2 + 12);
                int h = (int) (chartH * avg / 100.0);
                g2.setColor(new Color(232, 237, 247));
                g2.fillRoundRect(x, top, barW, chartH, 8, 8);
                g2.setColor(i % 2 == 0 ? BLUE : PURPLE);
                g2.fillRoundRect(x, bottom - h, barW, h, 8, 8);
                g2.setColor(MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                String label = new String[] { "Java", "Python", "DBMS", "OS", "Net" }[i];
                g2.drawString(label, x - 2, bottom + 15);
                g2.drawString(String.format(Locale.US, "%.0f", avg), x, Math.max(10, bottom - h - 4));
            }
            g2.dispose();
        }
    }

    private class GradeChart extends JPanel {
        GradeChart() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 170));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            String[] grades = { "A+", "A", "B", "C", "D", "F" };
            Color[] colors = { PURPLE, BLUE, new Color(35, 155, 128),
                    new Color(222, 160, 55), new Color(225, 125, 65), new Color(190, 75, 85) };
            int max = 1;
            int[] counts = new int[grades.length];
            for (Student s : GradeTracker.students) {
                String grade = s.calculateGrade();
                for (int i = 0; i < grades.length; i++)
                    if (grades[i].equals(grade))
                        counts[i]++;
                max = Math.max(max, counts[grades.length - 1]);
            }
            for (int count : counts)
                max = Math.max(max, count);

            int left = 28, bottom = getHeight() - 28, top = 12;
            int chartH = Math.max(30, bottom - top);
            int barW = Math.max(16, (getWidth() - 70) / (grades.length * 2));
            for (int i = 0; i < grades.length; i++) {
                int x = left + i * (barW * 2 + 8);
                int h = (int) (chartH * counts[i] / (double) max);
                g2.setColor(new Color(238, 241, 247));
                g2.fillRoundRect(x, top, barW, chartH, 7, 7);
                g2.setColor(colors[i]);
                g2.fillRoundRect(x, bottom - h, barW, h, 7, 7);
                g2.setColor(MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.drawString(grades[i], x + 2, bottom + 15);
                g2.drawString(Integer.toString(counts[i]), x + 3, Math.max(10, bottom - h - 4));
            }
            g2.dispose();
        }
    }

    
private static class StudentForm {

    private final Window owner;
    private final Student existing;
    private Student result;

    private final Color BLUE = new Color(65, 105, 225);
    private final Color DARK = new Color(39, 49, 68);
    private final Color MUTED = new Color(119, 130, 151);

    StudentForm(Window owner, Student existing) {
        this.owner = owner;
        this.existing = existing;
    }

    Student showDialog() {

        JDialog dialog = new JDialog(
            owner,
            existing == null ? "Add New Student" : "Update Student",
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setSize(520, 610);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(20, 31, 56));
        header.setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel title = new JLabel(
            existing == null ? "Register New Student" : "Edit Student Details"
        );
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
            "Enter student information and academic marks"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(190, 203, 225));

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);

        // Form fields
        JTextField idField = createField(
            existing == null ? "" : existing.getId()
        );

        JTextField nameField = createField(
            existing == null ? "" : existing.getName()
        );

        idField.setEditable(existing == null);

        JTextField[] markFields = new JTextField[5];

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 28, 15, 28));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 5, 7, 5);
        c.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, c, 0, "Student ID", idField);
        addFormRow(form, c, 1, "Student Name", nameField);

        JLabel section = new JLabel("SUBJECT MARKS");
        section.setFont(new Font("Segoe UI", Font.BOLD, 11));
        section.setForeground(BLUE);

        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.insets = new Insets(15, 5, 5, 5);
        form.add(section, c);

        c.gridwidth = 1;
        c.insets = new Insets(7, 5, 7, 5);

        for (int i = 0; i < 5; i++) {

            String value = existing == null
                ? ""
                : Integer.toString(existing.getMark(i));

            markFields[i] = createField(value);

            addFormRow(
                form,
                c,
                i + 3,
                SUBJECTS[i] + " (out of 100)",
                markFields[i]
            );
        }

        // Footer buttons
        JPanel footer = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 15)
        );
        footer.setBackground(new Color(248, 250, 253));
        footer.setBorder(
            BorderFactory.createMatteBorder(
                1, 0, 0, 0, new Color(230, 234, 241)
            )
        );

        JButton cancel = new JButton("Cancel");
        cancel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cancel.setForeground(DARK);
        cancel.setBackground(new Color(235, 239, 246));
        cancel.setFocusPainted(false);
        cancel.setBorder(new EmptyBorder(11, 22, 11, 22));

        JButton save = new JButton(
            existing == null ? "Save Student" : "Update Student"
        );
        save.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        save.setFont(new Font("Segoe UI", Font.BOLD, 12));
        save.setForeground(Color.WHITE);
        save.setBackground(new Color(65, 105, 225));
        save.setOpaque(true);
        save.setContentAreaFilled(true);
        save.setBorderPainted(false);
        save.setFocusPainted(false);
        save.setBorder(new EmptyBorder(11, 22, 11, 22));
        save.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            String studentId = idField.getText().trim();
            String studentName = nameField.getText().trim();
            if (studentId.isEmpty() || studentName.isEmpty()) {
                showFormError(dialog, "Please enter Student ID and Name.");
                return;
            }
            int[] marks = new int[5];
            try {
                for (int i = 0; i < 5; i++) {

                    String value = markFields[i].getText().trim();

                    if (value.isEmpty()) {
                        throw new IllegalArgumentException(
                            "Please enter marks for " + SUBJECTS[i] + "."
                        );
                    }

                    marks[i] = Integer.parseInt(value);

                    if (marks[i] < 0 || marks[i] > 100) {
                        throw new IllegalArgumentException(
                            SUBJECTS[i] + " marks must be between 0 and 100."
                        );
                    }
                }

                result = new Student(
                    studentId,
                    studentName,
                    marks
                );

                dialog.dispose();

            } catch (NumberFormatException ex) {

                showFormError(
                    dialog,
                    "Please enter whole numbers for all subject marks."
                );

            } catch (IllegalArgumentException ex) {

                showFormError(dialog, ex.getMessage());
            }
        });

        footer.add(cancel);
        footer.add(save);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.setVisible(true);

        return result;
    }

    private JTextField createField(String value) {

        JTextField field = new JTextField(value, 20);

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(DARK);
        field.setBackground(new Color(249, 250, 253));
        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(215, 222, 234)
                ),
                new EmptyBorder(9, 10, 9, 10)
            )
        );

        return field;
    }

    private void addFormRow(
        JPanel panel,
        GridBagConstraints c,
        int row,
        String label,
        JComponent field
    ) {

        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0.35;
        c.gridwidth = 1;

        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.BOLD, 12));
        text.setForeground(DARK);

        panel.add(text, c);

        c.gridx = 1;
        c.weightx = 0.65;

        panel.add(field, c);
    }

    private void showFormError(Window window, String message) {

        JOptionPane.showMessageDialog(
            window,
            message,
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try {
            GradeTracker.loadStudents();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(),
                    "Data loading error", JOptionPane.ERROR_MESSAGE);
        }

        SwingUtilities.invokeLater(() -> new StudentGradeTrackerGUI().setVisible(true));
    }
}