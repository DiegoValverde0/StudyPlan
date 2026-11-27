package com.upds.studyplan.data.remote;

import androidx.annotation.NonNull;

import com.upds.studyplan.data.entity.Estudiante;

/**
 * Gestor de autenticación preparado para Modo Local inmediato y futura integración con
 * Firebase Auth + Android Credential Manager (Google / Apple-iCloud) sin dependencias rotas.
 * // Implementa HU-00A y HU-00C
 */
public class AuthManager {

    public interface AuthCallback {
        void onSuccess(@NonNull Estudiante estudiante);

        void onCloudNotConfigured(@NonNull String proveedor);

        void onError(@NonNull String mensaje);
    }

    /**
     * Indica si el backend cloud (Firebase) está habilitado en la compilación actual.
     */
    public boolean isCloudAuthConfigured() {
        return false;
    }

    /**
     * Inicia sesión inmediatamente en Modo Invitado Local (Offline-First).
     * // Implementa HU-00A: Acceso inmediato en Modo Local
     */
    public void iniciarModoLocal(@NonNull String nombreEstudiante, @NonNull AuthCallback callback) {
        String nombreLimpio = nombreEstudiante.trim().isEmpty() ? "Estudiante" : nombreEstudiante.trim();
        callback.onSuccess(Estudiante.crearLocal(nombreLimpio));
    }

    /**
     * Punto de extensión para Google Sign-In vía Credential Manager cuando se agregue Firebase.
     * // Implementa HU-00A
     */
    public void iniciarConGoogle(@NonNull AuthCallback callback) {
        callback.onCloudNotConfigured(Estudiante.PROVEEDOR_GOOGLE);
    }

    /**
     * Punto de extensión para Apple / iCloud OAuth cuando se agregue Firebase.
     * // Implementa HU-00A
     */
    public void iniciarConApple(@NonNull AuthCallback callback) {
        callback.onCloudNotConfigured(Estudiante.PROVEEDOR_APPLE);
    }

    /**
     * Cierra la sesión actual de forma segura.
     * // Implementa HU-00C
     */
    public void cerrarSesion(@NonNull Runnable onComplete) {
        onComplete.run();
    }
}
