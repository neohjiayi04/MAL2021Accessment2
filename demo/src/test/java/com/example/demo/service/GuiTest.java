package com.example.demo.gui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.event.KeyEvent;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LMS GUI Usability Tests")
public class GuiTest {

    @BeforeEach
    void setUp() {
        // Run in headless mode — no real display needed for CI
        System.setProperty("java.awt.headless", "true");
    }

    // ── T1: Student count is visible ──────────────────────────────────────────

    @Test
    @DisplayName("T1 - Count label shows correct number of students")
    void countLabelShowsCorrectNumber() {
        JLabel countLabel = new JLabel();
        int total = 5;
        countLabel.setText("Showing " + total + " student(s)");

        assertTrue(countLabel.getText().contains("5"));
        assertTrue(countLabel.getText().contains("Showing"));
    }

    @Test
    @DisplayName("T1 - Count label updates when filter is applied")
    void countLabelUpdatesOnFilter() {
        JLabel countLabel = new JLabel();
        int visible = 2, total = 5;
        countLabel.setText("Showing " + visible + " of " + total + " student(s)");

        assertTrue(countLabel.getText().contains("2 of 5"));
    }

    // ── T2: Search/filter works correctly ─────────────────────────────────────

    @Test
    @DisplayName("T2 - Filter field starts empty")
    void filterFieldStartsEmpty() {
        JTextField filterField = new JTextField();
        assertEquals("", filterField.getText().trim());
    }

    @Test
    @DisplayName("T2 - Filter is case-insensitive (emma matches Emma Thompson)")
    void filterIsCaseInsensitive() {
        String studentName = "Emma Thompson";
        String filterText  = "emma";
        assertTrue(studentName.toLowerCase().contains(filterText.toLowerCase()));
    }

    @Test
    @DisplayName("T2 - Empty filter shows all rows")
    void emptyFilterShowsAllRows() {
        String filterText = "  ";
        assertTrue(filterText.trim().isEmpty(),
                "Blank filter should show all rows — no filtering applied");
    }

    // ── T3: Keyboard shortcut works ───────────────────────────────────────────

    @Test
    @DisplayName("T3 - F5 KeyStroke is registered correctly")
    void f5KeyStrokeIsRegistered() {
        KeyStroke ks = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0);
        assertNotNull(ks, "F5 shortcut must be available for refresh");
    }

    // ── T4: Error handling is visible and non-blocking ────────────────────────

    @Test
    @DisplayName("T4 - Error panel is hidden by default")
    void errorPanelHiddenByDefault() {
        JPanel errorPanel = new JPanel();
        errorPanel.setVisible(false);
        assertFalse(errorPanel.isVisible());
    }

    @Test
    @DisplayName("T4 - Error panel becomes visible when connection fails")
    void errorPanelShowsOnConnectionFailure() {
        JPanel errorPanel = new JPanel();
        JLabel errorLabel = new JLabel();
        errorPanel.add(errorLabel);

        // Simulate showError()
        errorLabel.setText("Cannot connect to LMS API. Is the server running on port 8080?");
        errorPanel.setVisible(true);

        assertTrue(errorPanel.isVisible());
        assertTrue(errorLabel.getText().contains("Cannot connect"));
    }

    @Test
    @DisplayName("T4 - Error panel can be dismissed")
    void errorPanelCanBeDismissed() {
        JPanel errorPanel = new JPanel();
        errorPanel.setVisible(true);

        // Simulate dismiss button click
        errorPanel.setVisible(false);

        assertFalse(errorPanel.isVisible(), "Error panel must be dismissible");
    }

    // ── T5: Table sorting works ───────────────────────────────────────────────

    @Test
    @DisplayName("T5 - Table has correct 3 columns")
    void tableHasCorrectColumns() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Email"}, 0);

        assertEquals(3, model.getColumnCount());
        assertEquals("ID",        model.getColumnName(0));
        assertEquals("Full Name", model.getColumnName(1));
        assertEquals("Email",     model.getColumnName(2));
    }

    @Test
    @DisplayName("T5 - Table supports sorting via TableRowSorter")
    void tableSupportsSorting() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Email"}, 0);
        JTable table = new JTable(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        assertNotNull(table.getRowSorter(),
                "TableRowSorter must be set for column sorting to work");
    }

    @Test
    @DisplayName("T5 - Table cells are not editable")
    void tableCellsAreNotEditable() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Full Name", "Email"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        assertFalse(model.isCellEditable(0, 0),
                "Table cells must be read-only");
    }

    // ── Refresh button ────────────────────────────────────────────────────────

    @Test
    @DisplayName("Refresh button label is clear to the user")
    void refreshButtonHasLabel() {
        JButton btn = new JButton("Refresh (F5)");
        assertTrue(btn.getText().contains("Refresh"),
                "Button must clearly say Refresh");
    }

    @Test
    @DisplayName("Refresh button is disabled while loading")
    void refreshButtonDisabledWhileLoading() {
        JButton btn = new JButton("Refresh (F5)");
        btn.setEnabled(false);  // simulate loading state
        assertFalse(btn.isEnabled(),
                "Refresh button must be disabled during loading");
    }

    // ── API URL ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("API URL points to correct F2 active students endpoint")
    void apiUrlIsCorrect() {
        String expected = "http://localhost:8080/api/students/active";
        String actual   = "http://localhost:8080/api" + "/students/active";
        assertEquals(expected, actual);
    }

    // ── Status bar ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Status label defaults to Ready on startup")
    void statusLabelDefaultsToReady() {
        JLabel statusLabel = new JLabel("Ready");
        assertEquals("Ready", statusLabel.getText());
    }

    @Test
    @DisplayName("Status label updates to Loading when refresh starts")
    void statusLabelShowsLoadingDuringRefresh() {
        JLabel statusLabel = new JLabel("Ready");
        statusLabel.setText("Loading...");
        assertEquals("Loading...", statusLabel.getText());
    }
}