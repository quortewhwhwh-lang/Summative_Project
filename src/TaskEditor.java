import javax.swing.*;
//import javax.swing.event.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

public class TaskEditor extends JPanel{
    GridBagConstraints gbc = new GridBagConstraints();
    Font inputFont = new Font("Arial", Font.PLAIN, 24);
    Font buttonFont = new Font("Arial", Font.BOLD, 16);

    ActionListener textField_AL;
    ActionListener checkBox_AL;
    ActionListener cancelButton_AL;
    ActionListener confirmButton_AL;

    public TaskEditor(String title, String buttonName){
        this(title, null, buttonName);
    }

    public TaskEditor(String title, String ghostText, String buttonName){
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder(title));
        //Task Input;
        JTextField taskInput = new JTextField(20);
        taskInput.setFont(inputFont);
        taskInput.addActionListener(textField_AL);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(taskInput, gbc);
        //Due Date Selector
        JCheckBox dateCheckBox = new JCheckBox("Include Due Date: ");
        dateCheckBox.setFont(inputFont);
        dateCheckBox.addActionListener(checkBox_AL);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(dateCheckBox, gbc);
        JSpinner dateInput = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateInput, Data.DATE_FORMAT);
        dateInput.setEditor(dateEditor);
        dateInput.setFont(inputFont);
        gbc.gridx = 1; gbc.gridy = 1;
        add(dateInput, gbc);
        //Buttons
        JButton confirmButton = new JButton(buttonName);
        JButton cancelButton = new JButton("Cancel");
        confirmButton.setFont(buttonFont);
        cancelButton.setFont(buttonFont);
        confirmButton.addActionListener(confirmButton_AL);
        cancelButton.addActionListener(cancelButton_AL);
        gbc.gridx = 0; gbc.gridy = 2;
        add(cancelButton, gbc);
        gbc.gridx = 1; gbc.gridy = 2;
        add(confirmButton, gbc);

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
    }

    public void setTextField_AL(ActionListener al){
        textField_AL = al;
    }

    public void setCheckBox_AL(ActionListener al){
        checkBox_AL = al;
    }

    public void setCancelButton_AL(ActionListener al){
        cancelButton_AL = al;
    }

    public void setConfirmButton_AL(ActionListener al){
        confirmButton_AL = al;
    }
}
