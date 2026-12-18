package ru.sortviz.app;
import java.util.*;
import javax.swing.*;
import ru.sortviz.algorithm.*;
import java.awt.image.BufferedImage;
public class SmokeCheck {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        Random r=new Random(16);int n=0;
        for(Algorithms a:Algorithms.values())for(int k=0;k<200;k++){
            int[] input=r.ints(k%65,-30,31).toArray(), expected=input.clone(), actual=input.clone();
            Arrays.sort(expected);
            a.strategy().sort(actual, f->{int[] sorted=f.clone();Arrays.sort(sorted);check(Arrays.equals(expected,sorted));});
            check(Arrays.equals(expected,actual));
            Playback p=new Playback();p.load(input);p.start(a);
            if(p.state()==Playback.State.RUNNING){p.togglePause();check(!p.advance());p.togglePause();}
            while(p.advance()){}
            check(Arrays.equals(expected,p.frame()));n++;
        }
        SwingUtilities.invokeAndWait(()->{
            Visualizer v=new Visualizer();
            try{
                check(v.bars.values().length==32);
                int[] input=v.bars.values(), exp=input.clone();Arrays.sort(exp);
                for(Algorithms a:Algorithms.values()){
                    v.choice.setSelectedItem(a);v.start.doClick(0);
                    check(Arrays.equals(input,v.bars.values()));
                    while(v.model.state()==Playback.State.RUNNING)v.tick();
                    check(Arrays.equals(exp,v.bars.values()));
                }
                v.model.load(new int[]{3,2,1});v.start.doClick(0);v.pause.doClick(0);
                check(!v.timer.isRunning());int i=v.model.index();v.tick();check(v.model.index()==i);
                v.pause.doClick(0);check(v.timer.isRunning());
                v.speed.setValue(350);check(v.timer.getDelay()==350);
                v.generate.doClick(0);check(!v.timer.isRunning());
                v.bars.setSize(300,200);var g=new BufferedImage(300,200,BufferedImage.TYPE_INT_RGB).createGraphics();
                try{v.bars.paint(g);}finally{g.dispose();}
            }finally{v.timer.stop();}
        });
        System.out.println("SMOKE OK: "+n+" algorithm/playback cases + Swing EDT scenario");
    }
}
