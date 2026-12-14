package catgame.sound;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SoundManager {

    private static final ExecutorService POOL = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "sound");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean enabled = true;
    private static volatile boolean musicEnabled = true;
    private static volatile float volume = 0.8f;
    private static volatile long lastPlay = 0;
    private static Thread musicThread;
    private static Clip currentMusicClip; // Ссылка на текущий музыкальный клип

    private static final float E4 = 329.63f, G4 = 392.00f, C4 = 261.63f;
    private static final float D4 = 293.66f, F4 = 349.23f;
    private static final float Q = 0.25f;
    private static final float H = 0.5f;

    private static final float[][] MELODY = {
            {E4, Q}, {E4, Q}, {H, H},
            {E4, Q}, {E4, Q}, {H, H},
            {E4, Q}, {G4, Q}, {C4, Q}, {D4, Q}, {E4, H},
            {F4, Q}, {F4, Q}, {F4, Q}, {F4, Q},
            {F4, Q}, {E4, Q}, {E4, Q}, {E4, Q},
            {E4, Q}, {D4, Q}, {D4, Q}, {E4, Q},
            {D4, H}, {G4, H}
    };

    private SoundManager() {}

    public static void setEnabled(boolean e) {
        enabled = e;
        System.out.println("[SoundManager] Звук: " + (e ? "ВКЛ" : "ВЫКЛ"));
    }

    public static void setVolume(float v) {
        volume = Math.max(0f, Math.min(1f, v));
    }

    public static synchronized void setMusicEnabled(boolean e) {
        musicEnabled = e;
        System.out.println("[SoundManager] Музыка: " + (e ? "ВКЛ" : "ВЫКЛ"));

        if (!e) {
            // Останавливаем текущий клип
            if (currentMusicClip != null && currentMusicClip.isRunning()) {
                currentMusicClip.stop();
                currentMusicClip.close();
                currentMusicClip = null;
            }
            // Прерываем поток
            if (musicThread != null) {
                musicThread.interrupt();
                musicThread = null;
            }
        } else if (musicThread == null || !musicThread.isAlive()) {
            startMusic();
        }
    }

    public static void play(String name) {
        if (!enabled) {
            System.out.println("[SoundManager] Звук выключен, пропуск: " + name);
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastPlay < 40) return;
        lastPlay = now;

        POOL.submit(() -> {
            try {
                switch (name) {
                    case "meow" -> meowNormal();
                    case "meow_hungry" -> meowHungry();
                    case "meow_happy" -> meowHappy();
                    case "meow_grumpy" -> meowGrumpy();
                    case "purr" -> purr();
                    case "pop" -> pop();
                    case "coin" -> coin();
                    case "level" -> levelUp();
                    case "thud" -> thud();
                    case "splash" -> splash();
                    case "click" -> click();
                    default -> {}
                }
            } catch (Exception ignored) {}
        });
    }

    private static void purr() {
        new Thread(() -> {
            try {
                rumble(2.5f, 120f);
            } catch (Exception ignored) {}
        }, "purr").start();
    }

    private static void rumble(float dur, float freq) throws Exception {
        if (!enabled) return;

        float sr = 22050f;
        int len = Math.round(sr * dur);
        byte[] data = new byte[len * 2];
        float v = 0.9f * volume;

        for (int i = 0; i < len; i++) {
            float t = i / sr;
            double carrier = Math.sin(2 * Math.PI * freq * t);
            double modulation = 0.6 + 0.4 * Math.sin(2 * Math.PI * 25 * t);
            double s = carrier * modulation;
            float env = Math.min(1f, i / (sr * 0.1f)) * Math.min(1f, (len - i) / (sr * 0.3f));
            long sample = Math.round(s * env * v * 32767);
            data[i * 2] = (byte) (sample & 0xFF);
            data[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }

        var clip = AudioSystem.getClip();
        clip.open(new AudioFormat(sr, 16, 1, true, false), data, 0, data.length);
        clip.start();
        Thread.sleep((long)(dur * 1000) + 100);
        clip.close();
    }

    private static void startMusic() {
        musicThread = new Thread(() -> {
            while (musicEnabled) {
                try {
                    byte[] buffer = generateMelodyBuffer();
                    float dur = buffer.length / 2f / 22050f;

                    currentMusicClip = AudioSystem.getClip();
                    currentMusicClip.open(new AudioFormat(22050f, 16, 1, true, false), buffer, 0, buffer.length);
                    currentMusicClip.start();

                    long end = System.currentTimeMillis() + (long)(dur * 1000);
                    while (System.currentTimeMillis() < end && musicEnabled) {
                        Thread.sleep(500);
                    }

                    if (currentMusicClip.isRunning()) {
                        currentMusicClip.stop();
                    }
                    currentMusicClip.close();
                    currentMusicClip = null;

                    if (musicEnabled) Thread.sleep(2000);

                } catch (InterruptedException ex) {
                    return;
                } catch (Exception e) {
                    System.err.println("[SoundManager] Ошибка музыки: " + e.getMessage());
                }
            }
        }, "music");
        musicThread.setDaemon(true);
        musicThread.start();
    }

    private static byte[] generateMelodyBuffer() {
        float sr = 22050f;
        float totalDur = 0;
        for (float[] n : MELODY) totalDur += n[1];
        totalDur += 1.0f;

        int totalSamples = Math.round(sr * totalDur);
        byte[] data = new byte[totalSamples * 2];

        float pos = 0;
        for (float[] note : MELODY) {
            float freq = note[0];
            float dur = note[1];
            int len = Math.round(sr * dur);

            for (int i = 0; i < len; i++) {
                int idx = (int)(pos + i);
                if (idx >= totalSamples) break;

                float t = i / (float) len;
                float phase = 2f * (float) Math.PI * freq * i / sr;
                float s = (float)Math.sin(phase) * 0.6f + (float)Math.sin(phase * 2) * 0.2f;
                float attack = Math.min(1, i / (sr * 0.02f));
                float decay = (float)Math.exp(-4.0f * t);
                s *= attack * decay * 0.3f * volume;

                int sample = Math.round(s * 32767);
                data[idx * 2] = (byte) (sample & 0xFF);
                data[idx * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            pos += len;
        }
        return data;
    }

    private static void meowNormal() { tone(540, 0.18f, 0.5f, WaveType.SOFT, 760); sleep(150); tone(720, 0.24f, 0.45f, WaveType.SOFT, 460); }
    private static void meowHungry() { tone(380, 0.28f, 0.55f, WaveType.SOFT, 420); sleep(200); tone(340, 0.35f, 0.5f, WaveType.SOFT, 360); }
    private static void meowHappy() { tone(680, 0.12f, 0.45f, WaveType.SOFT, 880); sleep(80); tone(820, 0.14f, 0.4f, WaveType.SOFT, 920); }
    private static void meowGrumpy() { tone(420, 0.08f, 0.6f, WaveType.SINE, 380); sleep(60); tone(360, 0.1f, 0.55f, WaveType.SINE, 340); }
    private static void pop() { tone(640, 0.09f, 0.5f, WaveType.SINE, 920); }
    private static void click() { tone(760, 0.05f, 0.3f, WaveType.SINE, 760); }
    private static void coin() { tone(1180, 0.07f, 0.4f, WaveType.TRIANGLE, 1180); sleep(70); tone(1560, 0.15f, 0.35f, WaveType.TRIANGLE, 1560); }
    private static void thud() { tone(120, 0.15f, 0.6f, WaveType.SINE, 60); }
    private static void splash() { tone(700, 0.12f, 0.4f, WaveType.SINE, 220); sleep(90); tone(420, 0.14f, 0.3f, WaveType.SINE, 180); }

    private static void levelUp() {
        float[] notes = { 523, 659, 784, 1046 };
        for (float n : notes) { tone(n, 0.16f, 0.4f, WaveType.SOFT, n); sleep(100); }
    }

    private enum WaveType { SINE, SOFT, TRIANGLE }

    private static void tone(float freq, float dur, float vol, WaveType type, float slideTo) {
        if (!enabled) return;

        try {
            float sr = 22050f;
            int len = Math.round(sr * dur);
            byte[] data = new byte[len * 2];
            float phase = 0;
            float v = vol * volume;
            for (int i = 0; i < len; i++) {
                float t = i / (float) len;
                float f = freq + (slideTo - freq) * t;
                phase += 2f * (float) Math.PI * f / sr;
                float vib = type == WaveType.SOFT ? 1f + 0.012f * (float) Math.sin(2 * Math.PI * 6 * i / sr) : 1f;
                float s = switch (type) {
                    case SINE -> (float) Math.sin(phase * vib);
                    case SOFT -> (float) Math.sin(phase * vib) * 0.85f + (float) Math.sin(2 * phase * vib) * 0.15f;
                    case TRIANGLE -> (float) (2 / Math.PI * Math.asin(Math.sin(phase)));
                };
                float attack = Math.min(1, i / (sr * 0.02f));
                float release = Math.min(1, (len - i) / (float) (sr * 0.08f));
                s *= attack * release;
                int sample = Math.round(s * v * 32767);
                data[i * 2] = (byte) (sample & 0xFF);
                data[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            var clip = AudioSystem.getClip();
            clip.open(new AudioFormat(sr, 16, 1, true, false), data, 0, data.length);
            clip.start();
            Thread.sleep((long)(dur * 1000) + 50);
            clip.close();
        } catch (Exception ignored) {}
    }

    private static void sleep(int ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) {} }
}