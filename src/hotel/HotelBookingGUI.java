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
        setSize(960, 640);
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

        housekeepingStatusLabel = new JLabel("Housekeeping: RUNNING");
        housekeepingStatusLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        housekeepingStatusLabel.setForeground(new Color(74, 222, 128));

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
        JPanel controlsContainer = new JPanel(new GridLayout(2, 1, 6, 6));
        controlsContainer.setBorder(new EmptyBorder(4, 12, 12, 12));

        // Row 1: Manual Booking & Checkout
        JPanel manualPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        manualPanel.add(new JLabel("Guest Name:"));
        guestNameField = new JTextField(14);
        manualPanel.add(guestNameField);

        manualPanel.add(new JLabel("Room:"));
        roomSelector = new JComboBox<>(new String[]{
                "Any Available", "101", "102", "103", "201", "202", "203", "301", "302"
        });
        manualPanel.add(roomSelector);

        JButton bookBtn = new JButton("Book Room (Runnable + join)");
        bookBtn.addActionListener(e -> handleManualBooking());
        manualPanel.add(bookBtn);

        JButton checkoutBtn = new JButton("Check-Out Selected Room");
        checkoutBtn.addActionListener(e -> handleCheckOut());
        manualPanel.add(checkoutBtn);

        // Row 2: Multithreading Simulation & Housekeeping Controls
        JPanel simPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        runSimulationBtn = new JButton("Run Concurrent Simulation (ExecutorService)");
        runSimulationBtn.setBackground(new Color(37, 99, 235));
        runSimulationBtn.setForeground(Color.WHITE);
        runSimulationBtn.addActionListener(e -> handleRunSimulation());
        simPanel.add(runSimulationBtn);

        toggleHousekeepingBtn = new JButton("Stop Housekeeping (interrupt)");
        toggleHousekeepingBtn.addActionListener(e -> handleToggleHousekeeping());
        simPanel.add(toggleHousekeepingBtn);

        JButton resetBtn = new JButton("Reset All Rooms");
        resetBtn.addActionListener(e -> hotelManager.resetAllRooms("GUI-User"));
        simPanel.add(resetBtn);

        JButton clearLogBtn = new JButton("Clear Log");
        clearLogBtn.addActionListener(e -> logArea.setText(""));
        simPanel.add(clearLogBtn);

        controlsContainer.add(manualPanel);
        controlsContainer.add(simPanel);
        add(controlsContainer, BorderLayout.SOUTH);

        // Handle clean shutdown when closing the window
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (housekeepingThread != null && housekeepingThread.isAlive()) {
                    housekeepingThread.interrupt();
                }
                dispose();
                System.exit(0);
            }
        });

        refreshRoomTable();
        startHousekeepingService();
    }

    private void startHousekeepingService() {
        housekeepingThread = new HousekeepingThread(hotelManager, 3000, this::appendLog);
        housekeepingThread.start();
        housekeepingStatusLabel.setText("Housekeeping: RUNNING");
        housekeepingStatusLabel.setForeground(new Color(74, 222, 128));
        toggleHousekeepingBtn.setText("Stop Housekeeping (interrupt)");
    }

    private void handleToggleHousekeeping() {
        if (housekeepingThread != null && housekeepingThread.isAlive()) {
            housekeepingThread.interrupt();
            housekeepingStatusLabel.setText("Housekeeping: STOPPED");
            housekeepingStatusLabel.setForeground(new Color(248, 113, 113));
            toggleHousekeepingBtn.setText("Start Housekeeping (start)");
        } else {
            startHousekeepingService();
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
