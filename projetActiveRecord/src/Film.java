import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
    
    public static Film findById(int id) throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "SELECT * FROM Film WHERE id=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.setInt(1, id);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        
        Film f = null;
        
        // s'il y a un resultat
        if (rs.next()) {
            String titre = rs.getString("titre");
            int id_real = rs.getInt("id_rea");
            
            f = new Film(titre, id, id_real);
        }
        
        return f;
    }
    
    public Personne getRealisateur() throws SQLException, ClassNotFoundException{
        return Personne.findById(this.id_real);
    }
}
