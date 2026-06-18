import java.util.ArrayList;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.File;
import java.util.*;
import java.io.InputStreamReader;
import java.io.Reader;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String path = System.getenv("PATH");
        String[] pathDirs = path.split(":");

        while (true) {
            System.out.print("$ ");
            String cmd = sc.nextLine();
            String []parts=cmd.split(" ");
            String commandName=parts[0];
            if (cmd.equals("exit")) {
                break;
            } else if (cmd.startsWith("echo")) {
                System.out.println(cmd.substring(5));
            } else if (cmd.startsWith("type")) {
                String typeArg = cmd.substring(5);
                System.out.println(type(typeArg));
            } else {
                boolean found=false;
                String executablePath=null;
                for(int i=0;i<pathDirs.length;i++){
                    File file=new File(pathDirs[i],parts[0]);
                    if(file.exists() && file.canExecute()){
                         executablePath= file.getAbsolutePath();
                        found=true;
                        break;
                    }
                }

                if(found){
                    List<String> commandArgs= new ArrayList<>();

                    commandArgs.add(executablePath);
                    for(String part:parts){
                        commandArgs.add(part);
                    }

                    ProcessBuilder pb= new ProcessBuilder(commandArgs);
                    Process process=pb.start();
                    
                    BufferedReader br= new BufferedReader(new InputStreamReader(process.getInputStream()));
                    String output;
                    while((output = br.readLine()) !=null){
                        System.out.println(output);
                    }
                    process.waitFor();
                }
                
                
                else{

                    System.out.println( commandName + ": command not found");
                }
            }
        }

        sc.close();
    }

    public static String type(String cmd) {
        String[] commands = { "exit", "echo", "type" };
        String path = System.getenv("PATH");
        String[] pathDirs = path.split(":");

        // boolean isBuiltIn=false;
        for (int i = 0; i < commands.length; i++) {
            if (commands[i].equals(cmd)) {
                return cmd + " is a shell builtin";
            }
        }
        for (int i = 0; i < pathDirs.length; i++) {
            File file = new File(pathDirs[i], cmd);
            if (file.exists() && file.canExecute()) {
                return cmd + " is " + file.getAbsolutePath();
            }
        }

        return cmd + ": not found";
    }
}
