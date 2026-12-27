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
        // Original 50 questions from Flappytron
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
            listOf("Carbon dioxide", "Carbon dioxides", "CO2"),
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
            listOf("Static electricity", "Static"),
        ),
        QuizQuestion(
            "What tiny particles make up everything around us?",
            listOf("Atoms", "Atom"),
        ),
        QuizQuestion(
            "What brilliant light show often appears near the Earth's poles?",
            listOf("Aurora", "Aurora Borealis", "Northern lights"),
        ),
        QuizQuestion(
            "What is the powerhouse of the cell?",
            listOf("Mitochondria", "Mitochondrion"),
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
            listOf("Potential energy", "Potential", "Elastic potential energy"),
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
            listOf("Pupil", "Pupils", "Iris"),
        ),
        QuizQuestion(
            "What is the gas we breathe out?",
            listOf("Carbon dioxide", "Carbon dioxides", "CO2"),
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
            listOf("Coordination", "Coordinations", "Balance"),
        ),
        QuizQuestion(
            "What do we call the change of inherited characteristics of a population over generations?",
            listOf("Evolution", "Evolutions"),
        ),
        QuizQuestion(
            "What is the name of the first artificial satellite to orbit the Earth?",
            listOf("Sputnik", "Sputnik satellite", "Sputnik 1"),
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
            listOf("Electrical Energy", "Electrical", "Electricity"),
        ),
        QuizQuestion(
            "What is the name of the layer of the Earth we live on?",
            listOf("Crust", "Crusts", "Earth's crust"),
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

        // 50 New Fun Science Facts & Kid-Friendly Trivia Questions (51..100)
        QuizQuestion(
            "How many hearts does an octopus have?",
            listOf("3", "Three"),
        ),
        QuizQuestion(
            "Which planet is known as the Red Planet?",
            listOf("Mars"),
        ),
        QuizQuestion(
            "What is the largest animal to have ever lived on Earth?",
            listOf("Blue whale", "Blue whales", "Whale"),
        ),
        QuizQuestion(
            "Which planet in our solar system has the most famous ring system?",
            listOf("Saturn"),
        ),
        QuizQuestion(
            "What is the largest organ on the human body?",
            listOf("Skin", "The skin"),
        ),
        QuizQuestion(
            "What natural food made by bees almost never spoils?",
            listOf("Honey"),
        ),
        QuizQuestion(
            "What is the fastest land animal in the world?",
            listOf("Cheetah", "Cheetahs"),
        ),
        QuizQuestion(
            "Which gas makes balloons float in the air and gives you a squeaky voice?",
            listOf("Helium", "He"),
        ),
        QuizQuestion(
            "What is the hottest planet in our solar system?",
            listOf("Venus"),
        ),
        QuizQuestion(
            "How many legs does a spider have?",
            listOf("8", "Eight"),
        ),
        QuizQuestion(
            "What do you call molten rock after it erupts onto Earth's surface?",
            listOf("Lava"),
        ),
        QuizQuestion(
            "What do you call molten rock while it is still underground?",
            listOf("Magma"),
        ),
        QuizQuestion(
            "Which planet is the largest in our solar system?",
            listOf("Jupiter"),
        ),
        QuizQuestion(
            "What is the closest planet to the Sun?",
            listOf("Mercury"),
        ),
        QuizQuestion(
            "What gas do humans need to breathe in to survive?",
            listOf("Oxygen", "O2"),
        ),
        QuizQuestion(
            "What is the only mammal capable of true sustained flight?",
            listOf("Bat", "Bats"),
        ),
        QuizQuestion(
            "What do we call the deep winter sleep that bears and some animals enter?",
            listOf("Hibernation", "Hibernate"),
        ),
        QuizQuestion(
            "What do we call an animal's ability to blend into its surroundings?",
            listOf("Camouflage"),
        ),
        QuizQuestion(
            "What is the transformation of a caterpillar into a butterfly called?",
            listOf("Metamorphosis"),
        ),
        QuizQuestion(
            "How many bones are in an adult human body?",
            listOf("206"),
        ),
        QuizQuestion(
            "Which sea creature has no brain, no heart, and no bones?",
            listOf("Jellyfish", "Sea sponge", "Starfish"),
        ),
        QuizQuestion(
            "What is the name of the sound bouncing back off a wall or mountain?",
            listOf("Echo", "Echoes"),
        ),
        QuizQuestion(
            "Which travels faster: light or sound?",
            listOf("Light", "Speed of light"),
        ),
        QuizQuestion(
            "What instrument do scientists use to look at tiny cells and bacteria?",
            listOf("Microscope", "Microscopes"),
        ),
        QuizQuestion(
            "What instrument do astronomers use to look at distant stars and planets?",
            listOf("Telescope", "Telescopes"),
        ),
        QuizQuestion(
            "What tool is used to measure temperature?",
            listOf("Thermometer", "Thermometers"),
        ),
        QuizQuestion(
            "What do we call preserved remains or traces of ancient dinosaurs and plants in rock?",
            listOf("Fossil", "Fossils"),
        ),
        QuizQuestion(
            "What is the name of the giant ocean wave often caused by an underwater earthquake?",
            listOf("Tsunami", "Tsunamis"),
        ),
        QuizQuestion(
            "What happens when the Moon moves directly between the Earth and the Sun?",
            listOf("Solar eclipse", "Eclipse"),
        ),
        QuizQuestion(
            "What causes the ocean tides on Earth?",
            listOf("The Moon", "Moon", "Moon's gravity", "Gravity"),
        ),
        QuizQuestion(
            "What is the freezing point of water in degrees Celsius?",
            listOf("0", "Zero", "0C", "0 degrees"),
        ),
        QuizQuestion(
            "What is the boiling point of water at sea level in degrees Celsius?",
            listOf("100", "100C", "100 degrees"),
        ),
        QuizQuestion(
            "Which organ pumps blood throughout the human body?",
            listOf("Heart", "The heart"),
        ),
        QuizQuestion(
            "Which planet is famous for its Giant Red Spot storm?",
            listOf("Jupiter"),
        ),
        QuizQuestion(
            "What is the lightest and most abundant chemical element in the universe?",
            listOf("Hydrogen", "H"),
        ),
        QuizQuestion(
            "What color is octopus blood?",
            listOf("Blue"),
        ),
        QuizQuestion(
            "What type of rock is formed from cooled lava or magma?",
            listOf("Igneous", "Igneous rock"),
        ),
        QuizQuestion(
            "Which bird is the largest and heaviest living bird on Earth?",
            listOf("Ostrich", "Ostriches"),
        ),
        QuizQuestion(
            "What do we call a scientist who studies dinosaurs and fossils?",
            listOf("Paleontologist", "Palaeontologist"),
        ),
        QuizQuestion(
            "What metal is liquid at room temperature?",
            listOf("Mercury", "Hg"),
        ),
        QuizQuestion(
            "How many planets are in our solar system?",
            listOf("8", "Eight"),
        ),
        QuizQuestion(
            "What is the colorful arc seen in the sky when sunlight shines through raindrops?",
            listOf("Rainbow", "Rainbows"),
        ),
        QuizQuestion(
            "What do we call animals that only eat plants?",
            listOf("Herbivores", "Herbivore"),
        ),
        QuizQuestion(
            "What do we call animals that only eat meat?",
            listOf("Carnivores", "Carnivore"),
        ),
        QuizQuestion(
            "What is the tallest living land animal on Earth?",
            listOf("Giraffe", "Giraffes"),
        ),
        QuizQuestion(
            "What part of a plant grows underground and absorbs water and nutrients?",
            listOf("Roots", "Root"),
        ),
        QuizQuestion(
            "What is the bright flash of electricity seen during a thunderstorm?",
            listOf("Lightning"),
        ),
        QuizQuestion(
            "What do we call a spinning column of air that reaches from a storm cloud to the ground?",
            listOf("Tornado", "Twister", "Tornadoes"),
        ),
        QuizQuestion(
            "What tiny insects are famous for lifting many times their own body weight?",
            listOf("Ants", "Ant"),
        ),
        QuizQuestion(
            "Which planet is tilted on its side so it appears to roll around the Sun?",
            listOf("Uranus"),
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
