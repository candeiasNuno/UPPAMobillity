package mobility.test.mobility_logging;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FileEventLogger implements EventLogger{
/* VARIABLES */    
    private final Path path;

/* CONSTRUCTEUR */
    FileEventLogger(Path path){
        if(path == null){
            throw new IllegalArgumentException("logFile ne doit pas être null");
        }
        this.path = path;
    }

/* METHODES */
    @Override
    public void logInfo(String message) throws IOException{
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String mes =  "[" + time + "] INFO " + message;
        Files.writeString(path,
            mes + System.lineSeparator(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND            
            );
    }

    @Override
    public void logError(String message) throws IOException{
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String mes =  "[" + time + "] ERROR " + message;
        Files.writeString(path,
            mes + System.lineSeparator(),
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND            
            );
    }
}
