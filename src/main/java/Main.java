import java.util.ArrayList;
import java.util.Scanner;

import javax.sound.sampled.SourceDataLine;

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
        String home=System.getenv("HOME");

        File currentDir = new File(System.getProperty("user.dir"));
        while (true) {
            System.out.print("$ ");
            String input = sc.nextLine();

            List<String> parts=parseCommands(input);

            if(parts.isEmpty()) continue;
            String cmd=parts.get(0);
            String rem= parts.size()>1 ? String.join(" ", parts.subList(1, parts.size())) : "";

            if (cmd.equals("exit")) {
                break;
            }
            else if(cmd.equals("jobs")){
                System.out.println("$ "+rem);
            }
             else if (cmd.equals("type")) {
                System.out.println(type(rem));
            } else if (cmd.equals("echo")) {
                System.out.println(rem);
            } else if (cmd.equals("pwd")) {
                System.out.println(currentDir.getAbsolutePath());
            } else if (cmd.equals("cd")) {
                File newDir;
                if(rem.startsWith("/")){
                    newDir = new File(rem);

                }
                else if(rem.startsWith("~")){
                    newDir=new File(home);
                }
                else{
                    newDir=new File(currentDir,rem);
                }
                newDir=newDir.getCanonicalFile();
                if (newDir.exists() && newDir.isDirectory()) {
                    currentDir = newDir;
                } else {
                    System.out.println("cd: " + rem + ": No such file or directory");
                }
            } else if (getExecutable(cmd) != null) {
                Process process = Runtime.getRuntime().exec(parts.toArray(new String[0]));
                process.getInputStream().transferTo(System.out);
            } else {

                System.out.println(cmd + ": command not found");

            }
        }

        sc.close();
    }

    public static String type(String cmd) {
        String[] commands = { "exit", "echo", "type", "pwd","cd","jobs" };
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

    public static String getExecutable(String cmd) {
        String path = System.getenv("PATH");
        String[] pathDir = path.split(":");

        for (String dir : pathDir) {
            File file = new File(dir, cmd);
            if (file.exists() && file.canExecute())
                return file.getAbsolutePath();
        }

        return null;
    }

    public static List<String> parseCommands(String input){
        List<String> tokens = new ArrayList<>();

        boolean isSingleQuote= false;
        boolean isDoubleQuote= false;
        StringBuilder current= new StringBuilder();

        for(int i=0;i<input.length();i++){
            char c=input.charAt(i);
            if(c=='\\' && isDoubleQuote){
                if(i+1<input.length()){
                    char next=input.charAt(i+1);
                    if(next=='"'||next=='\\'){
                        current.append(next);
                        i++;
                    }
                    else{
                        current.append('\\');
                    }
                    continue;
                }
            }
            if(c=='\\' && !isSingleQuote && !isDoubleQuote){
                if(i+1<input.length()){
                    current.append(input.charAt(i+1));
                    i++;
                }
                continue;
            }
            else if(c=='\'' && !isDoubleQuote){
                isSingleQuote =!isSingleQuote;
            }
            else if(c=='"' && !isSingleQuote){
                isDoubleQuote=!isDoubleQuote;
            }
            else if(c==' ' && !isSingleQuote && !isDoubleQuote){
                if(current.length()>0){
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            }
            else{
                current.append(c);
            }
        }
        if(current.length()>0){
            tokens.add(current.toString());
        }
        return tokens;
    }


}
