package activeRecord;

import java.sql.*;
import java.util.ArrayList;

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
    
    public static void createTable() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        // creation de la table Personne
        String createString = "CREATE TABLE Film (" +
                "    id INT(11) NOT NULL AUTO_INCREMENT," +
                "    titre VARCHAR(40) NOT NULL," +
                "    id_rea INT(11) DEFAULT NULL," +
                "    PRIMARY KEY (id)," +
                "    CONSTRAINT film_ibfk_1" +
                "        FOREIGN KEY (id_rea)" +
                "        REFERENCES Personne(id)" +
                ");";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(createString);
        
    }
    
    public static void deleteTable() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String drop = "DROP TABLE Film";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(drop);
    }
    
    public void delete() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "DELETE FROM Film WHERE id=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.setInt(1, this.id);
        prep1.execute();
        
        this.id = -1;
    }
    
    public void save() throws SQLException, ClassNotFoundException{
        if (this.id_real != -1){
            if (this.id == -1){
                this.saveNew();
            } else {
                this.update();
            }
        } else {
            throw new RealisateurAbsentException("Le film n'a pas de réalisateur");
        }
    }
    
    private void saveNew() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "INSERT INTO Film (titre, id_rea) VALUES (?,?);";
        //l'option RETURN_GENERATED_KEYS permet de récupérer l'id auto increment
        PreparedStatement prep = connect.prepareStatement(SQLPrep,
                Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, this.titre);
        prep.setInt(2, this.id_real);
        prep.executeUpdate();
        
        // recuperation de la derniere ligne ajoutée (auto increment)
        // recupere le nouvel id
        int autoInc = -1;
        ResultSet rs = prep.getGeneratedKeys();
        if (rs.next()) {
            autoInc = rs.getInt(1);
        }
        this.id = autoInc;
    }
    
    private void update() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLprep = "update Film set titre=?, id_rea=? where id=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLprep);
        
        prep1.setString(1, this.titre);
        prep1.setInt(2, this.id_real);
        prep1.setInt(3, this.id);
        prep1.execute();
    }
    
    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        int id_real = p.getId();
        
        String SQLPrep = "SELECT * FROM Film WHERE id_rea=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.setInt(1, id_real);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        
        ArrayList<Film> films = new ArrayList<>();
        
        // s'il y a un resultat
        while (rs.next()) {
            String titre = rs.getString("titre");
            int id = rs.getInt("id");
            
            Film f = new Film(titre, id, id_real);
            
            films.add(f);
        }
        
        return films;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }
}
