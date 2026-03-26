package com.example.demo.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class LmsClientApp extends JFrame {

    // ── Configuration ─────────────────────────────────────────────────────────
    private static final String BASE_URL       = "http://localhost:8080/api";
    private static final String ACTIVE_URL     = BASE_URL + "/students/active";
    private static final String COURSES_URL    = BASE_URL + "/courses";
    private static final Color  HEADER_BG      = new Color(37, 99, 235);
    private static final Color  ROW_ALT        = new Color(239, 246, 255);
    private static final Color  ACCENT         = new Color(16, 185, 129);
    private static final Color  LIGHT_GREY     = new Color(248, 250, 252);

    // ── Components ────────────────────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField filterField;
    private JLabel statusLabel;
    private JLabel countLabel;
    private JButton refreshBtn;
    private JButton showAllBtn;
    private JLabel errorLabel;
    private JPanel errorPanel;
    private JComboBox<String> courseDropdown;
    private JLabel modeLabel;
    private TableRowSorter<DefaultTableModel> sorter;

    // ── State ─────────────────────────────────────────────────────────────────
    private List<String[]> courseIdList = new ArrayList<>(); // stores course IDs matching dropdown

    public LmsClientApp() {
        super("LMS – Student Viewer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 580);
        setMinimumSize(new Dimension(650, 430));
        setLocationRelativeTo(null);
        buildUI();
        setupKeyboardShortcuts();
        SwingUtilities.invokeLater(() -> {
            loadCourses();       // populate dropdown first
            loadAllActive();     // then load default view
        });
    }

    // ── UI Construction ───────────────────────────────────────────────────────
    private void buildUI() {
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel("LMS Student Viewer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("View active students or search by course");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(new Color(191, 219, 254));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        refreshBtn = makeButton("Refresh (F5)", ACCENT, Color.WHITE);
        refreshBtn.addActionListener(e -> refresh());

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(refreshBtn, BorderLayout.EAST);

        // ── Error Panel ───────────────────────────────────────────────────────
        errorPanel = new JPanel(new BorderLayout(8, 0));
        errorPanel.setBackground(new Color(254, 226, 226));
        errorPanel.setBorder(new EmptyBorder(10, 16, 10, 16));
        errorPanel.setVisible(false);

        errorLabel = new JLabel();
        errorLabel.setForeground(new Color(185, 28, 28));
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton dismissBtn = new JButton("X");
        dismissBtn.setBorderPainted(false);
        dismissBtn.setContentAreaFilled(false);
        dismissBtn.setForeground(new Color(185, 28, 28));
        dismissBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dismissBtn.addActionListener(e -> errorPanel.setVisible(false));

        errorPanel.add(errorLabel, BorderLayout.CENTER);
        errorPanel.add(dismissBtn, BorderLayout.EAST);

        // ── North stack ───────────────────────────────────────────────────────
        JPanel northStack = new JPanel();
        northStack.setLayout(new BoxLayout(northStack, BoxLayout.Y_AXIS));
        northStack.add(header);
        northStack.add(errorPanel);
        add(northStack, BorderLayout.NORTH);

        // ── Toolbar ───────────────────────────────────────────────────────────
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(10, 16, 10, 16));
        toolbar.setBackground(LIGHT_GREY);

        // Left side: course dropdown + show all button
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftPanel.setOpaque(false);

        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        courseDropdown = new JComboBox<>();
        courseDropdown.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        courseDropdown.setPreferredSize(new Dimension(230, 30));
        courseDropdown.setToolTipText("Select a course to see enrolled students");
        courseDropdown.addActionListener(e -> {
            if (courseDropdown.getSelectedIndex() > 0) {
                // A specific course selected (index 0 = "All Active Students")
                loadByCourse();
            } else {
                loadAllActive();
            }
        });

        showAllBtn = makeButton("Show All", new Color(99, 102, 241), Color.WHITE);
        showAllBtn.setToolTipText("Show all active students");
        showAllBtn.addActionListener(e -> {
            courseDropdown.setSelectedIndex(0);
            loadAllActive();
        });

        leftPanel.add(courseLabel);
        leftPanel.add(courseDropdown);
        leftPanel.add(showAllBtn);

        // Right side: search + count
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        filterField = new JTextField(16);
        filterField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterField.setToolTipText("Filter by name or email");
        filterField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });

        countLabel = new JLabel("Showing 0 students");
        countLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        countLabel.setForeground(new Color(100, 116, 139));

        rightPanel.add(searchLabel);
        rightPanel.add(filterField);
        rightPanel.add(countLabel);

        toolbar.add(leftPanel,  BorderLayout.WEST);
        toolbar.add(rightPanel, BorderLayout.EAST);

        // ── Mode label (shows current view) ───────────────────────────────────
        modeLabel = new JLabel("  Viewing: All Active Students");
        modeLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        modeLabel.setForeground(new Color(100, 116, 139));
        modeLabel.setBorder(new EmptyBorder(2, 16, 4, 16));
        modeLabel.setBackground(LIGHT_GREY);
        modeLabel.setOpaque(true);

        JPanel topControls = new JPanel(new BorderLayout());
        topControls.add(toolbar,    BorderLayout.CENTER);
        topControls.add(modeLabel,  BorderLayout.SOUTH);

        // ── Table ─────────────────────────────────────────────────────────────
        String[] columns = {"ID", "Full Name", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(Color.BLACK);

        // Alternating row colours
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                return this;
            }
        });

        // Column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.getColumnModel().getColumn(2).setPreferredWidth(300);

        // Sortable
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Header style
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(51, 65, 85));
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(226, 232, 240)));

        // ── Centre ────────────────────────────────────────────────────────────
        JPanel centre = new JPanel(new BorderLayout());
        centre.add(topControls, BorderLayout.NORTH);
        centre.add(scrollPane,  BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        // ── Status bar ────────────────────────────────────────────────────────
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new EmptyBorder(6, 16, 6, 16));
        statusBar.setBackground(LIGHT_GREY);

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 116, 139));
        statusBar.add(statusLabel, BorderLayout.WEST);

        JLabel apiLabel = new JLabel(BASE_URL + "  ");
        apiLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        apiLabel.setForeground(new Color(148, 163, 184));
        statusBar.add(apiLabel, BorderLayout.EAST);

        add(statusBar, BorderLayout.SOUTH);
    }

    // ── Load courses into dropdown ────────────────────────────────────────────
    private void loadCourses() {
        try {
            String json = fetchJson(COURSES_URL);
            List<String[]> courses = parseCourses(json);

            courseDropdown.removeAllItems();
            courseIdList.clear();

            courseDropdown.addItem("— All Active Students —");
            courseIdList.add(new String[]{"0", ""});

            for (String[] course : courses) {
                courseDropdown.addItem(course[1]); // show title
                courseIdList.add(course);          // store [id, title]
            }
        } catch (IOException e) {
            showError("Cannot load courses from API. Is the server running on port 8080?");
        }
    }

    // ── Load all active students (F2) ─────────────────────────────────────────
    private void loadAllActive() {
        setLoading(true);
        errorPanel.setVisible(false);
        modeLabel.setText("  Viewing: All Active Students");

        SwingWorker<List<String[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String[]> doInBackground() throws Exception {
                return parseStudents(fetchJson(ACTIVE_URL));
            }
            @Override
            protected void done() {
                try {
                    populateTable(get());
                    setStatus("Loaded all active students", ACCENT);
                } catch (Exception ex) {
                    showError("Cannot connect to LMS API. Is the server running on port 8080?");
                    setStatus("Connection failed", new Color(220, 38, 38));
                } finally {
                    setLoading(false);
                }
            }
        };
        worker.execute();
    }

    // ── Load students by selected course ─────────────────────────────────────
    private void loadByCourse() {
        int idx = courseDropdown.getSelectedIndex();
        if (idx <= 0 || idx >= courseIdList.size()) return;

        String courseId    = courseIdList.get(idx)[0];
        String courseTitle = courseIdList.get(idx)[1];
        String url = BASE_URL + "/courses/" + courseId + "/students";

        setLoading(true);
        errorPanel.setVisible(false);
        modeLabel.setText("  Viewing: Students enrolled in  \"" + courseTitle + "\"");

        SwingWorker<List<String[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String[]> doInBackground() throws Exception {
                return parseStudents(fetchJson(url));
            }
            @Override
            protected void done() {
                try {
                    List<String[]> rows = get();
                    populateTable(rows);
                    setStatus("Found " + rows.size() + " student(s) in " + courseTitle, ACCENT);
                } catch (Exception ex) {
                    showError("Failed to load students for this course.");
                    setStatus("Error", new Color(220, 38, 38));
                } finally {
                    setLoading(false);
                }
            }
        };
        worker.execute();
    }

    // ── Refresh based on current view ─────────────────────────────────────────
    private void refresh() {
        loadCourses();
        if (courseDropdown.getSelectedIndex() <= 0) {
            loadAllActive();
        } else {
            loadByCourse();
        }
    }

    // ── Populate table ────────────────────────────────────────────────────────
    private void populateTable(List<String[]> rows) {
        tableModel.setRowCount(0);
        filterField.setText("");
        sorter.setRowFilter(null);
        for (String[] row : rows) tableModel.addRow(row);
        updateCount();
    }

    // ── HTTP fetch ────────────────────────────────────────────────────────────
    private String fetchJson(String urlStr) throws IOException {
        URL url = URI.create(urlStr).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("Accept", "application/json");
        conn.connect();
        if (conn.getResponseCode() != 200)
            throw new IOException("HTTP " + conn.getResponseCode());
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    // ── JSON parsers ──────────────────────────────────────────────────────────
    private List<String[]> parseStudents(String json) {
        List<String[]> rows = new ArrayList<>();
        json = stripArray(json);
        if (json.isBlank()) return rows;
        for (String obj : splitObjects(json))
            rows.add(new String[]{
                    extractField(obj, "id"),
                    extractField(obj, "name"),
                    extractField(obj, "email")
            });
        return rows;
    }

    private List<String[]> parseCourses(String json) {
        List<String[]> rows = new ArrayList<>();
        json = stripArray(json);
        if (json.isBlank()) return rows;
        for (String obj : splitObjects(json))
            rows.add(new String[]{
                    extractField(obj, "id"),
                    extractField(obj, "title")
            });
        return rows;
    }

    private String stripArray(String json) {
        json = json.trim();
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]"))   json = json.substring(0, json.length() - 1);
        return json;
    }

    private List<String> splitObjects(String json) {
        List<String> objects = new ArrayList<>();
        int depth = 0, start = 0;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') { if (depth++ == 0) start = i; }
            else if (c == '}') {
                if (--depth == 0) objects.add(json.substring(start, i + 1));
            }
        }
        return objects;
    }

    private String extractField(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return "";
        int colon = json.indexOf(':', idx + search.length());
        int start = colon + 1;
        while (start < json.length() &&
                (json.charAt(start) == ' ' || json.charAt(start) == '"')) start++;
        int end = start;
        while (end < json.length() &&
                json.charAt(end) != ',' &&
                json.charAt(end) != '}' &&
                json.charAt(end) != '"') end++;
        return json.substring(start, end).trim().replace("\"", "");
    }

    // ── Filter ────────────────────────────────────────────────────────────────
    private void applyFilter() {
        String text = filterField.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + text));
        updateCount();
    }

    private void updateCount() {
        int visible = table.getRowCount();
        int total   = tableModel.getRowCount();
        countLabel.setText(visible == total
                ? "Showing " + total + " student(s)"
                : "Showing " + visible + " of " + total + " student(s)");
    }

    // ── UI helpers ────────────────────────────────────────────────────────────
    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorPanel.setVisible(true);
        revalidate();
    }

    private void setStatus(String msg, Color color) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        statusLabel.setText(msg + "  [" + time + "]");
        statusLabel.setForeground(color);
    }

    private void setLoading(boolean loading) {
        refreshBtn.setEnabled(!loading);
        courseDropdown.setEnabled(!loading);
        showAllBtn.setEnabled(!loading);
        if (loading) {
            statusLabel.setText("Loading...");
            statusLabel.setForeground(new Color(100, 116, 139));
        }
    }

    // ── Keyboard shortcut ─────────────────────────────────────────────────────
    private void setupKeyboardShortcuts() {
        getRootPane().registerKeyboardAction(
                e -> refresh(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LmsClientApp().setVisible(true));
    }
}
