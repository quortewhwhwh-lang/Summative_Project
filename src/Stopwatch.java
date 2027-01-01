import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Stopwatch extends JPanel implements ActionListener {
    JLabel title = new JLabel("Stopwatch");
    Font titleFont = new Font("Monospaced", Font.BOLD, 60);

    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JPanel togglePanel = new JPanel(new FlowLayout());
    JButton startButton = new JButton("Start");
    JButton stopButton = new JButton("Stop");
    JButton resetButton = new JButton("Reset");
    Font buttonFont = new Font("Arial", Font.BOLD, 24);

    long startTime;
    long stoppedTime;
    long elapsedTime;
    Timer timer;
    JLabel timeDisplay = new JLabel("00:00:00.000", SwingConstants.CENTER);
    Font timerFont = new Font("Monospaced", Font.BOLD, 48);

    public Stopwatch(){
        setLayout(new BorderLayout());
        timeDisplay.setFont(timerFont);
        title.setFont(titleFont);
        add(title, BorderLayout.NORTH);
        add(timeDisplay, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        startButton.addActionListener(this);
        stopButton.addActionListener(this);
        resetButton.addActionListener(this);
        startButton.setFont(buttonFont);
        stopButton.setFont(buttonFont);
        resetButton.setFont(buttonFont);
        resetButton.setBackground(Color.RED);
        resetButton.setForeground(Color.WHITE);

        stopButton.setVisible(false);

        togglePanel.add(startButton);
        togglePanel.add(stopButton);
        buttonPanel.add(togglePanel);
        buttonPanel.add(resetButton);

        timer = new Timer(1, e -> {
            elapsedTime = (System.currentTimeMillis() - startTime) + stoppedTime;
            timeDisplay.setText(convertToHHMMSS(elapsedTime));

            repaint();
            revalidate();
        });
    }

    public String convertToHHMMSS(long time){
        long totalSeconds = time / 1000;

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds / 60) % 60;
        long seconds = totalSeconds % 60;
        long ms = time % 1000;

        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, ms);
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(e.getSource() == startButton){
            //stores when the timer started running
            startTime = System.currentTimeMillis();
            timer.start();
            startButton.setVisible(false);
            stopButton.setVisible(true);
        }
        if(e.getSource() == stopButton){
            //stores when timer stopped since it started running
            stoppedTime = elapsedTime;
            timer.stop();
            startButton.setVisible(true);
            stopButton.setVisible(false);
        }
        if(e.getSource() == resetButton){
            elapsedTime = 0;
            startTime = 0;
            stoppedTime = 0;
            timeDisplay.setText(convertToHHMMSS(elapsedTime));
            timer.stop();
            startButton.setVisible(true);
            stopButton.setVisible(false);
        }
    }
}
