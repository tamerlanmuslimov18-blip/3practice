package ru.sortviz.app;
import org.junit.jupiter.api.Test;
import ru.sortviz.algorithm.Algorithms;
import javax.swing.SwingUtilities;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
class VisualizerIntegrationTest {
    interface Scenario {void run(Visualizer v);}
    private void onEdt(Scenario s)throws Exception{
        SwingUtilities.invokeAndWait(()->{Visualizer v=new Visualizer();try{s.run(v);}finally{v.timer.stop();}});
    }
    private void finish(Visualizer v){int guard=10000;while(v.model.state()==Playback.State.RUNNING && guard-->0)v.tick();assertEquals(Playback.State.FINISHED,v.model.state());}
    @Test void newArrayAndDisplay()throws Exception{onEdt(v->{v.generate.doClick(0);assertEquals(32,v.bars.values().length);assertTrue(Arrays.stream(v.bars.values()).allMatch(n->n>=1&&n<100));assertEquals(Playback.State.READY,v.model.state());});}
    @Test void eachStrategySortsSameInput()throws Exception{onEdt(v->{int[] input=v.bars.values();int[] expected=input.clone();Arrays.sort(expected);for(Algorithms a:Algorithms.values()){v.choice.setSelectedItem(a);v.start.doClick(0);assertArrayEquals(input,v.bars.values());finish(v);assertArrayEquals(expected,v.bars.values());}});}
    @Test void pauseAndContinue()throws Exception{onEdt(v->{v.model.load(new int[]{4,3,2,1});v.start.doClick(0);v.tick();int i=v.model.index();int[] a=v.bars.values();v.pause.doClick(0);assertFalse(v.timer.isRunning());v.tick();assertEquals(i,v.model.index());assertArrayEquals(a,v.bars.values());v.pause.doClick(0);assertTrue(v.timer.isRunning());finish(v);});}
    @Test void changesDelay()throws Exception{onEdt(v->{v.speed.setValue(350);assertEquals(350,v.timer.getDelay());assertEquals(350,v.model.delay());});}
    @Test void restartResetsPlayback()throws Exception{onEdt(v->{v.model.load(new int[]{5,4,3,2,1});v.start.doClick(0);v.tick();v.start.doClick(0);assertEquals(0,v.model.index());assertArrayEquals(new int[]{5,4,3,2,1},v.bars.values());});}
    @Test void generateStopsRunningSession()throws Exception{onEdt(v->{v.model.load(new int[]{5,4,3,2,1});v.start.doClick(0);v.generate.doClick(0);assertFalse(v.timer.isRunning());assertEquals(Playback.State.READY,v.model.state());assertEquals(32,v.bars.values().length);});}
}
