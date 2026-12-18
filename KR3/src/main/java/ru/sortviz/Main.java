package ru.sortviz;
import java.io.PrintStream;
import java.util.*;
import javax.swing.SwingUtilities;
import ru.sortviz.algorithm.Algorithms;
import ru.sortviz.app.*;
public final class Main {
    private Main() {}
    public static void main(String[] args) {
        if(args.length==0 || (args.length==1 && args[0].equals("--gui"))) {
            if(java.awt.GraphicsEnvironment.isHeadless()) { System.err.println("GUI requires DISPLAY. Use --demo."); System.exit(2); }
            SwingUtilities.invokeLater(Visualizer::showWindow); return;
        }
        int code=run(args,System.out);
        if(code!=0) System.exit(code);
    }
    public static int run(String[] args, PrintStream out) {
        try {
            if(args.length==1 && args[0].equals("--self-test")) {
                int[][] sets={{},{5},{1,2,3},{3,2,1},{4,1,4,0},{-3,0,-1}};
                int checks=0;
                for(Algorithms a:Algorithms.values()) for(int[] source:sets) {
                    int[] actual=source.clone(), expected=source.clone(); Arrays.sort(expected);
                    a.strategy().sort(actual,frame->{});
                    if(!Arrays.equals(actual,expected)) { out.println("FAIL "+a); return 1; }
                    checks++;
                }
                out.println("SELF-TEST OK: "+checks+" checks"); return 0;
            }
            if(args.length==1 && args[0].equals("--help")) {
                out.println("--gui | --self-test | --demo [BUBBLE|QUICK|MERGE] [integers...]"); return 0;
            }
            if(args.length>=1 && args[0].equals("--demo")) {
                Algorithms a=args.length>=2?Algorithms.valueOf(args[1].toUpperCase(Locale.ROOT)):Algorithms.BUBBLE;
                int[] values=args.length>2?Arrays.stream(args,2,args.length).mapToInt(Integer::parseInt).toArray():new int[]{4,1,3,2};
                Playback p=new Playback(); p.load(values); p.start(a);
                out.println(a+" input: "+Arrays.toString(p.frame()));
                while(p.advance()) out.println("frame "+p.index()+": "+Arrays.toString(p.frame()));
                out.println("result: "+Arrays.toString(p.frame())); return 0;
            }
        } catch(IllegalArgumentException ex) { out.println("Invalid argument: "+ex.getMessage()); return 2; }
        out.println("Use --help"); return 2;
    }
}
