package com.cipher.triggerbot;

import java.util.Random;

/**
 * Генератор человекоподобных задержек.
 * Античиты анализируют дисперсию времени между ударами.
 * Равномерное распределение или фиксированная задержка = бан.
 * Используем усеченное нормальное распределение.
 */
public class Humanizer {
    private final Random random = new Random();
    
    // Базовые параметры реакции (мс)
    private int baseDelayMin = 180;
    private int baseDelayMax = 350;
    
    // Шанс пропустить идеальный момент (человек не робот)
    private float missChance = 0.03f; 

    public void setDelayRange(int min, int max) {
        this.baseDelayMin = min;
        this.baseDelayMax = max;
    }

    /**
     * Возвращает следующую задержку в тиках (1 тик = 50мс).
     * Формула: Gaussian(mean, stddev) + jitter
     */
    public int getNextDelayTicks() {
        if (random.nextFloat() < missChance) {
            // Имитация "залипания" или потери фокуса
            return (int)(getGaussianMs() / 50f) + random.nextInt(5);
        }
        
        float ms = getGaussianMs();
        // Перевод в тики с округлением
        return Math.max(1, Math.round(ms / 50f));
    }

    private float getGaussianMs() {
        double mean = (baseDelayMin + baseDelayMax) / 2.0;
        double stdDev = (baseDelayMax - baseDelayMin) / 6.0; // 99.7% попадают в диапазон
        double val = random.nextGaussian() * stdDev + mean;
        
        // Ограничиваем, чтобы не было отрицательных или абсурдных значений
        return (float) Math.clamp(val, baseDelayMin, baseDelayMax * 1.5);
    }
}
