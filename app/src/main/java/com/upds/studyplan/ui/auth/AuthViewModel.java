package com.upds.studyplan.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.upds.studyplan.R;
import com.upds.studyplan.data.entity.Estudiante;
import com.upds.studyplan.data.remote.AuthManager;
import com.upds.studyplan.data.repository.StudyRepository;

/**
 * ViewModel encargado de coordinar el inicio de sesión local y los puntos de entrada OAuth.
 * // Implementa HU-00A: Inicio de Sesión y Acceso en Modo Local
 */
public class AuthViewModel extends AndroidViewModel {

    private final StudyRepository repository;
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> autenticacionExitosa = new MutableLiveData<>(false);
    private final MutableLiveData<String> mensajeEstado = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        this.repository = StudyRepository.getInstance(application);
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<Boolean> getAutenticacionExitosa() {
        return autenticacionExitosa;
    }

    public LiveData<String> getMensajeEstado() {
        return mensajeEstado;
    }

    public void limpiarMensajeEstado() {
        mensajeEstado.setValue(null);
    }

    public void consumirAutenticacionExitosa() {
        autenticacionExitosa.setValue(false);
    }

    /**
     * Inicia sesión en Modo Local creando el perfil inicial, materias semilla y meta semanal.
     * // Implementa HU-00A
     */
    public void iniciarModoLocal() {
        if (Boolean.TRUE.equals(cargando.getValue())) {
            return;
        }
        cargando.setValue(true);
        String nombreDefault = getApplication().getString(R.string.estudiante_local_default);
        repository.getAuthManager().iniciarModoLocal(nombreDefault, crearAuthCallback());
    }

    /**
     * Intenta iniciar sesión con Google (informa estado cuando Firebase aún no está conectado).
     * // Implementa HU-00A
     */
    public void iniciarConGoogle() {
        repository.getAuthManager().iniciarConGoogle(crearAuthCallback());
    }

    /**
     * Intenta iniciar sesión con Apple / iCloud (informa estado cuando Firebase aún no está conectado).
     * // Implementa HU-00A
     */
    public void iniciarConApple() {
        repository.getAuthManager().iniciarConApple(crearAuthCallback());
    }

    private AuthManager.AuthCallback crearAuthCallback() {
        return new AuthManager.AuthCallback() {
            @Override
            public void onSuccess(@NonNull Estudiante estudiante) {
                repository.registrarPerfilYPrepararDatos(estudiante, guardado -> {
                    cargando.setValue(false);
                    autenticacionExitosa.setValue(true);
                });
            }

            @Override
            public void onCloudNotConfigured(@NonNull String proveedor) {
                cargando.setValue(false);
                mensajeEstado.setValue(getApplication().getString(R.string.auth_cloud_no_configurado));
            }

            @Override
            public void onError(@NonNull String mensaje) {
                cargando.setValue(false);
                mensajeEstado.setValue(mensaje);
            }
        };
    }
}
