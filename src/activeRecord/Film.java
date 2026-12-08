package activeRecord;

import java.sql.*;
import java.util.ArrayList;

public class Film {

    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne real) {
        this.titre = titre;
        this.id_real = real.getId();
        this.id = -1;
    }

    private Film(String titre, int id, int id_real) {
        this.titre = titre;
        this.id = id;
        this.id_real = id_real;
    }

    public static Film findById(int id) throws SQLException {
        Connection connect = DBConnection.getConnection();
        String createString = "SELECT * FROM Film WHERE ID = ?;";
        PreparedStatement prep;
        prep = connect.prepareStatement(createString);
        prep.setInt(1, id);
        prep.execute();
        ResultSet rs = prep.getResultSet();
        if (!rs.next()){
            return null;
        }
        Film f=new Film(rs.getString("titre"), rs.getInt("id"), rs.getInt("id_real"));
        return f;
    }

    public Personne getRealisateur() throws SQLException {
        return Personne.findById(this.id_real);
    }

    public static void createTable() throws SQLException {
        Film.deleteTable();
        Connection conn = DBConnection.getConnection();
        String query= "CREATE TABLE `Film` (`id` int(11) AUTO_INCREMENT, `titre` varchar(40) NOT NULL, `id_real` int(11) DEFAULT NULL, PRIMARY KEY (`id`), FOREIGN KEY (`id_real`) REFERENCES Personne(`id`)) ENGINE=InnoDB DEFAULT CHARSET=latin1;";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.execute();
    }

    public static void deleteTable() throws SQLException {
        Connection conn = DBConnection.getConnection();
        String query="DROP TABLE IF EXISTS Film";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.execute();
    }

    public void delete() throws SQLException {
        Connection conn=DBConnection.getConnection();
        String query="delete from Film where id=?";
        PreparedStatement ps=conn.prepareStatement(query);
        ps.setInt(1,id);
        ps.executeUpdate();
        id=-1;
    }

    private void update() throws SQLException {
        Connection conn=DBConnection.getConnection();
        String SQLprep = "update Film set titre=?, id_real=? where id=?;";
        PreparedStatement prep1 = conn.prepareStatement(SQLprep);
        prep1.setString(1, titre);
        prep1.setInt(2, id_real);
        prep1.setInt(3, id);
        prep1.execute();
    }

    private void saveNew() throws SQLException {
        Connection conn=DBConnection.getConnection();
        String query="INSERT INTO Film (titre, id_real) VALUES (?,?);";
        PreparedStatement prep = conn.prepareStatement(query,
                Statement.RETURN_GENERATED_KEYS);
        prep.setString(1, titre);
        prep.setInt(2, id_real);
        prep.executeUpdate();
        ResultSet rs = prep.getGeneratedKeys();
        int autoInc = -1;
        if (rs.next()) {
            autoInc = rs.getInt(1);
        }
        id=autoInc;
    }

    public void save() throws SQLException, RealisateurAbsentException{
        if (id_real==-1){
            throw new RealisateurAbsentException("Aucun réalisateur trouvé");
        }
        if (id == -1) {
            this.saveNew();
        }else{
            this.update();
        }
    }

    public static ArrayList<Film> findByRealisateur(Personne p) throws SQLException {
        ArrayList<Film> films=new ArrayList<Film>();
        Connection connect = DBConnection.getConnection();
        String createString = "SELECT * FROM Film WHERE ID_REAL = ?;";
        PreparedStatement prep;
        prep = connect.prepareStatement(createString);
        prep.setInt(1, p.getId());
        prep.execute();
        ResultSet rs = prep.getResultSet();
        while(rs.next()){
            films.add(new Film(rs.getString("titre"), rs.getInt("id"), p.getId()));
        }
        return films;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }
}
