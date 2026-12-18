# Compilateur et options
JAVAC = javac
JAVA = java
SRC_DIR = src
BIN_DIR = bin
LIB_DIR = lib

JUNIT_JAR = $(LIB_DIR)/junit-platform-console-standalone-1.14.5.jar
SQLITE_JAR = $(LIB_DIR)/sqlite-jdbc-3.55.0.0-natives-all.jar

SOURCES = \
	$(SRC_DIR)/mobility/Bike.java \
	$(SRC_DIR)/mobility/ElectricBike.java \
	$(SRC_DIR)/mobility/User.java \
	$(SRC_DIR)/mobility/Station.java \
	$(SRC_DIR)/mobility/Rental.java \
	$(SRC_DIR)/mobility/errors/PersistenceException.java \
	$(SRC_DIR)/mobility/errors/RentalProcessingException.java \
	$(SRC_DIR)/mobility/errors/RentalRejectedException.java \
	$(SRC_DIR)/mobility/errors/StationFullException.java \
	$(SRC_DIR)/mobility/logging/EventLogger.java \
	$(SRC_DIR)/mobility/logging/FileEventLogger.java \
	$(SRC_DIR)/mobility/repository/StationRepository.java \
	$(SRC_DIR)/mobility/repository/JdbcStationRepository.java \
	$(SRC_DIR)/mobility/MobilityService.java \
	$(SRC_DIR)/Main.java

all: compile

compile:
	mkdir -p $(BIN_DIR)
	$(JAVAC) -d $(BIN_DIR) -sourcepath $(SRC_DIR) -cp "$(LIB_DIR)/*" $(SOURCES)

run: compile
	$(JAVA) -cp "$(BIN_DIR):$(LIB_DIR)/*" Main

test-jdbc: compile
	$(JAVAC) -d $(BIN_DIR) -sourcepath $(SRC_DIR) -cp "$(BIN_DIR):$(JUNIT_JAR):$(SQLITE_JAR)" $(SRC_DIR)/mobility/test/JdbcStationRepositoryTest.java
	$(JAVA) -jar $(JUNIT_JAR) --class-path "$(BIN_DIR):$(SQLITE_JAR)" --select-class mobility.test.JdbcStationRepositoryTest

log:
	@if [ -f mobility.log ]; then cat mobility.log; else echo "Aucun fichier mobility.log pour le moment."; fi

clean:
	rm -rf $(BIN_DIR)

clean-all: clean
	rm -f mobility.log

.PHONY: all compile run test-jdbc log clean clean-all