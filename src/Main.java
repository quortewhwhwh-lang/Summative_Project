import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;

public class Main extends JFrame implements ActionListener {
    public static void main(String[] args){
        new Main();
    }
    GridBagConstraints gbc = new GridBagConstraints();
//Popup Menu
    JPopupMenu popup = new JPopupMenu();
    JMenuItem editItem = new JMenuItem("Edit");
    JMenuItem deleteItem = new JMenuItem("Delete");
    private Component lastTarget;

//contentPanel
    CardLayout cardLayout = new CardLayout();
    JPanel contentPanel = new JPanel(cardLayout);

//sidePanel
    //Users can type here to find the task by title
    JTextField find = new JTextField();
    JButton factoryReset = new JButton("FACTORY RESET");

    JPanel toolbar = new JPanel(new GridBagLayout());
    JPanel taskBoardPanel = new JPanel(new GridBagLayout());
    JPanel taskBoardButtons = new JPanel(new GridLayout(0, 1));
    JButton addTask = new JButton("+ ADD");

    JPanel noteBoardPanel = new JPanel(new GridBagLayout());
    JButton addNote = new JButton("+ ADD");
    JPanel noteBoardButtons = new JPanel(new GridLayout(0, 1));

    JPanel timerPanel = new JPanel(new GridBagLayout());
    JButton stopwatchButton = new JButton("Stopwatch");
    JButton countdownButton = new JButton("Countdown");

//Toggleable tabs/boards
    TaskBoard[] taskBoards = Data.taskBoards;
    NoteBoard[] noteBoards = Data.noteBoards;
    Stopwatch stopwatch = new Stopwatch();
    Countdown countdown = new Countdown();

    public Main(){
        setLayout(new BorderLayout());
    //Panel where the content of each board appears
        add(contentPanel, BorderLayout.CENTER);
        setUpContent();

    //Pop up
        popup.add(editItem);
        popup.addSeparator();
        popup.add(deleteItem);
        //Gets the last JButton where the popup come from
        popup.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
                lastTarget = popup.getInvoker();
            }
            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e){}
            @Override
            public void popupMenuCanceled(PopupMenuEvent e){}
        });

        editItem.addActionListener(e -> {
            if(lastTarget instanceof JButton button){
                String title = JOptionPane.showInputDialog(null, "New title:");
                if(isTitleValid(title)){
                    for(TaskBoard board: taskBoards){
                        if(board != null){
                            if(button.getText().equals(board.getTitle())){
                                //Change both task board's and button's title
                                button.setText(title);
                                board.changeTitle(title);
                                setUpContent();
                                cardLayout.show(contentPanel, title);
                                break;
                            }
                        }
                    }
                }
            }
        });
        deleteItem.addActionListener(e -> {
            if(lastTarget instanceof JButton button) {
                String buttonText = button.getText();

                if(JOptionPane.showConfirmDialog(null, String.format("Delete '%s' board?", buttonText)) != JOptionPane.YES_OPTION){
                    return;
                }

                for(int i = 0; i < taskBoards.length; i++){
                    TaskBoard board = taskBoards[i];
                    if(board != null){
                        if(buttonText.equals(board.getTitle())){
                            contentPanel.remove(board);
                            taskBoards[i] = null;
                            break;
                        }
                    }
                }
                taskBoardButtons.remove(button);
            }
            repaint();
            revalidate();
        });

    //Toolbar
        JScrollPane scroll = new JScrollPane(toolbar);
        add(scroll, BorderLayout.LINE_START);
        //Each element is added one after another
        gbc.gridx = 0;
        gbc.gridy = -1;
        //Tasks
        taskBoardPanel.setBorder(BorderFactory.createTitledBorder("Tasks"));
        addTask.setContentAreaFilled(false);
        addTask.setBorderPainted(false);
        addTask.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addTask.addActionListener(this);
        taskBoardPanel.add(taskBoardButtons, gbc);
        taskBoardPanel.add(addTask, gbc);
        toolbar.add(taskBoardPanel, gbc);
        //Notes
        noteBoardPanel.setBorder(BorderFactory.createTitledBorder("Notes"));
        noteBoardPanel.add(noteBoardButtons, gbc);
        noteBoardPanel.add(addNote, gbc);
        addNote.setContentAreaFilled(false);
        addNote.setBorderPainted(false);
        addNote.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addNote.addActionListener(this);
        toolbar.add(noteBoardPanel, gbc);
        //Timers
        timerPanel.setBorder(BorderFactory.createTitledBorder("Timers"));
        stopwatchButton.addActionListener(this);
        countdownButton.addActionListener(this);
        timerPanel.add(stopwatchButton, gbc);
        timerPanel.add(countdownButton, gbc);
        toolbar.add(timerPanel, gbc);
        //Settings
        factoryReset.addActionListener(this);
        toolbar.add(factoryReset, gbc);

        setBounds(0, 0, 1080, 720);
        setVisible(true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int choice = JOptionPane.showConfirmDialog(
                        Main.this,
                        "Save changes before exiting?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_CANCEL_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if(choice == JOptionPane.YES_OPTION){
                    Data.saveState();
                    dispose();
                    System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION){
                    dispose();
                    System.exit(0);
                }
            }
        });
    }

    public void setUpContent(){
        contentPanel.removeAll();
        taskBoardButtons.removeAll();
        noteBoardButtons.removeAll();
        //Tasks
        for(TaskBoard board: taskBoards) {
            if (board != null) {
                contentPanel.add(board, board.getTitle());

                JButton button = new JButton(board.getTitle());
                button.setComponentPopupMenu(popup);
                button.addActionListener(this);
                taskBoardButtons.add(button);
            }
        }
        //Notes
        for(NoteBoard noteBoard: noteBoards){
            if(noteBoard != null){
                contentPanel.add(noteBoard, noteBoard.getTitle());

                JButton button = new JButton(noteBoard.getTitle());
                button.addActionListener(this);
                noteBoardButtons.add(button);
            }
        }
        //Timers
        contentPanel.add(stopwatch, "stopwatch");
        contentPanel.add(countdown, "countdown");

        repaint();
        revalidate();
    }

    public boolean isTitleValid(String title){
        if (title == null) {
            return false;
        }
        if (title.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Title can't be blank!");
            return false;
        }
        for(TaskBoard board: taskBoards){
            if(board != null){
                if(title.equals(board.getTitle())){
                    JOptionPane.showMessageDialog(null, "Title already exist. Choose a different one");
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isDuplicate(JPanel[] boards, JPanel board){
        for(JPanel b: boards){
            if(board.equals(b)){
                return true;
            }
        }
        return false;
    }

    public boolean isLimitReached(JPanel panel){
        if (panel.getComponentCount() >= Data.BOARD_LIMIT) {
            JOptionPane.showMessageDialog(this, String.format(
                    "LIMIT REACHED (Max: %d)\nReduce the amount of boards you have!", Data.BOARD_LIMIT));
            return true;
        }
        return false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addTask) {
            if(isLimitReached(taskBoardButtons)){
                return;
            }
            String title = JOptionPane.showInputDialog(this, "Title: ");
            if(!isTitleValid(title)){
                return;
            }

            TaskBoard taskBoard = new TaskBoard(title);
            JButton button = new JButton(taskBoard.getTitle());
            button.addActionListener(this);
            taskBoardButtons.add(button);
            for (int i = 0; i < taskBoards.length; i++) {
                if (taskBoards[i] == null) {
                    taskBoards[i] = taskBoard;
                    contentPanel.add(taskBoard, title);
                    cardLayout.show(contentPanel, title);
                    break;
                }
            }
        }
        else if (e.getSource() == addNote) {
            String title = JOptionPane.showInputDialog(this, "Title: ");
            if(isLimitReached(noteBoardButtons)){
                return;
            }

            NoteBoard noteBoard = new NoteBoard(title);
            if (isDuplicate(noteBoards, noteBoard)) {
                JOptionPane.showMessageDialog(this, "Title already exist. Choose a different one");
                return;
            }

            JButton button = new JButton(noteBoard.getTitle());
            button.addActionListener(this);
            noteBoardButtons.add(button);
            for (int i = 0; i < noteBoards.length; i++) {
                if (noteBoards[i] == null) {
                    noteBoards[i] = noteBoard;
                    contentPanel.add(noteBoard, title);
                    cardLayout.show(contentPanel, title);
                    break;
                }
            }
        }
        else if (e.getSource() == stopwatchButton) {
            cardLayout.show(contentPanel, "stopwatch");
        }
        else if (e.getSource() == countdownButton){
            cardLayout.show(contentPanel, "countdown");
        }
        else if (e.getSource() == factoryReset){
            int confirm = JOptionPane.showConfirmDialog(
                    Main.this,
                    "Are you sure? This action will permanently erase all saved data",
                    "Confirm Reset",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if(confirm == JOptionPane.YES_OPTION){
                Data.resetState();
                setUpContent();
            }
        }
        else if (e.getSource() instanceof JButton) {
            //Shows the board the user wants to see
            String buttonText = ((JButton) e.getSource()).getText();
            cardLayout.show(contentPanel, buttonText);
        }
    }
}