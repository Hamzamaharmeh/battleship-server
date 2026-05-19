package hamza.maharmeh.dto;
import hamza.maharmeh.dto.MessageType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class M {

    public static void main(String[] args) {
        var types = MessageType.values();
        for(MessageType type: types) {
            create(type.toString().toLowerCase().trim());
        }
    }
    private static void create(String name) {
        var split = name.split("_");
        String className = "";
        for(String s: split) {
            className += s.substring(0,1).toUpperCase() + s.substring(1).toLowerCase();
        }
        className += "Message";
        Path path = Path.of(className+ ".java");
        String content = String.format("""
            package hamza.maharmeh.dto;
            public class %s extends Message {
                protected %s() {
                    super(MessageType.%s); 
                } 
            }
            """,className,className,name.toUpperCase());
        try {
            Files.write(path, content.getBytes());
        }catch(IOException e) {

        }
    }
}