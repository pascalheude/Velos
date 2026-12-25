package com.pascalheude.velos;

import android.app.Application;

import com.pascalheude.velos.params.AppParameters;
import com.pascalheude.velos.params.ParameterStore;
import com.pascalheude.velos.repo.RadarRepository;

import java.io.IOException;

public final class VelosApplication extends Application {
    private RadarRepository radarRepository;
    private ParameterStore parameterStore;
    private AppParameters parameters;

    @Override
    public void onCreate() {
        super.onCreate();
        radarRepository = new RadarRepository();
        parameterStore = new ParameterStore(this);
        parameters = parameterStore.load();
        radarRepository.loadFromDatabase(this);
    }

    public RadarRepository getRadarRepository() {
        return radarRepository;
    }

    public AppParameters getParameters() {
        return parameters;
    }

    public void saveParameters(AppParameters newParameters) throws IOException {
        parameterStore.save(newParameters);
        parameters = newParameters;
    }
}
