package com.khytron.flappytron.game

/**
 * 100 additional fun science facts (questions 201..300):
 * Space, Physics, Chemistry, Earth, Weather, Ocean & Inventions — all with handcrafted non-spoiler hints.
 */
internal object BonusScienceQuestionsA {
    val questions: List<QuizQuestion> = listOf(
        QuizQuestion(
            "Which planet in our solar system has the most moons (over 140 discovered so far)?",
            listOf("Saturn", "Planet Saturn"),
            "Its dazzling icy rings get all the attention, yet this pale golden gas giant also holds the crown for the biggest moon family.",
        ),
        QuizQuestion(
            "What do astronomers call a year in which February has 29 days?",
            listOf("Leap year", "Leap years", "Bissextile year"),
            "Because Earth actually takes about 365.24 days to orbit the Sun, we add an extra calendar day every four years to stay in sync.",
        ),
        QuizQuestion(
            "What is the name of the force that causes a spinning top or bicycle wheel to resist tipping over?",
            listOf("Gyroscopic effect", "Angular momentum", "Gyroscope", "Gyroscopic", "Gyroscopic stability", "Conservation of angular momentum"),
            "Satellites and smartphones even contain tiny spinning or vibrating versions of this stabilizer to track which way they are tilted.",
        ),
        QuizQuestion(
            "Which gas is used inside bright glowing orange-red storefront signs?",
            listOf("Neon", "Ne", "Neon gas", "Element neon"),
            "Atomic number 10 is a noble gas whose name comes from the Greek word for 'new' — and it lights up Tokyo and Las Vegas at night.",
        ),
        QuizQuestion(
            "What metal gives the Statue of Liberty its famous green color as it oxidizes over time?",
            listOf("Copper", "Cu", "Oxidized copper", "Copper patina", "Verdigris", "Patina"),
            "It started out shiny reddish-brown like a brand-new penny before decades of sea air formed a protective patina.",
        ),
        QuizQuestion(
            "What is the name of the phenomenon where hot air rises and cool air sinks to form a circulating loop?",
            listOf("Convection", "Convection current", "Thermal convection", "Convection currents"),
            "It drives boiling water in a pot, ocean currents, and the warm updrafts that hawks glide on.",
        ),
        QuizQuestion(
            "What do scientists call the coldest theoretically possible temperature (-273.15°C), where atomic motion nearly stops?",
            listOf("Absolute zero", "0 Kelvin", "Zero Kelvin", "0 K", "0K", "Zero K", "-273.15 C", "-273.15°C", "-273 C"),
            "Even outer space is slightly warmer than this theoretical rock-bottom limit on the Kelvin scale.",
        ),
        QuizQuestion(
            "What is the name of the instrument sailors use to find North using Earth's magnetic field?",
            listOf("Compass", "Magnetic compass", "Navigational compass", "Compasses"),
            "A tiny magnetized needle floats freely on a pivot and always aligns itself with our planet's invisible magnetic poles.",
        ),
        QuizQuestion(
            "What is the name of the super-salty sea between Jordan and Israel where swimmers float effortlessly?",
            listOf("Dead Sea", "The Dead Sea", "Salt Sea"),
            "It is nearly ten times saltier than the open ocean, making the water so dense that you can literally read a book while bobbing on your back.",
        ),
        QuizQuestion(
            "What do we call a meteor shower's parent debris — icy space travelers that leave dusty trails behind them?",
            listOf("Comets", "Comet", "Icy comet", "Icy comets", "Space comet"),
            "Every August when Earth sweeps through Swift-Tuttle's dusty wake, we get the dazzling Perseid shooting stars.",
        ),
        QuizQuestion(
            "What is the name of the bright halo visible around the Sun during a total solar eclipse?",
            listOf("Corona", "Solar corona", "Sun corona", "Sun's corona"),
            "Weirdly, this wispy outer solar atmosphere is millions of degrees hotter than the Sun's actual surface! Its Latin name means 'crown'.",
        ),
        QuizQuestion(
            "Which metallic element has the highest melting point of any pure metal (over 3,400°C), making it ideal for old light bulb filaments?",
            listOf("Tungsten", "W", "Wolfram", "Tungsten metal"),
            "Its chemical symbol 'W' comes from the mineral wolframite, and its name means 'heavy stone' in Swedish.",
        ),
        QuizQuestion(
            "What do geologists call the molten, slowly churning rock layer between Earth's crust and its core?",
            listOf("Mantle", "Earth's mantle", "The mantle", "Earths mantle", "Upper mantle"),
            "Making up about 84% of Earth's total volume, slow currents inside this thick hot zone push our continents around.",
        ),
        QuizQuestion(
            "What is the name of the giant storm belt around Earth's equator known for calm, windless sailing conditions?",
            listOf("Doldrums", "The doldrums", "Intertropical convergence zone", "ITCZ"),
            "Old wooden sailing ships sometimes sat stuck for weeks in this equatorial calm zone where warm air rises straight up instead of blowing sideways.",
        ),
        QuizQuestion(
            "What kind of cloud is fluffy, cotton-ball shaped, and usually means fair weather?",
            listOf("Cumulus", "Cumulus cloud", "Cumulus clouds", "Puffy cloud", "Cumulus formation"),
            "Kids love spotting dragons and bunnies in these flat-bottomed white puffs whose Latin name means 'heap' or 'pile'.",
        ),
        QuizQuestion(
            "What kind of towering dark anvil-shaped cloud produces thunderstorms, lightning, and hail?",
            listOf("Cumulonimbus", "Thunderhead", "Thundercloud", "Anvil cloud", "Storm cloud"),
            "Combining the Latin words for 'heap' and 'rainstorm', these skyscraper clouds can tower over 12 kilometers tall.",
        ),
        QuizQuestion(
            "What is the name of the scale used to measure the hardness of minerals from 1 (talc) to 10 (diamond)?",
            listOf("Mohs scale", "Mohs", "Mohs hardness scale", "Mohs hardness"),
            "Created by a German mineralogist in 1812, geologists test rocks by seeing which mineral can scratch another.",
        ),
        QuizQuestion(
            "What is the name of the lightweight volcanic rock so full of tiny gas bubbles that it floats on water?",
            listOf("Pumice", "Pumice stone", "Volcanic pumice", "Pumice rock"),
            "Formed when frothy lava cools almost instantly in mid-air, people even use smooth blocks of it to scrub calluses off their feet.",
        ),
        QuizQuestion(
            "What do we call frozen pellets of ice that bounce up and down inside thunderstorm updrafts before falling?",
            listOf("Hail", "Hailstones", "Hailstone", "Ice pellets", "Hail storm"),
            "Cut a big one in half and you'll see onion-like rings showing how many trips it took up into the freezing cloud tops!",
        ),
        QuizQuestion(
            "Which planet is the densest in our solar system?",
            listOf("Earth", "Planet Earth"),
            "Packed with a heavy iron-nickel core, our very own home world beats all seven other planets in average density.",
        ),
        QuizQuestion(
            "Which planet is the least dense — light enough that it would float if you had a bathtub big enough?",
            listOf("Saturn", "Planet Saturn"),
            "Mostly hydrogen and helium gas, its average density is only about 0.69 g/cm³ — lighter than liquid water!",
        ),
        QuizQuestion(
            "What is the name of the famous dwarf planet with a giant heart-shaped nitrogen glacier on its surface?",
            listOf("Pluto", "Dwarf planet Pluto"),
            "NASA's New Horizons spacecraft zoomed past this icy Kuiper Belt world in 2015 and photographed its adorable heart.",
        ),
        QuizQuestion(
            "What is the name of the massive asteroid belt region beyond Neptune filled with icy bodies and dwarf planets?",
            listOf("Kuiper Belt", "Kuiper", "The Kuiper Belt", "Edgeworth-Kuiper belt"),
            "Shaped like a giant cosmic donut at the edge of our planetary neighborhood, it's home to Pluto, Eris, and Makemake.",
        ),
        QuizQuestion(
            "What is the name of the phenomenon where an object appears to shift position when viewed from two different angles?",
            listOf("Parallax", "Parallax effect", "Stellar parallax", "Parallax shift"),
            "Hold your thumb out, wink left then right, and watch it jump — astronomers use this exact trick to measure distances to nearby stars!",
        ),
        QuizQuestion(
            "What is the unit astronomers use for the distance light travels in one full year?",
            listOf("Light-year", "Light year", "Light years", "Light-years", "ly", "1 light year", "Lightyear", "Lightyears"),
            "Even though it has a unit of time in its name, it actually measures distance — roughly 9.46 trillion kilometers!",
        ),
        QuizQuestion(
            "What do we call the upward push that makes boats float and beach balls pop back out of a swimming pool?",
            listOf("Buoyancy", "Buoyant force", "Upthrust", "Buoyant", "Archimedes principle", "Hydrostatic lift"),
            "Archimedes famously shouted 'Eureka!' in his bathtub when he figured out this upward force equals the weight of displaced fluid.",
        ),
        QuizQuestion(
            "What is the name of the thin invisible skin on water's surface that lets water strider bugs walk on ponds?",
            listOf("Surface tension", "Water surface tension", "Cohesion", "Cohesive force"),
            "Water molecules cling tightly to their neighbors like holding hands, forming a stretchy film strong enough to support a floating paperclip.",
        ),
        QuizQuestion(
            "What do physicists call a material that lets electricity flow with zero resistance at super-cold temperatures?",
            listOf("Superconductor", "Superconductors", "Superconducting", "Superconducting material"),
            "Besides carrying lossless current, these chilly marvels can magnetically levitate high-speed maglev trains!",
        ),
        QuizQuestion(
            "What is the name of the glass or plastic lens shape that curves outward and magnifies objects like a magnifying glass?",
            listOf("Convex", "Convex lens", "Converging lens", "Biconvex lens", "Convex lenses"),
            "Thicker in the middle than at the edges, it bends parallel rays of sunlight inward to meet at a single bright focal point.",
        ),
        QuizQuestion(
            "What is the name of a material that lets NO light pass through it, casting a crisp shadow?",
            listOf("Opaque", "Opaque material", "Non-transparent", "Not transparent"),
            "Clear glass is transparent, frosted glass is translucent, while a brick wall or wooden door is described by this six-letter word.",
        ),
        QuizQuestion(
            "What is the SI unit of frequency, equal to one cycle or vibration per second?",
            listOf("Hertz", "Hz", "Cycle per second", "Cycles per second", "CPS"),
            "Screen refresh rates like 60 and 120, plus radio station dials, are measured in this unit named after a German radio-wave pioneer.",
        ),
        QuizQuestion(
            "What type of invisible electromagnetic light gives you a sunburn and makes white shirts glow under blacklights?",
            listOf("Ultraviolet", "UV", "UV light", "UV rays", "Ultraviolet light", "Ultraviolet radiation", "UV radiation"),
            "Sitting just beyond violet on the rainbow spectrum, bees can actually see these patterns painted on flower petals!",
        ),
        QuizQuestion(
            "What type of invisible light is used by TV remotes and thermal night-vision cameras to see body heat?",
            listOf("Infrared", "IR", "Infrared light", "IR light", "Infrared radiation", "Thermal radiation", "Heat rays"),
            "Sitting just below red on the light spectrum, rattlesnakes have special heat-sensing pits on their faces to detect it.",
        ),
        QuizQuestion(
            "What is the name of the scientist who invented the alternating-current (AC) power system and the famous electric coil?",
            listOf("Nikola Tesla", "Tesla", "N Tesla", "N. Tesla", "Tesla coil inventor"),
            "A famous electric car company bears his surname, and his high-voltage coils can shoot musical arcs of indoor lightning.",
        ),
        QuizQuestion(
            "What is the name of the sound barrier boom created when a fighter jet flies faster than the speed of sound?",
            listOf("Sonic boom", "Mach boom", "Supersonic boom", "Shockwave boom"),
            "Compressed air pressure waves pile into a sharp shock cone behind a supersonic aircraft, sounding like a sudden thunderclap on the ground.",
        ),
        QuizQuestion(
            "What do chemists call a chart organizing every known chemical element by atomic number?",
            listOf("Periodic table", "Periodic table of elements", "The periodic table", "Mendeleev table", "Element table"),
            "Created by Dmitri Mendeleev in 1869, he even left blank spots predicting undiscovered elements before anyone found them!",
        ),
        QuizQuestion(
            "What is the only letter of the English alphabet that does NOT appear anywhere on the periodic table?",
            listOf("J", "Letter J", "The letter J"),
            "Every other letter from A to Z shows up in at least one element's name or symbol — look right between I and K!",
        ),
        QuizQuestion(
            "What common kitchen powder (sodium bicarbonate) fizzes wildly when mixed with vinegar in volcano science projects?",
            listOf("Baking soda", "Bicarbonate of soda", "Sodium bicarbonate", "Baking powder", "NaHCO3", "Bicarb"),
            "It's a mild base that reacts instantly with acidic vinegar to release a foamy flood of carbon dioxide bubbles.",
        ),
        QuizQuestion(
            "What is the name of the noble gas that is the second most abundant element in the entire universe?",
            listOf("Helium", "He", "Helium gas", "He gas"),
            "Forged inside stars when hydrogen atoms fuse together, it's completely non-flammable and super light.",
        ),
        QuizQuestion(
            "What is the chemical symbol for lead?",
            listOf("Pb", "PB symbol", "Plumbum"),
            "Its two-letter abbreviation comes from the Latin word 'plumbum' — which is also where the word 'plumber' comes from!",
        ),
        QuizQuestion(
            "What is the chemical symbol for copper?",
            listOf("Cu", "CU symbol", "Cuprum"),
            "Its two-letter symbol comes from 'cuprum', named after the ancient Mediterranean island of Cyprus where it was mined.",
        ),
        QuizQuestion(
            "What is the chemical symbol for tin?",
            listOf("Sn", "SN symbol", "Stannum"),
            "Its two-letter abbreviation comes from the Latin word 'stannum', and it's mixed with copper to make bronze.",
        ),
        QuizQuestion(
            "What is the chemical symbol for oxygen?",
            listOf("O", "O symbol", "O2"),
            "Atomic number 8 — a single round letter that sits right in the middle of H2O!",
        ),
        QuizQuestion(
            "What is the name of a metal mixture created by combining two or more metals, like bronze or steel?",
            listOf("Alloy", "Alloys", "Metal alloy", "Metal alloys", "Metallic alloy"),
            "Ancient blacksmiths discovered that blending soft copper with tin created a much tougher weapon-grade material.",
        ),
        QuizQuestion(
            "What is the process of coating iron or steel with a thin layer of zinc to stop it from rusting?",
            listOf("Galvanization", "Galvanizing", "Galvanized", "Galvanisation", "Zinc coating", "Hot-dip galvanizing"),
            "Named after Italian scientist Luigi Galvani, shiny spangled streetlamps and guardrails use this rust-proof shield.",
        ),
        QuizQuestion(
            "What is the fourth state of matter — a superheated glowing gas of charged particles found in lightning and stars?",
            listOf("Plasma", "Ionized gas", "Plasma state", "Superheated plasma"),
            "Solid, liquid, gas, and this electrified fourth state actually makes up over 99% of all visible matter in the universe!",
        ),
        QuizQuestion(
            "What is the name of the subatomic particle with a negative electric charge that orbits an atom's nucleus?",
            listOf("Electron", "Electrons", "Negative electron", "Valence electron"),
            "Nearly 2,000 times lighter than a proton, their flow through wires creates electric current.",
        ),
        QuizQuestion(
            "What is the name of the positively charged particle found inside the nucleus of every atom?",
            listOf("Proton", "Protons", "Positive proton"),
            "Counting how many of these live in an atom's center determines its atomic number and which element it is.",
        ),
        QuizQuestion(
            "What is the name of the uncharged subatomic particle that sits alongside protons in an atom's nucleus?",
            listOf("Neutron", "Neutrons", "Neutral neutron"),
            "Its name starts just like 'neutral' because it carries zero electric charge.",
        ),
        QuizQuestion(
            "What do physicists call the splitting of a heavy atomic nucleus (like uranium) into smaller pieces, releasing huge energy?",
            listOf("Fission", "Nuclear fission", "Atomic fission", "Splitting atoms"),
            "Current nuclear power plants use this controlled chain-reaction split to boil water and spin turbines.",
        ),
        QuizQuestion(
            "What do physicists call joining two light atomic nuclei (like hydrogen) into a heavier one — the power source of the Sun?",
            listOf("Fusion", "Nuclear fusion", "Atomic fusion", "Thermonuclear fusion", "Solar fusion"),
            "Scientists on Earth are building giant magnetic donut reactors called tokamaks to recreate this clean star-power reaction.",
        ),
        QuizQuestion(
            "What is the name of the giant curved desert sand hills sculpted and slowly moved by the wind?",
            listOf("Dunes", "Sand dunes", "Dune", "Sand dune", "Desert dune", "Desert dunes"),
            "In the Sahara and on Mars, some of these wind-carved ridges can even 'sing' with a low humming vibration when sand slides down!",
        ),
        QuizQuestion(
            "What do we call an underground natural spring that shoots boiling columns of water and steam high into the air?",
            listOf("Geyser", "Geysers", "Hot spring", "Steam geyser", "Old Faithful"),
            "Yellowstone's Old Faithful is the world's most famous example, erupting like clockwork every hour or two.",
        ),
        QuizQuestion(
            "What is the name of the giant slowly moving river of compacted snow and ice that carves U-shaped valleys?",
            listOf("Glacier", "Glaciers", "Ice glacier", "Alpine glacier"),
            "Even though it looks frozen solid, immense weight causes this icy sheet to creep inches or feet downhill every single day.",
        ),
        QuizQuestion(
            "What do we call a massive chunk of freshwater ice that broke off a glacier and floats in the ocean?",
            listOf("Iceberg", "Icebergs", "Floating iceberg", "Ice berg", "Ice bergs"),
            "Because ice is almost as dense as seawater, roughly 90% of its total bulk stays hidden underwater beneath the visible tip!",
        ),
        QuizQuestion(
            "What is the name of the famous warm Atlantic ocean current that keeps Western Europe much milder than Canada?",
            listOf("Gulf Stream", "The Gulf Stream", "North Atlantic Drift"),
            "Flowing northeast out of the Gulf of Mexico like a giant warm underwater river, it carries tropical heat across the Atlantic.",
        ),
        QuizQuestion(
            "What do scientists call the slow wearing away of rock and soil by wind, rain, rivers, and ice?",
            listOf("Erosion", "Weathering", "Soil erosion", "Rock erosion"),
            "Over millions of years, the Colorado River used this patient carving process to sculpt the mile-deep Grand Canyon.",
        ),
        QuizQuestion(
            "What type of rock is formed from compressed layers of mud, sand, and shells — where almost all fossils are found?",
            listOf("Sedimentary", "Sedimentary rock", "Sedimentary rocks", "Layered rock"),
            "Limestone and sandstone belong to this layered rock family named after the settled particles that build it up.",
        ),
        QuizQuestion(
            "What type of rock is transformed from existing rock by intense underground heat and crushing pressure (like marble)?",
            listOf("Metamorphic", "Metamorphic rock", "Metamorphic rocks", "Transformed rock"),
            "Just like a butterfly changing shape, its Greek roots mean 'change of form' — squeezing limestone turns it into glossy marble!",
        ),
        QuizQuestion(
            "What is the name of the scale commonly used to report the strength or magnitude of an earthquake?",
            listOf("Richter scale", "Richter", "Moment magnitude", "Moment magnitude scale", "Mercalli scale", "Richter magnitude"),
            "Every whole-number jump on this logarithmic scale means roughly 31 times more energy released!",
        ),
        QuizQuestion(
            "What is the name of the point on Earth's surface directly above where an earthquake starts underground?",
            listOf("Epicenter", "Epicentre", "Earthquake epicenter"),
            "News reports always pinpoint this spot on the map right above the underground fault rupture.",
        ),
        QuizQuestion(
            "What is the name of the swirling warm-water weather pattern in the Pacific that shifts global rainfall and temperatures?",
            listOf("El Nino", "El Niño", "ENSO", "El Nino Southern Oscillation", "El-Nino"),
            "Peruvian fishermen gave it this Spanish nickname meaning 'the little boy' because it often peaked around Christmas.",
        ),
        QuizQuestion(
            "What instrument measures atmospheric air pressure to help predict approaching storms?",
            listOf("Barometer", "Barometers", "Pressure gauge", "Mercury barometer", "Aneroid barometer"),
            "When its dial suddenly drops, weather watchers know a low-pressure stormy front is rolling in.",
        ),
        QuizQuestion(
            "What instrument with spinning cups measures how fast the wind is blowing?",
            listOf("Anemometer", "Anemometers", "Wind gauge", "Wind meter", "Wind speed meter"),
            "Its name comes from the Greek word 'anemos' (wind) — you often see its three or four little spinning scoops on weather roofs.",
        ),
        QuizQuestion(
            "What is the name of the spinning effect caused by Earth's rotation that makes hurricanes spin opposite ways in each hemisphere?",
            listOf("Coriolis effect", "Coriolis force", "Coriolis", "Coriolis deflection"),
            "Named after a French mathematician, it deflects moving air currents to the right in the North and left in the South.",
        ),
        QuizQuestion(
            "What is the name of the world's largest coral reef system, visible even from space off Australia?",
            listOf("Great Barrier Reef", "Barrier Reef", "The Great Barrier Reef", "Australia Great Barrier Reef"),
            "Built by billions of tiny coral polyps over thousands of years, it stretches over 2,300 kilometers.",
        ),
        QuizQuestion(
            "What is the name of the dark ocean zone below 1,000 meters where zero sunlight ever reaches?",
            listOf("Midnight zone", "Bathypelagic zone", "Abyssal zone", "Aphotic zone", "Deep ocean", "Bathypelagic", "Abyss"),
            "Down here, anglerfish and giant squid live in pitch blackness illuminated only by glowing bioluminescence.",
        ),
        QuizQuestion(
            "What is the name of the underwater volcanic chimney on the ocean floor that gushes mineral-rich scalding water?",
            listOf("Hydrothermal vent", "Black smoker", "Hydrothermal vents", "Deep sea vent", "Volcanic vent", "Black smokers", "Ocean vent"),
            "Shockingly, tube worms and blind shrimp thrive around these boiling deep-sea chimneys with zero sunlight!",
        ),
        QuizQuestion(
            "What is the name of the first human to walk on the surface of the Moon in 1969?",
            listOf("Neil Armstrong", "Armstrong", "Neil A. Armstrong", "Neil A Armstrong", "Astronaut Neil Armstrong", "Armstrong Neil"),
            "Stepping off the Apollo 11 lunar lander ladder, he spoke the famous words about 'one small step for man'.",
        ),
        QuizQuestion(
            "What was the name of the first human to journey into outer space and orbit Earth in 1961?",
            listOf("Yuri Gagarin", "Gagarin", "Yuri Alekseyevich Gagarin", "Gagarin Yuri", "Cosmonaut Gagarin"),
            "This Soviet cosmonaut completed a 108-minute orbit aboard Vostok 1 and marveled at how blue Earth looked.",
        ),
        QuizQuestion(
            "What is the name of the giant space laboratory orbiting 400 km above Earth where astronauts live and run experiments?",
            listOf("ISS", "International Space Station", "NASA ISS", "Space station", "The ISS", "The International Space Station"),
            "Zooming at 28,000 km/h, it circles the entire Earth 16 times every day — so astronauts watch 16 sunrises daily!",
        ),
        QuizQuestion(
            "What is the name of the farthest human-made spacecraft from Earth, launched in 1977 and now sailing in interstellar space?",
            listOf("Voyager 1", "Voyager", "NASA Voyager 1", "NASA Voyager", "Voyager One", "Voyager I", "Voyager 1 probe", "Voyager 1 spacecraft", "Voyager probe", "Voyager spacecraft", "NASA Voyager 1 probe", "NASA Voyager 1 spacecraft", "NASA Voyager probe", "NASA Voyager spacecraft"),
            "It even carries a Golden Record containing greetings in 55 languages, Bach, Chuck Berry, and whale songs for any future finders.",
        ),
        QuizQuestion(
            "What famous space telescope launched in 1990 captured the iconic 'Pillars of Creation' photograph?",
            listOf("Hubble", "Hubble Space Telescope", "NASA Hubble", "NASA Hubble Space Telescope", "HST", "Hubble telescope", "The Hubble"),
            "Named after the astronomer who proved the universe is expanding, astronauts even flew up on the Space Shuttle to fix its blurry mirror!",
        ),
        QuizQuestion(
            "What is the name of the supermassive black hole sitting right at the center of our Milky Way galaxy?",
            listOf("Sagittarius A*", "Sagittarius A", "Sagittarius A star", "Sgr A*", "Sgr A", "Sagittarius A-star"),
            "Weighing over 4 million times the mass of our Sun, astronomers captured its first glowing orange donut image in 2022.",
        ),
        QuizQuestion(
            "What is the name of the leading scientific theory explaining how the universe began expanding from a tiny hot state 13.8 billion years ago?",
            listOf("Big Bang", "Big Bang theory", "The Big Bang", "Big Bang model", "Cosmic Big Bang"),
            "Fun fact: a skeptical astronomer actually invented this catchy two-word name as a joke on a 1949 radio show!",
        ),
        QuizQuestion(
            "What mysterious invisible substance makes up about 27% of the universe and holds fast-spinning galaxies together?",
            listOf("Dark matter", "Invisible dark matter", "Cold dark matter", "CDM"),
            "We can't see it with telescopes because it doesn't emit or absorb light, yet we feel its gravitational tug on every galaxy.",
        ),
        QuizQuestion(
            "What is the name of the spinning, super-dense neutron star that sweeps beams of radio waves past Earth like a cosmic lighthouse?",
            listOf("Pulsar", "Pulsars", "Radio pulsar", "Spinning neutron star", "Magnetar"),
            "When Jocelyn Bell Burnell first spotted its super-regular blips in 1967, astronomers playfully nicknamed the signal 'LGM-1' for Little Green Men!",
        ),
        QuizQuestion(
            "What is the name of a planet that orbits a star OUTSIDE our own solar system?",
            listOf("Exoplanet", "Exoplanets", "Extrasolar planet", "Extrasolar planets"),
            "Astronomers have discovered over 5,500 of these distant worlds — including some where it rains molten glass or liquid iron!",
        ),
        QuizQuestion(
            "Which tiny rocky planet has the biggest daily temperature swing — scorching hot by day and freezing at night because it has almost no atmosphere?",
            listOf("Mercury", "Planet Mercury"),
            "Sitting closest to the Sun, its sunlit side bakes at 430°C while its dark side plunges to -180°C.",
        ),
        QuizQuestion(
            "What is the name of the two tiny potato-shaped moons orbiting Mars?",
            listOf("Phobos and Deimos", "Phobos", "Deimos", "Deimos and Phobos", "Phobos & Deimos", "Deimos & Phobos"),
            "Named after the Greek mythological twins representing Fear and Panic, the inner one orbits so fast it rises in the west!",
        ),
        QuizQuestion(
            "What do we call the curved path an object follows as it travels around a star or planet?",
            listOf("Orbit", "Orbits", "Orbital path", "Ellipse", "Elliptical orbit"),
            "Johannes Kepler discovered that planetary paths around the Sun are slightly stretched ovals called ellipses, not perfect circles.",
        ),
        QuizQuestion(
            "What is the name of the minimum speed needed for a rocket to break free from a planet's gravity without falling back?",
            listOf("Escape velocity", "Escape speed", "Planetary escape velocity"),
            "On Earth, a rocket must reach about 11.2 kilometers per second — roughly 40,000 km/h — to leave for deep space.",
        ),
        QuizQuestion(
            "What simple machine is a stiff bar that pivots on a fulcrum to lift heavy loads — like a playground seesaw?",
            listOf("Lever", "Levers", "Simple lever", "See-saw lever"),
            "Archimedes boasted: 'Give me a place to stand and one of these long enough, and I will move the Earth!'",
        ),
        QuizQuestion(
            "What simple machine uses a grooved wheel and a rope to make hoisting heavy buckets or flags easier?",
            listOf("Pulley", "Pulleys", "Block and tackle", "Rope pulley", "Wheel pulley"),
            "Link several together in a block-and-tackle system and one person can lift a car engine.",
        ),
        QuizQuestion(
            "What is the name of the sticky plant-burr-inspired fastener invented by Swiss engineer George de Mestral in 1941?",
            listOf("Velcro", "Hook and loop", "Hook-and-loop", "Hook and loop fastener"),
            "After examining prickly burdock seeds stuck to his dog's fur under a microscope, he copied their tiny hooks and loops!",
        ),
        QuizQuestion(
            "What accidental kitchen-appliance invention happened in 1945 when radar waves melted a candy bar in Percy Spencer's pocket?",
            listOf("Microwave", "Microwave oven", "Microwave ovens", "A microwave"),
            "Intrigued by his melted peanut cluster bar, he tested popcorn kernels next — and invented modern instant heating!",
        ),
        QuizQuestion(
            "What everyday medical imaging discovery did Wilhelm Röntgen name after the math symbol for an unknown?",
            listOf("X-ray", "X-rays", "Xray", "X rays", "X-radiation", "Roentgen rays", "Radiograph", "Radiography"),
            "The very first human image ever taken with these penetrating rays showed the bones and wedding ring on his wife's hand.",
        ),
        QuizQuestion(
            "What accidental 1928 discovery by Alexander Fleming in a moldy petri dish launched the era of antibiotics?",
            listOf("Penicillin", "Antibiotic", "Antibiotics", "Penicillin antibiotic", "Mold penicillin"),
            "Returning from vacation, he noticed a fuzzy blue-green mold had wiped out all the bacteria growing nearby.",
        ),
        QuizQuestion(
            "What do engineers call the streamlined shape of an airplane wing that creates upward lift as air flows over it?",
            listOf("Airfoil", "Aerofoil", "Wing airfoil", "Airfoil shape", "Aerofoil shape"),
            "Curved smoothly on top and flatter underneath, it deflects air downward and lowers pressure above to keep giant jets airborne.",
        ),
        QuizQuestion(
            "What physical property allows a stretched rubber band or coil spring to snap back to its original shape?",
            listOf("Elasticity", "Elastic force", "Hooke's law", "Elastic", "Elastic energy", "Springiness", "Hookes law"),
            "Robert Hooke showed that the harder you pull a coil spring, the farther it stretches proportionally — until you overstretch it.",
        ),
        QuizQuestion(
            "What is the name of the clean renewable energy harvested from sunlight using silicon panels?",
            listOf("Solar", "Solar energy", "Solar power", "Photovoltaic", "Solar electricity", "Solar panels", "PV power"),
            "Photovoltaic cells knock electrons loose the instant photons hit them, powering calculators, rooftops, and Mars rovers.",
        ),
        QuizQuestion(
            "What is the name of renewable energy captured from underground volcanic heat and hot springs?",
            listOf("Geothermal", "Geothermal energy", "Geothermal power", "Earth heat", "Geo thermal"),
            "Iceland heats nearly 90% of its homes using this underground warmth — its name combines Greek words for 'Earth' and 'heat'.",
        ),
        QuizQuestion(
            "What is the name of the optical illusion seen on hot desert highways that makes the road ahead look like a shimmering pool of water?",
            listOf("Mirage", "Heat mirage", "Desert mirage", "Fata Morgana", "Optical mirage"),
            "Superheated air right above the asphalt bends light from the blue sky upward into your eyes, tricking your brain.",
        ),
        QuizQuestion(
            "What is the name of the rare glowing ball-like electrical weather phenomenon sometimes spotted floating during thunderstorms?",
            listOf("Ball lightning", "Globe lightning", "Orb lightning", "Spherical lightning"),
            "Glowing like a floating grapefruit-sized orb for a few seconds before vanishing with a pop, physicists are still studying how it forms!",
        ),
        QuizQuestion(
            "What color of star is actually the HOTTEST in the universe — red, yellow, or blue?",
            listOf("Blue", "Blue star", "Blue stars", "Blue white", "Blue-white", "Blue star color"),
            "Just like the hottest core of a gas stove flame, super-energetic stars burn at over 30,000°C in this cool-looking hue!",
        ),
        QuizQuestion(
            "What is the name of the closest galaxy-like dwarf companion visible to the naked eye from the Southern Hemisphere?",
            listOf("Large Magellanic Cloud", "Magellanic Cloud", "LMC", "The Large Magellanic Cloud", "Small Magellanic Cloud", "Magellanic Clouds"),
            "Named after explorer Ferdinand Magellan, this glowing patch of stars orbits right outside our Milky Way.",
        ),
        QuizQuestion(
            "What happens to the boiling point of water when you climb to the top of Mount Everest?",
            listOf("Decreases", "Drops", "Lower", "It decreases", "Goes down", "Gets lower", "Goes lower", "Becomes lower", "Fall", "Falls", "Drop", "Decrease", "Reduced", "Reduces", "Lower boiling point"),
            "With far less air pressure pressing down on the pot at high altitude, water bubbles at just 68°C — too cool to properly boil an egg!",
        ),
        QuizQuestion(
            "What is the name of the device that converts mechanical motion into electricity by spinning magnets inside wire coils?",
            listOf("Generator", "Dynamo", "Electric generator", "Alternator", "Power generator"),
            "Wind turbines, hydroelectric dams, and bicycle headlights all rely on Michael Faraday's spinning-magnet discovery.",
        ),
        QuizQuestion(
            "What is the name of the tiny glass fibers that carry internet data across oceans at nearly the speed of light using laser pulses?",
            listOf("Fiber optics", "Optical fiber", "Fiber optic", "Optical fibers", "Fiber-optic", "Fiber-optics", "Fibre optic", "Fibre optics", "Fiber optic cable", "Optical cable", "Submarine cable"),
            "Thinner than a human hair, light bounces endlessly down their glass core via total internal reflection!",
        ),
        QuizQuestion(
            "What is the name of the invisible magnetic shield around Earth that deflects dangerous solar radiation?",
            listOf("Magnetosphere", "Magnetic field", "Earth's magnetic field", "Earth magnetic field", "Geomagnetic field", "Van Allen belts"),
            "Generated by churning liquid iron deep in Earth's outer core, without this bubble our atmosphere would slowly blow away into space.",
        ),
    )
}
