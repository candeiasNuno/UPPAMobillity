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
    @Test 
    void writesInfo(@TempDir Path dir) throws IOException{
        Path file = dir.resolve("test.log");
        EventLogger logger = new FileEventLogger(file);
        logger.logInfo("Rental accepted");
        String content = Files.readString(file);
        
        assertTrue(content.contains("INFO"));
        assertTrue(content.contains("Rental accepted"));
    }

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
