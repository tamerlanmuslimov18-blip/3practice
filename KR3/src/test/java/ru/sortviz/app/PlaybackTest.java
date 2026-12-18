package ru.sortviz.app;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import ru.sortviz.algorithm.Algorithms;
import static org.junit.jupiter.api.Assertions.*;
class PlaybackTest {
    static Stream<int[]> arrays(){return Stream.of(new int[]{},new int[]{1},new int[]{1,2,3},new int[]{3,2,1},new int[]{2,1,2},new int[]{-1,-3,0});}
    private Playback p(int[] a){Playback p=new Playback(); p.load(a); return p;}
    @ParameterizedTest @MethodSource("arrays")
    void loadResetsAndCopies(int[] a){
        Playback p=p(new int[]{3,1,2}); p.start(Algorithms.BUBBLE); p.advance(); p.load(a);
        int[] expected=a.clone(); Arrays.fill(a,99);
        assertArrayEquals(expected,p.frame()); assertEquals(0,p.index()); assertEquals(1,p.count()); assertEquals(Playback.State.READY,p.state());
    }
    @ParameterizedTest @MethodSource("arrays")
    void startKeepsOriginalAndEndsSorted(int[] a){
        Playback p=p(a); int[] expected=a.clone();Arrays.sort(expected);
        for(Algorithms algo:Algorithms.values()){
            p.start(algo); assertArrayEquals(a,p.frame()); assertEquals(0,p.index());
            while(p.advance()){}
            assertArrayEquals(expected,p.frame());assertEquals(Playback.State.FINISHED,p.state());
        }
    }
    @ParameterizedTest @MethodSource("arrays")
    void advanceOnlyWhileRunning(int[] a){
        Playback p=p(a);assertFalse(p.advance()); p.start(Algorithms.BUBBLE); int steps=0;
        while(p.advance()){steps++;assertEquals(steps,p.index());}
        assertEquals(p.count()-1,steps);assertFalse(p.advance());assertEquals(Playback.State.FINISHED,p.state());
    }
    static Stream<Arguments> pauseCases(){
        return Stream.of(Arguments.of("ready",false),Arguments.of("running",true),Arguments.of("paused",true),Arguments.of("finished",false),Arguments.of("resumed",true),Arguments.of("empty",false));
    }
    @ParameterizedTest @MethodSource("pauseCases")
    void pauseAndResumePreserveFrame(String mode,boolean active){
        Playback p=p(mode.equals("empty")?new int[]{}:new int[]{4,3,2,1});
        if(!mode.equals("ready"))p.start(Algorithms.BUBBLE);
        if(mode.equals("finished"))while(p.advance()){}
        if(mode.equals("paused")||mode.equals("resumed"))p.togglePause();
        if(mode.equals("resumed"))p.togglePause();
        int index=p.index();int[] frame=p.frame();Playback.State before=p.state();
        p.togglePause();assertEquals(index,p.index());assertArrayEquals(frame,p.frame());
        if(active) {
            assertEquals(before==Playback.State.RUNNING?Playback.State.PAUSED:Playback.State.RUNNING,p.state());
            if(p.state()==Playback.State.PAUSED)assertFalse(p.advance());
        } else assertEquals(before,p.state());
    }
    @ParameterizedTest @ValueSource(ints={0,1,100,500,1000,1001})
    void setDelayValidatesRange(int d){
        Playback p=new Playback();
        if(d<1||d>1000){assertThrows(IllegalArgumentException.class,()->p.setDelay(d));assertEquals(100,p.delay());}
        else {p.setDelay(d);assertEquals(d,p.delay());}
    }
    @ParameterizedTest @MethodSource("arrays")
    void frameCannotBeModifiedExternally(int[] a){
        Playback p=p(a);int[] f=p.frame();Arrays.fill(f,99);assertArrayEquals(a,p.frame());assertNotSame(f,p.frame());
    }
}
