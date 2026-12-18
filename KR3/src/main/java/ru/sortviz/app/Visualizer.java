package ru.sortviz.app;
import javax.swing.*;
import java.awt.*;
import java.util.Random;
import ru.sortviz.algorithm.Algorithms;
public final class Visualizer extends JPanel {
    final Playback model=new Playback();
    final Bars bars=new Bars();
    final JComboBox<Algorithms> choice=new JComboBox<>(Algorithms.values());
    final JButton generate=new JButton("Новый массив"), start=new JButton("Старт"), pause=new JButton("Пауза");
    final JSlider speed=new JSlider(1,1000,100);
    final JLabel status=new JLabel();
    final Timer timer=new Timer(100,e->tick());
    public Visualizer() {
        super(new BorderLayout());
        JPanel controls=new JPanel();
        controls.add(generate); controls.add(choice); controls.add(start); controls.add(pause);
        controls.add(new JLabel("Задержка, мс")); controls.add(speed);
        add(controls,BorderLayout.NORTH); add(bars,BorderLayout.CENTER); add(status,BorderLayout.SOUTH);
        generate.addActionListener(e->newArray());
        start.addActionListener(e->{ model.start((Algorithms)choice.getSelectedItem()); sync(); });
        pause.addActionListener(e->{ model.togglePause(); sync(); });
        speed.addChangeListener(e->{ model.setDelay(speed.getValue()); timer.setDelay(model.delay()); });
        newArray();
    }
    private void newArray() { model.load(new Random().ints(32,1,100).toArray()); sync(); }
    void tick() { model.advance(); sync(); }
    private void sync() {
        bars.setValues(model.frame());
        status.setText("Кадр "+(model.index()+1)+"/"+model.count()+" — "+model.state());
        pause.setText(model.state()==Playback.State.PAUSED?"Продолжить":"Пауза");
        if(model.state()==Playback.State.RUNNING) { if(!timer.isRunning()) timer.start(); }
        else timer.stop();
    }
    public static void showWindow() {
        JFrame f=new JFrame("Визуализатор алгоритмов сортировки");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); f.setContentPane(new Visualizer());
        f.pack(); f.setLocationRelativeTo(null); f.setVisible(true);
    }
}
