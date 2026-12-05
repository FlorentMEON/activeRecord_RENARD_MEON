package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Personne{
    private int id;
    private String nom, prenom;
    
    public Personne(String nom, String prenom){
        this.nom = nom;
        this.prenom = prenom;
        this.id = -1;
    }
    
    public static ArrayList<Personne> findAll() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "SELECT * FROM Personne;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        
        ArrayList<Personne> personnes = new ArrayList<>();
        
        // s'il y a un resultat
        while (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            int id = rs.getInt("id");
            
            Personne p = new Personne(nom, prenom);
            p.setId(id);
            
            personnes.add(p);
        }
        
        return personnes;
    }
    
    public static Personne findById(int id) throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "SELECT * FROM Personne WHERE id=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.setInt(1, id);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        
        Personne p = null;
        
        // s'il y a un resultat
        if (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            
            p = new Personne(nom, prenom);
            p.setId(id);
        }
        
        return p;
    }
    
    public static ArrayList<Personne> findByName(String name) throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "SELECT * FROM Personne WHERE nom=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.setString(1, name);
        prep1.execute();
        ResultSet rs = prep1.getResultSet();
        
        ArrayList<Personne> personnes = new ArrayList<>();
        
        // s'il y a un resultat
        while (rs.next()) {
            String nom = rs.getString("nom");
            String prenom = rs.getString("prenom");
            int id = rs.getInt("id");
            
            Personne p = new Personne(nom, prenom);
            p.setId(id);
            
            personnes.add(p);
        }
        
        return personnes;
    }
    
    public static void createTable() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        // creation de la table Personne
        String createString = "CREATE TABLE Personne ( "
                + "ID INTEGER  AUTO_INCREMENT, " + "NOM varchar(40) NOT NULL, "
                + "PRENOM varchar(40) NOT NULL, " + "PRIMARY KEY (ID))";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(createString);
        
    }
    
    public static void deleteTable() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String drop = "DROP TABLE Personne";
        Statement stmt = connect.createStatement();
        stmt.executeUpdate(drop);
    }
    
    public void delete() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "DELETE FROM Personne WHERE id=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLPrep);
        prep1.setInt(1, this.id);
        prep1.execute();
        
        this.id = -1;
    }
    
    public void save() throws SQLException, ClassNotFoundException{
        if (this.id == -1){
            this.saveNew();
        } else {
            this.update();
        }
    }
    
    private void saveNew() throws SQLException, ClassNotFoundException{
        Connection connect = DBConnection.getConnection();
        
        String SQLPrep = "INSERT INTO Personne (nom, prenom) VALUES (?,?);";
        //l'option RETURN_GENERATED_KEYS permet de récupérer l'id auto increment
        PreparedStatement prep = connect.prepareStatement(SQLPrep,
                Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, this.nom);
        prep.setString(2, this.prenom);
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
        
        String SQLprep = "update Personne set nom=?, prenom=? where id=?;";
        PreparedStatement prep1 = connect.prepareStatement(SQLprep);
        
        prep1.setString(1, this.nom);
        prep1.setString(2, this.prenom);
        prep1.setInt(3, this.id);
        prep1.execute();
    }
    
    public void setId(int id){
        this.id = id;
    }
    
    public int getId(){
        return id;
    }
    
    public String getNom(){
        return nom;
    }
    
    public String getPrenom(){
        return prenom;
    }
}
