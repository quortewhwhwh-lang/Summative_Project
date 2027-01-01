import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Countdown extends JPanel implements ActionListener {
    //Audio
    SoundPlayer sp = new SoundPlayer();

    JLabel title = new JLabel("Countdown");
    Font titleFont = new Font("Monospaced", Font.BOLD, 60);
    CardLayout cardLayout = new CardLayout();
    JPanel timerPanel = new JPanel(cardLayout);

//Center Screen
    //CARD 1 - Timer
    long startTime;
    long stoppedTime;
    long elapsedTime;
    long remainingTime;
    long inputTime;
    Timer timer;
    Font timerFont = new Font("Monospaced", Font.BOLD, 48);
    JProgressBar timeBar = new JProgressBar();
    //CARD 2 - Input
    JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JSpinner hoursField = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
    JSpinner minutesField = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    JSpinner secondsField = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));

    //Botton Screen
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JPanel togglePanel = new JPanel(new FlowLayout());
    JButton startButton = new JButton("Start");
    JButton stopButton = new JButton("Stop");
    JButton resetButton = new JButton("Reset");
    Font buttonFont = new Font("Arial", Font.BOLD, 24);

    public Countdown(){
        setLayout(new BorderLayout());
        title.setFont(titleFont);
        add(title, BorderLayout.NORTH);
        add(timerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        timeBar.setFont(timerFont);
        timeBar.setStringPainted(true);
        timerPanel.add(timeBar, "timer");
        timerPanel.add(inputPanel, "input");
        cardLayout.show(timerPanel, "input");

        hoursField.setFont(timerFont);
        minutesField.setFont(timerFont);
        secondsField.setFont(timerFont);
        inputPanel.add(hoursField);
        inputPanel.add(makeColon());
        inputPanel.add(minutesField);
        inputPanel.add(makeColon());
        inputPanel.add(secondsField);

        startButton.addActionListener(this);
        stopButton.addActionListener(this);
        resetButton.addActionListener(this);
        startButton.setFont(buttonFont);
        stopButton.setFont(buttonFont);
        resetButton.setFont(buttonFont);
        resetButton.setBackground(Color.RED);
        resetButton.setForeground(Color.WHITE);

        stopButton.setVisible(false);
        resetButton.setVisible(false);

        togglePanel.add(startButton);
        togglePanel.add(stopButton);
        buttonPanel.add(togglePanel);
        buttonPanel.add(resetButton);

    //TIMER
        timer = new Timer(1, e -> {
            elapsedTime = (System.currentTimeMillis() - startTime) + stoppedTime;
            remainingTime = inputTime - elapsedTime;
            timeBar.setString(convertToHHMMSS(remainingTime));

            timeBar.setMaximum((int)inputTime);
            timeBar.setValue((int)remainingTime);

            if(remainingTime <= 0){
                timeBar.setString("TIME'S UP!");
                timer.stop();
                startButton.setVisible(false);
                stopButton.setVisible(false);
                //Plays alarm
                sp.play("alarm.wav");
            }

            repaint();
            revalidate();
        });
    }

    private JLabel makeColon(){
        JLabel colon = new JLabel(":", SwingConstants.CENTER);
        colon.setFont(timerFont);
        return colon;
    }

    public String convertToHHMMSS(long time){
        long totalSeconds = time / 1000;

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds / 60) % 60;
        long seconds = totalSeconds % 60;
        long ms = time % 1000;

        return String.format("%02d:%02d:%02d.%.0f", hours, minutes, seconds, Math.floor(ms / 100.0));
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(e.getSource() == startButton){
            cardLayout.show(timerPanel, "timer");
            long hours = ((Number)hoursField.getValue()).longValue();
            long minutes = ((Number) minutesField.getValue()).longValue();
            long seconds = ((Number) secondsField.getValue()).longValue();
            inputTime = (hours * 3600 + minutes * 60 + seconds) * 1000;
            //stores when the timer started running
            startTime = System.currentTimeMillis();
            timer.start();
            startButton.setVisible(false);
            stopButton.setVisible(true);
            resetButton.setVisible(true);
        }
        if(e.getSource() == stopButton){
            //stores when timer stopped since it started running
            stoppedTime = elapsedTime;
            timer.stop();
            startButton.setVisible(true);
            stopButton.setVisible(false);
            resetButton.setVisible(true);
        }
        if(e.getSource() == resetButton){
            cardLayout.show(timerPanel, "input");
            //Reset
            elapsedTime = 0;
            startTime = 0;
            stoppedTime = 0;
            timeBar.setString(convertToHHMMSS(inputTime));
            timer.stop();
            startButton.setVisible(true);
            stopButton.setVisible(false);
            resetButton.setVisible(false);

            sp.stop();
        }
    }
}
