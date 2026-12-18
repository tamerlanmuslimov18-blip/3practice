package ru.sortviz.app;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
public final class Bars extends JPanel {
    private int[] values={};
    public Bars() { setPreferredSize(new Dimension(690,350)); setBackground(Color.WHITE); }
    public void setValues(int[] values) { this.values=values.clone(); repaint(); }
    public int[] values() { return values.clone(); }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if(values.length==0) return;
        double max=Arrays.stream(values).mapToDouble(v->Math.abs((double)v)).max().orElse(1);
        max=Math.max(1,max);
        int zero=getHeight()/2;
        g.setColor(Color.GRAY); g.drawLine(0,zero,getWidth(),zero);
        g.setColor(new Color(41,104,161));
        for(int i=0;i<values.length;i++) {
            int h=(int)(Math.abs((double)values[i])/max*Math.max(0,zero-12));
            int x=i*getWidth()/values.length, right=(i+1)*getWidth()/values.length;
            g.fillRect(x+1,values[i]>=0?zero-h:zero,Math.max(1,right-x-2),Math.max(1,h));
        }
    }
}
