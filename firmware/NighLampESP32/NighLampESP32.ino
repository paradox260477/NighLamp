/*
 * NighLamp firmware for ESP32 (classic ESP32 with Bluetooth Classic).
 *
 * Compatible with the NighLamp Android app:
 *   - Bluetooth Classic SPP, JSON protocol
 *   - 38 effects, 45 palettes
 *   - 12 custom colors, power, brightness, speed, timers
 *
 * Dependencies: ESP32 Arduino core (>= 2.0), FastLED (>= 3.4).
 * See ../README.md for wiring and build instructions.
 */

#include <Arduino.h>
#include <FastLED.h>
#include <BluetoothSerial.h>
#include <Preferences.h>

#include "palettes.h"

// ------------------------- User configuration -------------------------
#ifndef DATA_PIN
#define DATA_PIN 23          // LED data pin (GPIO23 on the factory board)
#endif
#ifndef LED_TYPE
#define LED_TYPE WS2812B     // WS2812B, WS2811, SK6812, ...
#endif
#ifndef COLOR_ORDER
#define COLOR_ORDER GRB      // order expected by your LED strip
#endif
#ifndef DEVICE_NAME
#define DEVICE_NAME "Garland" // must match one of the app's supported names (factory name)
#endif

#define MAX_LEDS 512         // app allows 1..512 LEDs
#define NUM_COLORS 12
#define MAX_TIME_MINUTES 1439 // app time pickers: 0..23 h, 1..59 min -> 1..1439; also used as upper bound for safety
#define STATE_MIN_INTERVAL_MS 30 // min gap between state packets (app parses one JSON per BT read)
#define FADE_MS 350             // crossfade when the palette or the effect changes

// Defaults (match a factory device observed in the app)
#define DEF_POWER 1
#define DEF_BRIGHTNESS 255
#define DEF_SPEED 89
#define DEF_MODE_EFFECT 2
#define DEF_MODE_PALETTE 2
#define DEF_EFFECT 18
#define DEF_PALETTE 37
#define DEF_TIME_EFFECT 10
#define DEF_TIME_PALETTE 1
#define DEF_TIMER_OFF 249
#define DEF_SWITCH_TIMER 0
#define DEF_NUMBER_LED 100
#define DEF_SCHEDULE_ENABLED 0
#define DEF_SCHEDULE_ON (18 * 60)   // 18:00 local time
#define DEF_SCHEDULE_OFF (23 * 60)  // 23:00 local time

// ------------------------- Globals -------------------------
CRGB leds[MAX_LEDS];      // effect working buffer (state of the animations)
CRGB ledsShow[MAX_LEDS];  // what is actually sent to the strip
CRGB ledsPrev[MAX_LEDS];  // snapshot taken when a crossfade starts
BluetoothSerial SerialBT;
Preferences prefs;

// ------------------------- Crossfade -------------------------
bool fadeActive = false;
uint32_t fadeStartMs = 0;

// Starts a crossfade from the currently displayed frame to whatever is drawn next.
void startCrossfade() {
  memcpy(ledsPrev, ledsShow, sizeof(ledsPrev));
  fadeStartMs = millis();
  fadeActive = true;
}

// Blends the working buffer into the output buffer and shows it.
void updateDisplay() {
  uint8_t t = 255;
  if (fadeActive) {
    uint32_t elapsed = millis() - fadeStartMs;
    if (elapsed >= FADE_MS) {
      fadeActive = false;
    } else {
      t = (uint8_t)((elapsed * 255UL) / FADE_MS);
    }
  }
  if (fadeActive) {
    for (uint16_t i = 0; i < MAX_LEDS; i++) ledsShow[i] = blend(ledsPrev[i], leds[i], t);
  } else {
    memcpy(ledsShow, leds, sizeof(ledsShow));
  }
  FastLED.show();
}

uint16_t numberLed = DEF_NUMBER_LED;
uint8_t brightness = DEF_BRIGHTNESS;
uint8_t speed = DEF_SPEED;
uint8_t powerState = DEF_POWER;        // p
uint8_t modeEffect = DEF_MODE_EFFECT;  // me: 1 repeat, 2 shuffle, 3 solid color, 4 manual effect
uint8_t modePalette = DEF_MODE_PALETTE;// mp: 1 repeat, 2 shuffle, 3 manual palette
uint8_t effectId = DEF_EFFECT;         // ie: 0..37
uint8_t paletteId = DEF_PALETTE;       // ip: 0..44
uint16_t timeEffect = DEF_TIME_EFFECT;  // te: minutes, 1..1439
uint16_t timePalette = DEF_TIME_PALETTE;// tp: minutes, 1..1439
uint16_t timerOff = DEF_TIMER_OFF;     // to: minutes, 1..1439
uint8_t switchTimer = DEF_SWITCH_TIMER;// sw: 0/1
uint8_t scheduleEnabled = DEF_SCHEDULE_ENABLED; // sch: 0/1, daily on/off schedule
uint16_t scheduleOnMinute = DEF_SCHEDULE_ON;     // onm: minutes from midnight, local time 0..1439
uint16_t scheduleOffMinute = DEF_SCHEDULE_OFF;   // offm: minutes from midnight, local time 0..1439
uint8_t selectedColorId = 0;           // colorId selected by tapping a color card
CRGB customColors[NUM_COLORS];

// ------------------------- Clock / schedule state -------------------------
// The ESP32 has no RTC battery and no NTP module, so the clock is set by the
// Android app right after connecting: the app sends its local time as
// {"key":"time","commands":<seconds since epoch>}. The clock is kept as
// (local epoch at set + elapsed millis) so we do not depend on the system clock.
// After a power loss the time is unknown until the app connects again.
int64_t timeBaseEpoch = 0;       // local epoch seconds at last set
uint32_t timeBaseMillis = 0;     // millis() at that set
bool timeSynced = false;
int32_t lastScheduleDay = -1;
int32_t lastScheduleMinute = -1;

CRGBPalette16 currentPalette;
uint32_t phase = 0;

#include "effects.h"

// Default custom colors (#FFFF2400, #FFB00000, ...)
const uint32_t DEFAULT_COLORS[NUM_COLORS] = {
  0xFF2400, 0xB00000, 0x4B0082, 0x0047AB,
  0x009900, 0xFFA500, 0x007DFF, 0xF754E1,
  0xFC0FC0, 0xFCFCEE, 0xFDE910, 0xBB86FC
};

// ------------------------- Timers -------------------------
uint32_t lastEffectChangeMs = 0;
uint32_t lastPaletteChangeMs = 0;
uint32_t timerOffStartMs = 0;

// ------------------------- Input JSON buffer -------------------------
String rxBuffer;
int rxDepth = 0;
bool rxInString = false;
bool rxEscape = false;

// ------------------------- Preferences -------------------------
void applyBrightness() {
  FastLED.setBrightness(brightness);
}

void applyPalette() {
  selectPalette(paletteId, currentPalette);
}

void applyNumberLeds() {
  if (numberLed < 1) numberLed = 1;
  if (numberLed > MAX_LEDS) numberLed = MAX_LEDS;
  if (numberLed < MAX_LEDS) fill_solid(leds + numberLed, MAX_LEDS - numberLed, CRGB::Black);
}

void loadSettings() {
  if (!prefs.begin("nighlamp", true)) {
    // First boot after flashing: the namespace does not exist yet. Create it once
    // (read-write) so the core does not log nvs_open failed: NOT_FOUND.
    prefs.begin("nighlamp", false);
  }
  powerState = prefs.getUChar("p", DEF_POWER);
  brightness = prefs.getUChar("b", DEF_BRIGHTNESS);
  speed = prefs.getUChar("s", DEF_SPEED);
  modeEffect = prefs.getUChar("me", DEF_MODE_EFFECT);
  modePalette = prefs.getUChar("mp", DEF_MODE_PALETTE);
  effectId = prefs.getUChar("ie", DEF_EFFECT);
  paletteId = prefs.getUChar("ip", DEF_PALETTE);
  timeEffect = prefs.getUShort("te", DEF_TIME_EFFECT);
  timePalette = prefs.getUShort("tp", DEF_TIME_PALETTE);
  timerOff = prefs.getUShort("to", DEF_TIMER_OFF);
  switchTimer = prefs.getUChar("sw", DEF_SWITCH_TIMER);
  numberLed = prefs.getUShort("nl", DEF_NUMBER_LED);
  selectedColorId = prefs.getUChar("cid", 0);
  scheduleEnabled = prefs.getUChar("sch", DEF_SCHEDULE_ENABLED);
  scheduleOnMinute = prefs.getUShort("onm", DEF_SCHEDULE_ON);
  scheduleOffMinute = prefs.getUShort("offm", DEF_SCHEDULE_OFF);

  for (uint8_t i = 0; i < NUM_COLORS; i++) {
    char key[6];
    snprintf(key, sizeof(key), "c%u", i);
    uint32_t c = prefs.getUInt(key, DEFAULT_COLORS[i]);
    customColors[i] = CRGB((c >> 16) & 0xFF, (c >> 8) & 0xFF, c & 0xFF);
  }
  prefs.end();

  // Sanitize everything that can come from old/corrupted NVS.
  powerState = powerState ? 1 : 0;
  switchTimer = switchTimer ? 1 : 0;
  scheduleEnabled = scheduleEnabled ? 1 : 0;
  scheduleOnMinute = (uint16_t)constrain((long)scheduleOnMinute, 0L, 1439L);
  scheduleOffMinute = (uint16_t)constrain((long)scheduleOffMinute, 0L, 1439L);
  if (modeEffect < 1 || modeEffect > 4) modeEffect = DEF_MODE_EFFECT;
  if (modePalette < 1 || modePalette > 3) modePalette = DEF_MODE_PALETTE;
  if (effectId >= EFFECT_COUNT) effectId = 0;
  if (paletteId >= PALETTE_COUNT) paletteId = 0;
  if (selectedColorId >= NUM_COLORS) selectedColorId = 0;
  numberLed = (uint16_t)constrain((long)numberLed, 1L, (long)MAX_LEDS);
  timeEffect = (uint16_t)constrain((long)timeEffect, 1L, (long)MAX_TIME_MINUTES);
  timePalette = (uint16_t)constrain((long)timePalette, 1L, (long)MAX_TIME_MINUTES);
  timerOff = (uint16_t)constrain((long)timerOff, 1L, (long)MAX_TIME_MINUTES);
}

// Scalar settings (saved on every user change and after auto changes).
void saveSettings() {
  prefs.begin("nighlamp", false);
  prefs.putUChar("p", powerState);
  prefs.putUChar("b", brightness);
  prefs.putUChar("s", speed);
  prefs.putUChar("me", modeEffect);
  prefs.putUChar("mp", modePalette);
  prefs.putUChar("ie", effectId);
  prefs.putUChar("ip", paletteId);
  prefs.putUShort("te", timeEffect);
  prefs.putUShort("tp", timePalette);
  prefs.putUShort("to", timerOff);
  prefs.putUChar("sw", switchTimer);
  prefs.putUShort("nl", numberLed);
  prefs.putUChar("cid", selectedColorId);
  prefs.putUChar("sch", scheduleEnabled);
  prefs.putUShort("onm", scheduleOnMinute);
  prefs.putUShort("offm", scheduleOffMinute);
  prefs.end();
}

// Colors are written to NVS only when the user confirms them with OK in the picker.
void saveColors() {
  prefs.begin("nighlamp", false);
  for (uint8_t i = 0; i < NUM_COLORS; i++) {
    char key[6];
    snprintf(key, sizeof(key), "c%u", i);
    uint32_t c = ((uint32_t)customColors[i].r << 16) | ((uint32_t)customColors[i].g << 8) | customColors[i].b;
    prefs.putUInt(key, c);
  }
  prefs.end();
}

// ------------------------- Outgoing state JSON -------------------------
// Important: the Android app ignores messages of 200 bytes or less (readBtData checks
// size > 200), so all 12 colors and all fields must always be present. The message is
// ~251 bytes, is written in one SPP write and is never concatenated with another JSON:
// the app does new JSONObject(readChunk) and throws if the chunk is incomplete or holds
// two objects. State packets are therefore coalesced and sent at most once per
// STATE_MIN_INTERVAL_MS.
bool stateDirty = false;
uint32_t lastStateSentMs = 0;

void requestState() {
  stateDirty = true;
}

void sendStateNow() {
  char out[380];
  int pos = 0;
  pos += snprintf(out + pos, sizeof(out) - pos, "{\"colorArray\":[");
  for (uint8_t i = 0; i < NUM_COLORS; i++) {
    pos += snprintf(out + pos, sizeof(out) - pos, "\"#FF%02X%02X%02X\"%s",
                    (unsigned)customColors[i].r, (unsigned)customColors[i].g, (unsigned)customColors[i].b,
                    (i < NUM_COLORS - 1) ? "," : "");
  }
  pos += snprintf(out + pos, sizeof(out) - pos,
                  "],\"p\":%u,\"b\":%u,\"s\":%u,\"me\":%u,\"mp\":%u,\"ie\":%u,\"ip\":%u,"
                  "\"te\":%u,\"tp\":%u,\"to\":%u,\"nl\":%u,\"sw\":%u,\"sch\":%u,\"onm\":%u,\"offm\":%u}",
                  (unsigned)powerState, (unsigned)brightness, (unsigned)speed,
                  (unsigned)modeEffect, (unsigned)modePalette, (unsigned)effectId, (unsigned)paletteId,
                  (unsigned)timeEffect, (unsigned)timePalette, (unsigned)timerOff,
                  (unsigned)numberLed, (unsigned)switchTimer,
                  (unsigned)scheduleEnabled, (unsigned)scheduleOnMinute, (unsigned)scheduleOffMinute);
  if (pos <= 0 || pos >= (int)sizeof(out)) {
    stateDirty = false;
    return;
  }
  SerialBT.write((const uint8_t*)out, (size_t)pos);
  lastStateSentMs = millis();
  stateDirty = false;
}

void serviceStateSender() {
  if (!stateDirty) return;
  uint32_t now = millis();
  if (lastStateSentMs != 0 && (uint32_t)(now - lastStateSentMs) < STATE_MIN_INTERVAL_MS) return;
  sendStateNow();
}

// ------------------------- Minimal JSON field parsing -------------------------
// Incoming command example:
// {"jsonCommand":[{"key":"brightness","commands":128,"colorId":0,"color":"#RRGGBB","flagColor":0}]}
static inline bool isJsonSpace(char c) {
  return c == ' ' || c == '\t' || c == '\r' || c == '\n';
}

// Returns index right after the colon of "key": or -1 when the key is absent.
int jsonValuePos(const String& s, const char* key) {
  String pat = String("\"") + key + "\"";
  int len = (int)s.length();
  int from = 0;
  while (from < len) {
    int pos = s.indexOf(pat, from);
    if (pos < 0) return -1;
    int p = pos + (int)pat.length();
    while (p < len && isJsonSpace(s[p])) p++;
    if (p < len && s[p] == ':') return p + 1;
    from = pos + 1;
  }
  return -1;
}

long jsonInt(const String& s, const char* key, long defValue) {
  int len = (int)s.length();
  int pos = jsonValuePos(s, key);
  if (pos < 0) return defValue;
  while (pos < len && isJsonSpace(s[pos])) pos++;
  bool neg = false;
  if (pos < len && s[pos] == '-') {
    neg = true;
    pos++;
  }
  long value = 0;
  bool digits = false;
  while (pos < len && s[pos] >= '0' && s[pos] <= '9') {
    value = value * 10 + (s[pos] - '0');
    digits = true;
    pos++;
  }
  if (!digits) return defValue;
  return neg ? -value : value;
}

String jsonString(const String& s, const char* key) {
  int len = (int)s.length();
  int pos = jsonValuePos(s, key);
  if (pos < 0) return String();
  while (pos < len && isJsonSpace(s[pos])) pos++;
  if (pos >= len || s[pos] != '"') return String();
  pos++;
  int end = s.indexOf('"', pos);
  if (end < 0) return String();
  return s.substring(pos, end);
}

int8_t hexNibble(char c) {
  if (c >= '0' && c <= '9') return (int8_t)(c - '0');
  if (c >= 'a' && c <= 'f') return (int8_t)(c - 'a' + 10);
  if (c >= 'A' && c <= 'F') return (int8_t)(c - 'A' + 10);
  return -1;
}

// Accepts "#RRGGBB" or "#AARRGGBB" (the color picker sends '#" + envelope.getHexCode(),
// i.e. #AARRGGBB) and returns true on success.
bool parseHexColor(const String& text, CRGB& color) {
  int len = (int)text.length();
  int start = 0;
  if (len > 0 && text[0] == '#') {
    start = 1;
    len--;
  }
  if (len == 8) {
    // Validate both alpha nibbles as hex too, then drop alpha.
    if (hexNibble(text[start]) < 0 || hexNibble(text[start + 1]) < 0) return false;
    start += 2;
    len -= 2;
  } else if (len != 6) {
    return false;
  }
  uint8_t v[6];
  for (int i = 0; i < 6; i++) {
    int8_t d = hexNibble(text[start + i]);
    if (d < 0) return false;
    v[i] = (uint8_t)d;
  }
  color = CRGB((uint8_t)((v[0] << 4) | v[1]), (uint8_t)((v[2] << 4) | v[3]), (uint8_t)((v[4] << 4) | v[5]));
  return true;
}

// ------------------------- Clock set from the app -------------------------
// No Wi-Fi and no NTP: the app sends its local time on every connection.
// commands = seconds since the Unix epoch in local time (the phone's timezone
// offset is already included), so the schedule can compare local minutes of day.
void setTimeFromApp(long epochSeconds) {
  if (epochSeconds <= 0) return;
  timeBaseEpoch = (int64_t)epochSeconds;
  timeBaseMillis = millis();
  timeSynced = true;
  lastScheduleDay = -1;
  lastScheduleMinute = -1;
  Serial.printf("Time set by app: %lld (local epoch seconds)\n", (long long)timeBaseEpoch);
}

int64_t nowLocalEpoch() {
  if (!timeSynced) return 0;
  return timeBaseEpoch + (int64_t)((uint32_t)(millis() - timeBaseMillis) / 1000UL);
}

// ------------------------- Daily on/off schedule -------------------------
void applySchedulePower(bool on) {
  uint8_t want = on ? 1 : 0;
  if (powerState == want) return;
  powerState = want;
  if (powerState) timerOffStartMs = millis();
  saveSettings();
  requestState();
  Serial.print("Schedule: power ");
  Serial.println(powerState ? "ON" : "OFF");
}

bool minuteInRange(uint16_t eventMinute, int32_t previous, int32_t current) {
  if (previous < 0) return current == (int32_t)eventMinute;
  if (current > previous) return (int32_t)eventMinute > previous && (int32_t)eventMinute <= current;
  if (current < previous) { // crossed midnight
    return (int32_t)eventMinute > previous || (int32_t)eventMinute <= current;
  }
  return current == (int32_t)eventMinute;
}

void serviceSchedule() {
  if (!scheduleEnabled || !timeSynced) return;
  if (scheduleOnMinute == scheduleOffMinute) return; // equal times = no events
  int64_t local = nowLocalEpoch();
  if (local <= 0) return;
  int32_t day = (int32_t)(local / 86400LL);
  int32_t minuteOfDay = (int32_t)((local % 86400LL) / 60LL);
  if (day == lastScheduleDay && minuteOfDay == lastScheduleMinute) return;

  bool sameDay = (day == lastScheduleDay);
  int32_t previous = sameDay ? lastScheduleMinute : -1;
  if (minuteInRange(scheduleOnMinute, previous, minuteOfDay)) applySchedulePower(true);
  if (minuteInRange(scheduleOffMinute, previous, minuteOfDay)) applySchedulePower(false);
  lastScheduleDay = day;
  lastScheduleMinute = minuteOfDay;
}

// ------------------------- Protocol commands -------------------------
void resetEffectTimers() {
  uint32_t now = millis();
  lastEffectChangeMs = now;
  lastPaletteChangeMs = now;
}

void handleAutoEffectChange() {
  if (modeEffect == 1) {
    effectId = (effectId + 1) % EFFECT_COUNT;
  } else if (modeEffect == 2) {
    uint8_t next = effectId;
    if (EFFECT_COUNT > 1) {
      while (next == effectId) next = random8(EFFECT_COUNT);
    }
    effectId = next;
  } else {
    return;
  }
  startCrossfade();
  resetEffectState();
  saveSettings();
  requestState();
}

void handleAutoPaletteChange() {
  if (modePalette == 1) {
    paletteId = (paletteId + 1) % PALETTE_COUNT;
  } else if (modePalette == 2) {
    uint8_t next = paletteId;
    if (PALETTE_COUNT > 1) {
      while (next == paletteId) next = random8(PALETTE_COUNT);
    }
    paletteId = next;
  } else {
    return;
  }
  selectPalette(paletteId, currentPalette);
  startCrossfade();
  saveSettings();
  requestState();
}

void handleCommand(const String& msg) {
  String key = jsonString(msg, "key");
  long commands = jsonInt(msg, "commands", 0);

  if (key == "hi") {
    requestState();
  } else if (key == "time") {
    setTimeFromApp(commands);
  } else if (key == "power") {
    powerState = powerState ? 0 : 1;
    if (powerState) timerOffStartMs = millis();
    saveSettings();
    requestState();
  } else if (key == "brightness") {
    brightness = (uint8_t)constrain(commands, 0L, 255L);
    applyBrightness();
    // No state reply: the app pushes every programmatic SeekBar.setProgress() back as a
    // "brightness" command (onProgressChanged ignores fromUser), so a reply would fight
    // with the user's finger during a drag. State is sent on hi/power/settings/timers.
  } else if (key == "stopBrightness") {
    saveSettings();
    requestState(); // one final state after the drag, never during it
  } else if (key == "speed") {
    speed = (uint8_t)constrain(commands, 0L, 255L);
    // No state reply for the same reason as brightness.
  } else if (key == "stopSpeed") {
    saveSettings();
    requestState(); // one final state after the drag, never during it
  } else if (key == "modeEffect") {
    if (commands == 1 || commands == 2) {
      modeEffect = (uint8_t)commands;
      lastEffectChangeMs = millis();
      saveSettings();
      requestState();
    }
  } else if (key == "modePalette") {
    if (commands == 1 || commands == 2) {
      modePalette = (uint8_t)commands;
      lastPaletteChangeMs = millis();
      saveSettings();
      requestState();
    }
  } else if (key == "effect") {
    if (commands >= 0 && commands < EFFECT_COUNT) {
      effectId = (uint8_t)commands;
      modeEffect = 4; // manual effect selection (stops effect timer)
      startCrossfade();
      resetEffectState();
      saveSettings();
      requestState();
    }
  } else if (key == "palette") {
    if (commands >= 0 && commands < PALETTE_COUNT) {
      paletteId = (uint8_t)commands;
      modePalette = 3; // manual palette selection (stops palette timer)
      selectPalette(paletteId, currentPalette);
      startCrossfade();
      saveSettings();
      requestState();
    }
  } else if (key == "customColor") {
    long colorId = jsonInt(msg, "colorId", -1);
    long flag = jsonInt(msg, "flagColor", 0);
    String colorText = jsonString(msg, "color");
    if (colorId >= 0 && colorId < NUM_COLORS) {
      CRGB c;
      bool valid = parseHexColor(colorText, c);
      if (flag == 1) {
        // Tap on a color card: switch to solid color mode
        selectedColorId = (uint8_t)colorId;
        modeEffect = 3;
        startCrossfade();
        saveSettings();
        requestState();
      } else if (flag == 2) {
        // Dragging in the color picker: live preview only, not persisted yet
        if (valid) customColors[colorId] = c;
        selectedColorId = (uint8_t)colorId;
        modeEffect = 3;
        requestState();
      } else if (flag == 3) {
        // OK in the color picker: save both the colour and the selection
        if (valid) customColors[colorId] = c;
        selectedColorId = (uint8_t)colorId;
        modeEffect = 3;
        startCrossfade();
        saveSettings();
        saveColors();
        requestState();
      }
      // flagColor 0 (opening the picker) needs no action/response
    }
  } else if (key == "numberLed") {
    numberLed = (uint16_t)constrain(commands, 1L, (long)MAX_LEDS);
    applyNumberLeds();
    saveSettings();
    requestState();
  } else if (key == "timeEffect") {
    timeEffect = (uint16_t)constrain(commands, 1L, (long)MAX_TIME_MINUTES);
    lastEffectChangeMs = millis();
    saveSettings();
    requestState();
  } else if (key == "timePalette") {
    timePalette = (uint16_t)constrain(commands, 1L, (long)MAX_TIME_MINUTES);
    lastPaletteChangeMs = millis();
    saveSettings();
    requestState();
  } else if (key == "timerOff") {
    timerOff = (uint16_t)constrain(commands, 1L, (long)MAX_TIME_MINUTES);
    timerOffStartMs = millis();
    saveSettings();
    requestState();
  } else if (key == "switchTimerOnOff") {
    switchTimer = commands ? 1 : 0;
    if (switchTimer) timerOffStartMs = millis();
    saveSettings();
    requestState();
  } else if (key == "scheduleEnabled") {
    scheduleEnabled = commands ? 1 : 0;
    lastScheduleDay = -1;
    lastScheduleMinute = -1;
    saveSettings();
    requestState();
  } else if (key == "scheduleOn") {
    scheduleOnMinute = (uint16_t)constrain(commands, 0L, 1439L);
    lastScheduleDay = -1;
    lastScheduleMinute = -1;
    saveSettings();
    requestState();
  } else if (key == "scheduleOff") {
    scheduleOffMinute = (uint16_t)constrain(commands, 0L, 1439L);
    lastScheduleDay = -1;
    lastScheduleMinute = -1;
    saveSettings();
    requestState();
  }
}

// ------------------------- Bluetooth receive loop -------------------------
void serviceBluetooth() {
  while (SerialBT.available()) {
    char c = (char)SerialBT.read();
    if (rxDepth == 0) {
      if (c == '{') {
        rxDepth = 1;
        rxBuffer = "{";
        rxInString = false;
        rxEscape = false;
      }
      continue;
    }
    rxBuffer += c;
    if (rxInString) {
      if (rxEscape) rxEscape = false;
      else if (c == '\\') rxEscape = true;
      else if (c == '"') rxInString = false;
    } else if (c == '"') {
      rxInString = true;
    } else if (c == '{') {
      rxDepth++;
    } else if (c == '}') {
      rxDepth--;
      if (rxDepth == 0) {
        handleCommand(rxBuffer);
        rxBuffer = "";
      }
    }
    if (rxBuffer.length() > 1024) {
      rxBuffer = "";
      rxDepth = 0;
      rxInString = false;
      rxEscape = false;
    }
  }
}

// ------------------------- Timers in loop -------------------------
void serviceTimers() {
  uint32_t now = millis();

  if (modeEffect == 1 || modeEffect == 2) {
    uint32_t period = (uint32_t)timeEffect * 60000UL;
    if (now - lastEffectChangeMs >= period) {
      lastEffectChangeMs = now;
      handleAutoEffectChange();
    }
  }
  if (modePalette == 1 || modePalette == 2) {
    uint32_t period = (uint32_t)timePalette * 60000UL;
    if (now - lastPaletteChangeMs >= period) {
      lastPaletteChangeMs = now;
      handleAutoPaletteChange();
    }
  }
  if (switchTimer == 1) {
    uint32_t period = (uint32_t)timerOff * 60000UL;
    if (now - timerOffStartMs >= period) {
      powerState = 0;
      switchTimer = 0;
      saveSettings();
      requestState();
    }
  }
}

// ------------------------- Main -------------------------
void setup() {
  Serial.begin(115200);
  delay(100);
  rxBuffer.reserve(1100);

  loadSettings();
  applyPalette();

  FastLED.addLeds<LED_TYPE, DATA_PIN, COLOR_ORDER>(ledsShow, MAX_LEDS);
  FastLED.setBrightness(brightness);
  fill_solid(leds, MAX_LEDS, CRGB::Black);
  fill_solid(ledsShow, MAX_LEDS, CRGB::Black);
  FastLED.show();

  SerialBT.begin(DEVICE_NAME);
  Serial.print("NighLamp started, BT name: ");
  Serial.println(DEVICE_NAME);

  // No RTC and no NTP: the clock is set by the app after it connects, so the
  // on/off schedule stays inactive until then.
  Serial.println("Clock: waiting for the app to send the time");

  resetEffectState();
  resetEffectTimers();
  timerOffStartMs = millis();
}

void loop() {
  serviceBluetooth();
  serviceSchedule();
  serviceTimers();
  serviceStateSender();

  phase += 1 + (speed >> 4);

  if (!powerState) {
    fill_solid(leds, MAX_LEDS, CRGB::Black);
  } else if (modeEffect == 3) {
    // Solid color mode (after tapping a color card or editing in picker)
    fill_solid(leds, MAX_LEDS, CRGB::Black);
    fill_solid(leds, numberLed, customColors[selectedColorId]);
  } else {
    renderEffect(effectId);
    if (numberLed < MAX_LEDS) fill_solid(leds + numberLed, MAX_LEDS - numberLed, CRGB::Black);
  }

  updateDisplay();
  delay(powerState ? 16 : 20);
}
