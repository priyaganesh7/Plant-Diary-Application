import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;

public class PlantDiaryApp extends JFrame {
    private DefaultListModel<Plant> plantListModel = new DefaultListModel<>();
    private JList<Plant> plantList = new JList<>(plantListModel);
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm a");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PlantDiaryApp().setVisible(true));
    }
    // function 
    public PlantDiaryApp() {
        setTitle("🌿 Plant Diary Pro");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Overall layout
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(245, 247, 250));

        // Left Sidebar (menu)
        JPanel sidebar = createSidebar();

        // Main area (plant list)
        JPanel mainArea = createMainArea();

        contentPanel.add(sidebar, BorderLayout.WEST);
        contentPanel.add(mainArea, BorderLayout.CENTER);
        add(contentPanel);

        startWateringReminder();
    }

    // Sidebar
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new GridLayout(8, 1, 10, 10));
        sidebar.setBackground(new Color(46, 125, 50));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel title = new JLabel("🌱 MENU", JLabel.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JButton addButton = createButton("➕ Add Plant");
        JButton viewGuideButton = createButton("📖 View Guide");
        JButton deleteButton = createButton("🗑️ Delete Plant");
        JButton nextWaterButton = createButton("💧 Next Water Times");
        JButton reminderButton = createButton("⏰ Check Reminder");
        JButton exitButton = createButton("❌ Exit");

        addButton.addActionListener(e -> addPlantDialog());
        viewGuideButton.addActionListener(e -> showGuide());
        deleteButton.addActionListener(e -> deleteSelectedPlant());
        nextWaterButton.addActionListener(e -> showNextWaterTimes());
        reminderButton.addActionListener(e -> checkWateringReminder());
        exitButton.addActionListener(e -> System.exit(0));

        sidebar.add(title);
        sidebar.add(addButton);
        sidebar.add(viewGuideButton);
        sidebar.add(deleteButton);
        sidebar.add(nextWaterButton);
        sidebar.add(reminderButton);
        sidebar.add(exitButton);

        return sidebar;
    }

    // Sidebar Buttons Style
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(new Color(76, 175, 80));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(new RoundedBorder(10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(56, 142, 60));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(76, 175, 80));
            }
        });
        return button;
    }

    // Main Plant List Area
    private JPanel createMainArea() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel header = new JLabel("🌿 My Plant Diary", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(46, 125, 50));

        plantList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        plantList.setBackground(Color.WHITE);
        plantList.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));

        JScrollPane scrollPane = new JScrollPane(plantList);
        scrollPane.setBorder(new EmptyBorder(10, 10, 10, 10));

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    // Rounded Border Class
    static class RoundedBorder extends LineBorder {
        RoundedBorder(int radius) {
            super(Color.WHITE, 1, true);
        }
    }

    // ======== Plant Add Dialog ========
    private void addPlantDialog() {
        JTextField nameField = new JTextField();
        JComboBox<String> speciesBox = new JComboBox<>(PlantGuideDatabase.getAvailablePlants());
        JTextField intervalField = new JTextField();
        JTextField timeField = new JTextField("08:00, 14:00, 20:00");

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.add(new JLabel("Plant Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Species:"));
        panel.add(speciesBox);
        panel.add(new JLabel("Water Interval (days):"));
        panel.add(intervalField);
        panel.add(new JLabel("Water Times (comma-separated, 24h):"));
        panel.add(timeField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Plant", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText();
                String species = (String) speciesBox.getSelectedItem();
                int interval = Integer.parseInt(intervalField.getText());
                String category = PlantGuideDatabase.getCategory(species);

                List<LocalTime> times = new ArrayList<>();
                for (String s : timeField.getText().split(",")) {
                    times.add(LocalTime.parse(s.trim()));
                }

                Plant p = new Plant(name, species, category, LocalDate.now(), interval, times);
                plantListModel.addElement(p);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input! Please check your values.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ======== Guide Viewer ========
    private void showGuide() {
        Plant selected = plantList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a plant first!");
            return;
        }
        PlantGuideInfo info = PlantGuideDatabase.getGuide(selected.getSpecies());
        JTextArea text = new JTextArea(
            "🌿 " + selected.getSpecies() + " (" + selected.getCategory() + ")\n\n" +
            "🪴 Soil: " + info.getSoilType() + "\n\n" +
            "🌾 Fertilizer: " + info.getFertilizer() + "\n\n" +
            "🦠 Care Tips:\n" + info.getDiseaseTips()
        );
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Plant Care Guide", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedPlant() {
        Plant selected = plantList.getSelectedValue();
        if (selected != null) plantListModel.removeElement(selected);
    }

    private void showNextWaterTimes() {
        Plant selected = plantList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a plant first!");
            return;
        }
        StringBuilder sb = new StringBuilder("💧 Watering times for " + selected.getName() + ":\n");
        for (LocalTime t : selected.getWaterTimes()) {
            sb.append("• ").append(t.format(timeFormat)).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString());
    }

    private void checkWateringReminder() {
        Plant selected = plantList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a plant first!");
            return;
        }
        LocalTime now = LocalTime.now();
        Optional<LocalTime> next = selected.getWaterTimes().stream()
                .filter(t -> t.isAfter(now))
                .min(LocalTime::compareTo);
        if (next.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All watering times today are done 😊");
        } else {
            Duration d = Duration.between(now, next.get());
            long h = d.toHours();
            long m = d.toMinutesPart();
            JOptionPane.showMessageDialog(this,
                    "Next watering for " + selected.getName() + " is at " +
                            next.get().format(timeFormat) + " (" + h + "h " + m + "m left)");
        }
    }

    private void startWateringReminder() {
        java.util.Timer timer = new java.util.Timer(true);
        timer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                LocalTime now = LocalTime.now().withSecond(0).withNano(0);
                for (int i = 0; i < plantListModel.size(); i++) {
                    Plant p = plantListModel.get(i);
                    for (LocalTime time : p.getWaterTimes()) {
                        if (time.equals(now)) {
                            Toolkit.getDefaultToolkit().beep();
                            SwingUtilities.invokeLater(() ->
                                    JOptionPane.showMessageDialog(PlantDiaryApp.this,
                                            "💧 Reminder: Time to water " + p.getName(),
                                            "Watering Reminder", JOptionPane.INFORMATION_MESSAGE));
                        }
                    }
                }
            }
        }, 0, 60_000);
    }
}

// ======== Supporting Classes ========
class Plant {
    private String name, species, category;
    private LocalDate datePlanted;
    private int waterIntervalDays;
    private List<LocalTime> waterTimes;

    public Plant(String name, String species, String category, LocalDate datePlanted, int waterIntervalDays, List<LocalTime> waterTimes) {
        this.name = name; this.species = species; this.category = category;
        this.datePlanted = datePlanted; this.waterIntervalDays = waterIntervalDays;
        this.waterTimes = waterTimes;
    }

    public String getName() { return name; }
    public String getSpecies() { return species; }
    public String getCategory() { return category; }
    public List<LocalTime> getWaterTimes() { return waterTimes; }

    public String toString() { return name + " (" + category + ")"; }
}

class PlantGuideInfo {
    private String soilType, fertilizer, diseaseTips, category;
    public PlantGuideInfo(String s, String f, String d, String c) { soilType=s; fertilizer=f; diseaseTips=d; category=c; }
    public String getSoilType() { return soilType; }
    public String getFertilizer() { return fertilizer; }
    public String getDiseaseTips() { return diseaseTips; }
    public String getCategory() { return category; }
}

class PlantGuideDatabase {
    private static Map<String, PlantGuideInfo> guide = new LinkedHashMap<>();
    static {
        guide.put("Rose", new PlantGuideInfo("Loamy soil", "NPK 10-10-10", "Powdery mildew — neem oil", "Flower"));
        guide.put("Hibiscus", new PlantGuideInfo("Well-draining", "Compost biweekly", "Aphids — wash leaves", "Flower"));
        guide.put("Tulsi", new PlantGuideInfo("Rich soil", "Cow dung manure", "Leaf yellowing — sunlight", "Herb"));
        guide.put("Aloe Vera", new PlantGuideInfo("Sandy soil", "Cactus fertilizer", "Avoid overwatering", "Succulent"));
        guide.put("Cactus", new PlantGuideInfo("Sandy soil", "Monthly fertilizer", "Rot if overwatered", "Succulent"));
        guide.put("Money Plant", new PlantGuideInfo("Coco peat mix", "Fertilizer 15 days", "Brown tips — humidity low", "Creeper"));
        guide.put("Neem", new PlantGuideInfo("Dry soil", "Rare fertilization", "Highly resistant", "Tree"));
    }
    public static PlantGuideInfo getGuide(String s){return guide.getOrDefault(s,new PlantGuideInfo("Unknown","General","No data","Unknown"));}
    public static String[] getAvailablePlants(){return guide.keySet().toArray(new String[0]);}
    public static String getCategory(String s){return guide.containsKey(s)?guide.get(s).getCategory():"Unknown";}
}