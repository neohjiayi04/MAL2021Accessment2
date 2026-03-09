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
    private static final String API_URL    = "http://localhost:8080/api/students/active";
    private static final Color  HEADER_BG  = new Color(37, 99, 235);
    private static final Color  ROW_ALT    = new Color(239, 246, 255);
    private static final Color  ACCENT     = new Color(16, 185, 129);

    // ── Components ────────────────────────────────────────────────────────────
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField filterField;
    private JLabel statusLabel;
    private JLabel countLabel;
    private JButton refreshBtn;
    private JLabel errorLabel;
    private JPanel errorPanel;
    private TableRowSorter<DefaultTableModel> sorter;

    public LmsClientApp() {
        super("LMS – Active Students Viewer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 550);
        setMinimumSize(new Dimension(600, 400));
        setLocationRelativeTo(null);
        buildUI();
        setupKeyboardShortcuts();
        SwingUtilities.invokeLater(this::loadData);
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel titleLabel = new JLabel("Active Students");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Connected to: " + API_URL);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitleLabel.setForeground(new Color(191, 219, 254));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);
        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        refreshBtn = new JButton("Refresh (F5)");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshBtn.setBackground(ACCENT);
        refreshBtn.setForeground(Color.BLACK);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setBorder(new EmptyBorder(10, 18, 10, 18));
        refreshBtn.setOpaque(true);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.addActionListener(e -> loadData());

        header.add(titlePanel,  BorderLayout.CENTER);
        header.add(refreshBtn,  BorderLayout.EAST);

        // ── Error Panel (hidden by default) ───────────────────────────────────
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

        // ── North Stack (header + error) ──────────────────────────────────────
        JPanel northStack = new JPanel();
        northStack.setLayout(new BoxLayout(northStack, BoxLayout.Y_AXIS));
        northStack.add(header);
        northStack.add(errorPanel);
        add(northStack, BorderLayout.NORTH);

        // ── Toolbar: filter + count ───────────────────────────────────────────
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBorder(new EmptyBorder(10, 16, 10, 16));
        toolbar.setBackground(new Color(248, 250, 252));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        filterField = new JTextField(20);
        filterField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterField.setToolTipText("Type to filter students by name or email");
        filterField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });

        searchPanel.add(searchLabel);
        searchPanel.add(filterField);

        countLabel = new JLabel("Showing 0 students");
        countLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        countLabel.setForeground(new Color(100, 116, 139));

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(countLabel,  BorderLayout.EAST);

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
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(280);

        // Sortable columns — click header to sort
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Table header style
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(new Color(51, 65, 85));
        table.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(226, 232, 240)));

        // ── Centre panel ──────────────────────────────────────────────────────
        JPanel centre = new JPanel(new BorderLayout());
        centre.add(toolbar,    BorderLayout.NORTH);
        centre.add(scrollPane, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);

        // ── Status Bar ────────────────────────────────────────────────────────
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new EmptyBorder(6, 16, 6, 16));
        statusBar.setBackground(new Color(248, 250, 252));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 116, 139));
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);
    }

    // ── Load data from API ────────────────────────────────────────────────────
    private void loadData() {
        refreshBtn.setEnabled(false);
        statusLabel.setText("Loading...");
        statusLabel.setForeground(new Color(100, 116, 139));
        errorPanel.setVisible(false);

        SwingWorker<List<String[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<String[]> doInBackground() throws Exception {
                String json = fetchJson(API_URL);
                return parseStudents(json);
            }

            @Override
            protected void done() {
                try {
                    List<String[]> rows = get();
                    tableModel.setRowCount(0);
                    for (String[] row : rows) tableModel.addRow(row);
                    filterField.setText("");
                    sorter.setRowFilter(null);
                    updateCount();
                    String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
                    statusLabel.setText("Loaded " + rows.size() + " student(s) at " + time);
                    statusLabel.setForeground(ACCENT);
                } catch (Exception ex) {
                    errorLabel.setText("Cannot connect to LMS API. Is the server running on port 8080?");
                    errorPanel.setVisible(true);
                    statusLabel.setText("Connection failed");
                    statusLabel.setForeground(new Color(220, 38, 38));
                } finally {
                    refreshBtn.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // ── Fetch JSON from API ───────────────────────────────────────────────────
    private String fetchJson(String urlStr) throws IOException {
        URL url = URI.create(urlStr).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("Accept", "application/json");
        conn.connect();

        if (conn.getResponseCode() != 200) {
            throw new IOException("HTTP " + conn.getResponseCode());
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    // ── Parse JSON manually ───────────────────────────────────────────────────
    private List<String[]> parseStudents(String json) {
        List<String[]> rows = new ArrayList<>();
        json = json.trim();
        if (json.startsWith("[")) json = json.substring(1);
        if (json.endsWith("]"))   json = json.substring(0, json.length() - 1);
        if (json.isBlank()) return rows;

        int depth = 0, start = 0;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') { if (depth++ == 0) start = i; }
            else if (c == '}') {
                if (--depth == 0) {
                    rows.add(extractStudent(json.substring(start, i + 1)));
                }
            }
        }
        return rows;
    }

    private String[] extractStudent(String obj) {
        return new String[]{
                extractField(obj, "id"),
                extractField(obj, "name"),
                extractField(obj, "email")
        };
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

    // ── Filter table ──────────────────────────────────────────────────────────
    private void applyFilter() {
        String text = filterField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
        updateCount();
    }

    private void updateCount() {
        int visible = table.getRowCount();
        int total   = tableModel.getRowCount();
        countLabel.setText(visible == total
                ? "Showing " + total + " student(s)"
                : "Showing " + visible + " of " + total + " student(s)");
    }

    // ── F5 keyboard shortcut ──────────────────────────────────────────────────
    private void setupKeyboardShortcuts() {
        getRootPane().registerKeyboardAction(
                e -> loadData(),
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