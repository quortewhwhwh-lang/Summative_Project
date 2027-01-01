import java.awt.*;
import javax.swing.*;

public class NoteBoard extends JPanel{
    private String title;

    JLabel titleLabel = new JLabel();

    String writtenDown = "Type Here!";
    JTextArea noteText = new JTextArea(writtenDown);

    public NoteBoard(String t){
        this(t, false);
    }

    public NoteBoard(String t, boolean visibility){
        title = t;

        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(noteText,BorderLayout.CENTER);

        //TITLE
        Font titleFont = new Font("Monospaced", Font.BOLD, 48);
        titleLabel.setFont(titleFont);
        titleLabel.setText(title);


        setVisible(visibility);
    }

    public void changeTitle(String t){
        title = t;
        titleLabel.setText(title);
    }

    public String getTitle(){
        return title;
    }

    @Override
    public boolean equals(Object o){
        if(o instanceof NoteBoard){
            NoteBoard n = (NoteBoard) o;
            return title.equals(n.title);
        }
        return false;
    }
}

