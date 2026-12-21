package duet;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) {
            System.out.println("usage: duet <file.duet>");
            return;
        }
        String source = Files.readString(Path.of(args[0]));
        System.out.println("Read " + source.length() + " characters from " + args[0]);
    }
}
