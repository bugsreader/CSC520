package hotel;

import hotel.Room.RoomStatus;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Main Java Swing GUI for the CSC520 Multithreaded Hotel Booking System.
 * Displays real-time room availability, manual booking/checkout controls,
 * ExecutorService concurrent simulation, and live thread activity logs.
 */
public class HotelBookingGUI extends JFrame {

    private final HotelManager hotelManager;
    private final BookingExecutorManager executorManager;
    private HousekeepingThread housekeepingThread;
    private final Timer threadStateTimer;

    private final DefaultTableModel tableModel;
    private final JTable roomTable;
    private final JTextArea logArea;
    private final JLabel statsLabel;
    private final JLabel housekeepingStatusLabel;

    private final JTextField guestNameField;
    private final JComboBox<String> roomSelector;
    private final JButton toggleHousekeepingBtn;
    private final JButton runSimulationBtn;

    public HotelBookingGUI() {
        super("CSC520 - Multithreaded Hotel Booking System");

        this.hotelManager = new HotelManager(this::appendLog, this::refreshRoomTable);
        this.executorManager = new BookingExecutorManager(hotelManager, this::appendLog);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1020, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout(10, 5));
        headerPanel.setBorder(new EmptyBorder(12, 14, 6, 14));
        headerPanel.setBackground(new Color(30, 41, 59));

        JLabel titleLabel = new JLabel("Hotel Booking System (Java Multithreading)");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        statsLabel = new JLabel(hotelManager.getSummaryStats());
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statsLabel.setForeground(new Color(148, 163, 184));

        housekeepingStatusLabel = new JLabel("Housekeeping State: NEW");
        housekeepingStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        housekeepingStatusLabel.setForeground(new Color(74, 222, 128));
        housekeepingStatusLabel.setToolTipText("Live Java Thread.State of HousekeepingThread (e.g. RUNNABLE, TIMED_WAITING, TERMINATED)");

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeader.setOpaque(false);
        rightHeader.add(statsLabel);
        rightHeader.add(housekeepingStatusLabel);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Split Pane: Room Table (Top) + Thread Log (Bottom)
        String[] columns = {"Room No", "Type", "Price / Night (RM)", "Status", "Guest Name"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        roomTable = new JTable(tableModel);
        roomTable.setRowHeight(28);
        roomTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        roomTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roomTable.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());

        JScrollPane tableScroll = new JScrollPane(roomTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Live Room Status"));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(new Color(15, 23, 42));
        logArea.setForeground(new Color(226, 232, 240));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Thread Activity Log"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, logScroll);
        splitPane.setDividerLocation(270);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        // Bottom Controls Panel
        JPanel controlsContainer = new JPanel(new GridLayout(3, 1, 6, 6));
        controlsContainer.setBorder(new EmptyBorder(6, 12, 12, 12));

        // Row 1: Manual Booking & Checkout
        JPanel manualPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JLabel guestLabel = new JLabel("Guest Name:");
        guestLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        manualPanel.add(guestLabel);
        guestNameField = new JTextField(14);
        guestNameField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        guestNameField.setToolTipText("Enter guest name to book a room manually");
        manualPanel.add(guestNameField);

        JLabel roomLabel = new JLabel("Room:");
        roomLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        manualPanel.add(roomLabel);
        roomSelector = new JComboBox<>(new String[]{
                "Any Available", "101", "102", "103", "201", "202", "203", "301", "302"
        });
        roomSelector.setFont(new Font("SansSerif", Font.PLAIN, 13));
        manualPanel.add(roomSelector);

        JButton bookBtn = createStyledButton(
                "Book Room (Runnable + join)",
                new Color(22, 163, 74),
                Color.WHITE,
                "Book selected room on a new Thread using Runnable & Thread.join()"
        );
        bookBtn.addActionListener(e -> handleManualBooking());
        manualPanel.add(bookBtn);

        JButton checkoutBtn = createStyledButton(
                "Check-Out Selected Room",
                new Color(217, 119, 6),
                Color.WHITE,
                "Select a BOOKED row in the table above, then click to check out"
        );
        checkoutBtn.addActionListener(e -> handleCheckOut());
        manualPanel.add(checkoutBtn);

        // Row 2: Multithreading Simulation & Housekeeping Controls
        JPanel simPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        runSimulationBtn = createStyledButton(
                "Run Concurrent Simulation (ExecutorService)",
                new Color(37, 99, 235),
                Color.WHITE,
                "Simulate 6 guests booking simultaneously using a 4-thread ExecutorService pool"
        );
        runSimulationBtn.addActionListener(e -> handleRunSimulation());
        simPanel.add(runSimulationBtn);

        toggleHousekeepingBtn = createStyledButton(
                "Stop Housekeeping (interrupt)",
                new Color(220, 38, 38),
                Color.WHITE,
                "Start or interrupt the background HousekeepingThread"
        );
        toggleHousekeepingBtn.addActionListener(e -> handleToggleHousekeeping());
        simPanel.add(toggleHousekeepingBtn);

        JButton resetBtn = createStyledButton(
                "Reset All Rooms",
                new Color(71, 85, 105),
                Color.WHITE,
                "Reset all rooms back to AVAILABLE"
        );
        resetBtn.addActionListener(e -> hotelManager.resetAllRooms("GUI-User"));
        simPanel.add(resetBtn);

        JButton clearLogBtn = createStyledButton(
                "Clear Log",
                new Color(100, 116, 139),
                Color.WHITE,
                "Clear the Thread Activity Log above"
        );
        clearLogBtn.addActionListener(e -> logArea.setText(""));
        simPanel.add(clearLogBtn);

        // Row 3: Quick User Guide Hint
        JPanel tipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        JLabel tipLabel = new JLabel(
                "Tip: Enter a guest name & click 'Book Room', select a BOOKED row to 'Check-Out', "
                        + "or click 'Run Concurrent Simulation' to see 6 threads compete for rooms."
        );
        tipLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        tipLabel.setForeground(new Color(71, 85, 105));
        tipPanel.add(tipLabel);

        controlsContainer.add(manualPanel);
        controlsContainer.add(simPanel);
        controlsContainer.add(tipPanel);
        add(controlsContainer, BorderLayout.SOUTH);

        // Handle clean shutdown when closing the window
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (threadStateTimer != null) {
                    threadStateTimer.stop();
                }
                if (housekeepingThread != null && housekeepingThread.isAlive()) {
                    housekeepingThread.interrupt();
                }
                dispose();
                System.exit(0);
            }
        });

        refreshRoomTable();
        startHousekeepingService();

        // Poll Thread.getState() every 250ms to show live Thread lifecycle state
        threadStateTimer = new Timer(250, e -> updateHousekeepingStateLabel());
        threadStateTimer.start();
        updateHousekeepingStateLabel();
    }

    private JButton createStyledButton(String text, Color bg, Color fg, String tooltip) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setToolTipText(tooltip);
        return btn;
    }

    private void startHousekeepingService() {
        housekeepingThread = new HousekeepingThread(hotelManager, 3000, this::appendLog);
        housekeepingThread.start();
        toggleHousekeepingBtn.setText("Stop Housekeeping (interrupt)");
        toggleHousekeepingBtn.setBackground(new Color(220, 38, 38));
        updateHousekeepingStateLabel();
    }

    private void handleToggleHousekeeping() {
        if (housekeepingThread != null && housekeepingThread.isAlive()) {
            housekeepingThread.interrupt();
            toggleHousekeepingBtn.setText("Start Housekeeping (start)");
            toggleHousekeepingBtn.setBackground(new Color(22, 163, 74));
            updateHousekeepingStateLabel();
        } else {
            startHousekeepingService();
        }
    }

    private void updateHousekeepingStateLabel() {
        if (housekeepingThread == null) {
            housekeepingStatusLabel.setText("Housekeeping State: NONE");
            housekeepingStatusLabel.setForeground(new Color(148, 163, 184));
            return;
        }

        Thread.State state = housekeepingThread.getState();
        housekeepingStatusLabel.setText("Housekeeping State: " + state);
        switch (state) {
            case RUNNABLE -> housekeepingStatusLabel.setForeground(new Color(74, 222, 128));
            case TIMED_WAITING -> housekeepingStatusLabel.setForeground(new Color(56, 189, 248));
            case TERMINATED -> housekeepingStatusLabel.setForeground(new Color(248, 113, 113));
            default -> housekeepingStatusLabel.setForeground(new Color(250, 204, 21));
        }
    }

    private void handleManualBooking() {
        String guest = guestNameField.getText().trim();
        if (guest.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a guest name.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selected = (String) roomSelector.getSelectedItem();
        int roomNumber = "Any Available".equals(selected) ? -1 : Integer.parseInt(selected);

        executorManager.runSingleBookingWithJoin(guest, roomNumber, () ->
                SwingUtilities.invokeLater(() -> guestNameField.setText(""))
        );
    }

    private void handleCheckOut() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a booked room from the table first.",
                    "No Room Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int roomNumber = (int) tableModel.getValueAt(selectedRow, 0);
        hotelManager.checkOutRoom(roomNumber, "GUI-User");
    }

    private void handleRunSimulation() {
        runSimulationBtn.setEnabled(false);
        executorManager.runConcurrentSimulation(() ->
                SwingUtilities.invokeLater(() -> runSimulationBtn.setEnabled(true))
        );
    }

    private void refreshRoomTable() {
        SwingUtilities.invokeLater(() -> {
            List<Room> snapshot = hotelManager.getRoomsSnapshot();
            tableModel.setRowCount(0);
            for (Room room : snapshot) {
                tableModel.addRow(new Object[]{
                        room.getRoomNumber(),
                        room.getType(),
                        String.format("%.2f", room.getPricePerNight()),
                        room.getStatus(),
                        room.getGuestName()
                });
            }
            statsLabel.setText(hotelManager.getSummaryStats());
        });
    }

    private void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(text + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    /**
     * Custom cell renderer to color-code room statuses cleanly.
     */
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component comp = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(getFont().deriveFont(Font.BOLD));

            if (!isSelected && value instanceof RoomStatus status) {
                switch (status) {
                    case AVAILABLE -> {
                        comp.setBackground(new Color(220, 252, 231));
                        comp.setForeground(new Color(22, 101, 52));
                    }
                    case BOOKED -> {
                        comp.setBackground(new Color(254, 226, 226));
                        comp.setForeground(new Color(153, 27, 27));
                    }
                    case CLEANING -> {
                        comp.setBackground(new Color(254, 249, 195));
                        comp.setForeground(new Color(133, 77, 14));
                    }
                }
            }
            return comp;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            HotelBookingGUI gui = new HotelBookingGUI();
            gui.setVisible(true);
        });
    }
}
