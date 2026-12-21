package com.example.curs.ui.medical;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.curs.R;
import com.example.curs.data.local.ClinicEntity;
import com.example.curs.data.local.VaccinationEntity;
import com.example.curs.data.local.VaccineDrugEntity;
import com.example.curs.data.local.VaccineTypeEntity;
import com.example.curs.data.repository.CatalogRepository;
import com.example.curs.data.repository.MedicalRepository;
import com.example.curs.ui.main.BaseActivity;
import com.example.curs.utils.NotificationScheduler;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Экран медкарты питомца.
 * <p>
 * Отображает список вакцинаций из локальной базы данных, поддерживает
 * добавление, редактирование и удаление записей, выбор даты через календарь,
 * автоматический расчёт даты ревакцинации и планирование уведомлений.
 */
public class MedicalCardActivity extends BaseActivity {

    /** Тег для логирования. */
    private static final String TAG = "MedicalCard";

    /** Репозиторий медкарты. */
    private MedicalRepository repo;

    /** Репозиторий справочников. */
    private CatalogRepository catalogRepo;

    /** Подписка на изменения вакцинаций в Firestore. */
    private ListenerRegistration reg;

    /** Адаптер списка вакцинаций. */
    private VaccAdapter adapter;

    /** Идентификатор питомца. */
    private String petId;

    /** Имя питомца. */
    private String petName;

    /** Формат отображения даты. */
    private final SimpleDateFormat displayFmt =
            new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    /** Кэш типов прививок. */
    private List<VaccineTypeEntity> typesCache = new ArrayList<>();

    /** Кэш клиник. */
    private List<ClinicEntity> clinicsCache = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medical_card);

        petId = getIntent().getStringExtra("petId");
        petName = getIntent().getStringExtra("petName");

        if (petId == null) {
            Toast.makeText(this, "Питомец не выбран", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        TextView tvTitle = findViewById(R.id.tvMedTitle);
        if (tvTitle != null) {
            tvTitle.setText("Медкарта: " + (petName != null ? petName : ""));
        }

        RecyclerView rv = findViewById(R.id.rvVaccinations);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VaccAdapter(this::openEditDialog, this::showDeleteDialog);
        rv.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fabAddVacc);
        if (fab != null) fab.setOnClickListener(v -> showVaccDialog(null));

        NotificationScheduler.createChannel(this);

        repo = new MedicalRepository(this);
        catalogRepo = new CatalogRepository(this);

        catalogRepo.forceReload(new CatalogRepository.OnCatalogCallback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "catalog reloaded");
            }

            @Override
            public void onFailure(String error) {
                Log.e(TAG, "catalog reload error: " + error);
                Toast.makeText(MedicalCardActivity.this,
                        "Справочники не загружены: " + error,
                        Toast.LENGTH_SHORT).show();
            }
        });

        catalogRepo.getTypes().observe(this, list ->
                typesCache = list != null ? list : new ArrayList<>());
        catalogRepo.getClinics().observe(this, list ->
                clinicsCache = list != null ? list : new ArrayList<>());

        repo.getVaccinations(petId).observe(this, list -> {
            Log.d(TAG, "vaccinations size=" + (list != null ? list.size() : 0));
            adapter.setData(list);
        });
        reg = repo.pullFromFirebase(petId);
        repo.syncUnsynced();
    }

    /**
     * Открывает диалог редактирования существующей записи вакцинации.
     *
     * @param existing существующая запись
     */
    private void openEditDialog(VaccinationEntity existing) {
        showVaccDialog(existing);
    }

    /**
     * Показывает диалог добавления или редактирования вакцинации.
     *
     * @param existing существующая запись или {@code null} для добавления
     */
    private void showVaccDialog(VaccinationEntity existing) {
        if (typesCache.isEmpty() || clinicsCache.isEmpty()) {
            Toast.makeText(this,
                    "Справочники ещё загружаются. Подождите...",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isEdit = existing != null;

        View v = LayoutInflater.from(this).inflate(R.layout.dialog_add_vaccination, null);

        Spinner spType = v.findViewById(R.id.spVaccType);
        Spinner spDrug = v.findViewById(R.id.spDrug);
        Spinner spClinic = v.findViewById(R.id.spClinic);
        TextView tvDate = v.findViewById(R.id.etDate);
        TextView tvNextDate = v.findViewById(R.id.tvNextDate);
        EditText etNotes = v.findViewById(R.id.etNotes);

        if (spType == null || spDrug == null || spClinic == null
                || tvDate == null || tvNextDate == null || etNotes == null) {
            Toast.makeText(this, "Ошибка разметки диалога", Toast.LENGTH_SHORT).show();
            return;
        }

        spDrug.setEnabled(false);

        final List<VaccineDrugEntity>[] drugsRef = new List[]{new ArrayList<>()};
        final VaccineTypeEntity[] selectedType = {null};
        final long[] selectedDate = {isEdit && existing.date > 0
                ? existing.date : System.currentTimeMillis()};

        Runnable updateDateText = () ->
                tvDate.setText(displayFmt.format(new Date(selectedDate[0])));
        updateDateText.run();

        Runnable recalcNextDate = () -> {
            if (selectedType[0] == null) {
                tvNextDate.setText("—");
                return;
            }
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selectedDate[0]);
            cal.add(Calendar.MONTH, selectedType[0].revaccinationMonths);
            tvNextDate.setText(displayFmt.format(cal.getTime()));
        };

        tvDate.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(selectedDate[0]);
            new DatePickerDialog(this,
                    (dp, year, month, day) -> {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, day, 12, 0, 0);
                        selectedDate[0] = picked.getTimeInMillis();
                        updateDateText.run();
                        recalcNextDate.run();
                    },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            ).show();
        });

        List<String> typeNames = new ArrayList<>();
        typeNames.add("— выберите тип —");
        for (VaccineTypeEntity t : typesCache) typeNames.add(t.name);
        spType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, typeNames));

        List<String> clinicNames = new ArrayList<>();
        for (ClinicEntity c : clinicsCache) clinicNames.add(c.name);
        spClinic.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, clinicNames));

        spDrug.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"— сначала выберите тип —"}));

        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position <= 0 || position - 1 >= typesCache.size()) {
                    selectedType[0] = null;
                    drugsRef[0] = new ArrayList<>();
                    spDrug.setEnabled(false);
                    spDrug.setAdapter(new ArrayAdapter<>(MedicalCardActivity.this,
                            android.R.layout.simple_spinner_dropdown_item,
                            new String[]{"— сначала выберите тип —"}));
                    recalcNextDate.run();
                    return;
                }

                selectedType[0] = typesCache.get(position - 1);

                catalogRepo.getDrugsByType(selectedType[0].id).observe(
                        MedicalCardActivity.this, list -> {
                            drugsRef[0] = list != null ? list : new ArrayList<>();
                            List<String> names = new ArrayList<>();
                            names.add("— выберите препарат —");
                            for (VaccineDrugEntity d : drugsRef[0]) names.add(d.name);
                            spDrug.setAdapter(new ArrayAdapter<>(MedicalCardActivity.this,
                                    android.R.layout.simple_spinner_dropdown_item, names));
                            spDrug.setEnabled(true);

                            if (isEdit && existing.drugId != null) {
                                for (int i = 0; i < drugsRef[0].size(); i++) {
                                    if (drugsRef[0].get(i).id.equals(existing.drugId)) {
                                        spDrug.setSelection(i + 1);
                                        break;
                                    }
                                }
                            }
                        });

                recalcNextDate.run();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        if (isEdit) {
            etNotes.setText(existing.notes != null ? existing.notes : "");

            for (int i = 0; i < typesCache.size(); i++) {
                if (typesCache.get(i).id != null
                        && typesCache.get(i).id.equals(existing.typeId)) {
                    spType.setSelection(i + 1);
                    break;
                }
            }

            for (int i = 0; i < clinicsCache.size(); i++) {
                if (clinicsCache.get(i).id != null
                        && clinicsCache.get(i).id.equals(existing.clinicId)) {
                    spClinic.setSelection(i);
                    break;
                }
            }

            recalcNextDate.run();
        }

        String title = isEdit ? "Редактировать вакцинацию" : "Новая вакцинация";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(v)
                .setPositiveButton("Сохранить", (d, w) -> {
                    int typePos = spType.getSelectedItemPosition();
                    int drugPos = spDrug.getSelectedItemPosition();

                    if (typePos <= 0 || selectedType[0] == null) {
                        Toast.makeText(this, "Выберите тип прививки", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (drugPos <= 0 || drugPos > drugsRef[0].size()) {
                        Toast.makeText(this, "Выберите препарат", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int clinicPos = spClinic.getSelectedItemPosition();
                    if (clinicPos < 0 || clinicPos >= clinicsCache.size()) {
                        Toast.makeText(this, "Выберите клинику", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    VaccineTypeEntity type = selectedType[0];
                    VaccineDrugEntity drug = drugsRef[0].get(drugPos - 1);
                    ClinicEntity clinic = clinicsCache.get(clinicPos);

                    long date = selectedDate[0];
                    Calendar cal = Calendar.getInstance();
                    cal.setTimeInMillis(date);
                    cal.add(Calendar.MONTH, type.revaccinationMonths);
                    long nextDate = cal.getTimeInMillis();

                    VaccinationEntity vac = isEdit ? existing : new VaccinationEntity();
                    if (!isEdit) vac.id = UUID.randomUUID().toString();

                    vac.petId = petId;
                    vac.typeId = type.id;
                    vac.name = type.name;
                    vac.drugId = drug.id;
                    vac.drug = drug.name;
                    vac.clinicId = clinic.id;
                    vac.clinic = clinic.name;
                    vac.notes = etNotes.getText().toString().trim();
                    vac.date = date;
                    vac.nextDate = nextDate;

                    MedicalRepository.OnCompleteCallback cb =
                            new MedicalRepository.OnCompleteCallback() {
                                @Override
                                public void onSuccess() {
                                    scheduleIfNeeded(vac);
                                    Toast.makeText(MedicalCardActivity.this,
                                            isEdit ? "Обновлено" : "Вакцинация добавлена",
                                            Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onFailure(String error) {
                                    scheduleIfNeeded(vac);
                                    Toast.makeText(MedicalCardActivity.this,
                                            "Сохранено локально, синхронизация позже",
                                            Toast.LENGTH_SHORT).show();
                                }
                            };

                    if (isEdit) repo.updateVaccination(vac, cb);
                    else repo.addVaccination(vac, cb);
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    /**
     * Планирует или отменяет напоминание о ревакцинации.
     *
     * @param vac запись вакцинации
     */
    private void scheduleIfNeeded(VaccinationEntity vac) {
        NotificationScheduler.cancelReminder(this, vac.id);
        if (vac.nextDate > 0) {
            NotificationScheduler.scheduleReminder(
                    this, vac.id, vac.nextDate,
                    "Пора делать прививку!",
                    petName + ": " + vac.name);
        }
    }

    /**
     * Показывает диалог подтверждения удаления записи.
     *
     * @param vac запись вакцинации для удаления
     */
    private void showDeleteDialog(VaccinationEntity vac) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить запись?")
                .setMessage("Удалить «" + safe(vac.name) + "» из медкарты?")
                .setPositiveButton("Да, удалить", (d, w) ->
                        repo.deleteVaccination(vac, new MedicalRepository.OnCompleteCallback() {
                            @Override
                            public void onSuccess() {
                                NotificationScheduler.cancelReminder(
                                        MedicalCardActivity.this, vac.id);
                                Toast.makeText(MedicalCardActivity.this,
                                        "Удалено", Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onFailure(String error) {
                                NotificationScheduler.cancelReminder(
                                        MedicalCardActivity.this, vac.id);
                                Toast.makeText(MedicalCardActivity.this,
                                        "Удалено локально, синхронизация позже",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }))
                .setNegativeButton("Отмена", null)
                .show();
    }

    /**
     * Возвращает безопасное строковое значение для отображения.
     *
     * @param s исходная строка
     * @return строка или тире, если значение пустое
     */
    private String safe(String s) {
        return s == null || s.isEmpty() ? "—" : s;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (reg != null) reg.remove();
    }

    /**
     * Адаптер списка вакцинаций.
     */
    static class VaccAdapter extends RecyclerView.Adapter<VaccAdapter.VH> {

        /** Список записей вакцинаций. */
        private List<VaccinationEntity> data = new ArrayList<>();

        /** Обработчик обычного нажатия. */
        private final OnItemClick click;

        /** Обработчик долгого нажатия. */
        private final OnItemLongClick longClick;

        /**
         * Колбэк обычного нажатия на элемент.
         */
        interface OnItemClick {
            /**
             * Вызывается при нажатии на элемент.
             *
             * @param vac запись вакцинации
             */
            void onClick(VaccinationEntity vac);
        }

        /**
         * Колбэк долгого нажатия на элемент.
         */
        interface OnItemLongClick {
            /**
             * Вызывается при долгом нажатии на элемент.
             *
             * @param vac запись вакцинации
             */
            void onLongClick(VaccinationEntity vac);
        }

        /**
         * Создаёт адаптер.
         *
         * @param click     обработчик обычного нажатия
         * @param longClick обработчик долгого нажатия
         */
        VaccAdapter(OnItemClick click, OnItemLongClick longClick) {
            this.click = click;
            this.longClick = longClick;
        }

        /**
         * Устанавливает новые данные списка.
         *
         * @param d список вакцинаций
         */
        void setData(List<VaccinationEntity> d) {
            data = d != null ? d : new ArrayList<>();
            notifyDataSetChanged();
        }

        @Override
        public VH onCreateViewHolder(ViewGroup p, int vt) {
            View v = LayoutInflater.from(p.getContext())
                    .inflate(R.layout.item_vaccination, p, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            VaccinationEntity x = data.get(pos);
            SimpleDateFormat f = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

            h.tvName.setText(safeStatic(x.name, "Прививка"));
            h.tvDetails.setText("Препарат: " + safeStatic(x.drug, "—")
                    + " | Клиника: " + safeStatic(x.clinic, "—"));

            StringBuilder sb = new StringBuilder();
            sb.append("Проведена: ").append(x.date > 0 ? f.format(new Date(x.date)) : "—");
            if (x.nextDate > 0) {
                sb.append(" | Ревакцинация: ").append(f.format(new Date(x.nextDate)));
            }
            h.tvDates.setText(sb.toString());

            h.itemView.setOnClickListener(v -> {
                if (click != null) click.onClick(x);
            });

            h.itemView.setOnLongClickListener(v -> {
                if (longClick != null) longClick.onLongClick(x);
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        /**
         * Возвращает безопасное строковое значение для отображения.
         *
         * @param s   исходная строка
         * @param def значение по умолчанию
         * @return строка или значение по умолчанию
         */
        private static String safeStatic(String s, String def) {
            return s == null || s.isEmpty() ? def : s;
        }

        /**
         * ViewHolder элемента списка вакцинаций.
         */
        static class VH extends RecyclerView.ViewHolder {

            /** Название прививки. */
            TextView tvName;

            /** Детали препарата и клиники. */
            TextView tvDetails;

            /** Даты проведения и ревакцинации. */
            TextView tvDates;

            /**
             * Создаёт ViewHolder.
             *
             * @param v корневое представление элемента
             */
            VH(View v) {
                super(v);
                tvName = v.findViewById(R.id.tvVaccName);
                tvDetails = v.findViewById(R.id.tvVaccDetails);
                tvDates = v.findViewById(R.id.tvVaccDates);
            }
        }
    }
}