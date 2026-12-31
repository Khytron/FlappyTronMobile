// Exact port of FlashcardRepository.kt: read-only Default Science deck (400 Qs)
// plus up to 10 custom user decks persisted via storage.js.
import { QuizRepository } from "./quiz.js";

export const MAX_CUSTOM_DECKS = 10;

export class FlashcardRepository {
  constructor(preferences) {
    this.prefs = preferences;
    this.defaultDeckId = preferences.DEFAULT_FLASHCARD_DECK_ID;
  }

  getDefaultDeck() {
    return {
      id: this.defaultDeckId,
      title: "Science Facts",
      isDefault: true,
      questions: QuizRepository.questions,
    };
  }

  getCustomDecks() {
    try {
      const arr = JSON.parse(this.prefs.customFlashcardsJson || "[]");
      if (!Array.isArray(arr)) return [];
      return arr
        .filter((d) => d && typeof d.id === "string" && typeof d.title === "string")
        .map((d) => ({
          id: d.id,
          title: d.title,
          isDefault: false,
          questions: Array.isArray(d.questions)
            ? d.questions.filter((q) => q?.prompt && Array.isArray(q.acceptedAnswers) && q.acceptedAnswers.length)
            : [],
        }));
    } catch {
      return [];
    }
  }

  saveCustomDecks(decks) {
    const clean = decks.slice(0, MAX_CUSTOM_DECKS).map((d) => ({
      id: d.id,
      title: d.title,
      questions: d.questions,
    }));
    this.prefs.customFlashcardsJson = JSON.stringify(clean);
  }

  getAllDecks() {
    return [this.getDefaultDeck(), ...this.getCustomDecks()];
  }

  getActiveDeck() {
    const id = this.prefs.activeFlashcardDeckId;
    if (!id || id === this.defaultDeckId) return this.getDefaultDeck();
    const found = this.getCustomDecks().find((d) => d.id === id && d.questions.length > 0);
    return found || this.getDefaultDeck();
  }

  setActiveDeckId(id) {
    if (!id || id === this.defaultDeckId) {
      this.prefs.activeFlashcardDeckId = this.defaultDeckId;
      return;
    }
    const found = this.getCustomDecks().find((d) => d.id === id && d.questions.length > 0);
    this.prefs.activeFlashcardDeckId = found ? found.id : this.defaultDeckId;
  }

  createDeck(rawTitle) {
    const title = String(rawTitle || "").trim().slice(0, 28);
    if (!title) throw new Error("Enter a deck name.");
    const decks = this.getCustomDecks();
    if (decks.length >= MAX_CUSTOM_DECKS) {
      throw new Error(`Maximum ${MAX_CUSTOM_DECKS} custom decks reached.`);
    }
    const deck = {
      id: `deck_${Date.now()}_${Math.floor(Math.random() * 1000)}`,
      title,
      isDefault: false,
      questions: [],
    };
    decks.push(deck);
    this.saveCustomDecks(decks);
    return deck;
  }

  deleteDeck(deckId) {
    const decks = this.getCustomDecks().filter((d) => d.id !== deckId);
    this.saveCustomDecks(decks);
    if (this.prefs.activeFlashcardDeckId === deckId) {
      this.prefs.activeFlashcardDeckId = this.defaultDeckId;
    }
  }

  addCard(deckId, prompt, answersCsv, hint) {
    const p = String(prompt || "").trim();
    const answers = String(answersCsv || "")
      .split("/")
      .map((s) => s.trim())
      .filter(Boolean);
    const h = String(hint || "").trim();
    if (!p) throw new Error("Question is required.");
    if (!answers.length) throw new Error("At least one answer is required.");
    const decks = this.getCustomDecks();
    const deck = decks.find((d) => d.id === deckId);
    if (!deck) throw new Error("Deck not found.");
    deck.questions.push({ prompt: p, acceptedAnswers: answers, hint: h });
    this.saveCustomDecks(decks);
    return deck;
  }

  deleteCard(deckId, index) {
    const decks = this.getCustomDecks();
    const deck = decks.find((d) => d.id === deckId);
    if (!deck) return;
    deck.questions.splice(index, 1);
    this.saveCustomDecks(decks);
    if (deck.questions.length === 0 && this.prefs.activeFlashcardDeckId === deckId) {
      this.prefs.activeFlashcardDeckId = this.defaultDeckId;
    }
  }
}
