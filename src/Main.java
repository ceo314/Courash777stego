import javax.crypto.Cipher;                     // для шифрования/дешифрования
import javax.crypto.spec.SecretKeySpec;        // для представления ключа
import javax.imageio.ImageIO;                  // для чтения/записи изображений
import javax.swing.*;                          // для графического интерфейса
import javax.swing.border.TitledBorder;        // для красивых рамок с названиями
import java.awt.*;                             // для работы с цветом и графикой
import java.awt.event.ActionEvent;             // для обработки событий кнопок
import java.awt.image.BufferedImage;           // для хранения и обработки изображений
import java.io.File;                           // для работы с файлами
import java.nio.charset.StandardCharsets;      // для корректной работы с UTF-8
import java.security.MessageDigest;             // для хэширования пароля
import java.security.NoSuchAlgorithmException; // для обработки ошибок алгоритма
import java.util.Arrays;                       // для копирования массива

public class Main extends JFrame {

    // Поля для компонентов интерфейса
    private JTextField imagePathField;          // поле для пути к файлу изображения
    private JTextArea messageArea;              // область для ввода/вывода текста
    private JPasswordField passwordField;       // поле для пароля (скрывает ввод)
    private JComboBox<String> modeComboBox;     // ВЫПАДАЮЩЕЕ МЕНЮ выбора режима работы
    private JButton actionButton;               // главная динамическая кнопка действия

    // Конструктор: создаёт окно и размещает элементы управления
    public Main() {
        setTitle("Криптостеганография — Скрытая передача данных");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // закрытие окна завершает программу
        setSize(650, 550);                              // оптимальный размер окна
        setLocationRelativeTo(null);                    // открытие строго по центру экрана
        initUI();                                       // вызываем метод создания интерфейса
    }

    // Метод, который строит аккуратный и красивый интерфейс
    private void initUI() {
        // Устанавливаем системный стиль отображения для красоты
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Основная панель с мягкими внутренними отступами
        JPanel mainPanel = new JPanel(new BorderLayout(12, 12));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ---- 1. Верхняя панель: Выбор файла ----
        JPanel filePanel = new JPanel(new BorderLayout(8, 8));
        filePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Шаг 1: Выбор контейнера (PNG/JPG)",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 12)));

        imagePathField = new JTextField();
        imagePathField.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JButton browseButton = new JButton("📁 Обзор...");
        browseButton.addActionListener(this::browseImage);

        filePanel.add(imagePathField, BorderLayout.CENTER);
        filePanel.add(browseButton, BorderLayout.EAST);
        mainPanel.add(filePanel, BorderLayout.NORTH);

        // ---- 2. Центральная панель: Настройки, Сообщение и Пароль ----
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createEtchedBorder(), "Шаг 2: Параметры защиты и данные",
                TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 12)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 8, 6, 8);

        // Строка 1: Выпадающее меню выбора режима
        gbc.gridx = 0; gbc.gridy = 0;
        centerPanel.add(new JLabel("Режим обработки данных:"), gbc);

        gbc.gridy = 1;
        String[] modes = {"🔒 Зашифровать и спрятать текст в картинку", "🔓 Извлечь и расшифровать текст из картинки"};
        modeComboBox = new JComboBox<>(modes);
        modeComboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        // При смене элемента в выпадающем меню меняем текст на главной кнопке
        modeComboBox.addActionListener(e -> updateActionButtonText());
        centerPanel.add(modeComboBox, gbc);

        // Строка 2: Секретное сообщение
        gbc.gridy = 2;
        centerPanel.add(new JLabel("Текст секретного сообщения:"), gbc);

        gbc.gridy = 3;
        messageArea = new JTextArea(7, 40);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 12));
        messageArea.setLineWrap(true);          // автоматический перенос строк
        messageArea.setWrapStyleWord(true);      // перенос строго по словам
        JScrollPane scrollPane = new JScrollPane(messageArea);
        centerPanel.add(scrollPane, gbc);

        // Строка 3: Пароль безопасности
        gbc.gridy = 4;
        centerPanel.add(new JLabel("Криптографический пароль (Ключ):"), gbc);

        gbc.gridy = 5;
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Monospaced", Font.PLAIN, 13));
        centerPanel.add(passwordField, gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // ---- 3. Нижняя панель: Универсальная кнопка действия ----
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionButton = new JButton("🔒 Запустить процесс сокрытия");
        actionButton.setFont(new Font("Arial", Font.BOLD, 13));
        actionButton.setPreferredSize(new Dimension(320, 38));
        actionButton.addActionListener(this::handleAction); // один общий обработчик
        buttonPanel.add(actionButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Инициализируем корректное отображение текста кнопки при старте
        updateActionButtonText();

        // Добавляем готовую панель в окно
        add(mainPanel);
    }

    // Метод, который меняет название кнопки в зависимости от выбора в выпадающем меню
    private void updateActionButtonText() {
        if (modeComboBox.getSelectedIndex() == 0) {
            actionButton.setText("🔒 Выполнить встраивание");
        } else {
            actionButton.setText("🔓 Выполнить извлечение");
        }
    }

    // Маршрутизатор клика: проверяет выпадающее меню и запускает нужный метод
    private void handleAction(ActionEvent e) {
        if (modeComboBox.getSelectedIndex() == 0) {
            hideMessage();
        } else {
            extractMessage();
        }
    }

    // Обработчик кнопки "Обзор": открывает красивый диалог выбора файла
    private void browseImage(ActionEvent e) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите файл-контейнер");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Изображения PNG, JPG", "png", "jpg", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            imagePathField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    // Генерация ключа AES-128 из пароля. Хэш SHA-256 усекается до первых 16 байт.
    private SecretKeySpec deriveKey(String password) throws NoSuchAlgorithmException {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(password.getBytes(StandardCharsets.UTF_8));
        keyBytes = Arrays.copyOf(keyBytes, 16); // AES-128 требует ровно 16 байт
        return new SecretKeySpec(keyBytes, "AES");
    }

    // Шифрование текста с паролем по алгоритму AES/ECB/PKCS5Padding
    private byte[] encrypt(String message, String password) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        SecretKeySpec key = deriveKey(password);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return cipher.doFinal(message.getBytes(StandardCharsets.UTF_8));
    }

    // Дешифрование байтов обратно в текстовую строку
    private String decrypt(byte[] encryptedData, String password) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        SecretKeySpec key = deriveKey(password);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decrypted = cipher.doFinal(encryptedData);
        return new String(decrypted, StandardCharsets.UTF_8);
    }

    // Встраивание зашифрованных данных в изображение (Последовательный LSB)
    private void hideMessage() {
        String imagePath = imagePathField.getText();
        String message = messageArea.getText();
        String password = new String(passwordField.getPassword());

        if (imagePath.isEmpty() || message.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Пожалуйста, заполните все поля для выполнения сокрытия!", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            BufferedImage img = ImageIO.read(new File(imagePath));
            if (img == null) {
                JOptionPane.showMessageDialog(this, "Не удалось загрузить картинку. Проверьте формат файла.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            byte[] encrypted = encrypt(message, password);
            byte[] dataToHide = new byte[encrypted.length + 4];

            // Запись 4 байт длины в big-endian порядке (заголовок контейнера)
            dataToHide[0] = (byte) (encrypted.length >> 24);
            dataToHide[1] = (byte) (encrypted.length >> 16);
            dataToHide[2] = (byte) (encrypted.length >> 8);
            dataToHide[3] = (byte) (encrypted.length);
            System.arraycopy(encrypted, 0, dataToHide, 4, encrypted.length);

            int totalBits = dataToHide.length * 8;
            int pixelsNeeded = (int) Math.ceil(totalBits / 3.0);

            if (img.getWidth() * img.getHeight() < pixelsNeeded) {
                JOptionPane.showMessageDialog(this,
                        "Изображение слишком маленькое! Требуется минимум " + pixelsNeeded +
                                " пикселей, а доступно всего " + (img.getWidth() * img.getHeight()), "Ошибка емкости", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ПОБИТОВОЕ ВСТРАИВАНИЕ С ОПТИМИЗАЦИЕЙ СДВИГОВ (Без создания лишних объектов Color)
            int bitIndex = 0;
            for (byte currentByte : dataToHide) {
                for (int bitPos = 7; bitPos >= 0; bitPos--) {
                    int bit = (currentByte >> bitPos) & 1;

                    int pixelNumber = bitIndex / 3;
                    int channel = bitIndex % 3;
                    int x = pixelNumber % img.getWidth();
                    int y = pixelNumber / img.getWidth();

                    int rgb = img.getRGB(x, y);
                    int alpha = (rgb >> 24) & 0xFF;
                    int red = (rgb >> 16) & 0xFF;
                    int green = (rgb >> 8) & 0xFF;
                    int blue = rgb & 0xFF;

                    // Модифицируем исключительно младший значащий бит выбранного канала
                    switch (channel) {
                        case 0: red = (red & 0xFE) | bit; break;
                        case 1: green = (green & 0xFE) | bit; break;
                        case 2: blue = (blue & 0xFE) | bit; break;
                    }

                    // Собираем обратно целочисленный RGB-сигнал пикселя
                    int newRgb = (alpha << 24) | (red << 16) | (green << 8) | blue;
                    img.setRGB(x, y, newRgb);

                    bitIndex++;
                }
            }

            // Формируем имя результирующего файла (добавляем суффикс _secret)
            String outputPath = imagePath.replaceFirst("(\\.[^.]+)$", "_secret$1");
            ImageIO.write(img, "png", new File(outputPath)); // Сохраняем строго в PNG без потерь качества

            JOptionPane.showMessageDialog(this,
                    "Данные успешно защищены и спрятаны!\nФайл сохранён как: " + outputPath, "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Критическая ошибка сокрытия: " + ex.getMessage(), "Ошибка выполнения", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Извлечение зашифрованных данных из изображения и их последующая расшифровка
    private void extractMessage() {
        String imagePath = imagePathField.getText();
        String password = new String(passwordField.getPassword());

        if (imagePath.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Укажите путь к изображению и секретный пароль!", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            BufferedImage img = ImageIO.read(new File(imagePath));
            if (img == null) {
                JOptionPane.showMessageDialog(this, "Не удалось прочитать файл изображения.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 1. Извлекаем первые 4 байта длины (32 бита данных из младших битов пикселей)
            byte[] lengthBytes = new byte[4];
            int bitIndex = 0;
            for (int i = 0; i < 32; i++) {
                int pixelNumber = bitIndex / 3;
                int channel = bitIndex % 3;
                int x = pixelNumber % img.getWidth();
                int y = pixelNumber / img.getWidth();

                int rgb = img.getRGB(x, y);
                int bit = 0;

                // Высокоскоростное чтение бита напрямую из целочисленной маски пикселя
                switch (channel) {
                    case 0: bit = (rgb >> 16) & 1; break;
                    case 1: bit = (rgb >> 8) & 1; break;
                    case 2: bit = rgb & 1; break;
                }

                int byteIndex = i / 8;
                int bitInByte = 7 - (i % 8);
                if (bit == 1) {
                    lengthBytes[byteIndex] |= (1 << bitInByte);
                }
                bitIndex++;
            }

            // Преобразуем массив байтов обратно в целочисленное значение длины шифротекста
            int encryptedLength = ((lengthBytes[0] & 0xFF) << 24) |
                    ((lengthBytes[1] & 0xFF) << 16) |
                    ((lengthBytes[2] & 0xFF) << 8)  |
                    (lengthBytes[3] & 0xFF);

            // Валидация корректности извлеченной длины
            if (encryptedLength <= 0 || encryptedLength > img.getWidth() * img.getHeight() * 3 / 8 - 4) {
                JOptionPane.showMessageDialog(this,
                        "Невозможно извлечь секрет. Скорее всего, изображение не содержит скрытых данных или введен неверный пароль.",
                        "Ошибка декодирования", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 2. Читаем ровно столько байт шифротекста, сколько указано в заголовке длины
            byte[] encrypted = new byte[encryptedLength];
            for (int i = 0; i < encryptedLength * 8; i++) {
                int globalBitIndex = i + 32; // Смещение на 32 бита вперед (пропускаем считанный заголовок)
                int pixelNumber = globalBitIndex / 3;
                int channel = globalBitIndex % 3;
                int x = pixelNumber % img.getWidth();
                int y = pixelNumber / img.getWidth();

                int rgb = img.getRGB(x, y);
                int bit = 0;
                switch (channel) {
                    case 0: bit = (rgb >> 16) & 1; break;
                    case 1: bit = (rgb >> 8) & 1; break;
                    case 2: bit = rgb & 1; break;
                }

                int byteIndex = i / 8;
                int bitInByte = 7 - (i % 8);
                if (bit == 1) {
                    encrypted[byteIndex] |= (1 << bitInByte);
                }
            }

            // 3. Расшифровываем полученный массив байт алгоритмом AES-128
            String decrypted = decrypt(encrypted, password);
            messageArea.setText(decrypted); // Выводим чистый расшифрованный текст на экран
            JOptionPane.showMessageDialog(this, "Скрытое сообщение успешно обнаружено и расшифровано!", "Успех", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ошибка аутентификации: возможно, указан неверный криптографический пароль.",
                    "Ошибка доступа", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Точка входа в программу
    public static void main(String[] args) {
        // Запуск безопасного графического интерфейса в потоке распределения событий Swing
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}