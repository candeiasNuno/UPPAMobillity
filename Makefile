# Compilateur et options
JAVAC = javac
JAVA = java
SRC_DIR = src
BIN_DIR = bin

# Fichiers sources du projet (hors tests JUnit)
SOURCES = \
	$(SRC_DIR)/mobility/Bike.java \
	$(SRC_DIR)/mobility/ElectricBike.java \
	$(SRC_DIR)/mobility/User.java \
	$(SRC_DIR)/mobility/Station.java \
	$(SRC_DIR)/mobility/Rental.java \
	$(SRC_DIR)/mobility/errors/RentalProcessingException.java \
	$(SRC_DIR)/mobility/errors/RentalRejectedException.java \
	$(SRC_DIR)/mobility/errors/StationFullException.java \
	$(SRC_DIR)/mobility/logging/EventLogger.java \
	$(SRC_DIR)/mobility/logging/FileEventLogger.java \
	$(SRC_DIR)/mobility/MobilityService.java \
	$(SRC_DIR)/Main.java

# Cible par défaut : compile le projet
all: compile

compile:
	mkdir -p $(BIN_DIR)
	$(JAVAC) -d $(BIN_DIR) -sourcepath $(SRC_DIR) $(SOURCES)

# Exécute la classe Main (génère/complète mobility.log à la racine)
run: compile
	$(JAVA) -cp $(BIN_DIR) Main

# Affiche le contenu de mobility.log s'il existe
log:
	@if [ -f mobility.log ]; then cat mobility.log; else echo "Aucun fichier mobility.log pour le moment."; fi

# Nettoie les fichiers compilés (conserve mobility.log)
clean:
	rm -rf $(BIN_DIR)

# Nettoie les fichiers compilés ET le fichier de log
clean-all: clean
	rm -f mobility.log

.PHONY: all compile run log clean clean-all