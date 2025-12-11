package com.steganography.ui;

import com.steganography.ImageProcessor;
import com.steganography.SteganographyEngine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Графический интерфейс приложения стеганографии
 * Красивый и интуитивный интерфейс для работы с изображениями
 */
public class SteganographyUI extends JFrame {
    private static final Logger logger = LogManager.getLogger(SteganographyUI.class);

    private final SteganographyEngine engine;
    private final ImageProcessor processor;

    private BufferedImage currentImage;
    private BufferedImage originalImage;
    private BufferedImage lsbImage;

    private JLabel imageLabel;
    private JTextArea messageTextArea;
    private JLabel imageSizeLabel;
    private JLabel maxSizeLabel;
    private JLabel currentCharCountLabel;
    private JProgressBar charProgressBar;

    public SteganographyUI() {
        engine = new SteganographyEngine();
        processor = new ImageProcessor();

        setTitle("🔐 Приложение Стеганографии - НЗБ алгоритм");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        // Установи иконку и внешний вид
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            logger.warn("Could not set system look and feel");
        }

        initUI();

        logger.info("GUI приложение инициализировано");
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.setBackground(new Color(240, 240, 240));

        // ═══════════════════════════════════════════════════════════════════════
        // ВЕРХНЯЯ ПАНЕЛЬ - БАННЕР И КНОПКИ
        // ═══════════════════════════════════════════════════════════════════════

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(41, 128, 185)); // Синий
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Баннер
        JLabel bannerLabel = new JLabel("ВСТАВКА СООБЩЕНИЙ В ИЗОБРАЖЕНИЯ");
        bannerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bannerLabel.setForeground(Color.WHITE);
        topPanel.add(bannerLabel, BorderLayout.WEST);

        // Кнопки справа
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton loadOriginalButton = createStyledButton("Оригинал", new Color(34, 177, 76));
        loadOriginalButton.addActionListener(this::loadOriginalImage);
        buttonPanel.add(loadOriginalButton);

        JButton loadEncodedButton = createStyledButton("Кодированное", new Color(100, 150, 200));
        loadEncodedButton.addActionListener(this::loadEncodedImage);
        buttonPanel.add(loadEncodedButton);


        JButton encodeButton = createStyledButton("Закодировать", new Color(52, 152, 219));
        encodeButton.addActionListener(this::encodeMessage);
        buttonPanel.add(encodeButton);

        JButton decodeButton = createStyledButton("Декодировать", new Color(155, 89, 182));
        decodeButton.addActionListener(this::decodeMessage);
        buttonPanel.add(decodeButton);

        JButton lsbButton = createStyledButton("LSB Визуализация", new Color(230, 126, 34));
        lsbButton.addActionListener(this::showLSBImage);
        buttonPanel.add(lsbButton);

        topPanel.add(buttonPanel, BorderLayout.EAST);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ═══════════════════════════════════════════════════════════════════════
        // ЦЕНТРАЛЬНАЯ ПАНЕЛЬ - ИЗОБРАЖЕНИЕ И ТЕКСТ
        // ═══════════════════════════════════════════════════════════════════════

        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        contentPanel.setOpaque(false);

        // ─────────────────────────────────────────────────────────────────────
        // ЛЕВАЯ ЧАСТЬ - ИЗОБРАЖЕНИЕ
        // ─────────────────────────────────────────────────────────────────────

        JPanel imagePanel = new JPanel(new BorderLayout(10, 10));
        imagePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
                "ИЗОБРАЖЕНИЕ",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 12),
                new Color(52, 152, 219)
        ));
        imagePanel.setBackground(Color.WHITE);

        // Область просмотра изображения
        imageLabel = new JLabel("Загрузите BMP изображение", SwingConstants.CENTER);
        imageLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        imageLabel.setBackground(new Color(240, 240, 240));
        imageLabel.setOpaque(true);
        imageLabel.setPreferredSize(new Dimension(400, 400));
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        // Информация об изображении
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        infoPanel.setOpaque(false);

        imageSizeLabel = new JLabel("Размер: N/A");
        imageSizeLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        maxSizeLabel = new JLabel("Макс. текста: N/A");
        maxSizeLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        JLabel formatLabel = new JLabel("Формат: BMP");
        formatLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        JLabel algoLabel = new JLabel("Алгоритм: LSB (НЗБ)");
        algoLabel.setFont(new Font("Arial", Font.PLAIN, 11));

        infoPanel.add(imageSizeLabel);
        infoPanel.add(maxSizeLabel);
        infoPanel.add(formatLabel);
        infoPanel.add(algoLabel);

        imagePanel.add(infoPanel, BorderLayout.SOUTH);

        contentPanel.add(imagePanel);

        // ─────────────────────────────────────────────────────────────────────
        // ПРАВАЯ ЧАСТЬ - ТЕКСТ И СЧЕТЧИК
        // ─────────────────────────────────────────────────────────────────────

        JPanel textPanel = new JPanel(new BorderLayout(10, 10));
        textPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(155, 89, 182), 2),
                "СООБЩЕНИЕ",
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 12),
                new Color(155, 89, 182)
        ));
        textPanel.setBackground(Color.WHITE);

        // Текстовое поле с автосохранением
        messageTextArea = new JTextArea(15, 30);
        messageTextArea.setLineWrap(true);
        messageTextArea.setWrapStyleWord(true);
        messageTextArea.setFont(new Font("Courier New", Font.PLAIN, 12));
        messageTextArea.setMargin(new Insets(10, 10, 10, 10));
        messageTextArea.setBackground(new Color(250, 250, 250));

        // Слушатель для подсчета символов
        messageTextArea.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                updateCharCount();
            }
        });

        JScrollPane scrollPane = new JScrollPane(messageTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        textPanel.add(scrollPane, BorderLayout.CENTER);

        // Счетчик символов и прогресс
        JPanel countPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        countPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        countPanel.setOpaque(false);

        currentCharCountLabel = new JLabel("Символов: 0");
        currentCharCountLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        countPanel.add(currentCharCountLabel);

        charProgressBar = new JProgressBar(0, 100);
        charProgressBar.setStringPainted(true);
        charProgressBar.setString("0%");
        charProgressBar.setFont(new Font("Arial", Font.PLAIN, 10));
        charProgressBar.setForeground(new Color(46, 204, 113));
        countPanel.add(charProgressBar);

        textPanel.add(countPanel, BorderLayout.SOUTH);

        contentPanel.add(textPanel);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // ═══════════════════════════════════════════════════════════════════════
        // НИЖНЯЯ ПАНЕЛЬ - СТАТУС
        // ═══════════════════════════════════════════════════════════════════════

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        statusPanel.setBorder(BorderFactory.createTitledBorder("СТАТУС"));
        statusPanel.setBackground(new Color(245, 245, 245));

        JLabel statusLabel = new JLabel("Приложение готово к работе");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusPanel.add(statusLabel);

        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    /**
     * Создает красивую кнопку со стилем
     */
    /**
     * Создает красивую кнопку со стилем
     */
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);  // Белый текст
        button.setBackground(color);
        button.setOpaque(true);  // ВАЖНО!
        button.setContentAreaFilled(true);  // ВАЖНО!
        button.setBorderPainted(false);  // БЕЗ БОРДЕРА!
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Эффект при наведении
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }


    /**
     * Обновляет счетчик символов и прогресс-бар
     */
    private void updateCharCount() {
        if (currentImage == null) {
            currentCharCountLabel.setText(" Символов: 0 (загрузите изображение)");
            charProgressBar.setValue(0);
            charProgressBar.setString("0%");
            return;
        }

        int textLength = messageTextArea.getText().length();
        int maxSize = processor.getMaxMessageSize(currentImage);

        currentCharCountLabel.setText(String.format(" Символов: %d / %d", textLength, maxSize));

        int progress = (textLength * 100) / maxSize;
        progress = Math.min(progress, 100);

        charProgressBar.setValue(progress);
        charProgressBar.setString(progress + "%");

        if (progress > 90) {
            charProgressBar.setForeground(new Color(231, 76, 60)); // Красный
        } else if (progress > 70) {
            charProgressBar.setForeground(new Color(230, 126, 34)); // Оранжевый
        } else {
            charProgressBar.setForeground(new Color(46, 204, 113)); // Зелёный
        }
    }

    /**
     * Загружает изображение из файла
     */
    private void loadImage(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("BMP Images (*.bmp)", "bmp"));
        fileChooser.setAcceptAllFileFilterUsed(false);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                originalImage = processor.loadImage(filepath);
                currentImage = originalImage;
                updateImageDisplay();
                messageTextArea.setText(""); // Очистить текст
                updateCharCount();
                logger.info("Изображение загружено: {}", filepath);
                JOptionPane.showMessageDialog(this,
                        "Изображение успешно загружено!\n" + filepath,
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                logger.error("Ошибка загрузки изображения", ex);
                JOptionPane.showMessageDialog(this,
                        "Ошибка: " + ex.getMessage(),
                        "Ошибка загрузки", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Обновляет отображение изображения на экране
     */
    private void updateImageDisplay() {
        if (currentImage != null) {
            ImageIcon icon = new ImageIcon(
                    currentImage.getScaledInstance(350, 350, Image.SCALE_SMOOTH)
            );
            imageLabel.setIcon(icon);

            imageSizeLabel.setText(String.format(
                    "Размер: %d × %d пикселей",
                    currentImage.getWidth(), currentImage.getHeight()));

            int maxSize = processor.getMaxMessageSize(currentImage);
            maxSizeLabel.setText(String.format(
                    "Макс. текста: %d байт (~%d символов)",
                    maxSize, maxSize));
        }
    }

    /**
     * Кодирует сообщение в изображение
     */
    private void encodeMessage(ActionEvent e) {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String message = messageTextArea.getText();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Введите текст для кодирования",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            currentImage = engine.encodeMessage(currentImage, message);
            updateImageDisplay();
            logger.info("Сообщение закодировано успешно");

            JOptionPane.showMessageDialog(this,
                    "Текст успешно закодирован в изображение!\nТеперь сохраните новое изображение.",
                    "Успех", JOptionPane.INFORMATION_MESSAGE);

            // Предложить сохранить
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("BMP Images (*.bmp)", "bmp"));
            fileChooser.setSelectedFile(new File("encoded_image.bmp"));

            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                processor.saveImage(currentImage, fileChooser.getSelectedFile().getAbsolutePath());
                logger.info("Кодированное изображение сохранено");
                JOptionPane.showMessageDialog(this,
                        "Изображение сохранено!",
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            logger.error("Ошибка кодирования", ex);
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Декодирует сообщение из изображения
     */
    private void decodeMessage(ActionEvent e) {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String message = engine.decodeMessage(currentImage);
            messageTextArea.setText(message);
            updateCharCount();
            logger.info("Сообщение декодировано успешно");
            JOptionPane.showMessageDialog(this,
                    "Сообщение успешно декодировано!",
                    "Успех", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            logger.error("Ошибка декодирования", ex);
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * Обновляет отображение LSB изображения
     */

    /**
     * Сохраняет визуализацию младших битов
     */
    private void showLSBImage(ActionEvent e) {
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this,
                    "Сначала загрузите изображение",
                    "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            lsbImage = processor.extractLSBImage(currentImage);

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new FileNameExtensionFilter("BMP Images (*.bmp)", "bmp"));
            fileChooser.setSelectedFile(new File("lsb_visualization.bmp"));

            int result = fileChooser.showSaveDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                processor.saveImage(lsbImage, fileChooser.getSelectedFile().getAbsolutePath());
                logger.info("LSB визуализация сохранена");
                JOptionPane.showMessageDialog(this,
                        "LSB визуализация сохранена!",
                        "Успех", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            logger.error("Ошибка извлечения LSB", ex);
            JOptionPane.showMessageDialog(this,
                    "Ошибка: " + ex.getMessage(),
                    "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Загружает оригинальное изображение
     */
    private void loadOriginalImage(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("BMP Images (*.bmp)", "bmp"));
        fileChooser.setAcceptAllFileFilterUsed(false);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                originalImage = processor.loadImage(filepath);
                currentImage = originalImage;
                updateImageDisplay();
                messageTextArea.setText("");
                updateCharCount();
                logger.info("Оригинальное изображение загружено: {}", filepath);
            } catch (Exception ex) {
                logger.error("Ошибка загрузки оригинала", ex);
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Загружает кодированное изображение с вложением
     */
    private void loadEncodedImage(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("BMP Images (*.bmp)", "bmp"));
        fileChooser.setAcceptAllFileFilterUsed(false);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                String filepath = fileChooser.getSelectedFile().getAbsolutePath();
                currentImage = processor.loadImage(filepath);
                updateImageDisplay();
                logger.info("Кодированное изображение загружено: {}", filepath);
            } catch (Exception ex) {
                logger.error("Ошибка загрузки кодированного", ex);
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Обновляет отображение LSB изображения в интерфейсе
     */
    private void updateLSBDisplay() {
        if (lsbImage != null) {
            ImageIcon icon = new ImageIcon(lsbImage.getScaledInstance(350, 350, Image.SCALE_SMOOTH));
            imageLabel.setIcon(icon);
            imageSizeLabel.setText(String.format("Размер: %d × %d пикселей", lsbImage.getWidth(), lsbImage.getHeight()));
            maxSizeLabel.setText("Это визуализация МЛАДШИХ БИТОВ (LSB)");
        }
    }

}

