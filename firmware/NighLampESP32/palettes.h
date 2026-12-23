// Palettes for NighLamp firmware, in the same order as in the Android app.
// 34 palettes use the original FastLED/cpt-city gradient definitions (gamma 2.6/2.2/2.5).
// 11 palettes are restored from the app preview images.
#pragma once
#include <FastLED.h>

// 0: Sunset_Real_gp
DEFINE_GRADIENT_PALETTE( Sunset_Real_gp_pal ) {
    0, 120,   0,   0,
   22, 179,  22,   0,
   51, 255, 104,   0,
   85, 167,  22,  18,
  135, 100,   0, 103,
  198,  16,   0, 130,
  255,   0,   0, 160
};

// 1: es_rivendell_15_gp
DEFINE_GRADIENT_PALETTE( es_rivendell_15_gp_pal ) {
    0,   1,  14,   5,
  101,  16,  36,  14,
  165,  56,  68,  30,
  242, 150, 156,  99,
  255, 150, 156,  99
};

// 2: es_ocean_breeze_036_gp
DEFINE_GRADIENT_PALETTE( es_ocean_breeze_036_gp_pal ) {
    0,   1,   6,   7,
   89,   1,  99, 111,
  153, 144, 209, 255,
  255,   0,  73,  82
};

// 3: rgi_15_gp
DEFINE_GRADIENT_PALETTE( rgi_15_gp_pal ) {
    0,   4,   1,  31,
   31,  55,   1,  16,
   63, 197,   3,   7,
   95,  59,   2,  17,
  127,   6,   2,  34,
  159,  39,   6,  33,
  191, 112,  13,  32,
  223,  56,   9,  35,
  255,  22,   6,  38
};

// 4: retro2_16_gp
DEFINE_GRADIENT_PALETTE( retro2_16_gp_pal ) {
    0, 188, 135,   1,
  255,  46,   7,   1
};

// 5: Analogous_1_gp
DEFINE_GRADIENT_PALETTE( Analogous_1_gp_pal ) {
    0,   3,   0, 255,
   63,  23,   0, 255,
  127,  67,   0, 255,
  191, 142,   0,  45,
  255, 255,   0,   0
};

// 6: es_pinksplash_08_gp
DEFINE_GRADIENT_PALETTE( es_pinksplash_08_gp_pal ) {
    0, 126,  11, 255,
  127, 197,   1,  22,
  175, 210, 157, 172,
  221, 157,   3, 112,
  255, 157,   3, 112
};

// 7: Coral_reef_gp
DEFINE_GRADIENT_PALETTE( Coral_reef_gp_pal ) {
    0,  40, 199, 197,
   50,  10, 152, 155,
   96,   1, 111, 120,
   96,  43, 127, 162,
  139,  10,  73, 111,
  255,   1,  34,  71
};

// 8: gr17_hult
DEFINE_GRADIENT_PALETTE( gr17_hult_pal ) {
    0, 208, 206, 204,
   17, 244, 242, 242,
   34, 189, 187, 185,
   51, 228, 226, 225,
   68, 182, 179, 179,
   85, 174, 172, 172,
  102, 201, 200, 200,
  119, 146, 143, 143,
  136, 224, 221, 221,
  153, 149, 146, 146,
  170, 223, 220, 220,
  187, 145, 142, 142,
  204, 208, 207, 207,
  221, 205, 202, 202,
  238, 178, 175, 175,
  255, 123, 122, 121
};

// 9: es_pinksplash_07_gp
DEFINE_GRADIENT_PALETTE( es_pinksplash_07_gp_pal ) {
    0, 229,   1,   1,
   61, 242,   4,  63,
  101, 255,  12, 255,
  127, 249,  81, 252,
  153, 255,  11, 235,
  193, 244,   5,  68,
  255, 232,   1,   5
};

// 10: es_vintage_01_gp
DEFINE_GRADIENT_PALETTE( es_vintage_01_gp_pal ) {
    0,   4,   1,   1,
   51,  16,   0,   1,
   76,  97, 104,   3,
  101, 255, 131,  19,
  127,  67,   9,   4,
  153,  16,   0,   1,
  229,   4,   1,   1,
  255,   4,   1,   1
};

// 11: departure_gp
DEFINE_GRADIENT_PALETTE( departure_gp_pal ) {
    0,   8,   3,   0,
   42,  23,   7,   0,
   63,  75,  38,   6,
   84, 169,  99,  38,
  106, 213, 169, 119,
  116, 255, 255, 255,
  138, 135, 255, 138,
  148,  22, 255,  24,
  170,   0, 255,   0,
  191,   0, 136,   0,
  212,   0,  55,   0,
  255,   0,  55,   0
};

// 12: es_landscape_64_gp
DEFINE_GRADIENT_PALETTE( es_landscape_64_gp_pal ) {
    0,   0,   0,   0,
   37,   2,  25,   1,
   76,  15, 115,   5,
  127,  79, 213,   1,
  128, 126, 211,  47,
  130, 188, 209, 247,
  153, 144, 182, 205,
  204,  59, 117, 250,
  255,   1,  37, 192
};

// 13: es_landscape_33_gp
DEFINE_GRADIENT_PALETTE( es_landscape_33_gp_pal ) {
    0,   1,   5,   0,
   19,  32,  23,   1,
   38, 161,  55,   1,
   63, 229, 144,   1,
   66,  39, 142,  74,
  255,   1,   4,   1
};

// 14: rainbowsherbet_gp
DEFINE_GRADIENT_PALETTE( rainbowsherbet_gp_pal ) {
    0, 255,  33,   4,
   43, 255,  68,  25,
   86, 255,   7,  25,
  127, 255,  82, 103,
  170, 255, 255, 242,
  209,  42, 255,  22,
  255,  87, 255,  65
};

// 15: gr65_hult_gp
DEFINE_GRADIENT_PALETTE( gr65_hult_gp_pal ) {
    0, 247, 176, 247,
   48, 255, 136, 255,
   89, 220,  29, 226,
  160,   7,  82, 178,
  216,   1, 124, 109,
  255,   1, 124, 109
};

// 16: gr64_hult_gp
DEFINE_GRADIENT_PALETTE( gr64_hult_gp_pal ) {
    0,   1, 124, 109,
   66,   1,  93,  79,
  104,  52,  65,   1,
  130, 115, 127,   1,
  150,  52,  65,   1,
  201,   1,  86,  72,
  239,   0,  55,  45,
  255,   0,  55,  45
};

// 17: GMT_drywet_gp
DEFINE_GRADIENT_PALETTE( GMT_drywet_gp_pal ) {
    0,  47,  30,   2,
   42, 213, 147,  24,
   84, 103, 219,  52,
  127,   3, 219, 207,
  170,   1,  48, 214,
  212,   1,   1, 111,
  255,   1,   7,  33
};

// 18: ib_jul01_gp
DEFINE_GRADIENT_PALETTE( ib_jul01_gp_pal ) {
    0, 194,   1,   1,
   94,   1,  29,  18,
  132,  57, 131,  28,
  255, 113,   1,   1
};

// 19: es_vintage_57_gp
DEFINE_GRADIENT_PALETTE( es_vintage_57_gp_pal ) {
    0,   2,   1,   1,
   53,  18,   1,   0,
  104,  69,  29,   1,
  153, 167, 135,  10,
  255,  46,  56,   4
};

// 20: ib15_gp
DEFINE_GRADIENT_PALETTE( ib15_gp_pal ) {
    0, 113,  91, 147,
   72, 157,  88,  78,
   89, 208,  85,  33,
  107, 255,  29,  11,
  141, 137,  31,  39,
  255,  59,  33,  89
};

// 21: Fuschia_7_gp
DEFINE_GRADIENT_PALETTE( Fuschia_7_gp_pal ) {
    0,  43,   3, 153,
   63, 100,   4, 103,
  127, 188,   5,  66,
  191, 161,  11, 115,
  255, 135,  20, 182
};

// 22: es_emerald_dragon_08_gp
DEFINE_GRADIENT_PALETTE( es_emerald_dragon_08_gp_pal ) {
    0,  97, 255,   1,
  101,  47, 133,   1,
  178,  13,  43,   1,
  255,   2,  10,   1
};

// 23: lava_gp
DEFINE_GRADIENT_PALETTE( lava_gp_pal ) {
    0,   0,   0,   0,
   46,  18,   0,   0,
   96, 113,   0,   0,
  108, 142,   3,   1,
  119, 175,  17,   1,
  146, 213,  44,   2,
  174, 255,  82,   4,
  188, 255, 115,   4,
  202, 255, 156,   4,
  218, 255, 203,   4,
  234, 255, 255,   4,
  244, 255, 255,  71,
  255, 255, 255, 255
};

// 24: fire_gp
DEFINE_GRADIENT_PALETTE( fire_gp_pal ) {
    0,   1,   1,   0,
   76,  32,   5,   0,
  146, 192,  24,   0,
  197, 220, 105,   5,
  240, 252, 255,  31,
  250, 252, 255, 111,
  255, 255, 255, 255
};

// 25: Colorfull_gp
DEFINE_GRADIENT_PALETTE( Colorfull_gp_pal ) {
    0,  10,  85,   5,
   25,  29, 109,  18,
   60,  59, 138,  42,
   93,  83,  99,  52,
  106, 110,  66,  64,
  109, 123,  49,  65,
  113, 139,  35,  66,
  116, 192, 117,  98,
  124, 255, 255, 137,
  168, 100, 180, 155,
  255,  22, 121, 174
};

// 26: Magenta_Evening_gp
DEFINE_GRADIENT_PALETTE( Magenta_Evening_gp_pal ) {
    0,  71,  27,  39,
   31, 130,  11,  51,
   63, 213,   2,  64,
   70, 232,   1,  66,
   76, 252,   1,  69,
  108, 123,   2,  51,
  255,  46,   9,  35
};

// 27: Pink_Purple_gp
DEFINE_GRADIENT_PALETTE( Pink_Purple_gp_pal ) {
    0,  19,   2,  39,
   25,  26,   4,  45,
   51,  33,   6,  52,
   76,  68,  62, 125,
  102, 118, 187, 240,
  109, 163, 215, 247,
  114, 217, 244, 255,
  122, 159, 149, 221,
  149, 113,  78, 188,
  183, 128,  57, 155,
  255, 146,  40, 123
};

// 28: es_autumn_19_gp
DEFINE_GRADIENT_PALETTE( es_autumn_19_gp_pal ) {
    0,  26,   1,   1,
   51,  67,   4,   1,
   84, 118,  14,   1,
  104, 137, 152,  52,
  112, 113,  65,   1,
  122, 133, 149,  59,
  124, 137, 152,  52,
  135, 113,  65,   1,
  142, 139, 154,  46,
  163, 113,  13,   1,
  204,  55,   3,   1,
  249,  17,   1,   1,
  255,  17,   1,   1
};

// 29: BlacK_Blue_Magenta_White_gp
DEFINE_GRADIENT_PALETTE( BlacK_Blue_Magenta_White_gp_pal ) {
    0,   0,   0,   0,
   42,   0,   0,  45,
   84,   0,   0, 255,
  127,  42,   0, 255,
  170, 255,   0, 255,
  212, 255,  55, 255,
  255, 255, 255, 255
};

// 30: BlacK_Magenta_Red_gp
DEFINE_GRADIENT_PALETTE( BlacK_Magenta_Red_gp_pal ) {
    0,   0,   0,   0,
   63,  42,   0,  45,
  127, 255,   0, 255,
  191, 255,   0,  45,
  255, 255,   0,   0
};

// 31: BlacK_Red_Magenta_Yellow_gp
DEFINE_GRADIENT_PALETTE( BlacK_Red_Magenta_Yellow_gp_pal ) {
    0,   0,   0,   0,
   42,  42,   0,   0,
   84, 255,   0,   0,
  127, 255,   0,  45,
  170, 255,   0, 255,
  212, 255,  55,  45,
  255, 255, 255,   0
};

// 32: Blue_Cyan_Yellow_gp
DEFINE_GRADIENT_PALETTE( Blue_Cyan_Yellow_gp_pal ) {
    0,   0,   0, 255,
   63,   0,  55, 255,
  127,   0, 255, 255,
  191,  42, 255,  45,
  255, 255, 255,   0
};

// 33: jet_gp
DEFINE_GRADIENT_PALETTE( jet_gp_pal ) {
    0,   0,   1, 190,
   17,   0,   0, 254,
   34,   0,  62, 255,
   51,   0, 128, 255,
   68,   1, 190, 255,
   85,   0, 254, 254,
  102,  61, 255, 254,
  119, 126, 255, 191,
  136, 190, 255, 125,
  153, 254, 255,  63,
  170, 254, 254,   0,
  187, 255, 190,   0,
  204, 255, 127,   0,
  221, 255,  63,   0,
  238, 253,   1,   0,
  255, 190,   0,   0
};

// 34: prism_gp
DEFINE_GRADIENT_PALETTE( prism_gp_pal ) {
    0, 254,   0,   0,
   17, 255, 127,   0,
   34, 253, 254,   2,
   51,   0, 253,   2,
   68,   0,   3, 250,
   85, 170,   0, 255,
  102, 253,   0,   2,
  119, 255, 125,   1,
  136, 253, 254,   0,
  153,   1, 251,   3,
  170,   0,   1, 252,
  187, 171,   0, 252,
  204, 254,   0,   3,
  221, 255, 126,   0,
  238, 253, 254,   0,
  255,   1, 255,   1
};

// 35: ramp_gp
DEFINE_GRADIENT_PALETTE( ramp_gp_pal ) {
    0,   0,   0,   0,
   84,   0,   0, 255,
   84,   0,   0,   0,
  170,   0, 255,   0,
  170,   0,   0,   0,
  255, 255,   0,   0
};

// 36: rainbow_gp
DEFINE_GRADIENT_PALETTE( rainbow_gp_pal ) {
    0, 254, 255,   0,
   17, 168, 255,   0,
   34,  84, 255,   1,
   51,   0, 255,   1,
   68,   1, 254,  83,
   85,   0, 255, 171,
  102,   0, 254, 252,
  119,   0, 170, 255,
  136,   0,  84, 255,
  153,   1,   0, 254,
  170,  83,   0, 254,
  187, 171,   0, 254,
  204, 254,   0, 254,
  221, 255,   0, 170,
  238, 255,   0,  86,
  255, 254,   0,   0
};

// 37: terrain_gp
DEFINE_GRADIENT_PALETTE( terrain_gp_pal ) {
    0,   0,   0,   0,
   17,   0,   0,   2,
   34,   0,   0,   8,
   51,   0,   0,  10,
   68,   1,   0,  14,
   85,   0,   0,  18,
  102,   0,   1,  22,
  119,   0,   0,  26,
  136,   0,   1,  66,
  153,  70, 148,  73,
  170, 169, 176, 135,
  187, 255, 255, 255,
  204, 255, 255, 255,
  221, 255, 255, 255,
  238, 255, 255, 255,
  255, 255, 255, 255
};

// 38: Fire_2_gp
DEFINE_GRADIENT_PALETTE( Fire_2_gp_pal ) {
    0, 255, 255,   0,
   17, 255, 238,   0,
   34, 254, 220,   0,
   51, 255, 204,   0,
   68, 255, 187,   0,
   85, 255, 169,   1,
  102, 254, 153,   0,
  119, 255, 136,   0,
  136, 255, 119,   1,
  153, 255, 102,   0,
  170, 255,  85,   0,
  187, 255,  68,   0,
  204, 255,  50,   0,
  221, 254,  34,   0,
  238, 254,  17,   0,
  255, 254,   0,   0
};

// 39: es_pinksplash_05_gp
DEFINE_GRADIENT_PALETTE( es_pinksplash_05_gp_pal ) {
    0, 233,  13, 101,
   17, 230,  97, 152,
   34, 224, 193, 208,
   51, 226, 149, 181,
   68, 230,  59, 127,
   85, 238,  42, 126,
  102, 246, 101, 176,
  119, 252, 161, 228,
  136, 252, 161, 228,
  153, 246, 101, 178,
  170, 238,  42, 126,
  187, 232,  58, 127,
  204, 226, 149, 181,
  221, 224, 190, 206,
  238, 231,  87, 146,
  255, 235,  12, 101
};

// 40: ofaurora3_gp
DEFINE_GRADIENT_PALETTE( ofaurora3_gp_pal ) {
    0, 255, 249, 249,
   17, 248,  25,  69,
   34, 248,  25,  69,
   51, 253, 218, 190,
   68, 249, 131,  25,
   85, 254, 215, 186,
  102, 251, 237,  24,
  119, 255, 248, 232,
  136,  74, 197, 117,
  153, 139, 226, 236,
  170,  25, 204, 226,
  187, 242, 236, 250,
  204,  89,  67, 254,
  221, 179, 167, 251,
  238, 162,  17, 210,
  255, 255, 248, 251
};

// 41: zurzach_1
DEFINE_GRADIENT_PALETTE( zurzach_1_pal ) {
    0, 252, 243, 216,
   17, 252, 243, 216,
   34, 252, 243, 216,
   51, 252, 243, 216,
   68, 252, 243, 216,
   85, 243, 225, 189,
  102, 243, 225, 189,
  119, 243, 225, 189,
  136, 225, 216, 180,
  153, 216, 189, 162,
  170, 216, 189, 162,
  187, 162, 144, 108,
  204, 135, 108,  72,
  221, 135, 108,  72,
  238, 135, 126,  72,
  255, 162, 162, 126
};

// 42: aips0
DEFINE_GRADIENT_PALETTE( aips0_pal ) {
    0,  50,  50,  50,
   17,  50,  50,  50,
   34, 121,   0, 155,
   51, 121,   0, 155,
   68,   0,   0, 200,
   85,  95, 167, 236,
  102,  95, 167, 236,
  119,   0, 152,   0,
  136,   0, 152,   0,
  153,   0, 246,   0,
  170,   0, 246,   0,
  187, 255, 255,   0,
  204, 255, 177,   0,
  221, 255, 177,   0,
  238, 255,   0,   0,
  255, 255,   0,   0
};

// 43: i8_gp
DEFINE_GRADIENT_PALETTE( i8_gp_pal ) {
    0,   0,   0,   0,
   17,   0,   0,   0,
   34,   0, 255,   0,
   51,   0, 255,   0,
   68,   0,   0, 255,
   85,   0,   0, 255,
  102,   0, 255, 255,
  119,   0, 255, 255,
  136, 255,   0,   0,
  153, 255,   0,   0,
  170, 255, 255,   0,
  187, 255, 255,   0,
  204, 255,   0, 255,
  221, 255,   0, 255,
  238, 255, 255, 255,
  255, 255, 255, 255
};

// 44: He_Said_IMA_gp
DEFINE_GRADIENT_PALETTE( He_Said_IMA_gp_pal ) {
    0, 240, 250, 243,
   17, 240, 250, 243,
   34, 241, 250, 243,
   51, 242, 249, 242,
   68, 244, 248, 242,
   85, 246, 248, 242,
  102, 248, 247, 241,
  119, 249, 246, 240,
  136, 251, 245, 239,
  153, 252, 242, 236,
  170, 253, 239, 233,
  187, 253, 236, 229,
  204, 254, 233, 226,
  221, 255, 230, 223,
  238, 255, 228, 221,
  255, 255, 228, 221
};

#define PALETTE_COUNT 45

inline void selectPalette(uint8_t id, CRGBPalette16& pal) {
  switch (id) {
    case 0: pal = Sunset_Real_gp_pal; break; // Sunset_Real_gp
    case 1: pal = es_rivendell_15_gp_pal; break; // es_rivendell_15_gp
    case 2: pal = es_ocean_breeze_036_gp_pal; break; // es_ocean_breeze_036_gp
    case 3: pal = rgi_15_gp_pal; break; // rgi_15_gp
    case 4: pal = retro2_16_gp_pal; break; // retro2_16_gp
    case 5: pal = Analogous_1_gp_pal; break; // Analogous_1_gp
    case 6: pal = es_pinksplash_08_gp_pal; break; // es_pinksplash_08_gp
    case 7: pal = Coral_reef_gp_pal; break; // Coral_reef_gp
    case 8: pal = gr17_hult_pal; break; // gr17_hult
    case 9: pal = es_pinksplash_07_gp_pal; break; // es_pinksplash_07_gp
    case 10: pal = es_vintage_01_gp_pal; break; // es_vintage_01_gp
    case 11: pal = departure_gp_pal; break; // departure_gp
    case 12: pal = es_landscape_64_gp_pal; break; // es_landscape_64_gp
    case 13: pal = es_landscape_33_gp_pal; break; // es_landscape_33_gp
    case 14: pal = rainbowsherbet_gp_pal; break; // rainbowsherbet_gp
    case 15: pal = gr65_hult_gp_pal; break; // gr65_hult_gp
    case 16: pal = gr64_hult_gp_pal; break; // gr64_hult_gp
    case 17: pal = GMT_drywet_gp_pal; break; // GMT_drywet_gp
    case 18: pal = ib_jul01_gp_pal; break; // ib_jul01_gp
    case 19: pal = es_vintage_57_gp_pal; break; // es_vintage_57_gp
    case 20: pal = ib15_gp_pal; break; // ib15_gp
    case 21: pal = Fuschia_7_gp_pal; break; // Fuschia_7_gp
    case 22: pal = es_emerald_dragon_08_gp_pal; break; // es_emerald_dragon_08_gp
    case 23: pal = lava_gp_pal; break; // lava_gp
    case 24: pal = fire_gp_pal; break; // fire_gp
    case 25: pal = Colorfull_gp_pal; break; // Colorfull_gp
    case 26: pal = Magenta_Evening_gp_pal; break; // Magenta_Evening_gp
    case 27: pal = Pink_Purple_gp_pal; break; // Pink_Purple_gp
    case 28: pal = es_autumn_19_gp_pal; break; // es_autumn_19_gp
    case 29: pal = BlacK_Blue_Magenta_White_gp_pal; break; // BlacK_Blue_Magenta_White_gp
    case 30: pal = BlacK_Magenta_Red_gp_pal; break; // BlacK_Magenta_Red_gp
    case 31: pal = BlacK_Red_Magenta_Yellow_gp_pal; break; // BlacK_Red_Magenta_Yellow_gp
    case 32: pal = Blue_Cyan_Yellow_gp_pal; break; // Blue_Cyan_Yellow_gp
    case 33: pal = jet_gp_pal; break; // jet_gp
    case 34: pal = prism_gp_pal; break; // prism_gp
    case 35: pal = ramp_gp_pal; break; // ramp_gp
    case 36: pal = rainbow_gp_pal; break; // rainbow_gp
    case 37: pal = terrain_gp_pal; break; // terrain_gp
    case 38: pal = Fire_2_gp_pal; break; // Fire_2_gp
    case 39: pal = es_pinksplash_05_gp_pal; break; // es_pinksplash_05_gp
    case 40: pal = ofaurora3_gp_pal; break; // ofaurora3_gp
    case 41: pal = zurzach_1_pal; break; // zurzach_1
    case 42: pal = aips0_pal; break; // aips0
    case 43: pal = i8_gp_pal; break; // i8_gp
    case 44: pal = He_Said_IMA_gp_pal; break; // He_Said_IMA_gp
    default: pal = Sunset_Real_gp_pal; break;
  }
}
