// 38 effects for NighLamp firmware. Effect index = "Номер эффекта - 1" in the app.
// All effects use the current palette, global brightness and speed.
#pragma once
#include <FastLED.h>

// Globals are defined in NighLampESP32.ino before this header is included:
// CRGB leds[MAX_LEDS]; uint16_t numberLed; uint8_t speed; uint32_t phase; CRGBPalette16 currentPalette;
#define EFFECT_COUNT 48

// The strip is mounted as a 10x10 matrix (indices 38..47 are the 2D effects).
// This panel, seen from the front (LEDs facing the viewer), is wired column by
// column with a serpentine: LED 0 is the bottom-right corner, the first column
// runs upwards, the next one downwards, and so on. Hence: vertical + serpentine
// + both axes flipped relative to the (0,0)=top-left drawing coordinates.
// Other panels can be configured with these macros (build flags), see docs/VERIFY.md.
#ifndef MATRIX_WIDTH
#define MATRIX_WIDTH 10
#endif
#ifndef MATRIX_HEIGHT
#define MATRIX_HEIGHT 10
#endif
#ifndef MATRIX_SERPENTINE
#define MATRIX_SERPENTINE 1
#endif
#ifndef MATRIX_VERTICAL
#define MATRIX_VERTICAL 1
#endif
#ifndef MATRIX_FLIP_X
#define MATRIX_FLIP_X 1
#endif
#ifndef MATRIX_FLIP_Y
#define MATRIX_FLIP_Y 1
#endif

// X/Y (0,0 = top-left) -> LED index in the strip.
static inline uint16_t mx(uint8_t x, uint8_t y) {
  if (x >= MATRIX_WIDTH) x = MATRIX_WIDTH - 1;
  if (y >= MATRIX_HEIGHT) y = MATRIX_HEIGHT - 1;
#if MATRIX_FLIP_X
  x = MATRIX_WIDTH - 1 - x;
#endif
#if MATRIX_FLIP_Y
  y = MATRIX_HEIGHT - 1 - y;
#endif
#if MATRIX_VERTICAL
#if MATRIX_SERPENTINE
  if (x & 1) y = MATRIX_HEIGHT - 1 - y;
#endif
  return (uint16_t)x * MATRIX_HEIGHT + y;
#else
#if MATRIX_SERPENTINE
  if (y & 1) x = MATRIX_WIDTH - 1 - x;
#endif
  return (uint16_t)y * MATRIX_WIDTH + x;
#endif
}

static uint8_t fxHeat[MAX_LEDS];
static uint32_t fxNoiseZ = 0;
static uint32_t fxLastBurst = 0;
static uint16_t fxBurstCenter = 0;
static uint16_t fxBurstRadius = 0;
static uint8_t fxBurstHue = 0;

// State of the 2D matrix effects
static uint8_t mxHeat[MATRIX_HEIGHT][MATRIX_WIDTH];
static uint8_t mxLife[MATRIX_HEIGHT][MATRIX_WIDTH];
static uint32_t mxLifeLast = 0;
static uint8_t mxDropY[MATRIX_WIDTH];
static uint8_t mxDropLen[MATRIX_WIDTH];
static int8_t mxBallX[6], mxBallY[6], mxBallDX[6], mxBallDY[6];
static bool mxBallsInit = false;
static uint16_t mxSnake[MATRIX_WIDTH * MATRIX_HEIGHT];
static uint8_t mxSnakeLen = 0;
static uint8_t mxSnakeDir = 1;
static uint8_t mxFoodX = 0, mxFoodY = 0;
static uint32_t mxSnakeLast = 0;
static uint16_t mxSpiral[MATRIX_WIDTH * MATRIX_HEIGHT];
static bool mxSpiralReady = false;

static inline uint16_t fxN() {
  return numberLed > MAX_LEDS ? MAX_LEDS : numberLed;
}

static inline CRGB fxPal(uint8_t index, uint8_t brightness = 255) {
  return ColorFromPalette(currentPalette, index, brightness, LINEARBLEND);
}

void resetEffectState() {
  memset(fxHeat, 0, sizeof(fxHeat));
  fxNoiseZ = 0;
  fxLastBurst = 0;
  fxBurstCenter = 0;
  fxBurstRadius = 0;
  fxBurstHue = 0;
  memset(mxHeat, 0, sizeof(mxHeat));
  memset(mxLife, 0, sizeof(mxLife));
  memset(mxDropY, 0, sizeof(mxDropY));
  memset(mxDropLen, 0, sizeof(mxDropLen));
  mxLifeLast = 0;
  mxBallsInit = false;
  mxSnakeLen = 0;
  mxSnakeLast = 0;
  mxSpiralReady = false;
  fill_solid(leds, MAX_LEDS, CRGB::Black);
}

// 0: Rainbow (FastLED rainbow, independent of palette)
static void fx0_Rainbow() {
  uint16_t n = fxN();
  fill_rainbow(leds, n, (uint8_t)(phase >> 2), 7);
}

// 1: Moving palette gradient
static void fx1_PaletteMove() {
  uint16_t n = fxN();
  uint8_t base = (uint8_t)(phase >> 2);
  for (uint16_t i = 0; i < n; i++) leds[i] = fxPal(base + i * 3);
}

// 2: Full-palette gradient, slowly moving through the palette
static void fx2_Gradient() {
  uint16_t n = fxN();
  uint8_t base = (uint8_t)(phase >> 3);
  for (uint16_t i = 0; i < n; i++) {
    uint8_t span = n > 1 ? (uint8_t)((uint32_t)i * 255 / (n - 1)) : 0;
    leds[i] = fxPal(base + span);
  }
}

// 3: Flowing palette
static void fx3_Flow() {
  uint16_t n = fxN();
  uint8_t base = (uint8_t)(phase >> 1);
  for (uint16_t i = 0; i < n; i++) leds[i] = fxPal(base + i * 2);
}

// 4: Color wipe forward then clear
static void fx4_ColorWipe() {
  uint16_t n = fxN();
  uint16_t cycle = n * 2;
  uint16_t pos = (phase / 3) % cycle;
  uint8_t col = (uint8_t)((phase / (3UL * cycle)) * 53);
  for (uint16_t i = 0; i < n; i++) {
    bool on;
    if (pos < n) on = (i <= pos);
    else on = (i > pos - n);
    leds[i] = on ? fxPal(col) : CRGB::Black;
  }
}

// 5: Theater chase
static void fx5_TheaterChase() {
  uint16_t n = fxN();
  uint16_t step = (phase >> 2) % 3;
  uint8_t col = (uint8_t)((phase / 120) * 40);
  for (uint16_t i = 0; i < n; i++) {
    if ((i + step) % 3 == 0) leds[i] = fxPal(col + i * 4);
    else leds[i] = CRGB(4, 4, 4);
  }
}

// 6: Single comet
static void fx6_Comet() {
  uint16_t n = fxN();
  uint8_t fade = 40 + (speed >> 3);
  fadeToBlackBy(leds, n, fade);
  uint16_t head = (phase / 2) % n;
  leds[head] = fxPal((uint8_t)(phase / 2));
  if (head + 1 < n) leds[head + 1] = CRGB(120, 120, 120);
}

// 7: Three comets
static void fx7_ThreeComets() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 45);
  for (uint8_t k = 0; k < 3; k++) {
    uint16_t off = n / 3 * k;
    uint16_t head = (phase / 2 + off) % n;
    leds[head] = fxPal((uint8_t)(phase / 2 + k * 85));
    if (head + 1 < n) leds[head + 1] = CRGB(80, 80, 80);
  }
}

// 8: Sinelon
static void fx8_Sinelon() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 40);
  uint8_t bpm = map(speed, 0, 255, 15, 180);
  uint16_t pos = beatsin16(bpm, 0, n - 1);
  leds[pos] += fxPal((uint8_t)phase);
}

// 9: Juggle
static void fx9_Juggle() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 50);
  uint8_t bpm = 10 + (speed >> 3);
  for (uint8_t k = 0; k < 8; k++) {
    uint16_t pos = beatsin16(bpm + k * 2, 0, n - 1, 0, k * 2000);
    leds[pos] += fxPal(k * 32);
  }
}

// 10: Sparkles
static void fx10_Sparkles() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 30);
  if (random8() < 120) {
    uint16_t p = random16(n);
    leds[p] = (random8(4) == 0) ? CRGB::White : fxPal(random8());
  }
}

// 11: Confetti
static void fx11_Confetti() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 20);
  uint8_t count = 1 + (speed >> 6);
  for (uint8_t k = 0; k < count; k++) {
    leds[random16(n)] = fxPal(random8());
  }
}

// 12: Fire 2012
static void fx12_Fire() {
  uint16_t n = fxN();
  uint8_t cooling = 55 + (speed >> 2);
  uint8_t sparking = 120;
  // Cooling step: random8() takes a uint8_t, so clamp for very short strips (n = 1..4).
  uint16_t coolStep = ((uint16_t)cooling * 10) / n + 2;
  if (coolStep > 255) coolStep = 255;
  for (uint16_t i = 0; i < n; i++) {
    fxHeat[i] = qsub8(fxHeat[i], random8((uint8_t)coolStep));
  }
  for (int i = (int)n - 1; i >= 2; i--) {
    fxHeat[i] = (fxHeat[i - 1] + fxHeat[i - 2] + fxHeat[i - 2]) / 3;
  }
  if (random8() < sparking) {
    uint16_t p = random16(n);
    // Keep the spark inside the active strip (the old p = 2 went out of range for n < 3).
    if (p < 2 && n > 2) p = 2;
    fxHeat[p] = qadd8(fxHeat[p], random8(160, 255));
  }
  for (uint16_t i = 0; i < n; i++) {
    leds[i] = ColorFromPalette(currentPalette, fxHeat[i], fxHeat[i], LINEARBLEND);
  }
}

// 13: Fire flicker
static void fx13_FireFlicker() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t v = inoise8(i * 31, phase * 3);
    uint8_t val = qadd8(scale8(v, 170), random8(30, 85));
    leds[i] = fxPal(32 + (v >> 2), val);
  }
}

// 14: Fireworks
static void fx14_Fireworks() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 25);
  uint32_t period = map(speed, 0, 255, 1400, 220);
  if (millis() - fxLastBurst >= period) {
    fxLastBurst = millis();
    fxBurstCenter = random16(n);
    fxBurstRadius = 0;
    fxBurstHue = random8();
  }
  fxBurstRadius += 1 + (speed >> 5);
  if (fxBurstRadius < n) {
    for (int8_t k = 0; k < 6; k++) {
      int32_t pos = (int32_t)fxBurstCenter + ((k & 1) ? -1 : 1) * (int32_t)fxBurstRadius * (k / 2 + 1) / 2;
      if (pos >= 0 && pos < (int32_t)n) {
        leds[pos] = fxPal(fxBurstHue + k * 12);
      }
    }
  }
}

// 15: Breathing
static void fx15_Breath() {
  uint16_t n = fxN();
  uint8_t b = beatsin8(map(speed, 0, 255, 5, 40), 20, 255);
  CRGB c = fxPal(160, b);
  fill_solid(leds, n, c);
}

// 16: Strobe
static void fx16_Strobe() {
  uint16_t n = fxN();
  uint8_t bpm = map(speed, 0, 255, 30, 240);
  bool on = beat8(bpm) < 128;
  for (uint16_t i = 0; i < n; i++) {
    leds[i] = on ? fxPal((uint8_t)(phase / 4 + i * 256 / n)) : CRGB::Black;
  }
}

// 17: Police (two palette colors alternate)
static void fx17_Police() {
  uint16_t n = fxN();
  uint16_t half = n / 2;
  bool flip = ((phase / 25) & 1) != 0;
  for (uint16_t i = 0; i < n; i++) {
    uint16_t p = flip ? (i + half) % n : i;
    leds[i] = (p < half) ? fxPal(0) : fxPal(128);
  }
}

// 18: Wipe from both ends, ping-pong (fills and retracts smoothly)
static void fx18_DualWipe() {
  uint16_t n = fxN();
  uint16_t period = n + 1;
  uint16_t p = (phase / 2) % (2 * period);
  uint16_t pos = (p < period) ? p : (uint16_t)(2 * period - p);
  uint16_t half = pos / 2;
  uint8_t col = (uint8_t)((phase / 70) * 32);
  for (uint16_t i = 0; i < n; i++) {
    if (i < half) leds[i] = fxPal(col);
    else if (i >= n - half) leds[i] = fxPal(col + 128);
    else leds[i] = CRGB::Black;
  }
}

// 19: Aurora
static void fx19_Aurora() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t a = sin8((uint8_t)(phase + i * 8));
    uint8_t b = sin8((uint8_t)((phase >> 1) + i * 3));
    uint8_t idx = (uint8_t)(((uint16_t)a + b) >> 1);
    leds[i] = fxPal(idx);
  }
}

// 20: Ocean waves
static void fx20_Ocean() {
  uint16_t n = fxN();
  uint8_t bpm = map(speed, 0, 255, 8, 70);
  for (uint16_t i = 0; i < n; i++) {
    uint8_t w = beatsin8(bpm, 0, 255, 0, i * 12);
    leds[i] = fxPal(qadd8(w, (uint8_t)(phase >> 2)));
  }
}

// 21: Plasma
static void fx21_Plasma() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t a = sin8((uint8_t)(phase + i * 10));
    uint8_t b = sin8((uint8_t)((phase >> 1) + i * 17));
    uint8_t c = sin8((uint8_t)((phase / 3) - i * 6));
    uint8_t idx = (uint8_t)(((uint16_t)a + b + c) / 3);
    leds[i] = fxPal(idx);
  }
}

// 22: Flowing noise
static void fx22_Noise() {
  uint16_t n = fxN();
  fxNoiseZ += 1 + (speed >> 4);
  for (uint16_t i = 0; i < n; i++) {
    uint8_t v = inoise8(i * 30, (uint16_t)fxNoiseZ);
    leds[i] = fxPal(v);
  }
}

// 23: Noise palette
static void fx23_NoisePalette() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t v = inoise8(i * 8, (uint16_t)(phase * 2));
    leds[i] = fxPal(v);
  }
}

// 24: Twinkle
static void fx24_Twinkle() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 22);
  if (random8() < 100) leds[random16(n)] += fxPal(random8());
}

// 25: Meteor shower
static void fx25_Meteors() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 50);
  uint16_t period = n + 48;
  for (uint8_t m = 0; m < 3; m++) {
    uint16_t pos = (phase / 2 + (uint32_t)m * period / 3) % period;
    if (pos < n) {
      leds[pos] = fxPal(m * 80 + (uint8_t)(phase / 10));
      if (pos >= 1) leds[pos - 1] = fxPal(m * 80 + (uint8_t)(phase / 10), 150);
      if (pos >= 2) leds[pos - 2] = fxPal(m * 80 + (uint8_t)(phase / 10), 80);
    }
  }
}

// 26: Bouncing comet
static void fx26_BounceComet() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 35);
  uint16_t period = (n > 1) ? (n - 1) * 2 : 1;
  uint16_t p = (phase / 2) % period;
  uint16_t pos = (p < n) ? p : period - p;
  leds[pos] = fxPal((uint8_t)(phase / 3));
}

// 27: Pulse rings
static void fx27_Pulse() {
  uint16_t n = fxN();
  int32_t center = (n - 1) / 2;
  uint8_t wave = (uint8_t)(phase >> 1);
  for (uint16_t i = 0; i < n; i++) {
    int32_t d = i > center ? i - center : center - i;
    uint8_t b = sin8((uint8_t)(wave - (uint8_t)(d * 2)));
    leds[i] = fxPal((uint8_t)((phase >> 2) + d), b);
  }
}

// 28: Alternating blocks
static void fx28_Alternate() {
  uint16_t n = fxN();
  uint16_t seg = n / 6;
  if (seg < 4) seg = 4;
  uint16_t shift = (phase >> 3) % (seg * 2);
  for (uint16_t i = 0; i < n; i++) {
    bool second = (((i + shift) / seg) & 1) != 0;
    leds[i] = second ? fxPal(160) : fxPal(0);
  }
}

// 29: Candle
static void fx29_Candle() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t v = inoise8(i * 60, (uint16_t)(phase * 5));
    uint8_t val = qadd8(scale8(v, 180), 75);
    leds[i] = fxPal(32 + (v >> 2), val);
  }
}

// 30: Matrix drops
static void fx30_Matrix() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 40);
  uint16_t period = n + 24;
  for (uint8_t d = 0; d < 5; d++) {
    uint16_t pos = (phase / 2 + d * period / 5) % period;
    if (pos < n) leds[pos] = fxPal(96, 255);
  }
}

// 31: Stars
static void fx31_Stars() {
  uint16_t n = fxN();
  fadeToBlackBy(leds, n, 12);
  if (random8() < 45) {
    leds[random16(n)] = fxPal(random8(), random8(160, 255));
  }
}

// 32: Heartbeat (the palette index slowly walks, so dark palette entries do not
// leave the strip black forever)
static void fx32_Heartbeat() {
  uint16_t n = fxN();
  uint8_t bpm = map(speed, 0, 255, 20, 120);
  uint8_t b = beat8(bpm);
  uint8_t v = 25;
  if (b < 35 || (b >= 60 && b < 95)) v = 255;
  else if (b < 50 || (b >= 75 && b < 110)) v = 130;
  fill_solid(leds, n, fxPal((uint8_t)(phase >> 4), v));
}

// 33: Zigzag palette
static void fx33_Zigzag() {
  uint16_t n = fxN();
  uint16_t period = 510;
  uint16_t p = phase % period;
  uint8_t base = (uint8_t)(p < 256 ? p : period - p);
  for (uint16_t i = 0; i < n; i++) leds[i] = fxPal(base + i * 4);
}

// 34: Running lights (groups)
static void fx34_RunningLights() {
  uint16_t n = fxN();
  uint16_t shift = (phase / 2) % 8;
  uint8_t col = (uint8_t)(phase / 8);
  for (uint16_t i = 0; i < n; i++) {
    if ((i + shift) % 8 < 3) leds[i] = fxPal(col + (i / 8) * 32);
    else leds[i] = CRGB::Black;
  }
}

// 35: Waves
static void fx35_Waves() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t a = sin8((uint8_t)(phase + i * 6));
    uint8_t b = sin8((uint8_t)((phase * 2) + i * 3));
    uint8_t idx = (uint8_t)(((uint16_t)a + b) >> 1);
    leds[i] = fxPal(idx);
  }
}

// 36: Rainbow bounce
static void fx36_RainbowBounce() {
  uint16_t n = fxN();
  uint16_t period = (n > 1) ? (n - 1) * 2 : 1;
  uint16_t p = phase % period;
  uint16_t pos = (p < n) ? p : period - p;
  for (uint16_t i = 0; i < n; i++) {
    uint16_t d = (i > pos) ? i - pos : pos - i;
    uint8_t val = d < 8 ? (uint8_t)(255 - d * 28) : 0;
    leds[i] = fxPal((uint8_t)(phase / 2 + i * 5), val);
  }
}

// 37: Rainbow plasma
static void fx37_RainbowPlasma() {
  uint16_t n = fxN();
  for (uint16_t i = 0; i < n; i++) {
    uint8_t idx = (uint8_t)((phase >> 1) + i * 8 + sin8((uint8_t)(phase + i * 12)));
    leds[i] = fxPal(idx);
  }
}

// ------------------------- 2D effects for the 10x10 matrix -------------------------

// Defined in NighLampESP32.ino (after this header is included).
int64_t nowLocalEpoch();

// 38: 2D plasma
static void fx38_Plasma2D() {
  for (uint8_t y = 0; y < MATRIX_HEIGHT; y++) {
    for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
      uint8_t a = sin8(x * 24 + (uint8_t)phase);
      uint8_t b = sin8(y * 24 + (uint8_t)(phase >> 1));
      uint8_t c = sin8((x + y) * 16 - (uint8_t)phase);
      leds[mx(x, y)] = fxPal((uint8_t)(((uint16_t)a + b + c) / 3));
    }
  }
}

// 39: 2D fire (heat rises from the bottom row)
static void fx39_Fire2D() {
  for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
    if (random8() < 160) {
      mxHeat[MATRIX_HEIGHT - 1][x] = qadd8(mxHeat[MATRIX_HEIGHT - 1][x], random8(80, 255));
    }
  }
  for (int y = 0; y < MATRIX_HEIGHT - 1; y++) {
    for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
      uint8_t l = mxHeat[y + 1][(x + MATRIX_WIDTH - 1) % MATRIX_WIDTH];
      uint8_t r = mxHeat[y + 1][(x + 1) % MATRIX_WIDTH];
      mxHeat[y][x] = (uint8_t)(((uint16_t)l + mxHeat[y + 1][x] + r) / 3);
    }
  }
  uint8_t cooling = 30 + (speed >> 2);
  for (uint8_t y = 0; y < MATRIX_HEIGHT; y++) {
    for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
      mxHeat[y][x] = qsub8(mxHeat[y][x], random8(cooling));
      leds[mx(x, y)] = ColorFromPalette(currentPalette, mxHeat[y][x], mxHeat[y][x], LINEARBLEND);
    }
  }
}

// 40: Matrix rain
static void fx40_MatrixRain() {
  fill_solid(leds, MATRIX_WIDTH * MATRIX_HEIGHT, CRGB::Black);
  for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
    if (mxDropLen[x] == 0) {
      if (random8() < 50) {
        mxDropY[x] = 0;
        mxDropLen[x] = random8(3, MATRIX_HEIGHT + 1);
      }
      continue;
    }
    uint8_t head = mxDropY[x];
    for (uint8_t k = 0; k < mxDropLen[x]; k++) {
      if (head >= k) {
        uint8_t y = head - k;
        if (y < MATRIX_HEIGHT) {
          leds[mx(x, y)] = fxPal(96, k == 0 ? 255 : (uint8_t)(200 - k * 18));
        }
      }
    }
    mxDropY[x]++;
    if (mxDropY[x] > MATRIX_HEIGHT + mxDropLen[x]) mxDropLen[x] = 0;
  }
}

// 41: Spiral
static void buildSpiralOrder() {
  int16_t left = 0, top = 0, right = MATRIX_WIDTH - 1, bottom = MATRIX_HEIGHT - 1;
  uint16_t i = 0;
  while (left <= right && top <= bottom && i < MATRIX_WIDTH * MATRIX_HEIGHT) {
    for (int x = left; x <= right && i < MATRIX_WIDTH * MATRIX_HEIGHT; x++) mxSpiral[i++] = mx((uint8_t)x, (uint8_t)top);
    top++;
    for (int y = top; y <= bottom && i < MATRIX_WIDTH * MATRIX_HEIGHT; y++) mxSpiral[i++] = mx((uint8_t)right, (uint8_t)y);
    right--;
    if (top <= bottom) {
      for (int x = right; x >= left && i < MATRIX_WIDTH * MATRIX_HEIGHT; x--) mxSpiral[i++] = mx((uint8_t)x, (uint8_t)bottom);
      bottom--;
    }
    if (left <= right) {
      for (int y = bottom; y >= top && i < MATRIX_WIDTH * MATRIX_HEIGHT; y--) mxSpiral[i++] = mx((uint8_t)left, (uint8_t)y);
      left++;
    }
  }
}

static void fx41_Spiral() {
  if (!mxSpiralReady) {
    buildSpiralOrder();
    mxSpiralReady = true;
  }
  fadeToBlackBy(leds, MATRIX_WIDTH * MATRIX_HEIGHT, 60);
  uint16_t step = (phase >> 2) % (MATRIX_WIDTH * MATRIX_HEIGHT);
  leds[mxSpiral[step]] = fxPal((uint8_t)(step * 2));
}

// 42: Radial waves from a wandering centre
static void fx42_RadialWaves() {
  int8_t cx = (int8_t)(4 + (sin8((uint8_t)(phase >> 2)) >> 5));
  int8_t cy = (int8_t)(4 + (cos8((uint8_t)(phase / 3)) >> 5));
  uint8_t hue = (uint8_t)(phase >> 2);
  for (uint8_t y = 0; y < MATRIX_HEIGHT; y++) {
    for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
      int8_t dx = (int8_t)x - cx;
      int8_t dy = (int8_t)y - cy;
      uint8_t d = (uint8_t)sqrt16((uint16_t)(dx * dx + dy * dy));
      uint8_t v = sin8((uint8_t)(d * 28 - phase * 2));
      leds[mx(x, y)] = fxPal((uint8_t)(hue + d * 3), v);
    }
  }
}

// 43: Bouncing balls with trails
static void fx43_BouncingBalls() {
  if (!mxBallsInit) {
    for (uint8_t k = 0; k < 6; k++) {
      mxBallX[k] = random8(MATRIX_WIDTH);
      mxBallY[k] = random8(MATRIX_HEIGHT);
      mxBallDX[k] = random8(2) ? 1 : -1;
      mxBallDY[k] = random8(2) ? 1 : -1;
    }
    mxBallsInit = true;
  }
  fadeToBlackBy(leds, MATRIX_WIDTH * MATRIX_HEIGHT, 30);
  for (uint8_t k = 0; k < 6; k++) {
    mxBallX[k] += mxBallDX[k];
    mxBallY[k] += mxBallDY[k];
    if (mxBallX[k] <= 0 || mxBallX[k] >= MATRIX_WIDTH - 1) mxBallDX[k] = -mxBallDX[k];
    if (mxBallY[k] <= 0 || mxBallY[k] >= MATRIX_HEIGHT - 1) mxBallDY[k] = -mxBallDY[k];
    if (mxBallX[k] < 0) mxBallX[k] = 0;
    if (mxBallX[k] > MATRIX_WIDTH - 1) mxBallX[k] = MATRIX_WIDTH - 1;
    if (mxBallY[k] < 0) mxBallY[k] = 0;
    if (mxBallY[k] > MATRIX_HEIGHT - 1) mxBallY[k] = MATRIX_HEIGHT - 1;
    leds[mx((uint8_t)mxBallX[k], (uint8_t)mxBallY[k])] = fxPal((uint8_t)(k * 40), 255);
  }
}

// 44: Self-playing snake
static void fx44_Snake() {
  if (mxSnakeLen == 0) {
    uint8_t x = MATRIX_WIDTH / 2, y = MATRIX_HEIGHT / 2;
    mxSnakeLen = 3;
    for (uint8_t k = 0; k < 3; k++) mxSnake[k] = mx((uint8_t)(x - k), y);
    mxSnakeDir = 1;
    mxFoodX = random8(MATRIX_WIDTH);
    mxFoodY = random8(MATRIX_HEIGHT);
    mxSnakeLast = millis();
  }
  uint32_t stepMs = (uint32_t)map(speed, 0, 255, 350, 60);
  if (millis() - mxSnakeLast >= stepMs) {
    mxSnakeLast = millis();
    uint16_t head = mxSnake[0];
    int8_t hx = (int8_t)(head % MATRIX_WIDTH);
    int8_t hy = (int8_t)(head / MATRIX_WIDTH);
    if (random8() < 40) {
      mxSnakeDir = random8(2) ? (uint8_t)((mxSnakeDir + 1) & 3) : (uint8_t)((mxSnakeDir + 3) & 3);
    }
    int8_t dx = 0, dy = 0;
    switch (mxSnakeDir) {
      case 0: dy = -1; break;
      case 1: dx = 1; break;
      case 2: dy = 1; break;
      default: dx = -1; break;
    }
    uint8_t nx = (uint8_t)((hx + dx + MATRIX_WIDTH) % MATRIX_WIDTH);
    uint8_t ny = (uint8_t)((hy + dy + MATRIX_HEIGHT) % MATRIX_HEIGHT);
    uint16_t nhead = mx(nx, ny);
    bool hit = false;
    for (uint8_t k = 0; k < mxSnakeLen; k++) {
      if (mxSnake[k] == nhead) hit = true;
    }
    if (hit) {
      mxSnakeLen = 0; // restart on the next frame
      return;
    }
    bool grow = (nx == mxFoodX && ny == mxFoodY);
    if (grow) {
      if (mxSnakeLen < MATRIX_WIDTH * MATRIX_HEIGHT) mxSnakeLen++;
      mxFoodX = random8(MATRIX_WIDTH);
      mxFoodY = random8(MATRIX_HEIGHT);
    }
    for (int k = (int)mxSnakeLen - 1; k > 0; k--) mxSnake[k] = mxSnake[k - 1];
    mxSnake[0] = nhead;
  }
  fill_solid(leds, MATRIX_WIDTH * MATRIX_HEIGHT, CRGB::Black);
  leds[mx(mxFoodX, mxFoodY)] = CRGB::Red;
  for (uint8_t k = 0; k < mxSnakeLen; k++) {
    leds[mxSnake[k]] = fxPal((uint8_t)(k * 8), k == 0 ? 255 : 160);
  }
}

// 45: Conway's Game of Life
static void fx45_Life() {
  if (millis() - mxLifeLast >= 200) {
    mxLifeLast = millis();
    uint8_t next[MATRIX_HEIGHT][MATRIX_WIDTH];
    uint8_t alive = 0;
    for (uint8_t y = 0; y < MATRIX_HEIGHT; y++) {
      for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
        uint8_t neighbors = 0;
        for (int8_t oy = -1; oy <= 1; oy++) {
          for (int8_t ox = -1; ox <= 1; ox++) {
            if (ox == 0 && oy == 0) continue;
            uint8_t px = (uint8_t)((x + ox + MATRIX_WIDTH) % MATRIX_WIDTH);
            uint8_t py = (uint8_t)((y + oy + MATRIX_HEIGHT) % MATRIX_HEIGHT);
            neighbors += mxLife[py][px] ? 1 : 0;
          }
        }
        bool cell = mxLife[y][x] != 0;
        next[y][x] = (cell && (neighbors == 2 || neighbors == 3)) || (!cell && neighbors == 3);
        alive += next[y][x];
      }
    }
    memcpy(mxLife, next, sizeof(mxLife));
    if (alive < 4 || alive > 70) {
      for (uint8_t y = 0; y < MATRIX_HEIGHT; y++) {
        for (uint8_t x = 0; x < MATRIX_WIDTH; x++) mxLife[y][x] = random8() < 40;
      }
    }
  }
  for (uint8_t y = 0; y < MATRIX_HEIGHT; y++) {
    for (uint8_t x = 0; x < MATRIX_WIDTH; x++) {
      leds[mx(x, y)] = mxLife[y][x] ? fxPal((uint8_t)(x * 16 + y * 8 + (phase >> 3)), 255) : CRGB::Black;
    }
  }
}

// 46: Scrolling clock (HH:MM) using the time sent by the app
static const uint8_t CLOCK_FONT[10][5] = {
  {0b111, 0b101, 0b101, 0b101, 0b111}, // 0
  {0b010, 0b110, 0b010, 0b010, 0b111}, // 1
  {0b111, 0b001, 0b111, 0b100, 0b111}, // 2
  {0b111, 0b001, 0b111, 0b001, 0b111}, // 3
  {0b101, 0b101, 0b111, 0b001, 0b001}, // 4
  {0b111, 0b100, 0b111, 0b001, 0b111}, // 5
  {0b111, 0b100, 0b111, 0b101, 0b111}, // 6
  {0b111, 0b001, 0b010, 0b010, 0b010}, // 7
  {0b111, 0b101, 0b111, 0b101, 0b111}, // 8
  {0b111, 0b101, 0b111, 0b001, 0b111}, // 9
};

static void fx46_Clock() {
  int64_t now = nowLocalEpoch();
  char text[6] = "--:--";
  if (now > 0) {
    int hh = (int)((now % 86400) / 3600);
    int mm = (int)((now % 3600) / 60);
    snprintf(text, sizeof(text), "%02d:%02d", hh, mm);
  }
  // 5 glyphs (3 px) + colon (1 px) + gaps: 3+1+3+1+1+1+3+1+3 = 17 px, 5 px tall
  const int textWidth = 17;
  int scroll = (int)((millis() / 80) % (uint32_t)(MATRIX_WIDTH + textWidth + 4));
  int startX = MATRIX_WIDTH - scroll;
  fill_solid(leds, MATRIX_WIDTH * MATRIX_HEIGHT, CRGB::Black);
  int pos = 0;
  for (const char* c = text; *c; c++) {
    if (*c == ':') {
      for (uint8_t gy = 0; gy < 5; gy++) {
        if (gy != 1 && gy != 3) continue;
        int px = startX + pos;
        if (px >= 0 && px < MATRIX_WIDTH) leds[mx((uint8_t)px, (uint8_t)(gy + 2))] = fxPal(0, 255);
      }
      pos += 1;
    } else if (*c >= '0' && *c <= '9') {
      const uint8_t* glyph = CLOCK_FONT[*c - '0'];
      for (uint8_t gy = 0; gy < 5; gy++) {
        for (uint8_t gx = 0; gx < 3; gx++) {
          if (!(glyph[gy] & (1 << (2 - gx)))) continue;
          int px = startX + pos + gx;
          if (px >= 0 && px < MATRIX_WIDTH) {
            leds[mx((uint8_t)px, (uint8_t)(gy + 2))] = fxPal((uint8_t)(pos * 12 + (phase >> 2)));
          }
        }
      }
      pos += 3;
    } else {
      pos += 3;
    }
    pos += 1;
  }
}

// 47: Matrix layout test. Looking at the lamp:
// top-left red, top-right green, bottom-left blue, bottom-right white, centre yellow.
static void fx47_MatrixTest() {
  fill_solid(leds, MATRIX_WIDTH * MATRIX_HEIGHT, CRGB::Black);
  leds[mx(0, 0)] = CRGB::Red;
  leds[mx(MATRIX_WIDTH - 1, 0)] = CRGB::Green;
  leds[mx(0, MATRIX_HEIGHT - 1)] = CRGB::Blue;
  leds[mx(MATRIX_WIDTH - 1, MATRIX_HEIGHT - 1)] = CRGB::White;
  leds[mx(MATRIX_WIDTH / 2, MATRIX_HEIGHT / 2)] = CRGB::Yellow;
}

void renderEffect(uint8_t id) {
  switch (id) {
    case 0:  fx0_Rainbow(); break;
    case 1:  fx1_PaletteMove(); break;
    case 2:  fx2_Gradient(); break;
    case 3:  fx3_Flow(); break;
    case 4:  fx4_ColorWipe(); break;
    case 5:  fx5_TheaterChase(); break;
    case 6:  fx6_Comet(); break;
    case 7:  fx7_ThreeComets(); break;
    case 8:  fx8_Sinelon(); break;
    case 9:  fx9_Juggle(); break;
    case 10: fx10_Sparkles(); break;
    case 11: fx11_Confetti(); break;
    case 12: fx12_Fire(); break;
    case 13: fx13_FireFlicker(); break;
    case 14: fx14_Fireworks(); break;
    case 15: fx15_Breath(); break;
    case 16: fx16_Strobe(); break;
    case 17: fx17_Police(); break;
    case 18: fx18_DualWipe(); break;
    case 19: fx19_Aurora(); break;
    case 20: fx20_Ocean(); break;
    case 21: fx21_Plasma(); break;
    case 22: fx22_Noise(); break;
    case 23: fx23_NoisePalette(); break;
    case 24: fx24_Twinkle(); break;
    case 25: fx25_Meteors(); break;
    case 26: fx26_BounceComet(); break;
    case 27: fx27_Pulse(); break;
    case 28: fx28_Alternate(); break;
    case 29: fx29_Candle(); break;
    case 30: fx30_Matrix(); break;
    case 31: fx31_Stars(); break;
    case 32: fx32_Heartbeat(); break;
    case 33: fx33_Zigzag(); break;
    case 34: fx34_RunningLights(); break;
    case 35: fx35_Waves(); break;
    case 36: fx36_RainbowBounce(); break;
    case 37: fx37_RainbowPlasma(); break;
    case 38: fx38_Plasma2D(); break;
    case 39: fx39_Fire2D(); break;
    case 40: fx40_MatrixRain(); break;
    case 41: fx41_Spiral(); break;
    case 42: fx42_RadialWaves(); break;
    case 43: fx43_BouncingBalls(); break;
    case 44: fx44_Snake(); break;
    case 45: fx45_Life(); break;
    case 46: fx46_Clock(); break;
    case 47: fx47_MatrixTest(); break;
    default: fx0_Rainbow(); break;
  }
}
