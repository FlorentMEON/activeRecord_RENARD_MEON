package activeRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestPersonne {

    @BeforeEach
    public void creerTable() throws SQLException, ClassNotFoundException {
        // création de la table
        Personne.createTable();


        new Personne("Dupont", "Jean").save();
        new Personne("Martin", "Marie").save();
        new Personne("Durand", "Pierre").save();
        new Personne("Martin", "Paul").save();
        new Personne("Bernard", "Sophie").save();
    }

    @AfterEach
    public void supprimerTable() throws SQLException, ClassNotFoundException {
        // suppression de toute la table
        Personne.deleteTable();
    }

    private int compterTuples(String nom) throws SQLException, ClassNotFoundException {
        Connection connect = DBConnection.getConnection();
        PreparedStatement prep;
        if (nom == null) {
            prep = connect.prepareStatement("SELECT COUNT(*) FROM Personne");
        } else {
            prep = connect.prepareStatement("SELECT COUNT(*) FROM Personne WHERE nom=?");
            prep.setString(1, nom);
        }
        ResultSet rs = prep.executeQuery();
        rs.next();
        return rs.getInt(1);
    }

    @Test
    public void testTrouverTous() throws SQLException, ClassNotFoundException {
        ArrayList<Personne> personnes = Personne.findAll();
        assertNotNull(personnes);
        assertEquals(compterTuples(null), personnes.size());
    }

    @Test
    public void testTrouverParId() throws SQLException, ClassNotFoundException {
        Personne attendue = Personne.findAll().get(0);

        Personne p = Personne.findById(attendue.getId());

        assertNotNull(p);
        assertEquals(attendue.getId(), p.getId());
        assertEquals(attendue.getNom(), p.getNom());
        assertEquals(attendue.getPrenom(), p.getPrenom());
    }

    @Test
    public void testTrouverParIdInexistant() throws SQLException, ClassNotFoundException {
        assertNull(Personne.findById(-1));
    }

    @Test
    public void testTrouverParNom() throws SQLException, ClassNotFoundException {
        String nom = Personne.findAll().get(0).getNom();

        ArrayList<Personne> personnes = Personne.findByName(nom);

        assertEquals(compterTuples(nom), personnes.size());
        for (Personne p : personnes) {
            assertEquals(nom, p.getNom());
        }
    }

    @Test
    public void testTrouverParNomInexistant() throws SQLException, ClassNotFoundException {
        ArrayList<Personne> personnes = Personne.findByName("NomQuiNExistePas");
        assertNotNull(personnes);
        assertTrue(personnes.isEmpty());
    }
}