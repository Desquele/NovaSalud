package com.example.login.expediente_medico.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.login.expediente_medico.data.Organizacion;
import com.example.login.expediente_medico.repository.OrganizacionRepository;
import com.example.login.expediente_medico.repository.ResultadoRegistro;

// Esta clase es el ViewModel para manejar la lógica de registro de organizaciones,
// y sirve de intermediario entre la UI (Activity) y el Repository
public class OrganizacionViewModel extends AndroidViewModel{
    private OrganizacionRepository repository;

    // MutableLiveData para mostrar resultado en la UI
    private MutableLiveData<ResultadoRegistro> resultadoRegistro = new MutableLiveData<>();

    // Constructor que recibe el contexto de la aplicación (requerido por AndroidViewModel)
    public OrganizacionViewModel(@NonNull Application application) {
        super(application);
        repository = new OrganizacionRepository(application);
    }

    // Método para registrar (insertar) una organización usando el Repository
    public void registrarOrganizacion(Organizacion organizacion) {
        repository.insertar(organizacion, resultado -> resultadoRegistro.postValue(resultado));
    }

    // Método que expone un LiveData para saber si el registro fue exitoso
    // Se puede observar desde la Activity para mostrar mensajes o navegar
    public LiveData<ResultadoRegistro> getResultadoRegistro() {
        return resultadoRegistro;
    }

}
