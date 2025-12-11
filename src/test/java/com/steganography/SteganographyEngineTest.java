package com.steganography;

import org.junit.Before;
import org.junit.Test;

import java.awt.image.BufferedImage;

import static org.junit.Assert.*;

/**
 * Unit-тесты для SteganographyEngine
 */
public class SteganographyEngineTest {
    private SteganographyEngine engine;
    private BufferedImage testImage;

    @Before
    public void setUp() {
        engine = new SteganographyEngine();
        // Создаем тестовое изображение 256x256 = 65536 пикселей
        testImage = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < testImage.getHeight(); y++) {
            for (int x = 0; x < testImage.getWidth(); x++) {
                testImage.setRGB(x, y, 0xFFFFFF); // Белый
            }
        }
    }

    @Test
    public void testEncodeSimpleMessage() {
        String message = "Hello";
        BufferedImage encoded = engine.encodeMessage(testImage, message);
        assertNotNull("Кодированное изображение не должно быть null", encoded);
    }

    @Test
    public void testDecodeSimpleMessage() {
        String original = "Hello";
        BufferedImage encoded = engine.encodeMessage(testImage, original);
        String decoded = engine.decodeMessage(encoded);
        assertEquals("Текст должен быть идентичным", original, decoded);
    }

    @Test
    public void testDecodeLongMessage() {
        String original = "This is a longer message to test the steganography engine";
        BufferedImage encoded = engine.encodeMessage(testImage, original);
        String decoded = engine.decodeMessage(encoded);
        assertEquals("Длинный текст должен быть идентичным", original, decoded);
    }

    @Test
    public void testUnicodeMessage() {
        String original = "Привет мир!";
        BufferedImage encoded = engine.encodeMessage(testImage, original);
        String decoded = engine.decodeMessage(encoded);
        assertEquals("Unicode текст должен быть идентичным", original, decoded);
    }

    @Test
    public void testEmptyMessage() {
        String original = "";
        BufferedImage encoded = engine.encodeMessage(testImage, original);
        String decoded = engine.decodeMessage(encoded);
        assertEquals("Пустой текст должен быть идентичным", original, decoded);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMessageTooLarge() {
        String message = "a".repeat(10000); // Слишком большое сообщение
        engine.encodeMessage(testImage, message);
    }
}
