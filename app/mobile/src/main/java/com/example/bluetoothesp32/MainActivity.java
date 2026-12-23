package com.example.bluetoothesp32;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.SeekBar;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.bluetoothesp32.databinding.ActivityMainBinding;
import com.google.android.material.tabs.TabLayoutMediator;
import io.objectbox.Box;
import io.objectbox.query.Query;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class MainActivity extends AppCompatActivity implements View.OnClickListener, SeekBar.OnSeekBarChangeListener {
    private static final UUID MY_UUID = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");
    private static final String PREF_SETTING = "prefSetting";
    private static final String PREF_MAC_DEVICE = "prefMacDevice";
    private static final String PREF_THEME = "prefTheme";
    private static final String PREF_VERSION = "prefVersion";
    private static final int CURRENT_VERSION = 128;

    private ActivityMainBinding binding;
    private Box<SaveDevice> boxStore;
    private BluetoothAdapter btAdapter;
    private BluetoothSocket btSocket;
    private String color = "";
    private int colorId;
    private int commands;
    private int countFireplace;
    private int countGarland;
    private int countNightLamp;
    private int countPanno;
    private final ArrayList<String> dbMacDeviceList = new ArrayList<>();
    private final ArrayList<String> dbNameDeviceList = new ArrayList<>();
    private ArrayList<Event.Data> deviceList = new ArrayList<>();
    private SharedPreferences.Editor editor;
    private int flagColor;
    private List<Fragment> fragmentList = Collections.emptyList();
    private List<String> fragmentTitles = Collections.emptyList();
    private int idEffect;
    private int idPalette;
    private InputStream inputStream;
    private String key = "";
    private String macDevice;
    private int modeEffect;
    private int modePalette;
    private int numberLed;
    private int oldVersion;
    private OutputStream outputStream;
    // Single writer thread: Bluetooth writes must keep the order in which they were queued
    // (time must reach the MCU before the state request that follows it).
    private final ExecutorService btWriter = Executors.newSingleThreadExecutor();
    private final ActivityResultLauncher<String[]> permissionLauncherMultiple;
    private int power;
    private final ActivityResultLauncher<Intent> resultLauncher;
    private ArrayList<SaveDevice> saveDeviceList;
    private int scheduleEnabled;
    private int scheduleOffValue;
    private int scheduleOnValue;
    private SharedPreferences sharedPreferences;
    private int switchTimerOnOff;
    private int timeEffect;
    private int timePalette;
    private int timerOffValue;
    private long lastReconnectMs;
    private boolean inForeground;
    // A half-open SPP socket accepts writes without an error, so the only reliable
    // way to notice a dead link is a heartbeat: send "hi" and expect a state back.
    private final Handler watchdogHandler = new Handler(Looper.getMainLooper());
    private long lastStateMs;
    private long lastHiMs;
    private final Runnable watchdog = new Runnable() {
        @Override
        public void run() {
            if (!inForeground) {
                return;
            }
            BluetoothSocket socket = btSocket;
            if (socket == null || !socket.isConnected()) {
                long now = System.currentTimeMillis();
                if (macDevice != null && now - lastReconnectMs > 15000) {
                    lastReconnectMs = now;
                    btConnect(macDevice, false);
                }
            } else {
                long now = System.currentTimeMillis();
                if (now - lastHiMs >= 30000) {
                    lastHiMs = now;
                    key = "hi";
                    commands = 1;
                    sendJson();
                    final long sentHi = now;
                    watchdogHandler.postDelayed(() -> {
                        if (inForeground && btSocket != null && btSocket.isConnected() && lastStateMs < sentHi) {
                            onConnectionLost("нет ответа на hi");
                        }
                    }, 5000);
                }
            }
            watchdogHandler.postDelayed(this, 5000);
        }
    };
    private PagerAdapter viewpagerAdapter;

    public MainActivity() {
        this.permissionLauncherMultiple = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), this::onPermissionResult);
        this.resultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), this::onEnableBluetoothResult);
    }

    private DataViewModel getDataViewModel() {
        return new ViewModelProvider(this).get(DataViewModel.class);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(this.binding.getRoot());
        setSupportActionBar(this.binding.toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        this.boxStore = ObjectBox.INSTANCE.get().boxFor(SaveDevice.class);
        this.binding.textViewDevice.setOnClickListener(this);
        this.binding.seekBarBrightness.setOnSeekBarChangeListener(this);
        this.binding.seekBarSpeed.setOnSeekBarChangeListener(this);
        this.binding.imageViewRepeatEffect.setOnClickListener(this);
        this.binding.imageViewShuffleEffect.setOnClickListener(this);
        this.binding.imageViewRepeatPalette.setOnClickListener(this);
        this.binding.imageViewShufflePalette.setOnClickListener(this);
        this.binding.imageViewToolbarPower.setOnClickListener(this);
        initDataView();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Log.d("MyTag", "Pressed...");
            }
        });
    }

    private void initPermission() {
        this.sharedPreferences = getSharedPreferences(PREF_SETTING, 0);
        this.editor = this.sharedPreferences.edit();
        this.oldVersion = this.sharedPreferences.getInt(PREF_VERSION, 0);
        boolean changeTheme = this.sharedPreferences.getBoolean(PREF_THEME, false);
        AppCompatDelegate.setDefaultNightMode(changeTheme ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        String[] requiredPermissions;
        if (Build.VERSION.SDK_INT < 31) {
            requiredPermissions = new String[]{"android.permission.ACCESS_FINE_LOCATION"};
        } else {
            requiredPermissions = new String[]{"android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN"};
        }
        this.permissionLauncherMultiple.launch(requiredPermissions);
    }

    private void onPermissionResult(Map<String, Boolean> result) {
        boolean allAreGranted = true;
        for (Boolean granted : result.values()) {
            allAreGranted = allAreGranted && granted;
        }
        if (allAreGranted) {
            Log.d("MyLog", "Разрешения получены");
            initializeBluetooth();
        } else {
            Log.d("MyLog", "Разрешения не получены");
        }
    }

    private void initializeBluetooth() {
        if (CURRENT_VERSION > this.oldVersion) {
            Log.d("MyLog", CURRENT_VERSION + "  " + this.oldVersion);
            getDataViewModel().getDialog().setValue(new Event.Dialog("changeVersion", null, getDataViewModel()));
            new DialogFragment().show(getSupportFragmentManager(), "dialog");
            this.editor.putInt(PREF_VERSION, CURRENT_VERSION);
            this.editor.apply();
            return;
        }
        this.sharedPreferences = getSharedPreferences(PREF_SETTING, 0);
        this.editor = this.sharedPreferences.edit();
        this.fragmentTitles = Arrays.asList("Цвет", "Эффекты", "Палитры");
        this.fragmentList = Arrays.asList(new ColorFragment(), new EffectsFragment(), new PalettesFragment());
        if (this.viewpagerAdapter == null) {
            this.viewpagerAdapter = new PagerAdapter(this, this.fragmentList);
            this.binding.viewPager.setAdapter(this.viewpagerAdapter);
            new TabLayoutMediator(this.binding.tabLayout, this.binding.viewPager, (tab, pos) -> tab.setText(this.fragmentTitles.get(pos))).attach();
        }
        openBluetooth();
    }

    private void initDataView() {
        getDataViewModel().getTheme().observe(this, theme -> {
            AppCompatDelegate.setDefaultNightMode(theme.getChangeTheme() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });
        getDataViewModel().getDialog().observe(this, dialog -> {
            switch (dialog.getTypePage()) {
                case "timerOff":
                    openSettingDialog("setTimerOff");
                    break;
                case "okChange":
                    initPermission();
                    break;
                case "timePalette":
                    openSettingDialog("setTimePalette");
                    break;
                case "timeEffect":
                    openSettingDialog("setTimeEffect");
                    break;
                case "numberLed":
                    openSettingDialog("setNumberLed");
                    break;
                case "scheduleOn":
                    openSettingDialog("setScheduleOn");
                    break;
                case "scheduleOff":
                    openSettingDialog("setScheduleOff");
                    break;
            }
        });
        getDataViewModel().getDeviceList().observe(this, devices -> {
            closeDialog();
            String deviceCommands = devices.getCommands();
            if (deviceCommands.isEmpty()) {
                return;
            }
            if ("getDevice".equals(deviceCommands)) {
                Query<SaveDevice> query = this.boxStore.query(SaveDevice_.macDevice.equal(devices.getMacDevice())).build();
                List<SaveDevice> found = query.find();
                query.close();
                for (SaveDevice it : found) {
                    this.editor.putString(PREF_MAC_DEVICE, it.getMacDevice()).apply();
                    this.editor.apply();
                    this.macDevice = it.getMacDevice();
                    this.binding.textViewDevice.setText(it.getNameDevice());
                    btConnect(this.macDevice);
                }
            } else if ("renameDevice".equals(deviceCommands)) {
                commitFragment();
                getDataViewModel().getDialog().setValue(new Event.Dialog("renameDevice", this.deviceList, getDataViewModel()));
            } else if ("renameDeviceComplete".equals(deviceCommands)) {
                Query<SaveDevice> query = this.boxStore.query(SaveDevice_.macDevice.equal(devices.getMacDevice())).build();
                List<SaveDevice> found = query.find();
                query.close();
                for (SaveDevice it : found) {
                    SaveDevice saveDevice = new SaveDevice(it.getId(), devices.getNameDevice(), it.getMacDevice());
                    this.boxStore.put(saveDevice);
                    this.binding.textViewDevice.setText(devices.getNameDevice());
                    btConnect(devices.getMacDevice());
                    this.editor.putString(PREF_MAC_DEVICE, it.getMacDevice());
                    this.editor.commit();
                }
            }
        });
        getDataViewModel().getGetJson().observe(this, it -> {
            this.lastStateMs = System.currentTimeMillis();
            this.binding.imageViewRepeatEffect.setImageResource(it.getImageViewRepeatEffect());
            this.binding.imageViewShuffleEffect.setImageResource(it.getImageViewShuffleEffect());
            this.binding.imageViewRepeatPalette.setImageResource(it.getImageViewRepeatPalette());
            this.binding.imageViewShufflePalette.setImageResource(it.getImageViewShufflePalette());
            this.binding.imageViewToolbarPower.setImageResource(it.getImageViewToolbarPower());
            this.binding.seekBarBrightness.setProgress(it.getBrightness());
            this.binding.seekBarSpeed.setProgress(it.getSpeedEffect());
            this.binding.textViewEffects.setText(getString(R.string.currentEffect) + (it.getIdEffect() + 1));
            this.binding.textViewPalettes.setText(getString(R.string.currentPalette) + (it.getIdPalette() + 1));
            this.modeEffect = it.getModeEffect();
            this.modePalette = it.getModePalette();
            this.idEffect = it.getIdEffect();
            this.idPalette = it.getIdPalette();
            this.timeEffect = it.getTimeEffect();
            this.timePalette = it.getTimePalette();
            this.numberLed = it.getNumberLed();
            this.timerOffValue = it.getTimerOffValue();
            this.switchTimerOnOff = it.getSwitchTimerOnOff();
            this.power = it.getPower();
            this.scheduleEnabled = it.getScheduleEnabled();
            this.scheduleOnValue = it.getScheduleOnValue();
            this.scheduleOffValue = it.getScheduleOffValue();
        });
        getDataViewModel().getCustomColor().observe(this, it -> {
            this.key = "customColor";
            this.colorId = it.getColorID();
            this.color = it.getColorEvent();
            this.flagColor = it.getFlag();
            this.modeEffect = 3;
            sendJson();
        });
        getDataViewModel().getEffect().observe(this, it -> {
            this.key = "effect";
            this.modeEffect = 3;
            this.commands = it.getIdEffect();
            sendJson();
        });
        getDataViewModel().getPalette().observe(this, it -> {
            this.key = "palette";
            this.modePalette = 3;
            this.commands = it.getIdPalette();
            sendJson();
        });
        getDataViewModel().getSetting().observe(this, it -> {
            switch (it.getFlagTime()) {
                case 1:
                    this.key = "timeEffect";
                    this.timeEffect = it.getTimeEffect();
                    this.commands = this.timeEffect;
                    sendJson();
                    break;
                case 2:
                    this.key = "timePalette";
                    this.timePalette = it.getTimePalette();
                    this.commands = this.timePalette;
                    sendJson();
                    break;
                case 3:
                    this.key = "numberLed";
                    this.numberLed = it.getNumberLed();
                    this.commands = this.numberLed;
                    sendJson();
                    break;
                case 4:
                    this.key = "timerOff";
                    this.timerOffValue = it.getTimerOffValue();
                    this.commands = this.timerOffValue;
                    sendJson();
                    break;
                case 5:
                    this.key = "switchTimerOnOff";
                    this.commands = it.getSwitchTimerOnOff();
                    sendJson();
                    break;
                case 6:
                    this.key = "scheduleOn";
                    this.scheduleOnValue = it.getScheduleOnValue();
                    this.commands = this.scheduleOnValue;
                    sendJson();
                    break;
                case 7:
                    this.key = "scheduleOff";
                    this.scheduleOffValue = it.getScheduleOffValue();
                    this.commands = this.scheduleOffValue;
                    sendJson();
                    break;
                case 8:
                    this.key = "scheduleEnabled";
                    this.scheduleEnabled = it.getScheduleEnabled();
                    this.commands = this.scheduleEnabled;
                    sendJson();
                    break;
            }
        });
    }

    private void openSettingDialog(String type) {
        getDataViewModel().getDialog().setValue(new Event.Dialog(type, null, getDataViewModel()));
        commitFragment();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_setting) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("setting", null, getDataViewModel()));
            commitFragment();
            getDataViewModel().getSetting().setValue(new Event.Setting(0, this.timeEffect, this.timePalette, this.numberLed, this.timerOffValue, this.switchTimerOnOff, this.scheduleEnabled, this.scheduleOnValue, this.scheduleOffValue));
            return true;
        }
        if (itemId == R.id.action_about) {
            getDataViewModel().getDialog().setValue(new Event.Dialog("about", null, getDataViewModel()));
            commitFragment();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void initBtAdapter() {
        BluetoothManager bManager = (BluetoothManager) getSystemService(BLUETOOTH_SERVICE);
        this.btAdapter = bManager.getAdapter();
        Set<BluetoothDevice> devices = this.btAdapter.getBondedDevices();
        this.deviceList.clear();
        this.countPanno = 0;
        this.countNightLamp = 0;
        this.countFireplace = 0;
        this.countGarland = 0;
        for (BluetoothDevice device : devices) {
            String name = device.getName();
            if (name == null) {
                continue;
            }
            switch (name) {
                case "Fireplace":
                case "Камин":
                    this.countFireplace++;
                    name = "Камин " + this.countFireplace;
                    break;
                case "Garland":
                case "Гирлянда":
                    this.countGarland++;
                    name = "Гирлянда " + this.countGarland;
                    break;
                case "Ночник":
                case "Nighlamp":
                case "NightLamp":
                    this.countNightLamp++;
                    name = "Ночник " + this.countNightLamp;
                    break;
                case "Панно":
                case "Panno":
                    this.countPanno++;
                    name = "Панно " + this.countPanno;
                    break;
                case "LED_Control":
                    break;
                default:
                    continue;
            }
            this.deviceList.add(new Event.Data(name, device.getAddress()));
            Log.d("MyTag", this.deviceList.toString());
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.textViewDevice) {
            this.deviceList.clear();
            Query<SaveDevice> query = this.boxStore.query().build();
            List<SaveDevice> devices = query.find();
            query.close();
            for (SaveDevice it : devices) {
                this.deviceList.add(new Event.Data(it.getNameDevice(), it.getMacDevice()));
            }
            getDataViewModel().getDialog().setValue(new Event.Dialog("device", this.deviceList, getDataViewModel()));
            commitFragment();
            return;
        }
        if (id == R.id.imageViewShuffleEffect) {
            this.modeEffect = 2;
            this.key = "modeEffect";
            this.commands = 2;
            sendJson();
            return;
        }
        if (id == R.id.imageViewRepeatEffect) {
            this.modeEffect = 1;
            this.key = "modeEffect";
            this.commands = 1;
            sendJson();
            return;
        }
        if (id == R.id.imageViewRepeatPalette) {
            this.modePalette = 1;
            this.key = "modePalette";
            this.commands = 1;
            sendJson();
            return;
        }
        if (id == R.id.imageViewShufflePalette) {
            this.modePalette = 2;
            this.key = "modePalette";
            this.commands = 2;
            sendJson();
            return;
        }
        if (id == R.id.imageViewToolbarPower) {
            this.key = "power";
            this.commands = this.power;
            sendJson();
        }
    }

    // Only one connect at a time: concurrent BluetoothSocket.connect() calls can
    // wedge the Bluetooth stack.
    private boolean connecting;

    private void btConnect(final String mac) {
        btConnect(mac, true);
    }

    private void btConnect(final String mac, final boolean showSplash) {
        synchronized (this) {
            if (this.connecting) {
                return;
            }
            this.connecting = true;
        }
        new Thread(() -> {
            try {
                Log.d("MyTag", "btConnect " + mac + " splash=" + showSplash);
                if (this.btSocket != null) {
                    closeConnection();
                }
                BluetoothDevice device = this.btAdapter.getRemoteDevice(mac);
                this.btSocket = device.createInsecureRfcommSocketToServiceRecord(MY_UUID);
                if (this.btSocket != null) {
                    if (showSplash) {
                        runOnUiThread(() -> {
                            commitFragment();
                            getDataViewModel().getDialog().setValue(new Event.Dialog("splash", this.deviceList, getDataViewModel()));
                        });
                    }
                    if (!this.btSocket.isConnected()) {
                        this.btSocket.connect();
                        // The MCU has no RTC/NTP: correct its clock right after connecting.
                        // Sent before "hi" so the first state already comes from a clock-adjusted MCU.
                        sendTimeToDevice();
                        this.key = "hi";
                        this.commands = 1;
                        sendJson();
                    }
                }
                runOnUiThread(() -> {
                    closeDialog();
                    readBtData();
                });
            } catch (Exception e) {
                Log.d("MyTag", "Ошибка подключения " + e.getMessage());
                closeConnection();
                runOnUiThread(this::closeDialog);
            } finally {
                synchronized (MainActivity.this) {
                    MainActivity.this.connecting = false;
                }
            }
        }).start();
    }

    private void commitFragment() {
        new DialogFragment().show(getSupportFragmentManager(), "dialog");
    }

    private void closeConnection() {
        try {
            BluetoothSocket socket = this.btSocket;
            if (socket != null) {
                if (socket.isConnected()) {
                    Log.d("MyTag", "Отключаемся");
                }
                socket.close();
            }
        } catch (IOException e) {
            Log.d("MyTag", e.toString());
        }
        this.btSocket = null;
        this.outputStream = null;
        this.inputStream = null;
    }

    // Called from the Bluetooth read/write threads when the link is gone.
    // Without this the app keeps writing into a dead socket ("Broken pipe") and
    // the lamp silently stays on the last effect. Guarded against reconnect storms.
    private void onConnectionLost(String reason) {
        Log.d("MyTag", "Соединение потеряно: " + reason);
        runOnUiThread(() -> {
            long now = System.currentTimeMillis();
            Log.d("MyTag", "Reconnect check: fg=" + this.inForeground + " mac=" + this.macDevice
                    + " connecting=" + this.connecting + " dt=" + (now - this.lastReconnectMs));
            if (!this.inForeground || this.macDevice == null || isFinishing() || now - this.lastReconnectMs < 10000) {
                return;
            }
            this.lastReconnectMs = now;
            closeConnection();
            btConnect(this.macDevice);
        });
    }

    private void closeDialog() {
        Fragment dialog = getSupportFragmentManager().findFragmentByTag("dialog");
        if (dialog != null && dialog.isAdded()) {
            ((DialogFragment) dialog).dismiss();
        }
    }

    private void readDataBase() {
        Query<SaveDevice> query = this.boxStore.query().build();
        List<SaveDevice> find = query.find();
        query.close();
        this.saveDeviceList = new ArrayList<>(find);
        this.dbNameDeviceList.clear();
        this.dbMacDeviceList.clear();
        for (SaveDevice it : this.saveDeviceList) {
            this.dbMacDeviceList.add(String.valueOf(it.getMacDevice()));
            this.dbNameDeviceList.add(String.valueOf(it.getNameDevice()));
        }
        if (this.btAdapter.isEnabled()) {
            addDataBase();
        }
    }

    private void addDataBase() {
        if (this.deviceList.size() > this.saveDeviceList.size()) {
            for (Event.Data it : this.deviceList) {
                Query<SaveDevice> query = this.boxStore.query(SaveDevice_.macDevice.equal(it.getMacAddressDevice())).build();
                List<SaveDevice> found = query.find();
                query.close();
                if (found.isEmpty()) {
                    this.boxStore.put(new SaveDevice(0L, it.getNameDevice(), it.getMacAddressDevice()));
                }
            }
            readDataBase();
        }
        if (this.saveDeviceList.size() > this.deviceList.size()) {
            Log.d("MyLog", this.deviceList.size() + "  " + this.saveDeviceList.size() + ' ');
            ArrayList<String> macDeviceList = new ArrayList<>();
            for (Event.Data it : this.deviceList) {
                macDeviceList.add(it.getMacAddressDevice());
            }
            for (String mac : this.dbMacDeviceList) {
                if (!macDeviceList.contains(mac)) {
                    Query<SaveDevice> query = this.boxStore.query(SaveDevice_.macDevice.equal(mac)).build();
                    List<SaveDevice> device = query.find();
                    query.close();
                    this.boxStore.remove(device);
                }
            }
            this.editor.putString(PREF_MAC_DEVICE, "").apply();
        }
    }

    private void initTextStart() {
        String mac = this.sharedPreferences.getString(PREF_MAC_DEVICE, "");
        Log.d("MyTag", String.valueOf(mac));
        if (this.deviceList.size() > 0) {
            readDataBase();
            Query<SaveDevice> query = this.boxStore.query(SaveDevice_.macDevice.equal(mac)).build();
            List<SaveDevice> found = query.find();
            query.close();
            if (!found.isEmpty()) {
                for (SaveDevice it : found) {
                    this.macDevice = it.getMacDevice();
                    this.binding.textViewDevice.setText(it.getNameDevice());
                    btConnect(it.getMacDevice());
                }
                return;
            }
            this.binding.textViewDevice.setText("Выбор устройства");
            return;
        }
        this.boxStore.removeAll();
        this.editor.putString(PREF_MAC_DEVICE, "");
        this.editor.commit();
        this.binding.textViewDevice.setText("Нет сопряжённых устройств");
    }

    private void onEnableBluetoothResult(ActivityResult result) {
        if (result.getResultCode() == RESULT_OK) {
            initBtAdapter();
            initTextStart();
        }
    }

    private void openBluetooth() {
        this.resultLauncher.launch(new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE));
    }

    @Override
    protected void onPause() {
        super.onPause();
        this.inForeground = false;
        this.watchdogHandler.removeCallbacksAndMessages(null);
        closeConnection();
        closeDialog();
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.inForeground = true;
        this.watchdogHandler.removeCallbacks(this.watchdog);
        this.watchdogHandler.post(this.watchdog);
    }

    @Override
    protected void onStart() {
        super.onStart();
        initPermission();
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        if (!fromUser) {
            return; // programmatic setProgress() from a state packet must not send a command back
        }
        int id = seekBar.getId();
        if (id == R.id.seekBarBrightness) {
            this.key = "brightness";
            this.commands = progress;
            sendJson();
        } else if (id == R.id.seekBarSpeed) {
            this.key = "speed";
            this.commands = progress;
            sendJson();
        }
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        int id = seekBar.getId();
        if (id == R.id.seekBarBrightness) {
            this.key = "stopBrightness";
            sendJson();
        } else if (id == R.id.seekBarSpeed) {
            this.key = "stopSpeed";
            sendJson();
        }
    }

    private void sendJson() {
        String data;
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("key", this.key);
            jsonObject.put("commands", this.commands);
            jsonObject.put("colorId", this.colorId);
            jsonObject.put("color", this.color);
            jsonObject.put("flagColor", this.flagColor);
            JSONArray customColorArray = new JSONArray();
            customColorArray.put(jsonObject);
            JSONObject jsonCommand = new JSONObject();
            jsonCommand.put("jsonCommand", customColorArray);
            data = jsonCommand.toString();
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        if (this.dbNameDeviceList.size() > 0 && data.length() > 0) {
            BluetoothSocket socket = this.btSocket;
            if (socket == null || !socket.isConnected()) {
                // Link is gone: reconnect instead of writing into a dead socket.
                // This command is dropped; the state sent after "hi" refreshes the UI.
                if (this.macDevice != null) {
                    btConnect(this.macDevice, false);
                }
                return;
            }
            writeBtData(data);
        }
    }

    // Sends the phone's local wall-clock time as seconds since the Unix epoch.
    // Local time (not UTC) is sent because the MCU's on/off schedule compares local minutes.
    // (int is enough until 2038-01-19; the MCU stores the value in int64_t.)
    private void sendTimeToDevice() {
        long nowMs = System.currentTimeMillis();
        long localMs = nowMs + TimeZone.getDefault().getOffset(nowMs);
        this.key = "time";
        this.commands = (int) (localMs / 1000L);
        sendJson();
    }

    private void writeBtData(String data) {
        Log.d("MyTag", "TX " + data);
        final byte[] byteArray = data.getBytes(StandardCharsets.UTF_8);
        try {
            BluetoothSocket socket = this.btSocket;
            if (socket != null && socket.isConnected()) {
                this.outputStream = socket.getOutputStream();
            }
        } catch (IOException e) {
            Log.d("MyLog", e.getStackTrace().toString());
        }
        this.btWriter.execute(() -> {
            try {
                BluetoothSocket socket = this.btSocket;
                OutputStream stream = this.outputStream;
                if (socket != null && socket.isConnected() && stream != null) {
                    stream.write(byteArray);
                }
            } catch (IOException e) {
                Log.d("MyTag", e.toString());
                onConnectionLost("write");
            }
        });
    }

    private void readBtData() {
        new Thread(() -> {
            InputStream stream;
            try {
                BluetoothSocket socket = this.btSocket;
                if (socket == null) {
                    return;
                }
                stream = socket.getInputStream();
                this.inputStream = stream;
            } catch (IOException e) {
                Log.d("MyLog", e.toString());
                onConnectionLost("read-open");
                return;
            }
            byte[] buf = new byte[4096];
            while (true) {
                try {
                    int size = stream.read(buf);
                    if (size <= 0) {
                        onConnectionLost("read-eof");
                        return;
                    }
                    Log.d("MyTag", "Size " + size);
                    if (size > 200) {
                        String json = new String(buf, 0, size, StandardCharsets.UTF_8);
                        Log.d("MyTag", json);
                        Log.d("MyTag", String.valueOf(size));
                        runOnUiThread(() -> getDataViewModel().getJsons(json));
                    }
                } catch (IOException e) {
                    Log.d("MyTag", "Ex json  " + e);
                    onConnectionLost("read");
                    return;
                }
            }
        }).start();
    }
}
