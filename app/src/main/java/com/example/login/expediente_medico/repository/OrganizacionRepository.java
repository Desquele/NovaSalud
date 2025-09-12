package com.example.login.expediente_medico.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.login.expediente_medico.data.AppDatabase;
import com.example.login.expediente_medico.data.Organizacion;
import com.example.login.expediente_medico.data.OrganizacionDao;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class OrganizacionRepository {
    private OrganizacionDao organizacionDao;
    private Executor executor = Executors.newSingleThreadExecutor();

    public OrganizacionRepository(Application application) {
        AppDatabase db = AppDatabase.obtenerInstancia(application);
        organizacionDao = db.organizacionDao();
    }

    // Registro local (Room)
    public void insertar(final Organizacion organizacion, final RepositoryCallback callback) {
        executor.execute(() -> {
            try {
                // 1. Buscar si ya existe una organización con ese correo
                Organizacion existente = organizacionDao.buscarPorCorreo(organizacion.getCorreo());
                if (existente != null) {
                    // Ya existe, NO insertamos y devolvemos false (o podrías devolver otro valor especial)
                    callback.onComplete(ResultadoRegistro.CORREO_YA_EXISTE);
                    return;
                }

                // 2. Si NO existe, insertamos y devolvemos true
                organizacionDao.insertar(organizacion);
                callback.onComplete(ResultadoRegistro.EXITO);

            } catch (Exception e) {
                // Ocurrió un error
                callback.onComplete(ResultadoRegistro.ERROR);
            }
        });
    }


    // Interface para callback
    public interface RepositoryCallback {
        void onComplete(ResultadoRegistro resultado);
    }


}



