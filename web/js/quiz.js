// Exact 1-to-1 JS port of QuizRepository.kt
import { DEFAULT_QUESTIONS } from "./questions.js";

const CHEAT_ANSWERS = new Set(["yaya"]);

const LEADING_FILLERS = new Set([
  "a", "an", "the", "its", "it", "is", "they", "are", "that", "about", "around", "roughly", "approximately",
]);

const NEGATION_STARTERS = new Set(["not", "no", "never", "except", "neither"]);

const SPELLING_FOLDS = {
  colour: "color",
  colours: "color",
  aluminium: "aluminum",
  sulphur: "sulfur",
  sulphuric: "sulfuric",
  sulphide: "sulfide",
  metre: "meter",
  metres: "meter",
  kilometre: "kilometer",
  kilometres: "kilometer",
  centre: "center",
  epicentre: "epicenter",
  vapour: "vapor",
  grey: "gray",
  palaeontologist: "paleontologist",
  palaeontologists: "paleontologist",
  haemoglobin: "hemoglobin",
  oesophagus: "esophagus",
  foetus: "fetus",
  fibres: "fiber",
  fibre: "fiber",
  litre: "liter",
  litres: "liter",
  aerofoil: "airfoil",
  galvanisation: "galvanization",
  pangea: "pangaea",
  moebius: "mobius",
  narwhale: "narwhal",
};

const NUMBER_WORDS = {
  zero: "0", one: "1", two: "2", three: "3", four: "4",
  five: "5", six: "6", seven: "7", eight: "8", nine: "9",
  ten: "10", eleven: "11", twelve: "12", thirteen: "13",
  fourteen: "14", fifteen: "15", sixteen: "16", seventeen: "17",
  eighteen: "18", nineteen: "19", twenty: "20", thirty: "30",
  forty: "40", fifty: "50", sixty: "60", seventy: "70",
  eighty: "80", ninety: "90", hundred: "100", thousand: "1000",
  million: "1000000", billion: "1000000000",
};

const TRAILING_ROMAN_DIGITS = {
  i: "1", ii: "2", iii: "3", iv: "4", v: "5",
};

function foldSingular(token) {
  if (token.length >= 5 && token.endsWith("ies")) return token.slice(0, -3) + "y";
  if (
    token.length >= 5 &&
    (token.endsWith("ches") || token.endsWith("shes") ||
      token.endsWith("xes") || token.endsWith("zes") || token.endsWith("oes"))
  ) {
    return token.slice(0, -2);
  }
  if (
    token.length >= 4 && token.endsWith("s") &&
    !token.endsWith("ss") && !token.endsWith("us") && !token.endsWith("is")
  ) {
    return token.slice(0, -1);
  }
  return token;
}

export function normalizeTokens(raw) {
  const noDiacritics = String(raw || "")
    .normalize("NFD")
    .replace(/\p{M}+/gu, "");
  const cleaned = noDiacritics
    .toLowerCase()
    .replaceAll("°", " degrees ")
    .replaceAll("%", " percent ")
    .replaceAll("'", "")
    .replace(/[^a-z0-9]+/g, " ")
    .trim();
  if (!cleaned) return [];

  const tokens = cleaned.split(/\s+/);
  while (tokens.length > 1 && LEADING_FILLERS.has(tokens[0])) {
    tokens.shift();
  }
  return tokens.map((tok, idx) => {
    const spelled = SPELLING_FOLDS[tok] || tok;
    const numbered = NUMBER_WORDS[spelled] || spelled;
    const romanFixed = idx > 0 && TRAILING_ROMAN_DIGITS[numbered]
      ? TRAILING_ROMAN_DIGITS[numbered]
      : numbered;
    return foldSingular(romanFixed);
  });
}

function containsContiguous(haystack, needle) {
  if (!needle.length || needle.length > haystack.length) return false;
  const limit = haystack.length - needle.length;
  for (let start = 0; start <= limit; start++) {
    let ok = true;
    for (let i = 0; i < needle.length; i++) {
      if (haystack[start + i] !== needle[i]) {
        ok = false;
        break;
      }
    }
    if (ok) return true;
  }
  return false;
}

export const QuizRepository = {
  questions: DEFAULT_QUESTIONS,

  primaryAnswer(question) {
    return question?.acceptedAnswers?.[0] ?? "";
  },

  isCheatAnswer(userInput) {
    const normalized = String(userInput || "").trim().toLowerCase();
    return normalized.length > 0 && CHEAT_ANSWERS.has(normalized);
  },

  isAnswerCorrect(userInput, question) {
    const rawTrimmed = String(userInput || "").trim().toLowerCase();
    if (!rawTrimmed) return false;
    if (CHEAT_ANSWERS.has(rawTrimmed)) return true;

    const userTokens = normalizeTokens(userInput);
    if (!userTokens.length) return false;
    const userJoined = userTokens.join("");
    const userNegated = NEGATION_STARTERS.has(userTokens[0]);

    for (const accepted of question.acceptedAnswers || []) {
      if (String(accepted).trim().toLowerCase() === rawTrimmed) return true;
      const accTokens = normalizeTokens(accepted);
      if (!accTokens.length) continue;
      const accNegated = NEGATION_STARTERS.has(accTokens[0]);
      if (userNegated && !accNegated) continue;

      if (
        userTokens.length === accTokens.length &&
        userTokens.every((t, idx) => t === accTokens[idx])
      ) {
        return true;
      }
      const accJoined = accTokens.join("");
      if (accJoined.length >= 2 && userJoined === accJoined) return true;

      const isSpecific = accJoined.length >= 5 || (accTokens.length >= 2 && accJoined.length >= 4);
      if (
        isSpecific &&
        userTokens.length <= accTokens.length + 2 &&
        containsContiguous(userTokens, accTokens)
      ) {
        return true;
      }
    }
    return false;
  },
};
