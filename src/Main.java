import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import mobility.*;
//Salut les amies
public class Main {
    public static void main(String[] args){

//Scénario de validation--------------------------------------------------------------

        Station campusNord = new Station("Campus Nord", 10);
        Station bibliotheque = new Station("Bibliotheque", 10);
        //creation de user
        User alice = new User("000", "Alice");
        //creation de vélo
        Bike b104 = new Bike("B-104");

        campusNord.addBike(b104);
        MobilityService emprunt = new MobilityService();
        LocalDateTime start = LocalDateTime.of(2026, 10, 12, 9, 0);
        Rental rent = emprunt.rentBike(alice, b104, campusNord, start);

        boolean estDans = campusNord.containsBike(b104);
        System.out.println(b104.getId() + " avaible : " + estDans);

        LocalDateTime end = LocalDateTime.of(2026, 10, 12, 11, 30);
        emprunt.returnBike(bibliotheque, rent, end);

        boolean actifRent = rent.isActive();
        System.out.println("Rental active : " + actifRent);

        boolean estDans2 = bibliotheque.containsBike(b104);
        System.out.println(b104.getId() + " now at Bibliotheque : " + estDans2);


 


//TEST TP1
/* 
//TEST-------------------------------------------------------------------------------------

        Station campusSud = new Station("Campus Sud", 1);
        User jean = new User("001", "Jean");
        Bike b105 = new Bike("B-105");
        Bike b106 = new Bike("B-106");
        campusSud.addBike(b105);

        //test station pleinne 7.1
        try {
            campusSud.addBike(b106);

        } catch (IllegalStateException e) {
            System.out.println("Station pleinne : " + e.getMessage());
}

//-------------------------------------------------------------------------------------

        //test velo plus dispo 7.2
        Rental rent2 = emprunt.rentBike(alice, b105 , campusSud, start);
        try{   
            emprunt.rentBike(jean, b105 , campusSud, start);
            System.out.println("Erreur la location ne devrai pas etre accepter");

        }catch(Exception e){
            System.out.println("location refuser" + e.getMessage());
        }
             

//-------------------------------------------------------------------------------------

        //Heure de retour invalide 7.3
    
        try{
            LocalDateTime end2 = LocalDateTime.of(2026, 10, 12, 8, 30);
            emprunt.returnBike(bibliotheque, rent2, end2);
            System.out.println("Erreur la location n'aurai pas du ce terminer");

        }catch(Exception e){
            System.out.println("L'heure de retour n'est pas valide" + e.getMessage());
            System.out.println("Rental active : " + rent2.isActive());
            
        }


//-------------------------------------------------------------------------------------

        //retour dans une sation pleine 7.4
         
        try {
            emprunt.returnBike(campusSud, rent2, end);
            System.out.println("Erreur le velo ne devrait pas etre ajouter");
            
        } catch (Exception e) {
            System.out.println("La station ne peut contenir plus de vélo" + e.getMessage());
            boolean actifRent2 = rent2.isActive();
            System.out.println("Rental active : " + actifRent2);  
        } 

*/
        


//TP2--------------------------------------------------------------
        Bike b1 = new Bike("B-104");
        Bike b2 = new ElectricBike("EB-201", 50);
        Bike b3 = new ElectricBike("EB-202", 5);

        ArrayList<Bike> listeVelo = new ArrayList<Bike>();
        listeVelo.add(b1);
        listeVelo.add(b2);
        listeVelo.add(b3);


        for(Bike b : listeVelo ){
            
            if(b.canBeRented()){
                System.out.println("Le vélo : " + b.getId() + "le vélo est disponible");
            }
            else{
                System.out.println("Le vélo : " + b.getId() +  " est indisponible");
            }

        }


//TEST TP2
        Station stationTest = new Station("stationTest", 10);
        Bike b107 = new Bike("B-107");
        stationTest.addBike(b107);
        User julien = new User("003", "Julien");
        User jason = new User("004", "Jason");

        
        
        Rental rent2 = emprunt.rentBike(julien, b107, stationTest, start);

        emprunt.returnBike(stationTest, rent2, end);

//-------------------------------------------------------------------------------------
        //Vélo électrique suffisamment chargé 7.2

        Bike eb200 = new ElectricBike("EB-200", 50);
        Bike eb201 = new ElectricBike("EB-201", 10);
        stationTest.addBike(eb200);
        stationTest.addBike(eb201);
        Rental rent3 = emprunt.rentBike(julien, eb200, stationTest, start);
        emprunt.returnBike(stationTest, rent3, end);
        Rental rent4 = emprunt.rentBike(julien, eb201, stationTest, start);
        emprunt.returnBike(stationTest, rent4, end);

//-------------------------------------------------------------------------------------
        //Batterie insuffisante 7.3
        Bike eb202 = new ElectricBike("EB-202", 5);
        stationTest.addBike(eb202);

        try {
            emprunt.rentBike(julien, eb202, stationTest, start);
            
        } catch (Exception e) {
            System.out.println("bike can be rented" + e.getMessage());
            Boolean estDans3 = stationTest.containsBike(eb202);
            Boolean valide = eb202.isAvailable();
            System.out.println(eb202.getId() + " avaible " + valide + " in station :" + estDans3);

        }

//-------------------------------------------------------------------------------------
        //Vélo déjà emprunté 7.4
        Bike eb203 = new ElectricBike("EB-203", 50);
        stationTest.addBike(eb203);
        emprunt.rentBike(julien, eb203, stationTest, start);

        try {
            emprunt.rentBike(jason, eb203, stationTest, start);
        } catch (Exception e) {
            System.out.println("le velo deja emprunter" + e.getMessage());
        }






        
        



            

    }

}
