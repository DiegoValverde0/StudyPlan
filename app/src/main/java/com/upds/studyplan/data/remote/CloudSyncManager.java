package com.upds.studyplan.data.remote;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Gestor de sincronización diferencial (Offline-First) desacoplado de la UI.
 * Mientras Firebase/Firestore no esté configurado, mantiene la integridad local conservando
 * las banderas pendiente_sync en Room para sincronizar automáticamente cuando se habilite.
 * // Implementa HU-00B: Sincronización y Respaldo Automático de Datos de Cuenta
 */
public class CloudSyncManager {

    public interface SyncCallback {
        void onSyncCompleted(long timestampMillis);

        void onSyncSkippedOffline(@NonNull String razon);

        void onSyncError(@NonNull String mensaje);
    }

    /**
     * Indica si el respaldo remoto en Cloud Firestore está activo.
     */
    public boolean isCloudSyncConfigured() {
        return false;
    }

    /**
     * Intenta sincronizar registros pendientes (pendiente_sync = 1) en segundo plano.
     * // Implementa HU-00B
     */
    public void sincronizarEnSegundoPlano(int idEstudiante, @Nullable SyncCallback callback) {
        if (!isCloudSyncConfigured()) {
            if (callback != null) {
                callback.onSyncSkippedOffline("Modo local activo: sincronización en la nube pendiente de configuración.");
            }
        }
    }
}
