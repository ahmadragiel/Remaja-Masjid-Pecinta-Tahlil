package id.rmpt.mobile.ui.activity;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteConstraintException;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.ToggleButton;

import id.rmpt.mobile.utils.DateFormats;
import id.rmpt.mobile.utils.Ui;
import id.rmpt.mobile.R;
import id.rmpt.mobile.data.DatabaseHelper;
import id.rmpt.mobile.model.ChoiceItem;
import id.rmpt.mobile.model.FieldSpec;
import id.rmpt.mobile.model.ModuleSpec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RecordFormActivity extends Activity {
    private static final String STATE_VALUES = "form_values";

    private DatabaseHelper database;
    private ModuleSpec module;
    private long recordId;
    private ScrollView formScroll;
    private LinearLayout fieldsContainer;
    private TextView formError;
    private Button saveButton;
    private boolean saving;

    private final Map<String, View> fieldViews = new HashMap<>();
    private final Map<String, Spinner> spinnerViews = new HashMap<>();
    private final Map<String, ToggleButton> toggleViews = new HashMap<>();
    private final Map<String, CheckBox> checkboxViews = new HashMap<>();
    private final Map<String, RadioGroup> radioGroupViews = new HashMap<>();
    private final Map<String, TextView> errorViews = new HashMap<>();
    private final Map<String, String> pendingValues = new HashMap<>();
    private ContentValues existingValues;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_form);

        String moduleKey = getIntent().getStringExtra(DetailDataActivity.EXTRA_MODULE);
        if (moduleKey == null) moduleKey = getIntent().getStringExtra("module");
        module = ModuleSpec.find(moduleKey == null ? "" : moduleKey);
        recordId = getIntent().getLongExtra(DetailDataActivity.EXTRA_RECORD_ID, 0);
        if (module == null) {
            Ui.toast(this, getString(R.string.module_not_found));
            finish();
            return;
        }

        database = new DatabaseHelper(this);
        formScroll = findViewById(R.id.formScroll);
        fieldsContainer = findViewById(R.id.formFieldsContainer);
        formError = findViewById(R.id.tvFormError);
        saveButton = findViewById(R.id.btnSave);

        existingValues = recordId > 0 ? database.getRecord(module.key, recordId) : new ContentValues();
        if (recordId > 0 && existingValues == null) {
            Ui.toast(this, "Data tidak ditemukan. Mungkin sudah dihapus.");
            finish();
            return;
        }
        if (savedInstanceState != null) {
            Object restored = savedInstanceState.getSerializable(STATE_VALUES);
            if (restored instanceof HashMap) {
                //noinspection unchecked
                pendingValues.putAll((HashMap<String, String>) restored);
            }
        }

        String action = recordId > 0 ? "Ubah " : "Tambah ";
        ((TextView) findViewById(R.id.tvFormTitle)).setText(action + module.shortTitle);
        ((TextView) findViewById(R.id.tvFormSubtitle)).setText(module.description);
        saveButton.setText(recordId > 0 ? "Simpan perubahan" : "Simpan data");

        if (pendingValues.isEmpty()) {
            for (FieldSpec field : module.fields) {
                String value = existingValues == null ? null : existingValues.getAsString(field.key);
                if (value != null) pendingValues.put(field.key, value);
            }
        }

        for (FieldSpec field : module.fields) addField(field);

        findViewById(R.id.btnFormBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnCancel).setOnClickListener(view -> finish());
        saveButton.setOnClickListener(view -> save());
        Ui.clearInitialFocus(this);
    }

    private void addField(final FieldSpec field) {
        int layoutRes;
        if (isCheckboxField(field)) {
            layoutRes = R.layout.form_field_checkbox;
        } else if (isStatusToggle(field)) {
            layoutRes = R.layout.form_field_toggle;
        } else if (isRadioChoice(field)) {
            layoutRes = R.layout.form_field_radio;
        } else if (field.type == FieldSpec.Type.CHOICE) {
            layoutRes = R.layout.form_field_choice;
        } else {
            layoutRes = R.layout.form_field_text;
        }

        View row = getLayoutInflater().inflate(layoutRes, fieldsContainer, false);
        TextView label = row.findViewById(R.id.tvFieldLabel);
        label.setText(field.label + (field.required ? " *" : ""));
        TextView note = row.findViewById(R.id.tvFieldNote);
        TextView error = row.findViewById(R.id.tvFieldError);
        errorViews.put(field.key, error);

        final View input;
        if (isCheckboxField(field)) {
            label.setVisibility(View.GONE);
            input = buildCheckboxField(field, row);
            label.setLabelFor(input.getId());
        } else if (isStatusToggle(field)) {
            input = buildStatusToggle(field, row);
        } else if (isRadioChoice(field)) {
            input = buildRadioChoice(field, row);
        } else if (field.type == FieldSpec.Type.CHOICE) {
            input = buildChoiceField(field, row);
        } else {
            input = buildEditField(field, row);
            label.setLabelFor(input.getId());
        }

        fieldsContainer.addView(row);
        fieldViews.put(field.key, input);

        if (field.helper != null && !field.helper.trim().isEmpty() && note != null) {
            note.setText(field.helper);
            note.setTextColor(Ui.color(this, R.color.rmpt_text_secondary));
            note.setVisibility(View.VISIBLE);
        }

        if (field.type == FieldSpec.Type.CHOICE && field.required
                && field.choiceSource != null && !input.isEnabled() && note != null) {
            note.setText(referenceEmptyMessage(field.choiceSource));
            note.setTextColor(Ui.color(this, R.color.rmpt_warning));
            note.setVisibility(View.VISIBLE);
        }
    }

    private boolean isCheckboxField(FieldSpec field) {
        return field.type == FieldSpec.Type.BOOLEAN;
    }

    private View buildCheckboxField(final FieldSpec field, View row) {
        CheckBox checkbox = row.findViewById(R.id.cbField);
        checkbox.setId(View.generateViewId());
        checkbox.setText(field.label);
        String existing = pendingValues.get(field.key);
        checkbox.setChecked("1".equals(existing) || "true".equalsIgnoreCase(existing));
        checkbox.setOnCheckedChangeListener((button, checked) -> clearError(field));
        checkboxViews.put(field.key, checkbox);
        return checkbox;
    }

    private View buildEditField(final FieldSpec field, View row) {
        final EditText edit = row.findViewById(R.id.etFieldValue);
        edit.setId(View.generateViewId());
        edit.setHint(hintFor(field));

        if (field.type == FieldSpec.Type.MULTILINE) {
            edit.setSingleLine(false);
            edit.setMinLines(3);
            edit.setMaxLines(6);
            edit.setGravity(Gravity.TOP | Gravity.START);
            edit.setInputType(InputType.TYPE_CLASS_TEXT
                    | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                    | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            edit.setMinHeight(Ui.dp(this, 96));
            edit.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            edit.setSingleLine(true);
        }

        if (field.type == FieldSpec.Type.PHONE) {
            edit.setInputType(InputType.TYPE_CLASS_PHONE);
        } else if (field.type == FieldSpec.Type.NUMBER) {
            edit.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        } else if (field.type == FieldSpec.Type.DATE || field.type == FieldSpec.Type.TIME) {
            edit.setFocusable(false);
            edit.setCursorVisible(false);
            edit.setClickable(true);
            edit.setLongClickable(false);
            edit.setInputType(InputType.TYPE_NULL);
            edit.setCompoundDrawablePadding(Ui.dp(this, 8));
            edit.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0,
                    field.type == FieldSpec.Type.DATE ? R.drawable.ic_calendar : R.drawable.ic_clock, 0);
            edit.setCompoundDrawableTintList(ColorStateList.valueOf(
                    Ui.color(this, R.color.rmpt_text_secondary)));
            edit.setOnClickListener(view -> {
                if (field.type == FieldSpec.Type.DATE) showDatePicker(edit);
                else showTimePicker(edit);
            });
        } else if (field.type == FieldSpec.Type.TEXT) {
            edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }

        String value = pendingValues.get(field.key);
        if (value != null) {
            edit.setText(value);
        } else if (field.type == FieldSpec.Type.DATE) {
            edit.setText(DateFormats.todayIso());
        } else if (field.type == FieldSpec.Type.TIME) {
            edit.setText(currentTime());
        }
        if (field.type == FieldSpec.Type.DATE) updateDateDescription(edit);
        if (field.type == FieldSpec.Type.TIME) updateTimeDescription(edit);

        edit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearError(field);
                if (field.type == FieldSpec.Type.DATE) updateDateDescription(edit);
                if (field.type == FieldSpec.Type.TIME) updateTimeDescription(edit);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        return edit;
    }

    private boolean isStatusToggle(FieldSpec field) {
        return "anggota".equals(module.key) && "status".equals(field.key);
    }

    private boolean isRadioChoice(FieldSpec field) {
        if ("peserta".equals(module.key) && "status_kehadiran".equals(field.key)) return true;
        return "keuangan".equals(module.key) && "jenis".equals(field.key);
    }

    private boolean isEditingPanitiaMember(FieldSpec field) {
        return recordId > 0 && "panitia".equals(module.key)
                && "anggota_id".equals(field.key) && "anggota".equals(field.choiceSource);
    }

    private View buildStatusToggle(final FieldSpec field, View row) {
        ToggleButton toggle = row.findViewById(R.id.toggleField);
        toggle.setId(View.generateViewId());

        String existing = pendingValues.get(field.key);
        boolean active = existing == null || !"Nonaktif".equalsIgnoreCase(existing);
        toggle.setChecked(active);
        toggle.setText(active ? "Aktif" : "Nonaktif");
        updateStatusDescription(toggle);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            updateStatusDescription(toggle);
            clearError(field);
        });
        toggleViews.put(field.key, toggle);
        return toggle;
    }

    private void updateStatusDescription(ToggleButton toggle) {
        toggle.setContentDescription("Status anggota. "
                + (toggle.isChecked() ? "Aktif" : "Nonaktif")
                + ". Ketuk untuk mengubah status.");
    }

    private View buildRadioChoice(final FieldSpec field, View row) {
        LinearLayout shell = row.findViewById(R.id.fieldShell);
        RadioGroup group = row.findViewById(R.id.rgField);
        group.setId(View.generateViewId());
        String existing = pendingValues.get(field.key);
        if (field.options != null) {
            for (String option : field.options) {
                RadioButton radio = new RadioButton(this);
                radio.setId(View.generateViewId());
                radio.setText(option);
                radio.setTag(option);
                radio.setTextSize(TypedValue.COMPLEX_UNIT_SP, Ui.sp(this, R.dimen.text_body));
                radio.setTextColor(Ui.color(this, R.color.rmpt_text_primary));
                radio.setMinHeight(Ui.dp(this, 44));
                radio.setButtonTintList(ColorStateList.valueOf(
                        Ui.color(this, R.color.rmpt_green)));
                if (option.equals(existing)) radio.setChecked(true);
                group.addView(radio, new RadioGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }
        if (group.getCheckedRadioButtonId() == -1
                && "keuangan".equals(module.key) && "jenis".equals(field.key)
                && group.getChildCount() > 0) {
            ((RadioButton) group.getChildAt(0)).setChecked(true);
        }

        radioGroupViews.put(field.key, group);
        updateRadioDescription(shell, field, group);
        group.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            updateRadioDescription(shell, field, radioGroup);
            clearError(field);
        });
        return shell;
    }

    private void updateRadioDescription(View shell, FieldSpec field, RadioGroup group) {
        String selected = "belum dipilih";
        int checkedId = group.getCheckedRadioButtonId();
        if (checkedId != -1) {
            View checked = group.findViewById(checkedId);
            if (checked != null && checked.getTag() != null) {
                selected = String.valueOf(checked.getTag());
            }
        }
        shell.setContentDescription("Pilih " + field.label + ". Saat ini " + selected + ".");
    }

    private View buildChoiceField(final FieldSpec field, View row) {
        final List<ChoiceItem> choices = new ArrayList<>();
        boolean hasUsableChoice;
        if (field.choiceSource != null) {
            // Saat mengubah panitia, anggota yang sudah terhubung tetap
            // ditampilkan walau statusnya sekarang Nonaktif.
            String ensuredValue = isEditingPanitiaMember(field)
                    ? pendingValues.get(field.key) : null;
            choices.addAll(database.getChoices(
                    field.choiceSource, field.optionalChoice, ensuredValue));
            hasUsableChoice = choices.size() > (field.optionalChoice ? 1 : 0);
            if (!field.optionalChoice) {
                if (hasUsableChoice) {
                    choices.add(0, new ChoiceItem("", "Pilih " + field.label.toLowerCase(Locale.ROOT)));
                } else {
                    choices.add(new ChoiceItem("", "Belum ada data referensi"));
                }
            }
        } else {
            for (String option : field.options) choices.add(new ChoiceItem(option, option));
            hasUsableChoice = !choices.isEmpty();
            if (field.required) {
                choices.add(0, new ChoiceItem("", "Pilih " + field.label.toLowerCase(Locale.ROOT)));
            }
        }

        FrameLayout shell = row.findViewById(R.id.fieldShell);
        final Spinner spinner = row.findViewById(R.id.spinnerField);
        spinner.setId(View.generateViewId());
        spinner.setFocusable(false);
        spinner.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        ArrayAdapter<ChoiceItem> adapter = new ArrayAdapter<>(
                this, R.layout.item_choice, choices);
        adapter.setDropDownViewResource(R.layout.item_choice_dropdown);
        spinner.setAdapter(adapter);

        String existing = pendingValues.get(field.key);
        int selected = 0;
        for (int i = 0; i < choices.size(); i++) {
            if (choices.get(i).value.equals(existing == null ? "" : existing)) {
                selected = i;
                break;
            }
        }
        spinner.setSelection(selected);
        spinnerViews.put(field.key, spinner);

        if (field.required && field.choiceSource != null && !hasUsableChoice) {
            shell.setEnabled(false);
            spinner.setEnabled(false);
            shell.setAlpha(0.72f);
        }

        updateChoiceDescription(shell, field, choices, selected);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view,
                                                 int position, long id) {
                updateChoiceDescriptionShell(field, choices, position);
                clearError(field);
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        shell.setOnClickListener(view -> spinner.performClick());
        return shell;
    }

    private void updateChoiceDescriptionShell(FieldSpec field, List<ChoiceItem> choices, int position) {
        View shell = fieldViews.get(field.key);
        if (shell != null) updateChoiceDescription(shell, field, choices, position);
    }

    private void updateChoiceDescription(View shell, FieldSpec field, List<ChoiceItem> choices, int position) {
        ChoiceItem selected = choices.isEmpty() ? null
                : choices.get(Math.max(0, Math.min(position, choices.size() - 1)));
        String selectedLabel;
        if (selected == null || selected.value.isEmpty()) {
            selectedLabel = selected != null && selected.label.startsWith("Belum ada")
                    ? selected.label
                    : "belum dipilih";
        } else {
            selectedLabel = selected.label;
        }
        shell.setContentDescription("Pilih " + field.label + ". Saat ini " + selectedLabel + ".");
    }

    private String referenceEmptyMessage(String source) {
        switch (source) {
            case "anggota":
                return "Belum ada anggota aktif. Tambahkan anggota berstatus Aktif terlebih dahulu.";
            case "jamaah":
                return "Belum ada data jamaah. Tambahkan jamaah terlebih dahulu.";
            case "kegiatan":
                return "Belum ada kegiatan. Buat kegiatan terlebih dahulu.";
            default:
                return "Belum ada data referensi yang dapat dipilih.";
        }
    }

    private String hintFor(FieldSpec field) {
        if ("no_hp".equals(field.key)) return "Contoh: 081234567890";
        if ("alamat".equals(field.key)) return "Masukkan alamat lengkap";
        if ("lokasi".equals(field.key)) return "Contoh: Masjid Al-Ikhlas";
        if ("nominal".equals(field.key)) return "Contoh: 150000";
        if ("nama".equals(field.key)) {
            return "kegiatan".equals(module.key) ? "Contoh: Tahlil Rutin Mingguan" : "Masukkan nama lengkap";
        }
        if ("keterangan".equals(field.key)) {
            return "keuangan".equals(module.key)
                    ? "Tulis keterangan transaksi"
                    : "Tambahkan catatan bila diperlukan";
        }
        if ("hasil_kegiatan".equals(field.key)) {
            return "Tulis ringkasan pelaksanaan dan hasil kegiatan";
        }
        return field.required ? "Wajib diisi" : "Opsional";
    }

    private void showDatePicker(final EditText target) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        String value = target.getText().toString().trim();
        try {
            String[] parts = value.split("-");
            calendar.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        } catch (Exception ignored) {
            // Nilai lama tidak valid. Picker mulai dari hari ini.
        }

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_date_picker);
        final DatePicker picker = dialog.findViewById(R.id.datePicker);
        picker.init(calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH), null);
        dialog.findViewById(R.id.btnDateCancel).setOnClickListener(view -> dialog.dismiss());
        dialog.findViewById(R.id.btnDateOk).setOnClickListener(view -> {
            target.setText(String.format(Locale.US, "%04d-%02d-%02d",
                    picker.getYear(), picker.getMonth() + 1, picker.getDayOfMonth()));
            dialog.dismiss();
        });
        Ui.showPreparedDialog(this, dialog, 0.94);
    }

    @SuppressWarnings("deprecation")
    private void showTimePicker(final EditText target) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int hour = calendar.get(java.util.Calendar.HOUR_OF_DAY);
        int minute = calendar.get(java.util.Calendar.MINUTE);
        try {
            String[] parts = target.getText().toString().split(":");
            hour = Integer.parseInt(parts[0]);
            minute = Integer.parseInt(parts[1]);
        } catch (Exception ignored) {
            // Nilai lama tidak valid. Picker mulai dari waktu sekarang.
        }

        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_time_picker);
        final TimePicker picker = dialog.findViewById(R.id.timePicker);
        picker.setIs24HourView(true);
        picker.setCurrentHour(hour);
        picker.setCurrentMinute(minute);
        dialog.findViewById(R.id.btnTimeCancel).setOnClickListener(view -> dialog.dismiss());
        dialog.findViewById(R.id.btnTimeOk).setOnClickListener(view -> {
            target.setText(String.format(Locale.US, "%02d:%02d",
                    picker.getCurrentHour(), picker.getCurrentMinute()));
            dialog.dismiss();
        });
        Ui.showPreparedDialog(this, dialog, 0.90);
    }

    private void updateDateDescription(EditText edit) {
        String value = edit.getText().toString().trim();
        String readable = value.isEmpty() ? "belum dipilih" : DateFormats.longDate(value);
        edit.setContentDescription("Tanggal. " + readable + ". Ketuk untuk memilih tanggal.");
    }

    private void updateTimeDescription(EditText edit) {
        String value = edit.getText().toString().trim();
        String readable = value.isEmpty() ? "belum dipilih" : DateFormats.time(value);
        edit.setContentDescription("Waktu. " + readable + ". Ketuk untuk memilih waktu.");
    }

    private String currentTime() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        return String.format(Locale.US, "%02d:%02d",
                calendar.get(java.util.Calendar.HOUR_OF_DAY),
                calendar.get(java.util.Calendar.MINUTE));
    }

    private void save() {
        if (saving) return;
        hideKeyboard();
        formError.setVisibility(View.GONE);
        for (String key : errorViews.keySet()) clearError(key);

        Map<String, String> values = collectValues();
        int invalidCount = 0;
        View firstInvalid = null;

        for (FieldSpec field : module.fields) {
            View input = fieldViews.get(field.key);
            String value = values.get(field.key);
            if (value == null) value = "";
            value = value.trim();
            String message = null;

            if (field.required && value.isEmpty()) {
                message = field.type == FieldSpec.Type.CHOICE
                        ? pickMessage(field)
                        : field.label + " wajib diisi.";
            } else if (field.type == FieldSpec.Type.NUMBER && !value.isEmpty()) {
                Double parsed = parseNominal(value);
                if (parsed == null) {
                    message = "Nominal belum valid. Gunakan angka tanpa pemisah ribuan, contoh 150000.";
                } else if (parsed <= 0) {
                    message = "Nominal harus lebih dari 0.";
                } else {
                    values.put(field.key, String.format(Locale.US, "%.2f", parsed)
                            .replaceAll("\\.00$", ""));
                }
            } else if (field.type == FieldSpec.Type.PHONE && !value.isEmpty()
                    && !value.matches("^[0-9+()\\-\\s]{6,20}$")) {
                message = "Nomor HP belum valid. Gunakan angka, spasi, tanda +, atau -.";
            }

            if (message == null && "kegiatan".equals(module.key)) {
                if ("is_report_public".equals(field.key)
                        && "1".equals(values.get("is_report_public"))
                        && !"1".equals(values.get("is_public"))) {
                    message = "Aktifkan \"Tampilkan jadwal kepada warga\" sebelum "
                            + "mempublikasikan laporan kegiatan.";
                } else if ("is_report_public".equals(field.key)
                        && "1".equals(values.get("is_report_public"))
                        && values.get("hasil_kegiatan") != null
                        && values.get("hasil_kegiatan").trim().isEmpty()) {
                    message = "Isi Ringkasan Hasil Kegiatan sebelum mempublikasikan laporan.";
                }
            }

            if (message != null) {
                showError(field, input, message);
                invalidCount++;
                if (firstInvalid == null) firstInvalid = input;
            }
        }

        if (invalidCount > 0) {
            formError.setText(invalidCount == 1
                    ? "Lengkapi kolom yang ditandai sebelum menyimpan."
                    : "Lengkapi " + invalidCount + " kolom yang ditandai sebelum menyimpan.");
            formError.setVisibility(View.VISIBLE);
            if (firstInvalid != null) {
                final View focusTarget = firstInvalid;
                focusTarget.requestFocus();
                focusTarget.post(() -> focusTarget.requestRectangleOnScreen(
                        new Rect(0, 0, focusTarget.getWidth(), focusTarget.getHeight()), true));
            }
            return;
        }

        setSaving(true);
        saveButton.post(() -> {
            try {
                long result = database.saveRecord(module.key, recordId, values);
                if (result > 0) {
                    Ui.toast(this, recordId > 0
                            ? getString(R.string.form_update_success)
                            : getString(R.string.form_save_success));
                    finish();
                } else {
                    setSaving(false);
                    showFormError(getString(R.string.form_save_failed) + " Periksa kembali data Anda.");
                }
            } catch (SQLiteConstraintException exception) {
                setSaving(false);
                showFormError(constraintMessage());
            } catch (Exception exception) {
                setSaving(false);
                showFormError("Data gagal disimpan. Silakan coba lagi.");
            }
        });
    }

    private Map<String, String> collectValues() {
        Map<String, String> values = new HashMap<>();
        for (FieldSpec field : module.fields) {
            View view = fieldViews.get(field.key);
            String value = "";
            if (view instanceof EditText) {
                value = ((EditText) view).getText().toString().trim();
            } else if (checkboxViews.containsKey(field.key)) {
                CheckBox checkbox = checkboxViews.get(field.key);
                if (checkbox != null) value = checkbox.isChecked() ? "1" : "0";
            } else if (toggleViews.containsKey(field.key)) {
                ToggleButton toggle = toggleViews.get(field.key);
                if (toggle != null) value = toggle.isChecked() ? "Aktif" : "Nonaktif";
            } else if (radioGroupViews.containsKey(field.key)) {
                RadioGroup group = radioGroupViews.get(field.key);
                if (group != null) {
                    int checkedId = group.getCheckedRadioButtonId();
                    if (checkedId != -1) {
                        View checked = group.findViewById(checkedId);
                        if (checked != null && checked.getTag() != null) {
                            value = String.valueOf(checked.getTag());
                        }
                    }
                }
            } else {
                Spinner spinner = spinnerViews.get(field.key);
                if (spinner != null) {
                    Object selected = spinner.getSelectedItem();
                    if (selected instanceof ChoiceItem) value = ((ChoiceItem) selected).value;
                }
            }
            values.put(field.key, value);
        }
        return values;
    }

    private String pickMessage(FieldSpec field) {
        if (field.choiceSource != null) {
            View shell = fieldViews.get(field.key);
            Spinner spinner = spinnerViews.get(field.key);
            if (shell != null && !shell.isEnabled()) {
                return referenceEmptyMessage(field.choiceSource);
            }
            if (spinner != null && spinner.getAdapter() != null && spinner.getAdapter().getCount() == 0) {
                return referenceEmptyMessage(field.choiceSource);
            }
        }
        return "Pilih " + field.label.toLowerCase(Locale.ROOT) + " terlebih dahulu.";
    }

    private Double parseNominal(String value) {
        String normalized = value.replace(',', '.');
        if (!normalized.matches("^[0-9]+(\\.[0-9]{1,2})?$")) return null;
        try {
            double parsed = Double.parseDouble(normalized);
            return Double.isFinite(parsed) ? parsed : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private void showError(FieldSpec field, View input, String message) {
        TextView error = errorViews.get(field.key);
        if (error == null) return;
        if (input instanceof EditText) {
            Ui.showFieldError(input, error, message);
        } else {
            if (!(input instanceof CheckBox)) {
                input.setBackgroundResource(R.drawable.bg_input_error);
            }
            error.setText(message);
            error.setVisibility(View.VISIBLE);
        }
    }

    private void clearError(FieldSpec field) {
        clearError(field.key);
    }

    private void clearError(String key) {
        View input = fieldViews.get(key);
        TextView error = errorViews.get(key);
        if (input == null || error == null) return;
        if (error.getVisibility() == View.VISIBLE) {
            if (input instanceof EditText) {
                Ui.clearFieldError(input, error);
            } else {
                if (!(input instanceof CheckBox)) {
                    input.setBackgroundResource(R.drawable.bg_input);
                }
                error.setText("");
                error.setVisibility(View.GONE);
            }
        }
        formError.setVisibility(View.GONE);
    }

    private void showFormError(String message) {
        formError.setText(message);
        formError.setVisibility(View.VISIBLE);
        formScroll.post(() -> formScroll.smoothScrollTo(0, formError.getBottom()));
    }

    private String constraintMessage() {
        if ("panitia".equals(module.key)) {
            return "Anggota tersebut sudah tercatat sebagai panitia pada kegiatan ini.";
        }
        if ("peserta".equals(module.key)) {
            return "Jamaah tersebut sudah terdaftar sebagai peserta pada kegiatan ini.";
        }
        if ("keuangan".equals(module.key)) {
            return "Transaksi belum valid. Pastikan nominal lebih dari 0 dan keterangan terisi.";
        }
        return "Data tidak dapat disimpan karena melanggar aturan database.";
    }

    private void setSaving(boolean value) {
        saving = value;
        saveButton.setEnabled(!value);
        saveButton.setText(value ? "Menyimpan…" : (recordId > 0 ? "Simpan perubahan" : "Simpan data"));
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) return;
        InputMethodManager manager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (manager != null) manager.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (!saving && module != null && !fieldViews.isEmpty()) {
            outState.putSerializable(STATE_VALUES, new HashMap<>(collectValues()));
        }
    }

    @Override
    protected void onDestroy() {
        if (database != null) database.close();
        super.onDestroy();
    }
}
