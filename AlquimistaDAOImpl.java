package cl.duoc.amestris.registro_transmutaciones_amestris.dao;

import cl.duoc.amestris.registro_transmutaciones_amestris.conexion.ConexionBD;
import cl.duoc.amestris.registro_transmutaciones_amestris.model.Alquimista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlquimistaDAOImpl implements AlquimistaDAO{
    @Override
    public List<Alquimista> obtenerTodos() throws ValidAmestrisException {
        String sql = """
                SELECT codigo_alquimista, nombre_completo, rango
                FROM alquimista
                ORDER BY codigo_alquimista
                """;
        List<Alquimista> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                Alquimista alquimista = new Alquimista(
                        rs.getString("codigo_alquimista"),
                        rs.getString("nombre_completo"),
                        rs.getString("rango")
                );
                lista.add(alquimista);
            }
            return lista;
        } catch (SQLException e){
            throw new ValidAmestrisException("Error al obtener la lista de alquimistas.", e);
        }
    }

    @Override
    public void insertar(Alquimista alquimista) throws ValidAmestrisException {
        if (existeAlquimista(alquimista.getCodigoAlquimista())){
            throw new ValidAmestrisException("Ya existe un alquimista registrado con el codigo "+ alquimista.getCodigoAlquimista() + ".");
        }

        String sql = """
                INSERT INTO alquimista (codigo_alquimista, nombre_completo, rango) 
                VALUES (?, ?, ?)
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, alquimista.getCodigoAlquimista());
            ps.setString(2, alquimista.getNombreCompleto());
            ps.setString(3, alquimista.getRango());
            ps.executeUpdate();
        } catch (SQLException e){
            throw new ValidAmestrisException("No fue posible registrar el alquimista en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Alquimista alquimista) throws ValidAmestrisException {
        String sql = """
            UPDATE alquimista
            SET nombre_completo = ?, rango = ?
            WHERE codigo_alquimista = ?
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, alquimista.getNombreCompleto());
            ps.setString(2, alquimista.getRango());
            ps.setString(3, alquimista.getCodigoAlquimista());

            int filas = ps.executeUpdate();
            if (filas == 0){
                throw new ValidAmestrisException("No se encontro el alquimista con codigo " + alquimista.getCodigoAlquimista() + " para actualizar.");
            }
        } catch (SQLException e){
            throw new ValidAmestrisException("No fue posible actualizar los datos del alquimista.", e);
        }
    }

    @Override
    public void eliminar(String codigoAlquimista) throws ValidAmestrisException {
        if (tieneOperacionesAsociadas(codigoAlquimista)){
            throw new ValidAmestrisException("No se puede eliminar el alquimista "+ codigoAlquimista +" porque tiene operaciones alquimicas asociadas.");
        }

        String sql = """
                DELETE FROM alquimista WHERE codigo_alquimista =?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, codigoAlquimista);

            int filas = ps.executeUpdate();
            if (filas == 0){
                throw new ValidAmestrisException("No se encontro el alquimista con codigo "+ codigoAlquimista + " para eliminar.");
            }
        } catch (SQLException e){
            throw new ValidAmestrisException("No fue posible eliminar el alquimista de la base de datos.", e);
        }
    }

    private boolean existeAlquimista(String codigoAlquimista) throws ValidAmestrisException{
        String sql = """
                SELECT COUNT(*)
                FROM alquimista 
                WHERE codigo_alquimista = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, codigoAlquimista);
            try (ResultSet rs = ps.executeQuery()){
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e){
            throw new ValidAmestrisException("No fue posible verificar el codigo del alquimista.", e);
        }
    }

    private boolean tieneOperacionesAsociadas(String codigoAlquimista) throws ValidAmestrisException {
        String sql = """
                SELECT COUNT(*) 
                FROM transmutacion 
                WHERE codigo_alquimista = ?
                """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, codigoAlquimista);
            try (ResultSet rs = ps.executeQuery()){
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e){
            throw new ValidAmestrisException("No fue posible verificar las operaciones asociadas al alquimista.", e);
        }
    }
}
