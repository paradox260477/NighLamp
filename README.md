# NighLamp

Проект управления светодиодной лентой: Android-приложение + прошивка ESP32.

```
nightLamp/
├── app/                      # Android Studio проект (Gradle root, модуль app/mobile)
│   ├── build.gradle, settings.gradle, gradlew, gradle/
│   └── mobile/               # модуль приложения (paradox77.nighlamp)
├── firmware/                 # прошивка ESP32
│   ├── NighLampESP32/        # NighLampESP32.ino, effects.h, palettes.h
│   ├── platformio.ini
│   └── README.md
├── docs/
│   ├── AUDIT.md              # отчёт аудита
│   ├── VERIFY.md             # живая проверка: приложение + заводская прошивка
│   └── reference/            # распакованный APK (локально, не коммитится)
└── .gitignore
```

## Что нового

- **Вкл/выкл по времени** (`sch`, `onm`, `offm`): ежедневное расписание в локальном времени;
  настраивается в приложении: `Настройки → Вкл/выкл по времени`.
- **Время МК от приложения**: Wi-Fi и NTP не нужны. После подключения приложение отправляет
  локальное время телефона (`{"key":"time","commands":<минуты эпохи>}`), МК корректирует часы.
  После потери питания время неизвестно до следующего подключения приложения.
- **Порядок в проекте**: Android-проект — в `app/`, прошивка — в `firmware/`, документация — в `docs/`.
- Исправлен баг приложения с переключателем таймера выключения (`setChecked(switchTimerOnOff == 1)`).
- Проверка на реальной плате с заводской прошивкой: исправлены пикеры расписания, обнуление
  остальных настроек при смене одного значения, начальный цвет пикера, падение на склеенном JSON
  и NPE при записи в отключённый сокет. Подробности — `docs/VERIFY.md`.

## Сборка Android-приложения

```powershell
cd app
.\gradlew.bat :mobile:assembleDebug --offline
```

APK: `app/mobile/build/outputs/apk/debug/mobile-debug.apk`.
Открыть в Android Studio можно папку `app/` (модуль `mobile`).

## Сборка и прошивка ESP32

```powershell
pio run -d firmware
pio run -d firmware -t upload
```

В Arduino IDE выберите `Tools → Partition Scheme → Huge APP (3MB No OTA/1MB SPIFFS)`.
Подробности протокола, времени и расписания — в `firmware/README.md`.
