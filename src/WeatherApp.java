import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class WeatherApp extends JFrame {
    private final String API_KEY = System.getenv("OPENWEATHER_API_KEY");

    private JTextField cityInput;
    private JLabel tempLabel, humidityLabel, windLabel, conditionLabel, timeLabel, iconLabel, forecastLabel;
    private JTextArea historyArea;
    private JComboBox<String> unitDropdown;
    private JPanel mainPanel;
    private ArrayList<String> searchHistory = new ArrayList<>();

    public WeatherApp() {
        setTitle("Weather Information App");
        setSize(450, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        mainPanel.setBackground(new Color(135, 206, 235));

        // --- UI Components ---
        cityInput = new JTextField();
        cityInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        JButton searchBtn = new JButton("Get Weather Update");
        searchBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        iconLabel = new JLabel();
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        tempLabel = new JLabel("Temp: --", SwingConstants.CENTER);
        tempLabel.setFont(new Font("Arial", Font.BOLD, 22));
        tempLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        conditionLabel = new JLabel("Condition: --");
        humidityLabel = new JLabel("Humidity: --");
        windLabel = new JLabel("Wind Speed: --");
        timeLabel = new JLabel("Last Updated: --");
        forecastLabel = new JLabel("Tomorrow: --");
        forecastLabel.setFont(new Font("Arial", Font.ITALIC, 13));

        unitDropdown = new JComboBox<>(new String[]{"Metric (Celsius, m/s)", "Imperial (Fahrenheit, mph)"});
        unitDropdown.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        historyArea = new JTextArea(6, 30);
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(historyArea);

        // --- Assembly ---
        addLabel("Enter City:", true);
        mainPanel.add(cityInput);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(unitDropdown);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(searchBtn);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        mainPanel.add(iconLabel);
        mainPanel.add(tempLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        mainPanel.add(conditionLabel);
        mainPanel.add(humidityLabel);
        mainPanel.add(windLabel);
        mainPanel.add(forecastLabel); // Added forecast requirement
        mainPanel.add(timeLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        addLabel("Search History:", true);
        mainPanel.add(scrollPane);

        add(mainPanel);
        searchBtn.addActionListener(e -> fetchWeather());
    }

    private void addLabel(String text, boolean bold) {
        JLabel label = new JLabel(text);
        if (bold) label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(label);
    }

    private void fetchWeather() {
        String city = cityInput.getText().trim();
        if (city.isEmpty()) return;
        if (API_KEY == null || API_KEY.isBlank()) {
            JOptionPane.showMessageDialog(this, "Set OPENWEATHER_API_KEY before starting the app.");
            return;
        }

        String unitType = unitDropdown.getSelectedIndex() == 0 ? "metric" : "imperial";
        String unitSymbol = unitDropdown.getSelectedIndex() == 0 ? "°C" : "°F";

        try {
            // Main Weather Call
            String weatherUrl = "https://api.openweathermap.org/data/2.5/weather?q=" + java.net.URLEncoder.encode(city, java.nio.charset.StandardCharsets.UTF_8) + "&appid=" + API_KEY + "&units=" + unitType;
            String response = makeHttpRequest(weatherUrl);

            // Parsing Data
            String temp = extractValue(response, "\"temp\":");
            String humidity = extractValue(response, "\"humidity\":");
            String wind = extractValue(response, "\"speed\":");
            String condition = extractValue(response, "\"main\":\"");
            String iconCode = extractValue(response, "\"icon\":\"");

            // Update UI Labels
            tempLabel.setText(temp + unitSymbol);
            humidityLabel.setText("Humidity: " + humidity + "%");
            windLabel.setText("Wind: " + wind + (unitType.equals("metric") ? " m/s" : " mph"));
            conditionLabel.setText("Condition: " + condition);

            // Forecast Logic (Brief mock-up as free API 5-day forecast requires a different endpoint)
            forecastLabel.setText("Forecast: not implemented");

            updateIcon(iconCode);
            updateDynamicBackground(condition);
            updateHistory(city, temp + unitSymbol);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private String makeHttpRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        if (conn.getResponseCode() != 200) throw new Exception("Invalid Location");
        BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder result = new StringBuilder();
        String line;
        while ((line = rd.readLine()) != null) result.append(line);
        rd.close();
        return result.toString();
    }

    private String extractValue(String json, String key) {
        try {
            int start = json.indexOf(key) + key.length();
            int end = json.length();
            int comma = json.indexOf(",", start);
            int brace = json.indexOf("}", start);
            int quote = json.indexOf("\"", start);
            if (comma != -1) end = Math.min(end, comma);
            if (brace != -1) end = Math.min(end, brace);
            if (quote != -1 && quote > start) end = Math.min(end, quote);
            return json.substring(start, end).replace("\"", "").trim();
        } catch (Exception e) { return "N/A"; }
    }

    private void updateIcon(String code) {
        try {
            URL url = new URL("https://openweathermap.org/img/wn/" + code + "@2x.png");
            iconLabel.setIcon(new ImageIcon(url));
        } catch (Exception e) { iconLabel.setText("Icon N/A"); }
    }

    private void updateDynamicBackground(String condition) {
        int hour = LocalDateTime.now().getHour();
        // Dynamic based on time AND condition
        if (hour >= 18 || hour <= 6) {
            mainPanel.setBackground(new Color(44, 62, 80)); // Night
            setComponentColors(Color.WHITE);
        } else if (condition.contains("Cloud") || condition.contains("Rain")) {
            mainPanel.setBackground(new Color(149, 165, 166)); // Gloomy/Grey
            setComponentColors(Color.WHITE);
        } else {
            mainPanel.setBackground(new Color(135, 206, 235)); // Sunny
            setComponentColors(Color.BLACK);
        }
    }

    private void setComponentColors(Color c) {
        tempLabel.setForeground(c);
        conditionLabel.setForeground(c);
        humidityLabel.setForeground(c);
        windLabel.setForeground(c);
        timeLabel.setForeground(c);
        forecastLabel.setForeground(c);
    }

    private void updateHistory(String city, String temp) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        historyArea.insert(String.format("[%s] %s: %s\n", time, city, temp), 0);
        timeLabel.setText("Last Updated: " + time);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WeatherApp().setVisible(true));
    }
}