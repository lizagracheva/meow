package catgame.sound;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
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

    private static final float C4 = 261.63f, D4 = 293.66f, E4 = 329.63f, F4 = 349.23f;
    private static final float G4 = 392.00f, A4 = 440.00f, B4 = 493.88f, C5 = 523.25f;
    private static final float Q = 0.32f, H = 0.64f, W = 1.28f;

    private static final float[][] MELODY = {
            {E4, Q}, {E4, Q}, {E4, H},
            {E4, Q}, {E4, Q}, {E4, H},
            {E4, Q}, {G4, Q}, {C4, Q}, {D4, Q}, {E4, W},
            {F4, Q}, {F4, Q}, {F4, Q}, {F4, Q},
            {F4, Q}, {E4, Q}, {E4, Q}, {E4, Q},
            {E4, Q}, {D4, Q}, {D4, Q}, {E4, Q},
            {D4, H}, {G4, H},
            {E4, Q}, {E4, Q}, {E4, H},
            {E4, Q}, {E4, Q}, {E4, H},
            {E4, Q}, {G4, Q}, {C4, Q}, {D4, Q}, {E4, W},
            {F4, Q}, {F4, Q}, {F4, Q}, {F4, Q},
            {F4, Q}, {E4, Q}, {E4, Q}, {E4, Q},
            {G4, Q}, {G4, Q}, {F4, Q}, {D4, Q},
            {C4, H}, {C4, H},
    };

    private static final float[][] BASS = {
            {C4 / 2, H}, {G4 / 2, H},
            {C4 / 2, H}, {F4 / 2, H},
            {C4 / 2, H}, {G4 / 2, H},
            {C4 / 2, W},
    };

    private SoundManager() {}

    public static void setEnabled(boolean e) { enabled = e; }
    public static void setVolume(float v) { volume = Math.max(0f, Math.min(1f, v)); }

    public static synchronized void setMusicEnabled(boolean e) {
        musicEnabled = e;
        if (e && (musicThread == null || !musicThread.isAlive())) startMusic();
    }

    public static void play(String name) {
        if (!enabled) return;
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

    // ================= МЯУКАНЬЯ =================

    private static void meowNormal() {
        tone(540, 0.18f, 0.5f, WaveType.SOFT, 760);
        try { Thread.sleep(150); } catch (InterruptedException ignored) {}
        tone(720, 0.24f, 0.45f, WaveType.SOFT, 460);
    }

    private static void meowHungry() {
        tone(380, 0.28f, 0.55f, WaveType.SOFT, 420);
        try { Thread.sleep(200); } catch (InterruptedException ignored) {}
        tone(340, 0.35f, 0.5f, WaveType.SOFT, 360);
    }

    private static void meowHappy() {
        tone(680, 0.12f, 0.45f, WaveType.SOFT, 880);
        try { Thread.sleep(80); } catch (InterruptedException ignored) {}
        tone(820, 0.14f, 0.4f, WaveType.SOFT, 920);
    }

    private static void meowGrumpy() {
        tone(420, 0.08f, 0.6f, WaveType.SINE, 380);
        try { Thread.sleep(60); } catch (InterruptedException ignored) {}
        tone(360, 0.1f, 0.55f, WaveType.SINE, 340);
    }

    // ================= МУРЛЫКАНЬЕ =================

    private static void purr() {
        // Короткое мурлыканье 0.8 секунды, повторяется автоматически
        rumble(3.0f, 120f);
    }

    // ================= ОСТАЛЬНЫЕ ЭФФЕКТЫ =================

    private static void pop() { tone(640, 0.09f, 0.5f, WaveType.SINE, 920); }
    private static void click() { tone(760, 0.05f, 0.3f, WaveType.SINE, 760); }

    private static void coin() {
        tone(1180, 0.07f, 0.4f, WaveType.TRIANGLE, 1180);
        try { Thread.sleep(70); } catch (InterruptedException ignored) {}
        tone(1560, 0.15f, 0.35f, WaveType.TRIANGLE, 1560);
    }

    private static void levelUp() {
        float[] notes = { 523, 659, 784, 1046 };
        for (float n : notes) {
            tone(n, 0.16f, 0.4f, WaveType.SOFT, n);
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        }
    }

    private static void thud() { tone(120, 0.15f, 0.6f, WaveType.SINE, 60); }

    private static void splash() {
        tone(700, 0.12f, 0.4f, WaveType.SINE, 220);
        try { Thread.sleep(90); } catch (InterruptedException ignored) {}
        tone(420, 0.14f, 0.3f, WaveType.SINE, 180);
    }

    // ================= ГЕНЕРАЦИЯ ТОНА =================

    private enum WaveType { SINE, SOFT, TRIANGLE }

    private static void tone(float freq, float dur, float vol, WaveType type, float slideTo) {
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
                float vib = type == WaveType.SOFT
                        ? 1f + 0.012f * (float) Math.sin(2 * Math.PI * 6 * i / sr)
                        : 1f;
                float s = switch (type) {
                    case SINE -> (float) Math.sin(phase * vib);
                    case SOFT -> (float) Math.sin(phase * vib) * 0.85f
                            + (float) Math.sin(2 * phase * vib) * 0.15f;
                    case TRIANGLE -> (float) (2 / Math.PI * Math.asin(Math.sin(phase)));
                };
                float attack = Math.min(1, i / (sr * 0.02f));
                float release = Math.min(1, (len - i) / (float) (sr * 0.08f));
                s *= attack * release;
                int sample = Math.round(s * v * 32767);
                data[i * 2] = (byte) (sample & 0xFF);
                data[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            playClip(new AudioFormat(sr, 16, 1, true, false), data, dur);
        } catch (Exception ignored) {}
    }

    /** Мурлыканье: 120 Гц с модуляцией 25 Гц */
    private static void rumble(float dur, float freq) {
        try {
            float sr = 22050f;
            int len = Math.round(sr * dur);
            byte[] data = new byte[len * 2];
            float v = 0.95f * volume;
            float baseFreq = freq;
            float modFreq = 25f;

            for (int i = 0; i < len; i++) {
                float t = i / sr;
                float rumble = (float) Math.sin(2 * Math.PI * baseFreq * t);
                float mod = (float) Math.sin(2 * Math.PI * modFreq * t);
                float s = rumble * (0.6f + 0.4f * mod);

                float env = Math.min(1, i / (sr * 0.03f)) * Math.min(1, (len - i) / (float) (sr * 0.08f));
                int sample = Math.round(s * env * v * 32767);
                data[i * 2] = (byte) (sample & 0xFF);
                data[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            playClip(new AudioFormat(sr, 16, 1, true, false), data, dur);
        } catch (Exception ignored) {}
    }

    private static void playClip(AudioFormat fmt, byte[] data, float dur) throws Exception {
        var clip = AudioSystem.getClip();
        clip.open(fmt, data, 0, data.length);
        clip.start();
        POOL.submit(() -> {
            try { Thread.sleep((long) (dur * 1000 + 150)); } catch (InterruptedException ignored) {}
            clip.close();
        });
    }

    // ================= МУЗЫКА: JINGLE BELLS (один буфер) =================

    private static void startMusic() {
        musicThread = new Thread(() -> {
            while (musicEnabled) {
                try {
                    byte[] buffer = generateMusicBuffer();
                    float dur = buffer.length / 2f / 22050f;
                    playBuffer(buffer, dur);
                    Thread.sleep(800);
                } catch (InterruptedException ex) {
                    return;
                }
            }
        }, "music");
        musicThread.setDaemon(true);
        musicThread.start();
    }

    private static byte[] generateMusicBuffer() {
        float sr = 22050f;
        float totalDur = 0;
        for (float[] n : MELODY) totalDur += n[1];
        int totalSamples = Math.round(sr * totalDur);
        byte[] data = new byte[totalSamples * 2];

        // Мелодия
        float samplePos = 0;
        for (float[] n : MELODY) {
            float freq = n[0];
            float dur = n[1];
            int len = Math.round(sr * dur);
            for (int i = 0; i < len; i++) {
                int idx = (int)(samplePos + i);
                if (idx >= totalSamples) break;
                float t = i / (float) len;
                float phase = 2f * (float) Math.PI * freq * i / sr;
                float s = (float) Math.sin(phase) * 0.55f
                        + (float) Math.sin(phase * 2) * 0.25f
                        + (float) Math.sin(phase * 3) * 0.12f
                        + (float) Math.sin(phase * 4.17f) * 0.08f;
                float attack = Math.min(1, i / (sr * 0.01f));
                float decay = (float) Math.exp(-2.5f * t);
                s *= attack * decay * 0.28f * volume;
                int sample = Math.round(s * 32767);
                data[idx * 2] = (byte) (sample & 0xFF);
                data[idx * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            samplePos += len;
        }

        // Бас
        float bassPos = 0;
        int bassIdx = 0;
        while (bassPos < totalDur) {
            float[] n = BASS[bassIdx % BASS.length];
            float freq = n[0];
            float dur = n[1];
            int len = Math.round(sr * dur);
            int startSample = Math.round(sr * bassPos);
            for (int i = 0; i < len; i++) {
                int idx = startSample + i;
                if (idx >= totalSamples) break;
                float t = i / (float) len;
                float phase = 2f * (float) Math.PI * freq * i / sr;
                float s = (float) Math.sin(phase) * 0.7f + (float) Math.sin(phase * 2) * 0.3f;
                float attack = Math.min(1, i / (sr * 0.02f));
                float decay = (float) Math.exp(-1.5f * t);
                s *= attack * decay * 0.14f * volume;
                int existing = (data[idx * 2] & 0xFF) | ((data[idx * 2 + 1] & 0xFF) << 8);
                if (existing > 32767) existing -= 65536;
                int sample = Math.round(s * 32767) + existing;
                sample = Math.max(-32768, Math.min(32767, sample));
                data[idx * 2] = (byte) (sample & 0xFF);
                data[idx * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
            }
            bassPos += dur;
            bassIdx++;
        }

        return data;
    }

    private static void playBuffer(byte[] data, float dur) {
        try {
            var clip = AudioSystem.getClip();
            clip.open(new AudioFormat(22050f, 16, 1, true, false), data, 0, data.length);
            clip.start();
            Thread.sleep((long)(dur * 1000 + 200));
            clip.close();
        } catch (Exception ignored) {}
    }
}