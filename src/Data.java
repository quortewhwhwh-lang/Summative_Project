import java.io.*;
import java.text.*;
import java.util.Arrays;
import java.util.Date;

public class Data {
    public static final int BOARD_LIMIT = 10;
    public static final int TASK_LIMIT = 100;
    public static final String DATE_FORMAT = "EEE MMM dd yyyy, hh:mm a";
    public static final String DEFAULT_STATE = """
            false
            Homework
            null
            false
            Soccer Practice
            null
            #Important
            false
            Task 1
            null
            false
            Task 2
            null
            #Planned
            """;

    public static TaskBoard[] taskBoards = new TaskBoard[BOARD_LIMIT];
    public static NoteBoard[] noteBoards = new NoteBoard[BOARD_LIMIT];

    static {
        noteBoards[0] = new NoteBoard("New Notes");
        loadState();
    }

    public static void resetState(){
        //Flush out any data made by user
        Arrays.fill(taskBoards, null);
        Arrays.fill(noteBoards, null);
        //Set the data to default configuration
        try{
            FileWriter fw = new FileWriter("task_data.txt");
            PrintWriter pw = new PrintWriter(fw, true);
            pw.println(DEFAULT_STATE);
        } catch(IOException e){
            System.out.println("Error: " + e);
        }
        loadState();
    }

    public static void loadState(){
        try{
            FileReader fr = new FileReader("task_data.txt");
            BufferedReader br = new BufferedReader(fr);
            String line = br.readLine();
            Task[] tasks = new Task[TASK_LIMIT];
            int taskCounter = 0;
            int boardCounter = 0;
            while(line != null && !line.isEmpty()){
                if(line.charAt(0) == '#'){
                    String boardTitle = line.substring(1);
                    taskBoards[boardCounter] = new TaskBoard(boardTitle, tasks);
                    boardCounter++;

                    taskCounter = 0;
                    tasks = new Task[TASK_LIMIT];

                } else {
                    boolean isDone = Boolean.parseBoolean(line);
                    line = br.readLine();
                    String taskText = line;
                    line = br.readLine();
                    try {
                        if(line.equals("null")){
                            tasks[taskCounter] = new Task(isDone, taskText);
                        } else {
                            Date dueDate = new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").parse(line);
                            tasks[taskCounter] = new Task(isDone, taskText, dueDate);
                        }
                    } catch (ParseException e) {
                        System.out.println("Error: " + e);
                    }

                    taskCounter++;
                }
                line = br.readLine();
            }
        } catch(IOException e){
            System.out.println("Error: " + e);
        }
    }

    public static void saveState(){
        try{
            FileWriter fw = new FileWriter("task_data.txt");
            PrintWriter pw = new PrintWriter(fw, true);
            for(TaskBoard taskBoard: taskBoards){
                if(taskBoard != null){
                    pw.println(taskBoard);
                }
            }
        } catch(IOException e){
            System.out.println("Error: " + e);
        }
    }
}
