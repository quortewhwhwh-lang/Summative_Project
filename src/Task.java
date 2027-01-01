import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;

public class Task extends JPanel{
    //Instance variables paired with constuctor parameters
    private String text;
    private boolean isDone;
    private Date dueDate;

    //Sound effects
    SoundPlayer sp = new SoundPlayer();

    //Elements of task object
    Font taskFont = new Font("Monospaced", Font.BOLD, 24);
    private final JCheckBox taskItem = new JCheckBox();
    private final JLabel dateText = new JLabel();

    public Task(String t){
        this(false, t);
    }
    public Task(String t, Date d){
        this(false, t, d);
    }
    public Task(boolean iD, String t){
        this(iD, t, null);
    }
    public Task(boolean iD, String t, Date d) {
        isDone = iD;
        text = t;
        dueDate = d;
        setLayout(new BorderLayout());
        Border border = BorderFactory.createEtchedBorder(EtchedBorder.RAISED);
        setBorder(border);

    //CHECKBOX and TITLE
        taskItem.setText(text);
        if(isDone){
            taskItem.setForeground(Color.GRAY);
        } else {
            taskItem.setForeground(Color.BLACK);
        }
        taskItem.setFont(taskFont);
        taskItem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        taskItem.setSelected(isDone);
        taskItem.addItemListener(e -> {
            if(!isDone){
                sp.play("checkmark.wav");
                taskItem.setForeground(Color.GRAY);
            } else {
                taskItem.setForeground(Color.BLACK);
            }
            isDone = taskItem.isSelected();
        });
        add(taskItem, BorderLayout.NORTH);

    //DUE DATE
        setDueDate(dueDate);
        add(dateText, BorderLayout.SOUTH);
    }

    public void setText(String t){
        text = t;
        taskItem.setText(text);
    }

    public String getText(){
        return text;
    }

    public JCheckBox getTaskItem(){
        return taskItem;
    }

    public void setDueDate(Date d){
        dueDate = d;
        if(dueDate != null){
            String currentYear = Year.now().toString();
            String dueYear = new SimpleDateFormat("yyyy").format(dueDate);

            String text;
            if(currentYear.equals(dueYear)){
                text = new SimpleDateFormat("EEE MMM dd, hh:mm a").format(dueDate);
            } else {
                text = new SimpleDateFormat(Data.DATE_FORMAT).format(dueDate);
            }
            dateText.setText("DUE " + text);
        }
    }

    @Override
    public String toString(){
        return String.format("%b\n%s\n%s", isDone, text, dueDate);
    }

    @Override
    public boolean equals(Object o){
        if(o instanceof Task){
            Task t = (Task)o;

            if(dueDate == null){
                return text.equals(t.text);
            } else {
                return text.equals(t.text) && dueDate.equals(t.dueDate);
            }
        }
        return false;
    }
}
