import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DemoAAADO {

    public static void main(String[] args) throws Exception {
        String command = "ls -a";
        Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", command});

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
        String line;
        while ((line = reader.readLine()) != null) {
            System.out.println(line);
        }

        int exitCode = process.waitFor();
        System.out.println("退出码: " + exitCode);
    }

}
