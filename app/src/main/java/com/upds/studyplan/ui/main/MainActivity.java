package com.upds.studyplan.ui.main;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavGraph;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.upds.studyplan.R;
import com.upds.studyplan.databinding.ActivityMainBinding;
import com.upds.studyplan.utils.SessionManager;

/**
 * Actividad principal contenedora del NavHostFragment y el BottomNavigationView.
 * // Implementa HU-04 (Menú de Navegación Inferior) y Flujo de Arranque del Documento 03
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        aplicarWindowInsets();
        configurarNavegacion(savedInstanceState == null);
    }

    private void aplicarWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });
    }

    /**
     * Configura NavController, destino inicial según SessionManager y visibilidad del BottomNav.
     * // Implementa HU-04 y control de barra inferior del Documento 03
     */
    private void configurarNavegacion(boolean esInicioNuevo) {
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment == null) {
            return;
        }
        NavController navController = navHostFragment.getNavController();

        if (esInicioNuevo || navController.getCurrentDestination() == null) {
            SessionManager sessionManager = new SessionManager(this);
            NavGraph navGraph = navController.getNavInflater().inflate(R.navigation.nav_graph);
            navGraph.setStartDestination(
                    sessionManager.haySesionActiva() ? R.id.nav_inicio : R.id.loginFragment
            );
            navController.setGraph(navGraph);
        }

        NavigationUI.setupWithNavController(binding.bottomNavigation, navController);

        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            int id = destination.getId();
            if (id == R.id.nav_inicio
                    && controller.getGraph().getStartDestinationId() != R.id.nav_inicio) {
                controller.getGraph().setStartDestination(R.id.nav_inicio);
            } else if (id == R.id.loginFragment
                    && controller.getGraph().getStartDestinationId() != R.id.loginFragment) {
                controller.getGraph().setStartDestination(R.id.loginFragment);
            }

            boolean mostrarBottomNav = id == R.id.nav_inicio
                    || id == R.id.nav_calendario
                    || id == R.id.nav_estadisticas
                    || id == R.id.nav_mas;
            binding.bottomNavigation.setVisibility(mostrarBottomNav ? View.VISIBLE : View.GONE);
        });
    }
}
