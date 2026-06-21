import javax.sound.sampled.SourceDataLine;
import java.io.FileWriter;
import java.io.FileOutputStream;
import java.io.BufferedReader;
import java.io.File;
import java.util.*;
import java.io.InputStreamReader;
import java.io.Reader;

public class Main {
    static class Job {
        int jobNumber;
        long pid;
        String command;
        Process process;

        Job(int jobNumber, long pid, String command, Process process) {
            this.jobNumber = jobNumber;
            this.pid = pid;
            this.command = command;
            this.process = process;
        }
    }

    static List<Job> jobsList = new ArrayList<>();
    static int nextJobNumber = 1;

    public static void reapCompletedJobs() {
    List<Job> completedJobs = new ArrayList<>();

    for (int i = 0; i < jobsList.size(); i++) {
        Job job = jobsList.get(i);

        try {
            job.process.exitValue(); // process finished
        } catch (IllegalThreadStateException e) {
            continue; // still running
        }

        String marker = " ";

        if (i == jobsList.size() - 1) {
            marker = "+";
        } else if (i == jobsList.size() - 2) {
            marker = "-";
        }

        System.out.printf(
                "[%d]%s Done                    %s%n",
                job.jobNumber,
                marker,
                job.command);

        completedJobs.add(job);
    }

    jobsList.removeAll(completedJobs);
}

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String path = System.getenv("PATH");
        String[] pathDirs = path.split(":");
        String home = System.getenv("HOME");

        File currentDir = new File(System.getProperty("user.dir"));
        while (true) {
            reapCompletedJobs();
            System.out.print("$ ");
            String input = sc.nextLine();
            List<String> parts = parseCommands(input);

            boolean stdoutRedirect = false;
            boolean stderrRedirect = false;
            String outputFile = null;
            boolean appendStdout = false;
            boolean appendStderr = false;
            boolean background = false;

            if (parts.isEmpty())
                continue;
            if (parts.get(parts.size() - 1).equals("&")) {
                background = true;
                parts.remove(parts.size() - 1);
            }
            int idx = parts.indexOf(">>");
            if (idx == -1)
                idx = parts.indexOf("1>>");

            if (idx != -1) {
                appendStdout = true;
                outputFile = parts.get(idx + 1);
                parts = new ArrayList<>(parts.subList(0, idx));
            } else {
                idx = parts.indexOf("2>>");

                if (idx != -1) {
                    appendStderr = true;
                    outputFile = parts.get(idx + 1);
                    parts = new ArrayList<>(parts.subList(0, idx));
                } else {
                    idx = parts.indexOf(">");

                    if (idx == -1) {
                        idx = parts.indexOf("1>");
                    }

                    if (idx != -1) {
                        stdoutRedirect = true;
                        outputFile = parts.get(idx + 1);
                        parts = new ArrayList<>(parts.subList(0, idx));
                    } else {
                        idx = parts.indexOf("2>");
                        if (idx != -1) {
                            stderrRedirect = true;
                            outputFile = parts.get(idx + 1);
                            parts = new ArrayList<>(parts.subList(0, idx));
                        }
                    }
                }
            }
            String cmd = parts.get(0);
            String rem = parts.size() > 1 ? String.join(" ", parts.subList(1, parts.size())) : "";

            if (parts.contains("|")) {

    List<List<String>> commands = new ArrayList<>();
    List<String> current = new ArrayList<>();

    for (String token : parts) {
        if (token.equals("|")) {
            commands.add(current);
            current = new ArrayList<>();
        } else {
            current.add(token);
        }
    }

    commands.add(current);

    if (commands.size() == 2) {
        List<String> left = commands.get(0);
        List<String> right = commands.get(1);

        String leftCmd = left.get(0);
        String rightCmd = right.get(0);

        if (leftCmd.equals("echo")) {

            String inputForRight =
                    String.join(" ", left.subList(1, left.size())) + "\n";

            Process process = new ProcessBuilder(right).start();

            process.getOutputStream().write(inputForRight.getBytes());
            process.getOutputStream().close();

            process.getInputStream().transferTo(System.out);
            process.getErrorStream().transferTo(System.err);

            process.waitFor();
            continue;
        }

        if (rightCmd.equals("type")) {

            String result =
                    type(right.size() > 1 ? right.get(1) : "");

            System.out.println(result);
            continue;
        }
    }

    List<ProcessBuilder> builders = new ArrayList<>();

    for (List<String> command : commands) {
        builders.add(new ProcessBuilder(command));
    }

    List<Process> pipeline = ProcessBuilder.startPipeline(builders);

    Process last = pipeline.get(pipeline.size() - 1);

    last.getInputStream().transferTo(System.out);
    last.getErrorStream().transferTo(System.err);

    last.waitFor();
    continue;
}

            if (cmd.equals("exit")) {
                break;
            } else if (cmd.equals("jobs")) {

                List<Job> completedJobs = new ArrayList<>();

                for (int i = 0; i < jobsList.size(); i++) {

                    Job job = jobsList.get(i);

                    String marker = " ";

                    if (i == jobsList.size() - 1) {
                        marker = "+";
                    } else if (i == jobsList.size() - 2) {
                        marker = "-";
                    }

                    if (job.process.isAlive()) {

                        System.out.printf(
                                "[%d]%s Running                 %s &%n",
                                job.jobNumber,
                                marker,
                                job.command);

                    } else {

                        System.out.printf(
                                "[%d]%s Done                    %s%n",
                                job.jobNumber,
                                marker,
                                job.command);

                        completedJobs.add(job);
                    }
                }

                jobsList.removeAll(completedJobs);
            } else if (cmd.equals("type")) {
                System.out.println(type(rem));
            } else if (cmd.equals("echo")) {
                if (appendStderr) {
                    FileWriter fw = new FileWriter(outputFile, true);
                    fw.close();
                    System.out.println(rem);
                } else if (appendStdout) {
                    FileWriter fw = new FileWriter(outputFile, true);
                    fw.write(rem + '\n');
                    fw.close();
                } else if (stdoutRedirect) {
                    FileWriter fw = new FileWriter(outputFile);
                    fw.write(rem + '\n');
                    fw.close();
                } else if (stderrRedirect) {
                    FileWriter fw = new FileWriter(outputFile);
                    fw.close();
                    System.out.println(rem);
                } else
                    System.out.println(rem);
            } else if (cmd.equals("pwd")) {
                System.out.println(currentDir.getAbsolutePath());
            } else if (cmd.equals("cd")) {
                File newDir;
                if (rem.startsWith("/")) {
                    newDir = new File(rem);

                } else if (rem.startsWith("~")) {
                    newDir = new File(home);
                } else {
                    newDir = new File(currentDir, rem);
                }
                newDir = newDir.getCanonicalFile();
                if (newDir.exists() && newDir.isDirectory()) {
                    currentDir = newDir;
                } else {
                    System.out.println("cd: " + rem + ": No such file or directory");
                }
            } else if (getExecutable(cmd) != null) {
                Process process;
                if (background) {
                    process = new ProcessBuilder(parts).inheritIO().start();

                    int jobNumber;
                    if (jobsList.isEmpty()) {
                        jobNumber = 1;
                    } else {
                        int maxJob = 0;
                        for (Job j : jobsList) {
                            maxJob = Math.max(maxJob, j.jobNumber);
                        }
                        jobNumber = maxJob + 1;
                    }

                    Job job = new Job(
                            jobNumber,
                            process.pid(),
                            String.join(" ", parts),
                            process);
                    jobsList.add(job);

                    System.out.println("[" + job.jobNumber + "] " + process.pid());
                    continue;
                }
                process = new ProcessBuilder(parts).start();
                if (appendStderr) {
                    FileOutputStream fos = new FileOutputStream(outputFile, true);
                    process.getInputStream().transferTo(System.out);
                    process.getErrorStream().transferTo(fos);
                    fos.close();
                } else if (appendStdout) {
                    FileOutputStream fos = new FileOutputStream(outputFile, true);
                    process.getInputStream().transferTo(fos);
                    process.getErrorStream().transferTo(System.err);
                    fos.close();
                } else if (stdoutRedirect) {
                    FileOutputStream fos = new FileOutputStream(outputFile);
                    process.getInputStream().transferTo(fos);
                    process.getErrorStream().transferTo(System.err);
                    fos.close();
                } else if (stderrRedirect) {
                    FileOutputStream fos = new FileOutputStream(outputFile);
                    process.getInputStream().transferTo(System.out);
                    process.getErrorStream().transferTo(fos);
                    fos.close();
                } else {
                    process.getInputStream().transferTo(System.out);
                    process.getErrorStream().transferTo(System.err);
                }
            } else {

                System.out.println(cmd + ": command not found");

            }
        }

        sc.close();
    }

    public static String type(String cmd) {
        String[] commands = { "exit", "echo", "type", "pwd", "cd", "jobs" };
        String path = System.getenv("PATH");
        String[] pathDirs = path.split(":");

        // boolean isBuiltIn=false;
        for (int i = 0; i < commands.length; i++) {
            if (commands[i].equals(cmd)) {
                return cmd + " is a shell builtin";
            }
            reapCompletedJobs();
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

    public static List<String> parseCommands(String input) {
        List<String> tokens = new ArrayList<>();

        boolean isSingleQuote = false;
        boolean isDoubleQuote = false;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '\\' && isDoubleQuote) {
                if (i + 1 < input.length()) {
                    char next = input.charAt(i + 1);
                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                    } else {
                        current.append('\\');
                    }
                    continue;
                }
            }
            if (c == '\\' && !isSingleQuote && !isDoubleQuote) {
                if (i + 1 < input.length()) {
                    current.append(input.charAt(i + 1));
                    i++;
                }
                continue;
            } else if (c == '\'' && !isDoubleQuote) {
                isSingleQuote = !isSingleQuote;
            } else if (c == '"' && !isSingleQuote) {
                isDoubleQuote = !isDoubleQuote;
            } else if (c == ' ' && !isSingleQuote && !isDoubleQuote) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            tokens.add(current.toString());
        }
        return tokens;
    }

}
