package com.khytron.flappytron.game

import kotlin.random.Random

data class QuizQuestion(
    val prompt: String,
    val acceptedAnswers: List<String>,
) {
    val primaryAnswer: String
        get() = acceptedAnswers.first()
}

object QuizRepository {

    private val cheatAnswers = setOf("yaya")

    val questions: List<QuizQuestion> = listOf(
        QuizQuestion(
            "What force pulls things towards the Earth?",
            listOf("Gravity", "Gravity force"),
        ),
        QuizQuestion(
            "What is H2O commonly known as?",
            listOf("Water", "Waters"),
        ),
        QuizQuestion(
            "What gas do plants absorb from the air?",
            listOf("Carbon dioxide", "Carbon dioxides"),
        ),
        QuizQuestion(
            "What is the closest star to our solar system (besides the Sun)?",
            listOf("Proxima Centauri"),
        ),
        QuizQuestion(
            "What is the process of a solid turning directly into a gas?",
            listOf("Sublimation"),
        ),
        QuizQuestion(
            "What makes a balloon stick to your hair after rubbing it?",
            listOf("Static electricity"),
        ),
        QuizQuestion(
            "What tiny particles make up everything around us?",
            listOf("Atoms", "Atom"),
        ),
        QuizQuestion(
            "What brilliant light show often appears near the Earth's poles?",
            listOf("Aurora", "Aurora Borealis"),
        ),
        QuizQuestion(
            "What is the powerhouse of the cell?",
            listOf("Mitochondria"),
        ),
        QuizQuestion(
            "What is the chemical symbol for table salt?",
            listOf("NaCl"),
        ),
        QuizQuestion(
            "What is the primary gas that makes up Earth's atmosphere?",
            listOf("Nitrogen", "Nitrogens"),
        ),
        QuizQuestion(
            "What is the process by which plants make their own food?",
            listOf("Photosynthesis"),
        ),
        QuizQuestion(
            "What is the name of our galaxy?",
            listOf("Milky Way", "Milky Way Galaxy"),
        ),
        QuizQuestion(
            "What is the galaxy that is on a collision course with our galaxy?",
            listOf("Andromeda", "Andromeda Galaxy"),
        ),
        QuizQuestion(
            "What type of energy is stored in a stretched rubber band?",
            listOf("Potential energy", "Potential"),
        ),
        QuizQuestion(
            "What is the hardest natural substance on Earth?",
            listOf("Diamond", "Diamonds"),
        ),
        QuizQuestion(
            "What do we call animals that eat both plants and animals?",
            listOf("Omnivores", "Omnivore"),
        ),
        QuizQuestion(
            "What common liquid expands when it freezes?",
            listOf("Water", "Waters"),
        ),
        QuizQuestion(
            "What is the name for a group of stars that form a pattern?",
            listOf("Constellation", "Constellations"),
        ),
        QuizQuestion(
            "What force opposes motion between two surfaces in contact?",
            listOf("Friction Force", "Friction"),
        ),
        QuizQuestion(
            "What color does litmus paper turn in an acid?",
            listOf("Red", "Red color"),
        ),
        QuizQuestion(
            "What part of the eye controls the amount of light entering?",
            listOf("Pupil", "Pupils"),
        ),
        QuizQuestion(
            "What is the gas we breathe out?",
            listOf("Carbon dioxide", "Carbon dioxides"),
        ),
        QuizQuestion(
            "What is the chemical symbol for gold?",
            listOf("Au"),
        ),
        QuizQuestion(
            "What is the chemical symbol for silver?",
            listOf("Ag"),
        ),
        QuizQuestion(
            "What is the process by which plants lose water through their leaves?",
            listOf("Transpiration", "Transpirations"),
        ),
        QuizQuestion(
            "What is the name for an animal without a backbone?",
            listOf("Invertebrate", "Invertebrates"),
        ),
        QuizQuestion(
            "What is the main component of natural gas?",
            listOf("Methane", "Methanes"),
        ),
        QuizQuestion(
            "What is the function of the cerebellum in the brain?",
            listOf("Coordination", "Coordinations"),
        ),
        QuizQuestion(
            "What do we call the change of inherited characteristics of a population over generations?",
            listOf("Evolution", "Evolutions"),
        ),
        QuizQuestion(
            "What is the name of the first artificial satellite to orbit the Earth?",
            listOf("Sputnik", "Sputnik satellite"),
        ),
        QuizQuestion(
            "What is the chemical formula for sugar?",
            listOf("C6H12O6"),
        ),
        QuizQuestion(
            "What is the process of light bending as it passes from one medium to another?",
            listOf("Refraction", "Refractions"),
        ),
        QuizQuestion(
            "What type of energy is associated with the movement of electrons?",
            listOf("Electrical Energy", "Electrical"),
        ),
        QuizQuestion(
            "What is the name of the layer of the Earth we live on?",
            listOf("Crust", "Crusts"),
        ),
        QuizQuestion(
            "What is the tiny gap between two nerve cells called?",
            listOf("Synapse", "Synapses"),
        ),
        QuizQuestion(
            "What is the process of a gas turning directly into a solid?",
            listOf("Deposition", "Depositions"),
        ),
        QuizQuestion(
            "What is the main pigment responsible for the green color of plants?",
            listOf("Chlorophyll", "Chlorophylls"),
        ),
        QuizQuestion(
            "What is the molecule that carries genetic information?",
            listOf("DNA", "Deoxyribonucleic acid"),
        ),
        QuizQuestion(
            "What type of energy is associated with heat?",
            listOf("Thermal Energy", "Thermal"),
        ),
        QuizQuestion(
            "What is the name for the layer of the atmosphere closest to the Earth's surface?",
            listOf("Troposphere", "Tropospheres"),
        ),
        QuizQuestion(
            "What is the study of sound called?",
            listOf("Acoustics", "Acoustic"),
        ),
        QuizQuestion(
            "What is the chemical symbol for iron?",
            listOf("Fe"),
        ),
        QuizQuestion(
            "What is the name for the phenomenon where light is separated into its different colors?",
            listOf("Dispersion", "Dispersions"),
        ),
        QuizQuestion(
            "What is the SI unit of energy?",
            listOf("Joule", "Joules"),
        ),
        QuizQuestion(
            "What is the name for a star that has exhausted its nuclear fuel and collapsed?",
            listOf(
                "Black hole",
                "Black holes",
                "White dwarf",
                "White dwarfs",
                "Neutron star",
                "Neutron stars",
            ),
        ),
        QuizQuestion(
            "What type of force opposes gravity and allows rockets to lift off?",
            listOf("Thrust Force", "Thrust"),
        ),
        QuizQuestion(
            "What is the name of the point in Earth's orbit when it is farthest from the Sun?",
            listOf("Aphelion"),
        ),
        QuizQuestion(
            "What is the name for a plant that retains its leaves throughout the year?",
            listOf("Evergreen", "Evergreen plant"),
        ),
        QuizQuestion(
            "What is the name of one of the developers of this game?",
            listOf("Kas", "Ikhmal", "Khytron"),
        ),
    )

    fun nextQuestion(
        previousQuestion: QuizQuestion? = null,
        random: Random = Random.Default,
    ): QuizQuestion {
        if (questions.size <= 1) return questions.first()
        var candidate: QuizQuestion
        do {
            candidate = questions[random.nextInt(questions.size)]
        } while (previousQuestion != null &&
            candidate.primaryAnswer.equals(previousQuestion.primaryAnswer, ignoreCase = true)
        )
        return candidate
    }

    fun isAnswerCorrect(userInput: String, question: QuizQuestion): Boolean {
        val normalized = userInput.trim().lowercase()
        if (normalized.isEmpty()) return false
        if (normalized in cheatAnswers) return true
        return question.acceptedAnswers.any { it.trim().lowercase() == normalized }
    }
}
