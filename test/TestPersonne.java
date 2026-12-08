import activeRecord.DBConnection;
import activeRecord.Personne;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;

public class TestPersonne {

    Personne p1;
    Personne p2;
    Personne p3;


    @BeforeEach
    void setUp() throws SQLException {
        Personne.createTable();
        p1=new Personne("Spielberg","Steven");
        p2=new Personne("Scott","Ridley");
        p3=new Personne("Kubrick","Stanley");

        p1.save();
        p2.save();
        p3.save();
    }

    @Test
    public void testInitialisationEtFindAll() throws SQLException {
        Assertions.assertEquals(1, p1.getId(), "L'ID de Spielberg devrait être 1");
        Assertions.assertEquals(2, p2.getId(), "L'ID de Scott devrait être 2");
        Assertions.assertEquals(3, p3.getId(), "L'ID de Kubrick devrait être 3");

        ArrayList<Personne> liste = Personne.findAll();
        Assertions.assertEquals(3, liste.size(), "La table devrait contenir 3 personnes");
    }

    // 8.5 (Cas 1) : Insertion d'une nouvelle personne (id == -1) et récupération de l'ID
    @Test
    public void testSaveNew() throws SQLException {
        Personne p4 = new Personne("Nolan", "Christopher");
        Assertions.assertEquals(-1, p4.getId(), "Avant save(), l'ID doit être -1");

        p4.save();

        Assertions.assertEquals(4, p4.getId(), "L'ID auto-incrémenté devrait être 4");

        Personne pRecup = Personne.findById(4);
        Assertions.assertNotNull(pRecup, "La personne ajoutée doit exister en base");
        Assertions.assertEquals("Nolan", pRecup.getNom());
        Assertions.assertEquals("Christopher", pRecup.getPrenom());
    }

    // 8.5 (Cas 2) : Mise à jour d'une personne existante (id != -1)
    @Test
    public void testSaveUpdate() throws SQLException {
        // On modifie p1 (qui a déjà l'ID 1)
        p1.setNom("Lucas");
        p1.setPrenom("George");
        p1.save();

        // L'ID ne doit pas changer, et aucune nouvelle ligne ne doit être créée
        Assertions.assertEquals(1, p1.getId(), "L'ID ne doit pas changer lors d'un update");
        Assertions.assertEquals(3, Personne.findAll().size(), "Le nombre total de lignes doit rester 3");

        // Vérification en base
        Personne pModifie = Personne.findById(1);
        Assertions.assertEquals("Lucas", pModifie.getNom(), "Le nom devrait être mis à jour en base");
        Assertions.assertEquals("George", pModifie.getPrenom(), "Le prénom devrait être mis à jour en base");
    }

    // 8.4 : Suppression d'une personne et remise à -1 de son ID
    @Test
    public void testDelete() throws SQLException {
        p2.delete();

        // Vérification de la remise à -1 de l'objet Java
        Assertions.assertEquals(-1, p2.getId(), "L'ID de l'objet supprimé doit repasser à -1");

        // Vérification en base de données
        Assertions.assertNull(Personne.findById(2), "Ridley Scott ne doit plus être trouvable par son ancien ID");
        Assertions.assertEquals(2, Personne.findAll().size(), "Il ne doit rester que 2 personnes en base");
    }

    // Test bonus : Réinsertion d'une personne fraîchement supprimée
    @Test
    public void testDeletePuisReSave() throws SQLException {
        p1.delete(); // ID repasse à -1
        p1.save();   // Doit être réinséré comme une nouvelle ligne (ID 4)

        Assertions.assertEquals(4, p1.getId(), "La personne réinsérée doit obtenir le nouvel ID auto-incrémenté (4)");
        Assertions.assertEquals(3, Personne.findAll().size());
    }

    @AfterEach
    void tearDown() throws SQLException {
        Personne.deleteTable();
    }
}
