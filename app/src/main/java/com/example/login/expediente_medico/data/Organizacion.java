package com.example.login.expediente_medico.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.annotation.NonNull;

@Entity(tableName = "organizaciones")
public class Organizacion {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String correo;

    @NonNull
    public String nit;

    @NonNull
    public String contrasena;

    // Constructor
    public Organizacion(@NonNull String correo, @NonNull String nit, @NonNull String contrasena) {
        this.correo = correo;
        this.nit = nit;
        this.contrasena = contrasena;
    }

    // (Opcional) Getters y setters si los necesitas
    public int getId() { return id; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getNit() { return nit; }
    public void setNit(String nit) { this.nit = nit; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
}
