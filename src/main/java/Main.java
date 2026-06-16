import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc=new Scanner(System.in); 
        while(true){
        System.out.print("$ ");
        String input=sc.next();
        if(input.equals("type")){
            String cmd=sc.nextLine().trim();
            if(cmd.equals("echo")||cmd.equals("exit")||cmd.equals("type")){
                System.out.println(cmd+" is a shell builtin");
            }
            else{
                System.out.println(cmd+": not found");
            }
        }
        else if(input.equals("exit")){
            break;
        }
        else if(input.equals("echo")){
            String line=sc.nextLine().trim();
            System.out.println(line);
        }
        else
            System.out.println(input+": command not found");
        }
    }
}
