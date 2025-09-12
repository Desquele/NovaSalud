package com.example.login.expediente_medico.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.room.Query;

import java.util.List;

@Dao
public interface OrganizacionDao {

    // Insertar una organización
    @Insert
    void insertar(Organizacion organizacion);

    // Actualizar una organización
    @Update
    void actualizar(Organizacion organizacion);

    // Eliminar una organizacón
    @Delete
    void eliminar(Organizacion organizacion);

    // Obtener todas las organizaciones
    @Query("SELECT * FROM organizaciones")
    List<Organizacion> obtenerTodas();

    // Permite buscar por correo
    @Query("SELECT * FROM organizaciones WHERE correo = :correo LIMIT 1")
    Organizacion buscarPorCorreo(String correo);

    // Eliminar todas las organizaciones
    @Query("DELETE FROM organizaciones")
    void eliminarTodas();
}
