package mobility.repository;
import mobility.Station;

import java.util.ArrayList;
import java.util.List;
import mobility.errors.PersistenceException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.io.IOException;

import mobility.repository.composant.*;

public class FileStationRepository implements StationRepository{
/* VARIABLES */ 
    private final Path path;
    private final StationSerializer serializer;

/* CONSTRUCTEUR */
    public FileStationRepository(Path path){
        if(path == null){
            throw new IllegalArgumentException("Path ne doit pas être null");
        }
        this.path = path;
        this.serializer = new StationSerializer();
    }

    @Override
    public void save(List<Station> stations) throws PersistenceException{
        String serialized = this.serializer.serializer(stations); // On appel la fonction qui va serializer la List
        try{
            /*
                On ecrit dans le fichier qui a pour chemin path
                Soit on le cree si il existe pas sinon on le remplace
            */
            Files.writeString(
            this.path,
            serialized,
            StandardOpenOption.CREATE,
            StandardOpenOption.TRUNCATE_EXISTING
        );
        } catch(IOException e){
            throw new PersistenceException("Erreur lors de la sauvegarde dans le fichier : " + this.path, e);
        }
    }

    @Override
    public List<Station> load() throws PersistenceException{
        /* Si le fichier exist pas On renvoi une list vide */
        if (Files.notExists(this.path)){
            return new ArrayList<>();
        }
        try{
            /* On recupere le texte et on l envoi a notre methode  */
            String texte = Files.readString(this.path);
            return this.serializer.deSerializer(texte);
        } catch(IOException e){
            throw new PersistenceException("Erreur lors de la lecture du fichier : " + this.path, e);
        }
    }
}
