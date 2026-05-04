package io.github.cdp122.app_horario;

import android.app.Application;
import io.github.cdp122.app_horario.di.DependencyContainer;

public class HorarioApp extends Application {
    private DependencyContainer dependencyContainer;

    @Override
    public void onCreate() {
        super.onCreate();
        dependencyContainer = new DependencyContainer(this);
    }

    public void resetDependencyContainer() {
        dependencyContainer = new DependencyContainer(this);
    }

    public DependencyContainer getDependencyContainer() {
        return dependencyContainer;
    }
}
