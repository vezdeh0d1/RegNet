package  de.sopro.model;
import de.sopro.model.entity.*;
import java.util.ArrayList;
import jakarta.persistence.*;

public class Formulare {
    private static ArrayList<Formular> formulare = new ArrayList<>();


    public static void neuesFormular( Formular formular){
        formulare.add(formular);
    }
    
    public static Formular getFormular(Integer formularID){
        for(int i=0; i < formulare.size()-1 ; i++){
            if(formulare.get(i).getFormularID()==formularID){
                return formulare.get(i);
            }
        }
        return null;
    }

    public static ArrayList<Formular> getListe(){
         return formulare;
        } 
}