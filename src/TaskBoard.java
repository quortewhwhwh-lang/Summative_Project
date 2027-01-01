import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

public class TaskBoard extends JPanel implements ActionListener{
    //Instance variables;
    private String title;
    private Task[] tasks;

    //Popup Menu
    JPopupMenu popup = new JPopupMenu();
    JMenuItem editItem = new JMenuItem("Edit");
    JMenuItem deleteItem = new JMenuItem("Delete");
    private Component lastTarget;

    GridBagConstraints gbc = new GridBagConstraints();
    //Title
    JPanel titlePanel = new JPanel(new GridBagLayout());
    JLabel titleLabel = new JLabel();

    //Tasks appear here
    JPanel listPanel = new JPanel(new GridLayout(0, 1));
    JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));

//Bottom screen
    CardLayout cardLayout = new CardLayout();
    JPanel controlsPanel = new JPanel(cardLayout);
    //When clicked shows addPanel
    JPanel smallButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton smallAddButton = new JButton("+");
    JButton smallClearButton = new JButton("Clear");
    JPanel addPanel = createControlPanel("Add Task", "Type here to add a task!", "Add");

    public TaskBoard(String t){
         this(t, new Task[Data.TASK_LIMIT]);
    }
    public TaskBoard(String t, Task[] ta){
        title = t;
        tasks = ta;
        if(tasks != null){
            updateTasks();
        }

        setLayout(new BorderLayout());
        add(titlePanel, BorderLayout.NORTH);

        wrapper.add(listPanel);
        JScrollPane scrollPane = new JScrollPane(wrapper);
        add(scrollPane, BorderLayout.CENTER);

        smallButtonsPanel.add(smallAddButton);
        smallButtonsPanel.add(smallClearButton);
        smallAddButton.addActionListener(e -> cardLayout.show(controlsPanel, "add"));
        smallClearButton.addActionListener(e -> {
                //Clear all tasks
                if(JOptionPane.showConfirmDialog(null, "Clear all task? This can not be undone.") == 0){
                    Arrays.fill(tasks, null);
                    updateTasks();
                }
        });

        controlsPanel.add(smallButtonsPanel, "button");
        controlsPanel.add(addPanel, "add");
//        controlsPanel.add(editPanel, "edit");
        add(controlsPanel, BorderLayout.SOUTH);
        cardLayout.show(controlsPanel, "button");

    //Popup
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
            Task task = new Task("");
            //Right-clicking on a checkbox or task panel will lead to the same result.
            if(lastTarget instanceof JCheckBox checkBox){
                task = (Task)checkBox.getParent();
            }
            if(lastTarget instanceof Task task1){
                task = task1;
            }

            JPanel editPanel = createControlPanel("Edit Task", "Type here to edit task title!", "Confirm");
            controlsPanel.add(editPanel, "edit");
            cardLayout.show(controlsPanel, "edit");
            //Edit task parts
            JTextField e_taskInput = (JTextField) getComponentFrom(editPanel, "textField");
            JSpinner e_dateInput = (JSpinner) getComponentFrom(editPanel, "spinner");
            JCheckBox e_dateCheckBox = (JCheckBox) getComponentFrom(editPanel, "checkBox");
            JButton confirmButton = (JButton) getComponentFrom(editPanel, "confirmButton");
            JButton cancelButton = (JButton) getComponentFrom(editPanel, "cancelButton");

            Task finalTask = task;
            confirmButton.addActionListener(e1 -> {
                System.out.println(((JButton)e1.getSource()).getText());

                String text = e_taskInput.getText();
                if(text.trim().isEmpty()){
                    JOptionPane.showMessageDialog(null, "Name can't be empty!");
                    return;
                }
                for(Task task2: tasks) {
                    if(task2 != null){
                        if(text.equals(task2.getText())){
                            JOptionPane.showMessageDialog(null, "Name already exist! Choose a different one.");
                            return;
                        }
                    }
                }
                finalTask.setText(text);
                if(e_dateCheckBox.isSelected()){
                    finalTask.setDueDate((Date)e_dateInput.getValue());
                }

                //Remove the edit panel automatically
                cardLayout.show(controlsPanel, "button");
                controlsPanel.remove(editPanel);
            });

            cancelButton.addActionListener(e1 -> {
                //Remove the edit panel automatically
                cardLayout.show(controlsPanel, "button");
                controlsPanel.remove(editPanel);
            });


        });
        deleteItem.addActionListener(e -> {
            Task task = new Task("");
            if(lastTarget instanceof JCheckBox checkBox){
                task = (Task)checkBox.getParent();
            }
            if(lastTarget instanceof Task task1){
                task = task1;
            }

            for(int i = 0; i < tasks.length; i++){
                if(tasks[i] != null && tasks[i].equals(task)){
                    //remove task from array
                    tasks[i] = null;
                    //remove task from UI
                    listPanel.remove(task);
                    repaint();
                    revalidate();
                }
            }
        });
        popup.add(editItem);
        popup.addSeparator();
        popup.add(deleteItem);

    //TITLE
        gbc.anchor = GridBagConstraints.CENTER;
        Font titleFont = new Font("Monospaced", Font.BOLD, 48);
        titleLabel.setFont(titleFont);
        titleLabel.setText(title);
        titleLabel.setComponentPopupMenu(popup);
        titlePanel.add(titleLabel, gbc);
    }

    public JPanel createControlPanel(String title, String ghostText, String buttonText){
        GridBagConstraints gbc = new GridBagConstraints();
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        //Task Input
        Font inputFont = new Font("Arial", Font.PLAIN, 24);
        JTextField taskInput = new JTextField(20);
        taskInput.addActionListener(this);
        taskInput.setFont(inputFont);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(taskInput, gbc);
        //Due Date Selector
        JCheckBox dateCheckBox = new JCheckBox("Include Due Date: ");
        JSpinner dateInput = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateInput, Data.DATE_FORMAT);
        dateInput.setEditor(dateEditor);
        dateCheckBox.setFont(inputFont);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(dateCheckBox, gbc);
        dateInput.setFont(inputFont);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(dateInput, gbc);
        //Buttons
        JButton confirmButton = new JButton(buttonText);
        JButton cancelButton = new JButton("Cancel");
        Font buttonFont = new Font("Arial", Font.BOLD, 16);
        confirmButton.setFont(buttonFont);
        cancelButton.setFont(buttonFont);
        confirmButton.addActionListener(this);
        cancelButton.addActionListener(e -> cardLayout.show(controlsPanel, "button"));
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(cancelButton, gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(confirmButton, gbc);

        //Visual aid for checkbox selection
        dateCheckBox.addItemListener(e -> {
            if(dateCheckBox.isSelected()){
                dateCheckBox.setForeground(Color.BLACK);
                dateInput.setEnabled(true);

            } else {
                dateCheckBox.setForeground(Color.GRAY);
                dateInput.setEnabled(false);
            }
        });
        dateCheckBox.setForeground(Color.GRAY);
        dateInput.setEnabled(false);

        //Ghost text inside task text field
        if(ghostText != null) {
            taskInput.setText(ghostText);
            taskInput.setFont(new Font("Arial", Font.ITALIC, 24));
            taskInput.setForeground(Color.GRAY);
            taskInput.addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    // Add a random message here like "Go shopping" "Movie night" "Soccer practice" "Chores" "Science homework"
                    if (taskInput.getText().equals(ghostText)) {
                        taskInput.setText("");
                        taskInput.setFont(inputFont);
                        taskInput.setForeground(Color.BLACK); // Switch back to normal typing color
                    }
                }
                @Override
                public void focusLost(FocusEvent e) {
                    if (taskInput.getText().isEmpty()) {
                        taskInput.setText(ghostText);
                        taskInput.setFont(new Font("Arial", Font.ITALIC, 24));
                        taskInput.setForeground(Color.GRAY);
                    }
                }
            });
        }

        return panel;
    }

    public Component getComponentFrom(JPanel panel, String type){
        for(Component component: panel.getComponents()){
            switch(type){
                case "textField" -> { if(component instanceof JTextField){ return component; } }
                case "spinner" -> { if(component instanceof JSpinner){ return component; } }
                case "checkBox" -> { if(component instanceof JCheckBox){ return component; } }
                case "confirmButton" -> { if(component instanceof JButton && !((JButton) component).getText().equals("Cancel")){ return component; } }
                case "cancelButton" -> { if(component instanceof JButton && ((JButton) component).getText().equals("Cancel")){ return component; } }
            }
        }
        return null;
    }

    @Override
    public void actionPerformed(ActionEvent e){
        //Add task part
        JTextField a_taskInput = (JTextField) getComponentFrom(addPanel, "textField");
        JSpinner a_dateInput = (JSpinner) getComponentFrom(addPanel, "spinner");
        JCheckBox a_dateCheckBox = (JCheckBox) getComponentFrom(addPanel, "checkBox");
        JButton addButton = (JButton) getComponentFrom(addPanel, "button");
    //ADD TASK
        //Add task when "add" button clicked
        if(e.getSource() == addButton || e.getSource() == a_taskInput){
            if(a_taskInput.getText().trim().isEmpty() || a_taskInput.getForeground() == Color.gray){
                JOptionPane.showMessageDialog(null, "Type something to add a task!");
                return;
            }
            //Adds a due date on users request
            Task newTask;
            if(a_dateCheckBox.isSelected()){
                System.out.println("Date added");
                Date date = (Date)a_dateInput.getValue();
                newTask = new Task(a_taskInput.getText(), date);
            } else {
                System.out.println("No Date added");
                newTask = new Task(a_taskInput.getText());
            }
            //Checks if another task be the same name exists
            for(Task task: tasks){
                if(newTask.equals(task)){
                    JOptionPane.showMessageDialog(null, "A task by the same name already exists!\nChoose a different name or date.");
                    return;
                }
            }
            //Adds the new task
            addTask(newTask);
            a_taskInput.setText("");
        }
    }

    public void addTask(Task task){
        for(int i = 0; i < tasks.length; i++){
            if(tasks[i] == null){
                tasks[i] = task;
                break;
            }
        }
        updateTasks();
    }

    public void updateTasks(){
        listPanel.removeAll();
        for(Task task: tasks){
            if(task != null){
                listPanel.add(task);
                task.getTaskItem().setComponentPopupMenu(popup);
                task.setComponentPopupMenu(popup);
            }
        }

        repaint();
        revalidate();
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
        if(o instanceof TaskBoard){
            TaskBoard t = (TaskBoard) o;
            return title.equals(t.title);
        }
        return false;
    }

    @Override
    public String toString(){
        String taskListStr = "";

        for(Task task: tasks){
            if(task != null){
                taskListStr += task.toString() + "\n";
            }
        }
        return taskListStr + "#" + title;
    }
}

