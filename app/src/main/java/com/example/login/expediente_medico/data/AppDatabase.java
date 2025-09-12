package com.example.login.expediente_medico.data;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

import com.example.login.expediente_medico.data.Doctor;
import com.example.login.expediente_medico.data.DoctorDao;
import com.example.login.expediente_medico.data.Paciente;
import com.example.login.expediente_medico.data.PacienteDao;
import com.example.login.expediente_medico.Usuario;
import com.example.login.expediente_medico.UsuarioDao;
import com.example.login.expediente_medico.data.Especialidad;
import com.example.login.expediente_medico.data.EspecialidadDao;
import com.example.login.expediente_medico.data.Consultorio;
import com.example.login.expediente_medico.data.ConsultorioDao;
import com.example.login.expediente_medico.data.Cita;
import com.example.login.expediente_medico.data.CitaDao;
import com.example.login.expediente_medico.data.RegistroMedico;
import com.example.login.expediente_medico.data.RegistroMedicoDao;
import com.example.login.expediente_medico.data.Organizacion;
import com.example.login.expediente_medico.data.OrganizacionDao;


// clase de base de datos principal de Room
@Database(
        entities = { Usuario.class, Doctor.class,
                Paciente.class , Especialidad.class,
                Consultorio.class, Cita.class,
                RegistroMedico.class, Organizacion.class},
        version = 6,
        exportSchema = false
)

public abstract class AppDatabase extends RoomDatabase {

    private static final String NOMBRE_BD = "nova_salud_db";
    private static AppDatabase INSTANCIA;

    /*
        Obtiene el DAO de Usuario
     */
    public abstract UsuarioDao usuarioDao();

    /*
        Obtiene el DAO de Doctor
     */
    public abstract DoctorDao doctorDao();

    /*
        Obtiene el DAO de paciente
     */
    public abstract PacienteDao pacienteDao();

    /*
        Obtiene el DAO de especialidad
     */
    public abstract EspecialidadDao especialidadDao();


    /*
        Obtiene el DAO de consultorios.
     */
    public abstract ConsultorioDao consultorioDao();

    /*
        Obtiene el DAO de citas
     */
    public abstract CitaDao citaDao();

    /*
        Obtiene el DAO de registro medico
     */
    public abstract RegistroMedicoDao registroMedicoDao();

    /*
        Obtiene el DAO de organización
     */
    public abstract OrganizacionDao organizacionDao();

    public static synchronized AppDatabase obtenerInstancia(Context contexto) {
        if (INSTANCIA == null) {
            INSTANCIA = Room.databaseBuilder(
                            contexto.getApplicationContext(),
                            AppDatabase.class,
                            NOMBRE_BD
                    )
                    .fallbackToDestructiveMigrationFrom(1, 2, 3)
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .build();
        }
        return INSTANCIA;
    }
}
