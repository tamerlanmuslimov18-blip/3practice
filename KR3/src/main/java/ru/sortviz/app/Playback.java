package ru.sortviz.app;
import java.util.*;
import ru.sortviz.algorithm.Algorithms;
public final class Playback {
    public enum State { READY, RUNNING, PAUSED, FINISHED }
    private int[] original = {};
    private List<int[]> frames = List.of(new int[0]);
    private int index, delay = 100;
    private State state = State.READY;
    public void load(int[] values) {
        original = values.clone(); frames = List.of(original.clone()); index=0; state=State.READY;
    }
    public void start(Algorithms a) {
        List<int[]> next = new ArrayList<>(); next.add(original.clone());
        int[] work = original.clone(); a.strategy().sort(work,next::add);
        frames=List.copyOf(next); index=0; state=frames.size()>1?State.RUNNING:State.FINISHED;
    }
    public boolean advance() {
        if(state!=State.RUNNING) return false;
        index++;
        if(index==frames.size()-1) state=State.FINISHED;
        return true;
    }
    public void togglePause() {
        if(state==State.RUNNING) state=State.PAUSED;
        else if(state==State.PAUSED) state=State.RUNNING;
    }
    public void setDelay(int ms) {
        if(ms<1 || ms>1000) throw new IllegalArgumentException("delay 1..1000");
        delay=ms;
    }
    public int[] frame() { return frames.get(index).clone(); }
    public int index() { return index; }
    public int count() { return frames.size(); }
    public int delay() { return delay; }
    public State state() { return state; }
}
