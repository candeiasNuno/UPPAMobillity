package mobility;

public class Bike {
/* VARIABLE */
    private String id;
    private boolean available;

/* COSNTRUCTEUR */
    public Bike (String id){
        this.id = id;
        this.available = true;
    }
/* METHODES */
    public String getId(){return this.id;}
    public boolean isAvailable(){return this.available;}
    public void setAvailable(boolean val){
        this.available = val;
    }
    public boolean canBeRented(){
        return this.isAvailable();
    }

}
