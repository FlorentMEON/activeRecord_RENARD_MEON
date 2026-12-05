public class Film{
    private String titre;
    private int id, id_real;
    
    public Film(String t, Personne realisateur){
        this.titre = t;
        this.id = -1;
        this.id_real = realisateur.getId();
    }
    
    private Film(String titre, int id, int id_real){
        this.titre = titre;
        this.id = id;
        this.id_real = id_real;
    }
}
