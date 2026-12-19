package mobility.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import mobility.logging.EventLogger;
import mobility.logging.FileEventLogger;

public class FileEventLoggerTest{


 //test que le message et le niveau INFO sont bien écrits dans le fichier, lorsqu'une location est acceptée.
 
    @Test 
    void writesInfo(@TempDir Path dir) throws IOException{
        Path file = dir.resolve("test.log");
        EventLogger logger = new FileEventLogger(file);
        logger.logInfo("Rental accepted");
        String content = Files.readString(file);
        
        assertTrue(content.contains("INFO"));
        assertTrue(content.contains("Rental accepted"));
    }

    
    //test que le message et le niveau ERROR sont bien écrits dans le fichier, lorsqu'une location est refusée.
 
    @Test 
    void writesError(@TempDir Path dir) throws IOException{
        Path file = dir.resolve("test.log");
        EventLogger logger = new FileEventLogger(file);
        logger.logError("Rental refused");
        String content = Files.readString(file);
        
        assertTrue(content.contains("ERROR"));
        assertTrue(content.contains("Rental refused"));
    }
}
