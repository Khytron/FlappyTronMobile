package com.khytron.flappytron.game

import kotlin.random.Random

data class QuizQuestion(
    val prompt: String,
    val acceptedAnswers: List<String>,
    val hint: String,
) {
    val primaryAnswer: String
        get() = acceptedAnswers.first()
}

object QuizRepository {

    private val cheatAnswers = setOf("yaya")

    val questions: List<QuizQuestion> = listOf(
        // Original 50 questions (1..50) with handcrafted non-spoiler hints
        QuizQuestion(
            "What force pulls things towards the Earth?",
            listOf("Gravity", "Gravity force"),
            "Legend says Isaac Newton thought of this invisible pull after watching an apple fall from a tree.",
        ),
        QuizQuestion(
            "What is H2O commonly known as?",
            listOf("Water", "Waters"),
            "It covers over 70% of Earth's surface and you drink it every day to stay hydrated.",
        ),
        QuizQuestion(
            "What gas do plants absorb from the air?",
            listOf("Carbon dioxide", "Carbon dioxides", "CO2"),
            "It's the exact same fizzy gas that puts bubbles in soda and leaves your lungs when you exhale.",
        ),
        QuizQuestion(
            "What is the closest star to our solar system (besides the Sun)?",
            listOf("Proxima Centauri"),
            "It's a small red dwarf about 4.2 light-years away in the Centaurus constellation; its first name means 'nearest' in Latin.",
        ),
        QuizQuestion(
            "What is the process of a solid turning directly into a gas?",
            listOf("Sublimation"),
            "Dry ice does this at room temperature, creating spooky fog without ever melting into a puddle.",
        ),
        QuizQuestion(
            "What makes a balloon stick to your hair after rubbing it?",
            listOf("Static electricity", "Static"),
            "It's the same invisible charge buildup that gives you a tiny zap when you touch a doorknob after walking on carpet.",
        ),
        QuizQuestion(
            "What tiny particles make up everything around us?",
            listOf("Atoms", "Atom"),
            "Each one has a dense center of protons and neutrons with buzzing electrons orbiting around it.",
        ),
        QuizQuestion(
            "What brilliant light show often appears near the Earth's poles?",
            listOf("Aurora", "Aurora Borealis", "Northern lights"),
            "Charged solar wind particles slam into Earth's upper atmosphere and paint glowing green and purple curtains in the night sky.",
        ),
        QuizQuestion(
            "What is the powerhouse of the cell?",
            listOf("Mitochondria", "Mitochondrion"),
            "These bean-shaped organelles convert food into ATP energy and even carry their own tiny loop of DNA.",
        ),
        QuizQuestion(
            "What is the chemical symbol for table salt?",
            listOf("NaCl"),
            "Combine the periodic table symbols for sodium and chlorine side by side.",
        ),
        QuizQuestion(
            "What is the primary gas that makes up Earth's atmosphere?",
            listOf("Nitrogen", "Nitrogens"),
            "Surprisingly it's not what we breathe for energy — this colorless gas makes up about 78% of the air around you and is used to keep chip bags puffy.",
        ),
        QuizQuestion(
            "What is the process by which plants make their own food?",
            listOf("Photosynthesis"),
            "Its name combines the Greek words for 'light' and 'putting together', turning sunlight into sugar.",
        ),
        QuizQuestion(
            "What is the name of our galaxy?",
            listOf("Milky Way", "Milky Way Galaxy"),
            "Ancient skywatchers named this spiral band of stars after a spilled dairy-like path across the night sky.",
        ),
        QuizQuestion(
            "What is the galaxy that is on a collision course with our galaxy?",
            listOf("Andromeda", "Andromeda Galaxy"),
            "Named after a princess from Greek mythology, it's our nearest major spiral neighbor about 2.5 million light-years away.",
        ),
        QuizQuestion(
            "What type of energy is stored in a stretched rubber band?",
            listOf("Potential energy", "Potential", "Elastic potential energy"),
            "It's the 'waiting-to-happen' energy held by position or tension before being released into motion.",
        ),
        QuizQuestion(
            "What is the hardest natural substance on Earth?",
            listOf("Diamond", "Diamonds"),
            "Made of pure carbon crushed under extreme underground pressure, it scores a perfect 10 on the Mohs scale and sparkles in rings.",
        ),
        QuizQuestion(
            "What do we call animals that eat both plants and animals?",
            listOf("Omnivores", "Omnivore"),
            "Bears, raccoons, and most humans belong to this flexible diet group whose Latin prefix means 'all'.",
        ),
        QuizQuestion(
            "What common liquid expands when it freezes?",
            listOf("Water", "Waters"),
            "Because its frozen crystals form an open hexagonal lattice, ice cubes float in your glass instead of sinking.",
        ),
        QuizQuestion(
            "What is the name for a group of stars that form a pattern?",
            listOf("Constellation", "Constellations"),
            "Orion the Hunter and the Big Dipper are famous connect-the-dots shapes astronomers map in the night sky.",
        ),
        QuizQuestion(
            "What force opposes motion between two surfaces in contact?",
            listOf("Friction Force", "Friction"),
            "It's what lets your shoes grip the sidewalk and warms your hands when you rub them together on a cold day.",
        ),
        QuizQuestion(
            "What color does litmus paper turn in an acid?",
            listOf("Red", "Red color"),
            "Think of a stop sign or a ripe strawberry — bases turn the paper blue, while lemon juice turns it this warm shade.",
        ),
        QuizQuestion(
            "What part of the eye controls the amount of light entering?",
            listOf("Pupil", "Pupils", "Iris"),
            "Look in a mirror and shine a dim light: the dark circular opening at the center shrinks in bright light and widens in the dark.",
        ),
        QuizQuestion(
            "What is the gas we breathe out?",
            listOf("Carbon dioxide", "Carbon dioxides", "CO2"),
            "Your body makes this waste gas when burning fuel for energy, and trees happily recycle it back into fresh air.",
        ),
        QuizQuestion(
            "What is the chemical symbol for gold?",
            listOf("Au"),
            "Its two-letter periodic table abbreviation comes from the Latin word 'aurum', meaning shining dawn.",
        ),
        QuizQuestion(
            "What is the chemical symbol for silver?",
            listOf("Ag"),
            "Its two-letter abbreviation comes from the Latin 'argentum', which also inspired the name of Argentina.",
        ),
        QuizQuestion(
            "What is the process by which plants lose water through their leaves?",
            listOf("Transpiration", "Transpirations"),
            "Think of it as a tree 'sweating' invisible vapor out of tiny leaf pores called stomata to pull moisture up from the roots.",
        ),
        QuizQuestion(
            "What is the name for an animal without a backbone?",
            listOf("Invertebrate", "Invertebrates"),
            "Over 95% of all animal species — including insects, octopuses, and jellyfish — lack a spinal column.",
        ),
        QuizQuestion(
            "What is the main component of natural gas?",
            listOf("Methane", "Methanes"),
            "Its simple formula is CH4, and besides heating homes, cows famously burp it out while digesting grass.",
        ),
        QuizQuestion(
            "What is the function of the cerebellum in the brain?",
            listOf("Coordination", "Coordinations", "Balance"),
            "Tucked at the back of your skull, this 'little brain' keeps your muscles working smoothly together when you ride a bike or catch a ball.",
        ),
        QuizQuestion(
            "What do we call the change of inherited characteristics of a population over generations?",
            listOf("Evolution", "Evolutions"),
            "Charles Darwin studied finches on the Galápagos Islands to explain how species gradually adapt through natural selection.",
        ),
        QuizQuestion(
            "What is the name of the first artificial satellite to orbit the Earth?",
            listOf("Sputnik", "Sputnik satellite", "Sputnik 1"),
            "Launched in 1957 by the Soviet Union, this beach-ball-sized metal sphere with four antennas beeped radio signals from space.",
        ),
        QuizQuestion(
            "What is the chemical formula for sugar?",
            listOf("C6H12O6"),
            "Simple glucose contains 6 carbon atoms, 12 hydrogen atoms, and 6 oxygen atoms.",
        ),
        QuizQuestion(
            "What is the process of light bending as it passes from one medium to another?",
            listOf("Refraction", "Refractions"),
            "It's the optical trick that makes a drinking straw look bent or broken when placed in a glass of clear liquid.",
        ),
        QuizQuestion(
            "What type of energy is associated with the movement of electrons?",
            listOf("Electrical Energy", "Electrical", "Electricity"),
            "It races through copper wires in your walls to power lamps, phones, and video games.",
        ),
        QuizQuestion(
            "What is the name of the layer of the Earth we live on?",
            listOf("Crust", "Crusts", "Earth's crust"),
            "Just like the outer edge of a pizza or a loaf of bread, it's the thin rocky shell floating above the hot mantle.",
        ),
        QuizQuestion(
            "What is the tiny gap between two nerve cells called?",
            listOf("Synapse", "Synapses"),
            "Chemical messengers called neurotransmitters leap across this microscopic bridge to pass signals from one neuron to the next.",
        ),
        QuizQuestion(
            "What is the process of a gas turning directly into a solid?",
            listOf("Deposition", "Depositions"),
            "On freezing mornings, invisible vapor in the air skips the liquid stage and forms frosty ice crystals directly on windows.",
        ),
        QuizQuestion(
            "What is the main pigment responsible for the green color of plants?",
            listOf("Chlorophyll", "Chlorophylls"),
            "It absorbs red and blue sunlight to fuel plant growth while reflecting emerald wavelengths back to your eyes.",
        ),
        QuizQuestion(
            "What is the molecule that carries genetic information?",
            listOf("DNA", "Deoxyribonucleic acid"),
            "Shaped like a twisted ladder called a double helix, this three-letter blueprint determines your eye color and height.",
        ),
        QuizQuestion(
            "What type of energy is associated with heat?",
            listOf("Thermal Energy", "Thermal"),
            "Its name shares a root with the Greek word 'thermos' — the same root behind insulated flasks that keep soup warm.",
        ),
        QuizQuestion(
            "What is the name for the layer of the atmosphere closest to the Earth's surface?",
            listOf("Troposphere", "Tropospheres"),
            "Almost all clouds, rainstorms, and commercial airplane flights happen inside this lowest atmospheric blanket.",
        ),
        QuizQuestion(
            "What is the study of sound called?",
            listOf("Acoustics", "Acoustic"),
            "Concert hall designers specialize in this branch of physics so every musical note reaches the back row clearly.",
        ),
        QuizQuestion(
            "What is the chemical symbol for iron?",
            listOf("Fe"),
            "Its two-letter symbol comes from the Latin word 'ferrum', the metal that makes steel strong and gives blood its rusty scent.",
        ),
        QuizQuestion(
            "What is the name for the phenomenon where light is separated into its different colors?",
            listOf("Dispersion", "Dispersions"),
            "When white sunlight passes through a triangular glass prism, each wavelength bends slightly differently and fans out into a spectrum.",
        ),
        QuizQuestion(
            "What is the SI unit of energy?",
            listOf("Joule", "Joules"),
            "Named after a 19th-century English physicist, lifting a small apple one meter off the floor takes roughly one of these units.",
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
            "Depending on the star's mass, its dramatic core collapse leaves behind a super-dense remnant — the most extreme version doesn't even let light escape.",
        ),
        QuizQuestion(
            "What type of force opposes gravity and allows rockets to lift off?",
            listOf("Thrust Force", "Thrust"),
            "By blasting hot exhaust gases downward at huge speed, Newton's third law creates an equal and opposite push straight upward.",
        ),
        QuizQuestion(
            "What is the name of the point in Earth's orbit when it is farthest from the Sun?",
            listOf("Aphelion"),
            "Earth actually reaches this distant orbital point in early July; its Greek roots mean 'away from the Sun'.",
        ),
        QuizQuestion(
            "What is the name for a plant that retains its leaves throughout the year?",
            listOf("Evergreen", "Evergreen plant"),
            "Pine, spruce, and fir trees stay lush and needle-covered even in the middle of snowy winter.",
        ),
        QuizQuestion(
            "What is the name of one of the developers of this game?",
            listOf("Kas", "Ikhmal", "Khytron"),
            "Check the creator's handle on itch.io or GitHub — it even inspired the second half of this game's title!",
        ),

        // Questions 51..100 with handcrafted non-spoiler hints
        QuizQuestion(
            "How many hearts does an octopus have?",
            listOf("3", "Three"),
            "Two of them pump blood strictly to its gills, while a separate main one circulates blood to the rest of its body.",
        ),
        QuizQuestion(
            "Which planet is known as the Red Planet?",
            listOf("Mars"),
            "Iron-oxide dust coats its rusty deserts, and NASA's Perseverance rover is currently exploring its craters.",
        ),
        QuizQuestion(
            "What is the largest animal to have ever lived on Earth?",
            listOf("Blue whale", "Blue whales", "Whale"),
            "Even bigger than any dinosaur, this ocean giant's tongue alone can weigh as much as an elephant.",
        ),
        QuizQuestion(
            "Which planet in our solar system has the most famous ring system?",
            listOf("Saturn"),
            "This golden gas giant is so light for its size that it would theoretically float in a giant bathtub, and its icy bands are visible through a small telescope.",
        ),
        QuizQuestion(
            "What is the largest organ on the human body?",
            listOf("Skin", "The skin"),
            "It's not tucked inside your chest — it wraps your entire body from head to toe as a waterproof protective shield.",
        ),
        QuizQuestion(
            "What natural food made by bees almost never spoils?",
            listOf("Honey"),
            "Archaeologists have found 3,000-year-old jars of this sweet golden nectar in Egyptian tombs that were still edible.",
        ),
        QuizQuestion(
            "What is the fastest land animal in the world?",
            listOf("Cheetah", "Cheetahs"),
            "This spotted African big cat can accelerate from 0 to 60 mph in about 3 seconds — quicker than most sports cars.",
        ),
        QuizQuestion(
            "Which gas makes balloons float in the air and gives you a squeaky voice?",
            listOf("Helium", "He"),
            "It's the second element on the periodic table and was actually discovered in sunlight before anyone found it on Earth.",
        ),
        QuizQuestion(
            "What is the hottest planet in our solar system?",
            listOf("Venus"),
            "Even though it's second from the Sun, its thick runaway greenhouse clouds trap enough heat to melt lead.",
        ),
        QuizQuestion(
            "How many legs does a spider have?",
            listOf("8", "Eight"),
            "Insects have six, while arachnids have one extra pair on each side.",
        ),
        QuizQuestion(
            "What do you call molten rock after it erupts onto Earth's surface?",
            listOf("Lava"),
            "Once fiery liquid stone escapes a volcano's crater and flows down the mountainside, geologists give it this four-letter name.",
        ),
        QuizQuestion(
            "What do you call molten rock while it is still underground?",
            listOf("Magma"),
            "Stored in superheated chambers deep beneath a volcano, it only changes its name once it breaks through to the open air.",
        ),
        QuizQuestion(
            "Which planet is the largest in our solar system?",
            listOf("Jupiter"),
            "More than 1,300 Earths could fit inside this banded gas giant named after the Roman king of the gods.",
        ),
        QuizQuestion(
            "What is the closest planet to the Sun?",
            listOf("Mercury"),
            "Named after the swift Roman messenger god, it zips around the Sun in just 88 Earth days.",
        ),
        QuizQuestion(
            "What gas do humans need to breathe in to survive?",
            listOf("Oxygen", "O2"),
            "Making up about 21% of Earth's air, your red blood cells carry it from your lungs to every cell in your body.",
        ),
        QuizQuestion(
            "What is the only mammal capable of true sustained flight?",
            listOf("Bat", "Bats"),
            "While flying squirrels only glide, this nocturnal creature flaps leathery wings and hunts insects using echolocation.",
        ),
        QuizQuestion(
            "What do we call the deep winter sleep that bears and some animals enter?",
            listOf("Hibernation", "Hibernate"),
            "During cold months when food is scarce, animals slow their heartbeat and breathing dramatically to conserve energy.",
        ),
        QuizQuestion(
            "What do we call an animal's ability to blend into its surroundings?",
            listOf("Camouflage"),
            "Chameleons, stick insects, and Arctic foxes use this natural disguise to hide from predators or ambush prey.",
        ),
        QuizQuestion(
            "What is the transformation of a caterpillar into a butterfly called?",
            listOf("Metamorphosis"),
            "Inside a chrysalis, the insect completely reorganizes its body; frogs go through a similar dramatic change from tadpoles.",
        ),
        QuizQuestion(
            "How many bones are in an adult human body?",
            listOf("206"),
            "Babies are born with around 270, but many fuse together as you grow into an adult — the final count is just over two hundred.",
        ),
        QuizQuestion(
            "Which sea creature has no brain, no heart, and no bones?",
            listOf("Jellyfish", "Sea sponge", "Starfish"),
            "This translucent, bell-shaped drifter has floated in Earth's oceans since before dinosaurs existed and trails stinging tentacles.",
        ),
        QuizQuestion(
            "What is the name of the sound bouncing back off a wall or mountain?",
            listOf("Echo", "Echoes"),
            "Shout 'hello!' across a wide canyon and wait a second to hear your own voice return from the cliffs.",
        ),
        QuizQuestion(
            "Which travels faster: light or sound?",
            listOf("Light", "Speed of light"),
            "During a thunderstorm, you always see the bright flash in the clouds several seconds before you hear the rumble of thunder.",
        ),
        QuizQuestion(
            "What instrument do scientists use to look at tiny cells and bacteria?",
            listOf("Microscope", "Microscopes"),
            "Place a glass slide under its magnifying lenses and a single drop of pond water turns into a bustling miniature world.",
        ),
        QuizQuestion(
            "What instrument do astronomers use to look at distant stars and planets?",
            listOf("Telescope", "Telescopes"),
            "Galileo pointed an early tube-shaped version at the night sky in 1609 and spotted moons orbiting a giant planet.",
        ),
        QuizQuestion(
            "What tool is used to measure temperature?",
            listOf("Thermometer", "Thermometers"),
            "A doctor uses one when you have a fever, and weather stations check it to see how hot or freezing it is outside.",
        ),
        QuizQuestion(
            "What do we call preserved remains or traces of ancient dinosaurs and plants in rock?",
            listOf("Fossil", "Fossils"),
            "Over millions of years, minerals slowly replace buried bones or footprints, turning them into stone clues of prehistoric life.",
        ),
        QuizQuestion(
            "What is the name of the giant ocean wave often caused by an underwater earthquake?",
            listOf("Tsunami", "Tsunamis"),
            "Its Japanese name literally translates to 'harbor wave' because it grows toweringly tall as it approaches shallow coasts.",
        ),
        QuizQuestion(
            "What happens when the Moon moves directly between the Earth and the Sun?",
            listOf("Solar eclipse", "Eclipse"),
            "For a few magical minutes in the middle of the day, the sky darkens and the Sun's glowing corona appears like a ring.",
        ),
        QuizQuestion(
            "What causes the ocean tides on Earth?",
            listOf("The Moon", "Moon", "Moon's gravity", "Gravity"),
            "Earth's rocky natural satellite tugs on our oceans as we spin, creating two high bulges of sea level every day.",
        ),
        QuizQuestion(
            "What is the freezing point of water in degrees Celsius?",
            listOf("0", "Zero", "0C", "0 degrees"),
            "Anders Celsius deliberately anchored the very bottom of the liquid-to-ice scale at this neat starting number.",
        ),
        QuizQuestion(
            "What is the boiling point of water at sea level in degrees Celsius?",
            listOf("100", "100C", "100 degrees"),
            "The metric temperature scale divides the range between freezing and steaming into a clean century of degrees.",
        ),
        QuizQuestion(
            "Which organ pumps blood throughout the human body?",
            listOf("Heart", "The heart"),
            "Roughly the size of your clenched fist, this tireless muscle beats about 100,000 times every single day.",
        ),
        QuizQuestion(
            "Which planet is famous for its Giant Red Spot storm?",
            listOf("Jupiter"),
            "That swirling hurricane is wider than the entire Earth and has been raging on our solar system's biggest world for centuries.",
        ),
        QuizQuestion(
            "What is the lightest and most abundant chemical element in the universe?",
            listOf("Hydrogen", "H"),
            "It sits at atomic number 1 on the periodic table and serves as the primary nuclear fuel inside stars.",
        ),
        QuizQuestion(
            "What color is octopus blood?",
            listOf("Blue"),
            "Instead of iron-rich hemoglobin like humans, these clever sea creatures use a copper-based protein called hemocyanin.",
        ),
        QuizQuestion(
            "What type of rock is formed from cooled lava or magma?",
            listOf("Igneous", "Igneous rock"),
            "Granite and basalt belong to this fiery rock family whose name comes from the Latin word 'ignis', meaning fire.",
        ),
        QuizQuestion(
            "Which bird is the largest and heaviest living bird on Earth?",
            listOf("Ostrich", "Ostriches"),
            "It can't fly, lays the world's largest eggs, and can sprint over 40 mph across African savannas on two long legs.",
        ),
        QuizQuestion(
            "What do we call a scientist who studies dinosaurs and fossils?",
            listOf("Paleontologist", "Palaeontologist"),
            "Armed with tiny brushes and chisels, these researchers excavate ancient skeletons from rock layers to piece together prehistoric life.",
        ),
        QuizQuestion(
            "What metal is liquid at room temperature?",
            listOf("Mercury", "Hg"),
            "Nicknamed 'quicksilver' for its shiny silver droplets, it shares its name with the innermost planet and used to fill old thermometers.",
        ),
        QuizQuestion(
            "How many planets are in our solar system?",
            listOf("8", "Eight"),
            "There are four rocky inner worlds and four giant outer worlds — Pluto was reclassified as a dwarf planet in 2006.",
        ),
        QuizQuestion(
            "What is the colorful arc seen in the sky when sunlight shines through raindrops?",
            listOf("Rainbow", "Rainbows"),
            "Its classic seven-band order is often remembered with the mnemonic ROYGBIV.",
        ),
        QuizQuestion(
            "What do we call animals that only eat plants?",
            listOf("Herbivores", "Herbivore"),
            "Cows, giraffes, koalas, and elephants belong to this leafy diet group named after the Latin word for grass or foliage.",
        ),
        QuizQuestion(
            "What do we call animals that only eat meat?",
            listOf("Carnivores", "Carnivore"),
            "Lions, sharks, and eagles sit at the top of food chains in this hunter group whose Latin root means 'flesh'.",
        ),
        QuizQuestion(
            "What is the tallest living land animal on Earth?",
            listOf("Giraffe", "Giraffes"),
            "Its famously long neck lets it nibble leaves at the tops of acacia trees, yet it still has only seven neck bones — the same as humans!",
        ),
        QuizQuestion(
            "What part of a plant grows underground and absorbs water and nutrients?",
            listOf("Roots", "Root"),
            "Hidden beneath the soil, this branching network also anchors tall trees firmly against strong winds.",
        ),
        QuizQuestion(
            "What is the bright flash of electricity seen during a thunderstorm?",
            listOf("Lightning"),
            "A single bolt can heat the surrounding air to around 30,000°C — five times hotter than the surface of the Sun!",
        ),
        QuizQuestion(
            "What do we call a spinning column of air that reaches from a storm cloud to the ground?",
            listOf("Tornado", "Twister", "Tornadoes"),
            "Often funnel-shaped and packing the fastest winds on Earth, these swirling storms frequently form in the US Great Plains.",
        ),
        QuizQuestion(
            "What tiny insects are famous for lifting many times their own body weight?",
            listOf("Ants", "Ant"),
            "Living in vast underground colonies led by a queen, these tiny picnic visitors can haul crumbs 10 to 50 times heavier than themselves.",
        ),
        QuizQuestion(
            "Which planet is tilted on its side so it appears to roll around the Sun?",
            listOf("Uranus"),
            "This pale cyan ice giant sits seventh from the Sun with an extreme 98-degree axial tilt, giving it 42-year-long polar summers.",
        ),
    ) + ExtraScienceQuestions.questions + BonusScienceQuestionsA.questions + BonusScienceQuestionsB.questions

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

    fun isCheatAnswer(userInput: String): Boolean {
        val normalized = userInput.trim().lowercase()
        return normalized.isNotEmpty() && normalized in cheatAnswers
    }

    fun isAnswerCorrect(userInput: String, question: QuizQuestion): Boolean {
        val normalized = userInput.trim().lowercase()
        if (normalized.isEmpty()) return false
        if (normalized in cheatAnswers) return true
        return question.acceptedAnswers.any { it.trim().lowercase() == normalized }
    }
}
