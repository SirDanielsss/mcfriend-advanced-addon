package net.donila.friend.module.emotecraft;

/** Short gestures sent as entity events to tracking clients. */
public enum BoryaGesture {
    WAVE(90, 24),
    DANCE(91, 40),
    CHEER(92, 22),
    STRETCH(93, 30);

    private final byte event;
    private final int duration;

    BoryaGesture(int event, int duration) {
        this.event = (byte) event;
        this.duration = duration;
    }

    public byte event() {
        return this.event;
    }

    public int duration() {
        return this.duration;
    }

    public static BoryaGesture fromEvent(byte event) {
        switch (event) {
            case 90: return WAVE;
            case 91: return DANCE;
            case 92: return CHEER;
            case 93: return STRETCH;
            default: return null;
        }
    }
}
