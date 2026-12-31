// Exact 1-to-1 port of BirdSkinCatalog.kt & BirdSkinResources.kt (17 skins: 9 Normal + 8 Hard)

export const SKIN_RARITIES = {
  STARTER: { label: "STARTER", accentColor: "#8A94A6", glowColor: "#FFD447" },
  UNCOMMON: { label: "UNCOMMON", accentColor: "#38BDF8", glowColor: "#7AE2FF" },
  RARE: { label: "RARE", accentColor: "#22C55E", glowColor: "#7BF5AC" },
  EPIC: { label: "EPIC", accentColor: "#00E5FF", glowColor: "#38BDF8" },
  MYTHIC: { label: "MYTHIC", accentColor: "#FF7A21", glowColor: "#FFD447" },
  LEGENDARY: { label: "LEGENDARY", accentColor: "#A855F7", glowColor: "#FFD447" },
  ASCENDED: { label: "ASCENDED", accentColor: "#FFE882", glowColor: "#5CE1FF" },
};

function skinFrames(id) {
  if (id === "classic") {
    return ["assets/img/bird_01.png", "assets/img/bird_02.png", "assets/img/bird_03.png"];
  }
  return [
    `assets/img/bird_skin_${id}_01.png`,
    `assets/img/bird_skin_${id}_02.png`,
    `assets/img/bird_skin_${id}_03.png`,
  ];
}

export const NORMAL_SKINS = [
  {
    id: "classic", name: "CLASSIC FLAPPY", requiredPb: 0, rarity: "STARTER",
    eggShellPrimary: "#FFD447", eggShellSecondary: "#F59E0B", eggSpotColor: "#FFF4CE",
    featherPalette: [0xFFFFFF, 0xFFF4CE, 0xFFD966], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "bluejay", name: "AZURE ROBIN", requiredPb: 20, rarity: "UNCOMMON",
    eggShellPrimary: "#2E86FF", eggShellSecondary: "#1D4ED8", eggSpotColor: "#E8F4FF",
    featherPalette: [0xFFFFFF, 0x7AE2FF, 0x2E86FF], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "emerald_falcon", name: "EMERALD FALCON", requiredPb: 50, rarity: "RARE",
    eggShellPrimary: "#16B966", eggShellSecondary: "#0D7A42", eggSpotColor: "#FFF6DC",
    featherPalette: [0x7BF5AC, 0x16B966, 0xFFD447], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "cyber_hawk", name: "NEON MECH", requiredPb: 100, rarity: "EPIC",
    eggShellPrimary: "#8EA8CC", eggShellSecondary: "#3C5885", eggSpotColor: "#18E2FF",
    featherPalette: [0x18E2FF, 0xE6F1FF, 0x3C5885], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "royal_emperor", name: "CRIMSON EMPEROR", requiredPb: 150, rarity: "EPIC",
    eggShellPrimary: "#FFF5DF", eggShellSecondary: "#E6CFA3", eggSpotColor: "#D11D3B",
    featherPalette: [0xFFD447, 0xD11D3B, 0xFFF9EB], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "magma_phoenix", name: "INFERNO PHOENIX", requiredPb: 200, rarity: "MYTHIC",
    eggShellPrimary: "#C92A1E", eggShellSecondary: "#5C1210", eggSpotColor: "#FFD94A",
    featherPalette: [0xFFFBE0, 0xFF8C1A, 0xFF3B1F], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "frost_guardian", name: "ARCTIC GRIFFIN", requiredPb: 300, rarity: "MYTHIC",
    eggShellPrimary: "#D6F4FF", eggShellSecondary: "#7AE6FF", eggSpotColor: "#2563EB",
    featherPalette: [0xFFFFFF, 0x7AE6FF, 0x2563EB], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "shadow_dragon", name: "OBSIDIAN DRAGON", requiredPb: 500, rarity: "LEGENDARY",
    eggShellPrimary: "#6D28D9", eggShellSecondary: "#3B1478", eggSpotColor: "#FFD447",
    featherPalette: [0xFFD447, 0xC084FC, 0x6D28D9], hasPrismaticTrail: false, isHardMode: false,
  },
  {
    id: "celestial_sovereign", name: "CELESTIAL SERAPH", requiredPb: 1000, rarity: "ASCENDED",
    eggShellPrimary: "#312E81", eggShellSecondary: "#1E1B4B", eggSpotColor: "#FFE866",
    featherPalette: [0xFFE866, 0x5CE1FF, 0xFFFDF7, 0x2CE0FF, 0xF5B027], hasPrismaticTrail: true, isHardMode: false,
  },
].map((s) => ({ ...s, frames: skinFrames(s.id) }));

export const HARD_SKINS = [
  {
    id: "hard_vanguard", name: "CRIMSON VANGUARD", requiredPb: 20, rarity: "UNCOMMON",
    eggShellPrimary: "#D63638", eggShellSecondary: "#7F1D1D", eggSpotColor: "#FFD447",
    featherPalette: [0xFF7A66, 0xD63638, 0xFFD447], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_viper", name: "VENOM VIPER", requiredPb: 50, rarity: "RARE",
    eggShellPrimary: "#146638", eggShellSecondary: "#0A381F", eggSpotColor: "#B4FF70",
    featherPalette: [0xB4FF70, 0x2CE05A, 0xFFD447], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_storm", name: "STORM VALKYRIE", requiredPb: 100, rarity: "EPIC",
    eggShellPrimary: "#1D4ED8", eggShellSecondary: "#1E3A8A", eggSpotColor: "#FFE866",
    featherPalette: [0xFFE866, 0x7DC8FF, 0x2D6DF6], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_shogun", name: "SAMURAI SHOGUN", requiredPb: 150, rarity: "EPIC",
    eggShellPrimary: "#7F1D2D", eggShellSecondary: "#450A14", eggSpotColor: "#FFD447",
    featherPalette: [0xFFD447, 0xF87171, 0xFFF4DE], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_solar", name: "SOLAR TITAN", requiredPb: 200, rarity: "MYTHIC",
    eggShellPrimary: "#EA580C", eggShellSecondary: "#9A3412", eggSpotColor: "#FFFDF2",
    featherPalette: [0xFFFDF2, 0xFFE047, 0xFF6B14], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_frost_king", name: "FROST REAPER", requiredPb: 300, rarity: "MYTHIC",
    eggShellPrimary: "#1E3A8A", eggShellSecondary: "#0F172A", eggSpotColor: "#FFFFFF",
    featherPalette: [0xFFFFFF, 0x67E8F9, 0x22D3EE], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_wyvern", name: "CRIMSON WYVERN", requiredPb: 500, rarity: "LEGENDARY",
    eggShellPrimary: "#9F1239", eggShellSecondary: "#4C0519", eggSpotColor: "#FFE866",
    featherPalette: [0xFFE866, 0xFF8C1A, 0xFB7185], hasPrismaticTrail: false, isHardMode: true,
  },
  {
    id: "hard_eclipse", name: "ECLIPSE EMPEROR", requiredPb: 1000, rarity: "ASCENDED",
    eggShellPrimary: "#2E1065", eggShellSecondary: "#14072B", eggSpotColor: "#FF75C3",
    featherPalette: [0xFFD94A, 0xFF75C3, 0xC084FC, 0xFFFDF0, 0xFF3DA5], hasPrismaticTrail: true, isHardMode: true,
  },
].map((s) => ({ ...s, frames: skinFrames(s.id) }));

export const ALL_SKINS = [...NORMAL_SKINS, ...HARD_SKINS];

export const BirdSkinCatalog = {
  DEFAULT_SKIN_ID: "classic",
  normalSkins: NORMAL_SKINS,
  hardSkins: HARD_SKINS,
  allSkins: ALL_SKINS,
  findById(skinId) {
    return ALL_SKINS.find((s) => s.id === skinId) || NORMAL_SKINS[0];
  },
  isUnlocked(skinId, normalPb, hardPb = 0) {
    const spec = ALL_SKINS.find((s) => s.id === skinId);
    if (!spec) return false;
    return (spec.isHardMode ? hardPb : normalPb) >= spec.requiredPb;
  },
  pendingEggsToHatch(normalPb, hardPb, hatchedSkinIds) {
    return ALL_SKINS.filter((spec) => {
      const relevantPb = spec.isHardMode ? hardPb : normalPb;
      return spec.requiredPb > 0 && relevantPb >= spec.requiredPb && !hatchedSkinIds.has(spec.id);
    });
  },
};
