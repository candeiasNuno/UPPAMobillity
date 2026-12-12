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
    /* Rajout d'une methode qui servira a implemente les conditions supplementaires */
    protected  boolean additionalCondition(){
        return true;
    }
    public void setAvailable(boolean val){
        this.available = val;
    }
    public final boolean canBeRented(){
        return this.isAvailable() && this.additionalCondition(); // Le velo doit etre dispo ET repecte les conditionSuplementaires
    }

}
