import activeRecord.Film;
import activeRecord.Personne;
import activeRecord.RealisateurAbsentException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;

class TestFilm {

    Personne p1;
    Personne p2;
    Film f1;
    Film f2;
    Film f3;

    @BeforeEach
    void setUp() throws SQLException {
        Personne.createTable();
        Film.createTable();

        p1 = new Personne("Shinkai", "Makoto");
        p2 = new Personne("Parsons", "Kane");

        p1.save();
        p2.save();

        f1 = new Film("Your Name", p1);
        f2 = new Film("Suzume", p1);
        f3 = new Film("Backrooms", p2);

        f1.save();
        f2.save();
        f3.save();
    }

    @Test
    public void testInitialisationEtFindById() throws SQLException {
        Assertions.assertNotNull(Film.findById(1), "Le film d'ID 1 devrait exister en base");
        Assertions.assertNotNull(Film.findById(2), "Le film d'ID 2 devrait exister en base");
        Assertions.assertNotNull(Film.findById(3), "Le film d'ID 3 devrait exister en base");
        Assertions.assertNull(Film.findById(4), "Un ID inexistant doit retourner null");
    }

    @Test
    public void testGetRealisateur() throws SQLException {
        Personne real1 = f1.getRealisateur();
        Assertions.assertNotNull(real1, "Le réalisateur de Your Name ne doit pas être null");
        Assertions.assertEquals("Shinkai", real1.getNom(), "Le nom du réalisateur devrait être Shinkai");
        Assertions.assertEquals("Makoto", real1.getPrenom(), "Le prénom du réalisateur devrait être Makoto");

        Personne real3 = f3.getRealisateur();
        Assertions.assertNotNull(real3, "Le réalisateur de Backrooms ne doit pas être null");
        Assertions.assertEquals("Parsons", real3.getNom(), "Le nom du réalisateur devrait être Parsons");
        Assertions.assertEquals("Kane", real3.getPrenom(), "Le prénom du réalisateur devrait être Kane");
    }

    // Insertion d'un nouveau film (id == -1) et récupération de l'ID
    @Test
    public void testSaveNew() throws SQLException {
        Film f4 = new Film("Les Enfants du Temps", p1);
        Assertions.assertNull(Film.findById(4), "Avant save(), le film 4 ne doit pas être en base");

        f4.save();

        Film fRecup = Film.findById(4);
        Assertions.assertNotNull(fRecup, "Le film ajouté doit exister en base sous l'ID 4");
        Assertions.assertEquals("Shinkai", fRecup.getRealisateur().getNom());
    }

    // Mise à jour d'un film existant (id != -1)
    @Test
    public void testSaveUpdate() throws SQLException {
        // f1 existe déjà en base (id = 1), appeler save() doit faire un UPDATE et non un INSERT
        f1.save();

        Assertions.assertNotNull(Film.findById(1), "Le film d'ID 1 doit toujours exister");
        Assertions.assertNull(Film.findById(4), "Aucune nouvelle ligne ne doit être créée lors d'un update");
    }

    // Suppression d'un film et remise à -1 de son ID
    @Test
    public void testDelete() throws SQLException {
        f2.delete();

        // Vérification en base de données
        Assertions.assertNull(Film.findById(2), "Suzume ne doit plus être trouvable par son ancien ID");
        Assertions.assertNotNull(Film.findById(1), "Your Name doit toujours exister en base");
        Assertions.assertNotNull(Film.findById(3), "Backrooms doit toujours exister en base");
    }

    // Réinsertion d'un film fraîchement supprimé (prouve que delete() a bien remis id à -1)
    @Test
    public void testDeletePuisReSave() throws SQLException {
        f1.delete(); // ID repasse à -1
        f1.save();   // Doit être réinséré comme une nouvelle ligne (ID 4)

        Assertions.assertNull(Film.findById(1), "L'ancien ID 1 ne doit plus exister");
        Assertions.assertNotNull(Film.findById(4), "Le film réinséré doit obtenir le nouvel ID auto-incrémenté (4)");
    }

    @Test
    public void testSaveRealisateurAbsent() throws SQLException {
        boolean b=false;
        Personne realInconnu = new Personne("Miyazaki", "Hayao");
        Film fInvalide = new Film("Le Voyage de Chihiro", realInconnu);
        try{
            fInvalide.save();
        } catch (RealisateurAbsentException e) {
            b=true;
        }
        Assertions.assertTrue(b,"réalisateur n'est pas trouvé");
    }

    @Test
    public void testUpdateRealisateurAbsent() throws SQLException {
        Personne realInconnu = new Personne("Nolan", "Christopher");
    }


    @Test
    public void testFindByRealisateur() throws SQLException {
        ArrayList<Film> filmsShinkai = Film.findByRealisateur(p1);
        Assertions.assertEquals(2, filmsShinkai.size(), "Shinkai doit avoir 2 films (Your Name et Suzume)");

        ArrayList<Film> filmsParsons = Film.findByRealisateur(p2);
        Assertions.assertEquals(1, filmsParsons.size(), "Parsons doit avoir 1 film (Backrooms)");

        Personne pSansFilm = new Personne("Tarantino", "Quentin");
        pSansFilm.save();
        Assertions.assertTrue(Film.findByRealisateur(pSansFilm).isEmpty(), "Un réalisateur sans film doit retourner une liste vide");
    }

    @Test
    public void testSuppressionRealisateurAvecFilms() {
        Assertions.assertThrows(SQLException.class, () -> {
            p1.delete();
        }, "Impossible de supprimer un réalisateur tant qu'il a des films en base");
    }


    @AfterEach
    void tearDown() throws SQLException {
        Film.deleteTable();
        Personne.deleteTable();
    }
}