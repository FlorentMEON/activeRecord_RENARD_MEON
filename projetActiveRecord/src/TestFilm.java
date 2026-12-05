import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {

    private Personne realisateur;
    private int idFilm;
    private String titreFilm;

    @BeforeEach
    public void creerDonnees() throws SQLException, ClassNotFoundException {

        realisateur = new Personne("Dupont", "Jean");
        realisateur.save();


        titreFilm = "Titre test";
        Connection connect = DBConnection.getConnection();
        PreparedStatement prep = connect.prepareStatement(
                "INSERT INTO Film (titre, id_rea) VALUES (?,?);",
                Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, titreFilm);
        prep.setInt(2, realisateur.getId());
        prep.executeUpdate();

        ResultSet rs = prep.getGeneratedKeys();
        rs.next();
        idFilm = rs.getInt(1);
    }

    @AfterEach
    public void supprimerDonnees() throws SQLException, ClassNotFoundException {
        // on supprime d'abord le film, puis le réalisateur qu'il référence
        Connection connect = DBConnection.getConnection();
        PreparedStatement prep = connect.prepareStatement("DELETE FROM Film WHERE id=?;");
        prep.setInt(1, idFilm);
        prep.execute();

        realisateur.delete();
    }

    @Test
    public void testTrouverParId() throws SQLException, ClassNotFoundException {
        Film f = Film.findById(idFilm);

        assertNotNull(f);
        assertEquals(idFilm, f.getId());
        assertEquals(titreFilm, f.getTitre());
    }

    @Test
    public void testTrouverParIdInexistant() throws SQLException, ClassNotFoundException {
        assertNull(Film.findById(-1));
    }

    @Test
    public void testGetRealisateur() throws SQLException, ClassNotFoundException {
        Film f = Film.findById(idFilm);
        Personne resultat = f.getRealisateur();

        assertNotNull(resultat);
        assertEquals(realisateur.getId(), resultat.getId());
        assertEquals(realisateur.getNom(), resultat.getNom());
        assertEquals(realisateur.getPrenom(), resultat.getPrenom());
    }

    @Test
    public void testGetRealisateurCorrespondALaPersonne() throws SQLException, ClassNotFoundException {

        Film f = new Film("t", realisateur);
        Personne resultat = f.getRealisateur();

        assertNotNull(resultat);
        assertEquals(realisateur.getId(), resultat.getId());
    }
}