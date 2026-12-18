package ru.sortviz.app;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.stream.Stream;
import javax.swing.SwingUtilities;
import static org.junit.jupiter.api.Assertions.*;
class BarsTest {
    static Stream<int[]> arrays(){return Stream.of(new int[]{},new int[]{0},new int[]{1,2,3},new int[]{4,1,4},new int[]{-1,0,2},new int[]{Integer.MIN_VALUE,Integer.MAX_VALUE});}
    @ParameterizedTest @MethodSource("arrays")
    void setValuesAndGetAreDefensive(int[] a)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Bars bars=new Bars(); int[] input=a.clone();bars.setValues(input);Arrays.fill(input,99);
            assertArrayEquals(a,bars.values());int[] returned=bars.values();Arrays.fill(returned,88);assertArrayEquals(a,bars.values());
        });
    }
    @ParameterizedTest @MethodSource("arrays")
    void paintOffscreen(int[] a)throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Bars bars=new Bars();bars.setSize(300,200);bars.setValues(a);
            BufferedImage img=new BufferedImage(300,200,BufferedImage.TYPE_INT_RGB);
            var g=img.createGraphics();try{bars.paint(g);}finally{g.dispose();}
            int blue=new java.awt.Color(41,104,161).getRGB();boolean found=false;
            for(int y=0;y<200 && !found;y++)for(int x=0;x<300;x++)if(img.getRGB(x,y)==blue){found=true;break;}
            assertEquals(a.length>0,found);
        });
    }
}
