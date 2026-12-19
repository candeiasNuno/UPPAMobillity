JAVA_HOME ?= /home/romain/.vscode/extensions/redhat.java-1.59.0-linux-x64/jre/25.0.5.1-linux-x86_64
JAVAC := $(JAVA_HOME)/bin/javac
JAVA := $(JAVA_HOME)/bin/java

SRC_DIR := src
BIN_DIR := bin
LIB_DIR := lib

JUNIT_JAR := $(LIB_DIR)/junit-platform-console-standalone-1.14.5.jar
SQLITE_JAR := $(LIB_DIR)/sqlite-jdbc-3.55.0.0.jar

MAIN_SRCS := \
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

.PHONY: all compile test-jdbc run clean

all: compile test-jdbc

compile:
	mkdir -p $(BIN_DIR)
	$(JAVAC) -d $(BIN_DIR) -sourcepath $(SRC_DIR) -cp "$(LIB_DIR)/*" $(MAIN_SRCS)

test-jdbc: compile
	$(JAVAC) -d $(BIN_DIR) -sourcepath $(SRC_DIR) -cp "$(BIN_DIR):$(JUNIT_JAR):$(SQLITE_JAR)" $(SRC_DIR)/mobility/test/JdbcStationRepositoryTest.java
	$(JAVA) -jar $(JUNIT_JAR) execute --class-path "$(BIN_DIR):$(SQLITE_JAR)" --select-class mobility.test.JdbcStationRepositoryTest

run: compile
	$(JAVA) -cp "$(BIN_DIR):$(SQLITE_JAR)" Main

run-jdbc: compile
	$(JAVA) --enable-native-access=ALL-UNNAMED -cp "$(BIN_DIR):$(SQLITE_JAR)" MainJdb

clean:
	rm -rf $(BIN_DIR)