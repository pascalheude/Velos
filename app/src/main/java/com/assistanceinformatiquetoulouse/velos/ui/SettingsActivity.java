package com.assistanceinformatiquetoulouse.velos.ui;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import com.assistanceinformatiquetoulouse.velos.R;
import com.assistanceinformatiquetoulouse.velos.VelosApplication;
import com.assistanceinformatiquetoulouse.velos.params.AppParameters;

import java.io.IOException;

public final class SettingsActivity extends Activity {
    private EditText frequencyInput;
    private EditText warningTimeInput;
    private EditText maxSpeedInput;
    private EditText corridorInput;
    private EditText maintainTimeInput;
    private Switch standbySwitch;
    private Button saveButton;
    private AppParameters initialParameters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        frequencyInput = findViewById(R.id.frequency_input);
        warningTimeInput = findViewById(R.id.warning_time_input);
        maxSpeedInput = findViewById(R.id.max_speed_input);
        corridorInput = findViewById(R.id.corridor_input);
        maintainTimeInput = findViewById(R.id.maintain_time_input);
        standbySwitch = findViewById(R.id.standby_switch);
        saveButton = findViewById(R.id.save_button);
        Button cancelButton = findViewById(R.id.cancel_button);
        initialParameters = ((VelosApplication) getApplication()).getParameters();
        frequencyInput.setText(String.valueOf(initialParameters.getFrequencyHz()));
        warningTimeInput.setText(String.valueOf(initialParameters.getWarningSeconds()));
        maxSpeedInput.setText(String.valueOf(initialParameters.getMaxSpeedKmh()));
        corridorInput.setText(String.valueOf(initialParameters.getCorridorMeters()));
        maintainTimeInput.setText(String.valueOf(initialParameters.getMaintainSeconds()));
        standbySwitch.setChecked(initialParameters.getScreenStandby());
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                updateSaveState();
            }
        };
        frequencyInput.addTextChangedListener(watcher);
        warningTimeInput.addTextChangedListener(watcher);
        maxSpeedInput.addTextChangedListener(watcher);
        corridorInput.addTextChangedListener(watcher);
        maintainTimeInput.addTextChangedListener(watcher);
        standbySwitch.addTextChangedListener(watcher);
        // REQ_APP_2.2.2_008
        cancelButton.setOnClickListener(view -> finish());
        // REQ_APP_2.2.2_009
        saveButton.setOnClickListener(view -> saveParameters());
        updateSaveState();
    }

    private void updateSaveState() {
        boolean modified = !frequencyInput.getText().toString().equals(String.valueOf(initialParameters.getFrequencyHz()))
                || !warningTimeInput.getText().toString().equals(String.valueOf(initialParameters.getWarningSeconds()))
                || !maxSpeedInput.getText().toString().equals(String.valueOf(initialParameters.getMaxSpeedKmh()))
                || !corridorInput.getText().toString().equals(String.valueOf(initialParameters.getCorridorMeters()))
                || !maintainTimeInput.getText().toString().equals(String.valueOf(initialParameters.getMaintainSeconds()))
                || (!standbySwitch.isChecked() ^ initialParameters.getScreenStandby());
        saveButton.setEnabled(modified);
    }

    // REQ_APP_2.2.2_007
    private void saveParameters() {
        try {
            AppParameters parameters = new AppParameters(
                    Integer.parseInt(frequencyInput.getText().toString().trim()),
                    Integer.parseInt(warningTimeInput.getText().toString().trim()),
                    Integer.parseInt(maxSpeedInput.getText().toString().trim()),
                    Integer.parseInt(corridorInput.getText().toString().trim()),
                    Integer.parseInt(maintainTimeInput.getText().toString().trim()),
                    standbySwitch.isChecked());
            if (!parameters.isValid()) {
                Toast.makeText(this, "Paramètres invalides", Toast.LENGTH_LONG).show();
                return;
            }
            ((VelosApplication) getApplication()).saveParameters(parameters);
            finish();
        } catch (NumberFormatException exception) {
            Toast.makeText(this, "Paramètres invalides", Toast.LENGTH_LONG).show();
        } catch (IOException exception) {
            Toast.makeText(this, "Impossible d’enregistrer les paramètres", Toast.LENGTH_LONG).show();
        }
    }
}
