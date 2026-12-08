package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Personne {

    private int id;
    private String nom;
    private String prenom;

    public  Personne(String nom, String prenom) {
        this.id = -1;
        this.nom = nom;
        this.prenom = prenom;
    }

    public void save() throws SQLException {
        if (id == -1) {
            this.saveNew();
        }else{
            this.update();
        }
    }

    private void saveNew() throws SQLException {
        Connection conn=DBConnection.getConnection();
        String query="INSERT INTO Personne (nom, prenom) VALUES (?,?);";
        PreparedStatement prep = conn.prepareStatement(query,
                Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, nom);
        prep.setString(2, prenom);
        prep.executeUpdate();
        ResultSet rs = prep.getGeneratedKeys();
        int autoInc = -1;
        if (rs.next()) {
            autoInc = rs.getInt(1);
        }
        id=autoInc;
    }

    public int getId(){
        return id;
    }

    public void delete() throws SQLException {
        Connection conn=DBConnection.getConnection();
        String query="delete from Personne where id=?";
        PreparedStatement ps=conn.prepareStatement(query);
        ps.setInt(1,id);
        ps.executeUpdate();
        id=-1;
    }

    private void update() throws SQLException {
        Connection conn=DBConnection.getConnection();
        String SQLprep = "update Personne set nom=?, prenom=? where id=?;";
        PreparedStatement prep1 = conn.prepareStatement(SQLprep);
        prep1.setString(1, nom);
        prep1.setString(2, prenom);
        prep1.setInt(3, id);
        prep1.execute();
    }

    public static Personne findById(int id) throws SQLException {
        Connection connect = DBConnection.getConnection();
        String createString = "SELECT * FROM Personne WHERE ID = ?;";
        PreparedStatement prep;
        prep = connect.prepareStatement(createString);
        prep.setInt(1, id);
        prep.execute();
        ResultSet rs = prep.getResultSet();
        if (!rs.next()){
            return null;
        }
        Personne p=new Personne(rs.getString("nom"), rs.getString("prenom"));
        p.id=id;
        return p;
    }

    public static ArrayList<Personne> findByName(String name) throws SQLException {
        ArrayList<Personne> list;
        Connection connect = DBConnection.getConnection();
        String createString = "SELECT * FROM Personne WHERE NOM = ?;";
        PreparedStatement prep;
        prep = connect.prepareStatement(createString);
        prep.setString(1, name);
        prep.execute();
        ResultSet rs = prep.getResultSet();
        if (rs==null){
            list= null;
        }else{
            list = new ArrayList<>();
            while (rs.next()){
                list.add(new Personne(rs.getString("nom"), rs.getString("prenom")));
            }
        }
        return list;
    }

    public static ArrayList<Personne> findAll() throws SQLException {
        ArrayList<Personne> personnes = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        String query = "SELECT * FROM Personne";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.execute();
        ResultSet res = ps.getResultSet();
        // s'il y a un resultat
        while (res.next()) {
            String nom = res.getString("nom");
            String prenom = res.getString("prenom");
            int id = res.getInt("id");
            Personne p = new Personne(nom, prenom);
            p.id = id;
            personnes.add(p);
        }
        return personnes;
    }

    public static void createTable() throws SQLException {
        Personne.deleteTable();
        Connection conn = DBConnection.getConnection();
        String query="CREATE TABLE `Personne` (id INTEGER AUTO_INCREMENT,nom varchar(40) NOT NULL,prenom varchar(40) NOT NULL, PRIMARY KEY (ID))";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.execute();
    }

    public static void deleteTable() throws SQLException {
        Connection conn = DBConnection.getConnection();
        String query="DROP TABLE IF EXISTS Personne";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.execute();
    }

    public String toString(){
        return nom + " " + prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
}
