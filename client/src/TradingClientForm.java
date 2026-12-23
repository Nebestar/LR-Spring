import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class TradingClientForm extends JFrame {
    private final String authHeader;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> sortBox;

    private final JTextField tickerField = new JTextField(6);
    private final JComboBox<String> opBox = new JComboBox<>(new String[]{"Покупка", "Продажа"});
    private final JComboBox<String> catBox = new JComboBox<>(new String[]{"Акции", "Облигации", "ETF", "Фьючерсы"});
    private final JComboBox<String> prioBox = new JComboBox<>(new String[]{"Обычный", "Высокий", "Низкий"});
    private final JTextField qtyField = new JTextField("10", 4);
    private final JTextField priceField = new JTextField("250", 5);
    private final JTextField dateField = new JTextField("2026-12-31", 8);
    private final JTextField commentField = new JTextField(10);

    public TradingClientForm(String username, String authHeader) {
        this.authHeader = authHeader;

        setTitle("AMG TRADE Desktop — Пользователь: " + username);
        setSize(1050, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        sortBox = new JComboBox<>(new String[]{"id", "ticker", "price", "total"});
        JButton refreshBtn = new JButton("Обновить");
        JButton statusBtn = new JButton("Сменить статус (ADMIN)");
        JButton deleteBtn = new JButton("Удалить (ADMIN)");
        JButton logoutBtn = new JButton("Выйти");

        topPanel.add(new JLabel("Сортировка:"));
        topPanel.add(sortBox);
        topPanel.add(refreshBtn);
        topPanel.add(statusBtn);
        topPanel.add(deleteBtn);
        topPanel.add(logoutBtn);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {
                "ID", "Тикер", "Операция", "Категория", "Лоты",
                "Цена", "Сумма", "Приоритет", "Срок", "Статус", "Комментарий"
        };
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        addPanel.setBorder(BorderFactory.createTitledBorder("Новая торговая заявка"));
        JButton addBtn = new JButton("Добавить");

        addPanel.add(new JLabel("Тикер:")); addPanel.add(tickerField);
        addPanel.add(opBox);
        addPanel.add(catBox);
        addPanel.add(prioBox);
        addPanel.add(new JLabel("Лоты:")); addPanel.add(qtyField);
        addPanel.add(new JLabel("Цена:")); addPanel.add(priceField);
        addPanel.add(new JLabel("Срок:")); addPanel.add(dateField);
        addPanel.add(new JLabel("Комм.:")); addPanel.add(commentField);
        addPanel.add(addBtn);
        add(addPanel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> loadOrders());
        sortBox.addActionListener(e -> loadOrders());
        addBtn.addActionListener(e -> addOrder());
        statusBtn.addActionListener(e -> changeStatus());
        deleteBtn.addActionListener(e -> deleteOrder());
        logoutBtn.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });

        loadOrders(); // сразу загружаем данные при открытии окна
    }
    private void loadOrders() {
        try {
            String sort = (String) sortBox.getSelectedItem();
            URL url = new URL("http://localhost:8080/api/orders?sort=" + sort);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                parseJson(response.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки: код " + conn.getResponseCode());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка подключения: " + e.getMessage());
        }
    }

    // Добавление
    private void addOrder() {
        String ticker = tickerField.getText().trim();
        if (ticker.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите тикер!");
            return;
        }
        try {
            int qty = Integer.parseInt(qtyField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));

            String json = String.format(Locale.US,
                    "{\"ticker\":\"%s\",\"operationType\":\"%s\",\"category\":\"%s\"," +
                            "\"quantity\":%d,\"price\":%.2f,\"priority\":\"%s\"," +
                            "\"expirationDate\":\"%s\",\"comment\":\"%s\"}",
                    ticker, opBox.getSelectedItem(), catBox.getSelectedItem(),
                    qty, price, prioBox.getSelectedItem(),
                    dateField.getText().trim(), commentField.getText().trim());

            URL url = new URL("http://localhost:8080/api/orders");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            OutputStream os = conn.getOutputStream();
            os.write(json.getBytes(StandardCharsets.UTF_8));
            os.close();

            int code = conn.getResponseCode();
            if (code == 200 || code == 201) {
                tickerField.setText("");
                commentField.setText("");
                loadOrders();
            } else if (code == 403) {
                JOptionPane.showMessageDialog(this, "Нет прав (403): ваша роль не может добавлять заявки!");
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка добавления: код " + code);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Проверьте введённые числа: " + e.getMessage());
        }
    }

    // статус
    private void changeStatus() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите заявку в таблице!");
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        boolean isDone = "Исполнена".equals(tableModel.getValueAt(row, 9).toString());

        try {
            URL url = new URL("http://localhost:8080/api/orders/" + id + "/status?executed=" + (!isDone));
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int code = conn.getResponseCode();
            if (code == 200) {
                loadOrders();
            } else if (code == 403) {
                JOptionPane.showMessageDialog(this, "Нет прав (403): менять статус может только ADMIN!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + e.getMessage());
        }
    }

    // Удаление
    private void deleteOrder() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите заявку для удаления!");
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        try {
            URL url = new URL("http://localhost:8080/api/orders/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            int code = conn.getResponseCode();
            if (code == 200 || code == 204) {
                loadOrders();
            } else if (code == 403) {
                JOptionPane.showMessageDialog(this, "Нет прав (403): удалять заявки может только ADMIN!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Ошибка удаления: " + e.getMessage());
        }
    }

    private void parseJson(String json) {
        tableModel.setRowCount(0);
        json = json.trim();
        if (json.equals("[]") || json.isEmpty()) return;

        json = json.replaceAll("\"user\":\\{[^}]*\\},?", "");

        if (json.startsWith("[") && json.endsWith("]")) {
            json = json.substring(1, json.length() - 1);
        }

        String[] items = json.split("\\},\\{");
        for (String item : items) {
            item = item.replace("{", "").replace("}", "").trim();

            String id = extractField(item, "id");
            String ticker = extractField(item, "ticker");
            if (id.isEmpty()) continue;

            String op = extractField(item, "operationType");
            String cat = extractField(item, "category");
            String qty = extractField(item, "quantity");
            String price = extractField(item, "price");
            String total = extractField(item, "totalAmount");
            String prio = extractField(item, "priority");
            String exp = extractField(item, "expirationDate");
            String status = "true".equals(extractField(item, "executed")) ? "Исполнена" : "Ожидает";
            String comment = extractField(item, "comment");

            tableModel.addRow(new Object[]{id, ticker, op, cat, qty, price, total, prio, exp, status, comment});
        }
    }

    private String extractField(String item, String fieldName) {
        String[] fields = item.split(",");
        for (String field : fields) {
            String[] pair = field.split(":", 2); // делим только по первому ":"
            if (pair.length == 2) {
                String key = pair[0].trim().replace("\"", "");
                String value = pair[1].trim().replace("\"", "");
                if (key.equals(fieldName)) {
                    return "null".equals(value) ? "" : value;
                }
            }
        }
        return "";
    }
}