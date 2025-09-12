package com.example.login.expediente_medico.repository;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.login.expediente_medico.data.AppDatabase;
import com.example.login.expediente_medico.data.Organizacion;
import com.example.login.expediente_medico.data.OrganizacionDao;
import com.example.login.expediente_medico.servicio.ApiClient;
import com.example.login.expediente_medico.servicio.OrganizacionServicio;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrganizacionRepository {
    private OrganizacionDao organizacionDao;
    private Executor executor = Executors.newSingleThreadExecutor();
    private MutableLiveData<ResultadoRegistro> resultadoRegistro = new MutableLiveData<>();

    // API Service (Retrofit)
    private OrganizacionServicio apiService;

    public OrganizacionRepository(Application application) {
        AppDatabase db = AppDatabase.obtenerInstancia(application);
        organizacionDao = db.organizacionDao();
        apiService = ApiClient.getRetrofitInstance().create(OrganizacionServicio.class);
    }

    // Insertar y sincronizar
    public void insertar(final Organizacion organizacion, final RepositoryCallback callback) {
        executor.execute(() -> {
            boolean exitoLocal = false;
            try {
                // Verifica si el correo ya existe
                Organizacion existente = organizacionDao.buscarPorCorreo(organizacion.correo);
                if (existente != null) {
                    postResult(callback, ResultadoRegistro.CORREO_YA_EXISTE);
                    return;
                }

                organizacionDao.insertar(organizacion);
                postResult(callback, ResultadoRegistro.EXITO);
            } catch (Exception e) {
                exitoLocal = false;
            }
            postResult(callback, ResultadoRegistro.EXITO);

            // 2. Aquí preparamos la llamada a API, si tuvieras backend (opcional)
            /*
            if (exitoLocal) {
                Call<Void> call = apiService.registrarOrganizacion(organizacion);
                call.enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        boolean exitoApi = response.isSuccessful();
                        postResult(callback, exitoApi);
                    }
                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        postResult(callback, false);
                    }
                });
            }
            */
        });
    }

    // Permite postear resultado en el hilo principal
    private void postResult(RepositoryCallback callback, ResultadoRegistro resultado) {
        new Handler(Looper.getMainLooper()).post(() -> {
            resultadoRegistro.setValue(resultado);
            if (callback != null) callback.onComplete(resultado);
        });
    }

    // Interface para callback
    public interface RepositoryCallback {
        void onComplete(ResultadoRegistro resultado);
    }

    public LiveData<ResultadoRegistro> getResultadoRegistro() {
        return resultadoRegistro;
    }
}
