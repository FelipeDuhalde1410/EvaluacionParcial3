package cl.duoc.pataverde.dao;

import cl.duoc.pataverde.conexion.ConexionBD;
import cl.duoc.pataverde.model.Mascota;
import cl.duoc.pataverde.model.Perro;
import cl.duoc.pataverde.model.Gato;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MySQLPataVerdeDAO implements MascotaDAO {
    private static final String SQL_SELECT = "SELECT * FROM pataverde.mascota;";
    public static final String SQL_INSERT_PERRO = "insert into mascota (id_tipo, nombre, edad, peso, raza, vacunado, disponible_adopcion) values (1,?,?,?,?,?,?,?);";
    public static final String SQL_INSERT_GATO = "insert into mascota (id_tipo, nombre, edad, peso, vive_exterior) values (2,?,?,?,?,?);";
    public static final String SQL_UPDATE = "UPDATE mascota SET id_tipo = ?, nombre = ?, edad = ?, peso = ?, tarifa_peaje = ?, raza = ?, vacunado = ?, disponible_adopcion = ?, vive_exterior = ? WHERE id = ?;";
    private static final String SQL_DELETE = "DELETE FROM  pataverde.mascota WHERE = ?;";

    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException, SQLException {
        ArrayList<Mascota> mascota = new ArrayList<>();
        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SQL_SELECT);
        ) {
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                int tipo = rs.getInt("id_tipo");
                String nombre = rs.getString("nombre");
                int edad = rs.getInt("edad");
                int peso = (int) rs.getDouble("peso");
            }
        }
        return mascota;
    }


    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        String sql = (mascota instanceof Perro) ? MySQLPataVerdeDAO.SQL_INSERT_PERRO : SQL_INSERT_GATO;
        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(2, mascota.getNombre());
            ps.setInt(3, mascota.getEdad());
            ps.setDouble(4, mascota.getPeso());

            if (mascota instanceof Perro) {
                Perro perro = (Perro) mascota;
                ps.setString(5, perro.getRaza());
                ps.setBoolean(6, perro.isVacunado());
                ps.setBoolean(7, perro.isDisponibleAdopcion());
            } else {
                Gato gato = (Gato) mascota;
                ps.setBoolean(8, gato.isViveExterior());
            }
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("Error en el registro", e);
        }
    }


    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SQL_UPDATE);
        ) {
            ps.setString(2, mascota.getNombre());
            ps.setInt(3, mascota.getEdad());
            ps.setDouble(4, mascota.getPeso());
            if (mascota instanceof Perro) {
                ps.setInt(1, 1);
                Perro perro = (Perro) mascota;
                ps.setString(2, perro.getNombre());
                ps.setInt(3, perro.getEdad());
                ps.setDouble(4, perro.getPeso());
                ps.setString(5, perro.getRaza());
                ps.setBoolean(6, perro.isVacunado());
                ps.setBoolean(7, perro.isDisponibleAdopcion());
                ps.setNull(8, Types.BOOLEAN);
            } else {
                Gato gato = (Gato) mascota;
                ps.setInt(1, 2);
                ps.setString(2, gato.getNombre());
                ps.setInt(3, gato.getEdad());
                ps.setDouble(4, gato.getPeso());
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.BOOLEAN);
                ps.setNull(7, Types.BOOLEAN);
                ps.setBoolean(8, gato.isViveExterior());

            }
            ps.setInt(9, mascota.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar", e);
        }

    }


    @Override
    public void eliminar(int id) throws PersistenciaException {
        try (
                Connection con = ConexionBD.getConnection();
                PreparedStatement ps = con.prepareStatement(SQL_DELETE);
        ) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error en la eliminación", e);
        }
    }
}