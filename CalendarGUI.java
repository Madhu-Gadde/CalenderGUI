import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.ArrayList;

public class CalendarGUI extends JFrame {
    private JLabel monthLabel;
    private JPanel calendarPanel;
    private YearMonth currentMonth;
    private HashMap<LocalDate, ArrayList<String>> events = new HashMap<>();
    private LocalDate selectedDate;
    private JLabel eventLabel;
    private JTextArea eventArea;
    private JButton addEventButton;
    private JTextField eventInput;

    public CalendarGUI() {
        setTitle("Calendar GUI");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        currentMonth = YearMonth.now();
        initUI();
    }

    private void initUI() {
        monthLabel = new JLabel();
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        JButton prevButton = new JButton("<");
        JButton nextButton = new JButton(">");
        prevButton.addActionListener(e -> changeMonth(-1));
        nextButton.addActionListener(e -> changeMonth(1));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(prevButton, BorderLayout.WEST);
        topPanel.add(monthLabel, BorderLayout.CENTER);
        topPanel.add(nextButton, BorderLayout.EAST);

        calendarPanel = new JPanel(new GridLayout(0, 7));
        updateCalendar();

        add(topPanel, BorderLayout.NORTH);
        add(calendarPanel, BorderLayout.CENTER);

        eventLabel = new JLabel("Select a day to view/add events.");
        eventArea = new JTextArea(5, 30);
        eventArea.setEditable(false);
        eventInput = new JTextField(20);
        addEventButton = new JButton("Add Event");
        addEventButton.addActionListener(e -> addEvent());
        JPanel eventPanel = new JPanel();
        eventPanel.setLayout(new BorderLayout());
        eventPanel.add(eventLabel, BorderLayout.NORTH);
        eventPanel.add(new JScrollPane(eventArea), BorderLayout.CENTER);
        JPanel inputPanel = new JPanel();
        inputPanel.add(eventInput);
        inputPanel.add(addEventButton);
        eventPanel.add(inputPanel, BorderLayout.SOUTH);
        add(eventPanel, BorderLayout.SOUTH);
    }

    private void changeMonth(int delta) {
        currentMonth = currentMonth.plusMonths(delta);
        updateCalendar();
    }

    private void updateCalendar() {
        calendarPanel.removeAll();
        monthLabel.setText(currentMonth.getMonth() + " " + currentMonth.getYear());
        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : days) {
            calendarPanel.add(new JLabel(day, SwingConstants.CENTER));
        }
        LocalDate firstDay = currentMonth.atDay(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7;
        int daysInMonth = currentMonth.lengthOfMonth();
        for (int i = 0; i < startDay; i++) {
            calendarPanel.add(new JLabel(""));
        }
        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            JButton dayButton = new JButton(String.valueOf(day));
            dayButton.addActionListener(e -> selectDate(date));
            if (events.containsKey(date)) {
                dayButton.setBackground(Color.CYAN);
            }
            calendarPanel.add(dayButton);
        }
        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void selectDate(LocalDate date) {
        selectedDate = date;
        eventLabel.setText("Events for " + date.toString());
        ArrayList<String> dayEvents = events.getOrDefault(date, new ArrayList<>());
        StringBuilder sb = new StringBuilder();
        for (String ev : dayEvents) {
            sb.append("- ").append(ev).append("\n");
        }
        eventArea.setText(sb.toString());
    }

    private void addEvent() {
        if (selectedDate == null) {
            JOptionPane.showMessageDialog(this, "Select a date first.");
            return;
        }
        String text = eventInput.getText().trim();
        if (text.isEmpty()) return;
        events.computeIfAbsent(selectedDate, k -> new ArrayList<>()).add(text);
        eventInput.setText("");
        selectDate(selectedDate);
        updateCalendar();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalendarGUI().setVisible(true);
        });
    }
}
