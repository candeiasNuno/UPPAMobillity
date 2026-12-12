package mobility;

public class ElectricBike extends Bike {
/* VARIABLES */    
    private int batteryLevel;

/* CONSTRUCTEUR */
    public ElectricBike(String id, int batteryLevel){
        super(id);
        if(batteryLevel < 0 || batteryLevel > 100){
            throw new IllegalArgumentException();
        }
        else{
            this.batteryLevel = batteryLevel;
        }
    }

/* METHODES */
    public int getBatteryLevel(){return this.batteryLevel;}
/*  
    On change les conditions supplementaires
*/
    @Override
    protected  boolean additionalCondition(){
        return this.batteryLevel >= 10;
    }


}
