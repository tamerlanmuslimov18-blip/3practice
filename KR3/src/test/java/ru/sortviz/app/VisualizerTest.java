package ru.sortviz.app;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.sortviz.algorithm.Algorithms;
import javax.swing.SwingUtilities;
import java.util.Arrays;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class VisualizerTest {
    static Stream<int[]> inputs() {
        return Stream.of(new int[]{}, new int[]{5}, new int[]{1,2,3},
                new int[]{3,2,1}, new int[]{4,1,4,0}, new int[]{-3,0,-1});
    }

    @ParameterizedTest
    @MethodSource("inputs")
    void tickUpdatesDisplayedFrame(int[] input) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Visualizer v = new Visualizer();
            try {
                v.model.load(input);
                v.choice.setSelectedItem(Algorithms.BUBBLE);
                v.start.doClick(0);
                assertArrayEquals(input, v.bars.values());
                int before = v.model.index();
                boolean running = v.model.state() == Playback.State.RUNNING;
                v.tick();
                assertEquals(before + (running ? 1 : 0), v.model.index());
                assertArrayEquals(v.model.frame(), v.bars.values());
                while (v.model.state() == Playback.State.RUNNING) v.tick();
                int[] expected = input.clone();
                Arrays.sort(expected);
                assertArrayEquals(expected, v.bars.values());
                assertFalse(v.timer.isRunning());
            } finally { v.timer.stop(); }
        });
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 25, 100, 350, 750, 1000})
    void sliderChangesPlaybackDelay(int delay) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Visualizer v = new Visualizer();
            try {
                v.speed.setValue(delay);
                assertEquals(delay, v.model.delay());
                assertEquals(delay, v.timer.getDelay());
            } finally { v.timer.stop(); }
        });
    }
}
