package net.donila.friend.module.voice;

/** Original nonverbal vocal cues for Borya. Samples are mono signed PCM at 48 kHz. */
final class VoiceReply {
    private static final int SAMPLE_RATE = 48_000;
    private static final short[] QUESTION = compose(0.38, 390, 600, 7200);
    private static final short[] WHISPER = compose(0.28, 320, 460, 2200);

    private VoiceReply() {}

    static short[] samples(boolean whisper) {
        return (whisper ? WHISPER : QUESTION).clone();
    }

    private static short[] compose(double duration, double firstPitch, double lastPitch, double volume) {
        int sampleCount = (int) (SAMPLE_RATE * duration);
        int frameSize = 960;
        short[] output = new short[((sampleCount + frameSize - 1) / frameSize) * frameSize];
        double phase = 0;
        for (int i = 0; i < sampleCount; i++) {
            double progress = (double) i / sampleCount;
            double envelope = Math.sin(Math.PI * progress);
            double bend = progress * progress;
            double wobble = 12 * Math.sin(i * 2 * Math.PI * 7 / SAMPLE_RATE);
            phase += 2 * Math.PI * (firstPitch + (lastPitch - firstPitch) * bend + wobble) / SAMPLE_RATE;
            double harmonics = Math.sin(phase) + 0.30 * Math.sin(phase * 2) + 0.08 * Math.sin(phase * 3);
            output[i] = (short) (volume * envelope * envelope * harmonics);
        }
        return output;
    }
}
