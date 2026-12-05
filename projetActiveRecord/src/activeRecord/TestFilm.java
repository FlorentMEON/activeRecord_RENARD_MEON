package activeRecord;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {

    private Personne realisateur;
    private int idFilm;
    private String titreFilm;

    @BeforeEach
    public void creerDonnees() throws SQLException, ClassNotFoundException {
        Personne.createTable();
        Film.createTable();

        Personne dupont = new Personne("Dupont", "Jean");
        dupont.save();
        Personne martin = new Personne("Martin", "Marie");
        martin.save();
        Personne jean = new Personne("jean", "Martin");
        jean.save();

        Film voyageDupont = new Film("Le Voyage de Dupont", dupont);
        voyageDupont.save();
        new Film("La Maison de Martin", martin).save();
        new Film("Le Voyage de jean", jean).save();

        // Attributs utilisés par les tests
        realisateur = dupont;
        idFilm = voyageDupont.getId();
        titreFilm = voyageDupont.getTitre();
    }

    @AfterEach
    public void supprimerDonnees() throws SQLException, ClassNotFoundException {

        Film.deleteTable();
        Personne.deleteTable();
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
    @Test
    public void testFindByRealisateurRetourneSesFilms() throws SQLException, ClassNotFoundException {
        Personne realisateur = Personne.findById(1); // un réalisateur présent dans la base
        ArrayList<Film> films = Film.findByRealisateur(realisateur);

        for (Film f : films) {
            assertEquals(realisateur.getId(), f.getRealisateur().getId());
        }
    }
    @Test
    public void testFindByRealisateurSansFilm() throws SQLException, ClassNotFoundException {
        Personne personne = new Personne("Dupont", "Jean");
        personne.save(); // nouvelle personne, aucun film

        ArrayList<Film> films = Film.findByRealisateur(personne);

        assertTrue(films.isEmpty());
    }
    @Test
    public void testSaveFilmRealisateurmoinun() throws ClassNotFoundException,SQLException {
        Personne personne= new Personne("Dupont", "Jean");
        Film f = new Film("Le Voyage de Dupont", personne);
        boolean exceptionLevee = false;

        try {
            f.save();
        } catch (RealisateurAbsentException e) {
            exceptionLevee = true;
        }

        assertTrue(exceptionLevee);
    }

}