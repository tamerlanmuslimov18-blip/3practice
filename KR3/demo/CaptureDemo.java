package ru.sortviz.app;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.*;
import ru.sortviz.algorithm.Algorithms;
public final class CaptureDemo {
 static final int[] INPUT={64,15,40,88,27,73,4,52,37,96,11,83,56,20,69,32,93,7,48,61,24,76,43,9,80,30,58,98,17,66,34,90};
 static final int[] SORTED=INPUT.clone();
 static int n=0;
 static void capture(Visualizer v,String label,int repeat) throws Exception {
   BufferedImage im=new BufferedImage(780,465,BufferedImage.TYPE_INT_RGB);
   Graphics2D g=im.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,780,465);
   g.setColor(new Color(33,50,68));g.setFont(new Font("SansSerif",Font.BOLD,20));g.drawString("Визуализатор алгоритмов сортировки",12,29);
   g.setFont(new Font("SansSerif",Font.PLAIN,14));g.drawString(label,12,52);
   g.translate(0,70);v.printAll(g);g.dispose();
   for(int i=0;i<repeat;i++) ImageIO.write(im,"png",new File(String.format("live-demo/frames/%04d.png",n++)));
 }
 static void layout(Container c){c.doLayout();for(Component x:c.getComponents()) if(x instanceof Container a)layout(a);}
 public static void main(String[] args) throws Exception {
  Arrays.sort(SORTED);
  SwingUtilities.invokeAndWait(()->{
   try {
    Visualizer v=new Visualizer();v.setSize(780,395);layout(v);
    for(Algorithms algo:Algorithms.values()){
     v.choice.setSelectedItem(algo);v.model.load(INPUT);v.bars.setValues(v.model.frame());v.status.setText("Кадр 1/1 — READY");
     capture(v,algo+" — исходный массив",8);
     v.speed.setValue(30); v.start.doClick(0);v.timer.stop();
     capture(v,algo+" — сортировка запущена",3);
     int total=v.model.count(), stride=Math.max(1,(total-1)/30);
     boolean paused=false;
     while(v.model.state()==Playback.State.RUNNING){
       v.tick();v.timer.stop();
       if(!paused && algo==Algorithms.BUBBLE && v.model.index()>=total/3 && v.model.state()==Playback.State.RUNNING){
        v.pause.doClick(0);v.timer.stop();capture(v,algo+" — пауза",10);
        v.pause.doClick(0);v.timer.stop();capture(v,algo+" — продолжение",4);paused=true;
       }
       if(v.model.index()%stride==0 || v.model.state()==Playback.State.FINISHED)capture(v,algo+" — сортировка",1);
     }
     if(!Arrays.equals(SORTED,v.model.frame()))throw new AssertionError(algo+" incorrect");
     capture(v,algo+" — массив отсортирован",13);
     System.out.println(algo+" OK: "+Arrays.toString(v.model.frame())+"; frames="+total);
    }
    v.timer.stop();System.out.println("All three algorithms: OK. UI frames: "+n);
   }catch(Exception e){throw new RuntimeException(e);}
  });
  System.exit(0);
 }
}
