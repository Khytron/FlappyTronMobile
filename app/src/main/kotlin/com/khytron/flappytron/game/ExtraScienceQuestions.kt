package com.khytron.flappytron.game

/**
 * 100 additional fun science & computer science facts (questions 101..200):
 * 50 fun general/space/physics/chemistry/nature facts + 50 fun computer science facts,
 * each with a handcrafted non-spoiler hint.
 */
internal object ExtraScienceQuestions {
    val questions: List<QuizQuestion> = listOf(
        // 50 Fun General Science Facts (Space, Physics, Chemistry, Earth & Amazing Nature)
        QuizQuestion(
            "What is the only bird that can fly backwards?",
            listOf("Hummingbird", "Hummingbirds", "Humming bird", "Humming birds", "The hummingbird"),
            "This tiny, jewel-colored nectar drinker flaps its wings up to 80 times per second and can hover like a miniature helicopter.",
        ),
        QuizQuestion(
            "What fruit is surprisingly slightly radioactive because it is rich in potassium?",
            listOf("Banana", "Bananas", "Ripe banana", "Yellow banana", "A banana"),
            "Monkeys love this curved yellow tropical fruit, and physicists even joke about measuring tiny radiation doses with it.",
        ),
        QuizQuestion(
            "Which planet has a day that is longer than its entire year?",
            listOf("Venus", "Planet Venus"),
            "This super-hot second planet spins backward so slowly that it finishes orbiting the Sun before completing one full rotation.",
        ),
        QuizQuestion(
            "What marine animal sleeps while holding hands so they don't drift apart?",
            listOf("Sea otter", "Sea otters", "Otter", "Otters", "Seaotter", "Seaotters", "California sea otter"),
            "These furry kelp-forest swimmers also keep a favorite flat rock in an armpit pocket to crack open clams on their bellies.",
        ),
        QuizQuestion(
            "What is the name of the supercontinent that existed around 250 million years ago?",
            listOf("Pangaea", "Pangea", "Pangaea supercontinent", "Pangea supercontinent"),
            "Long before plate tectonics drifted our landmasses apart, almost all dry land on Earth was joined into one giant jigsaw puzzle.",
        ),
        QuizQuestion(
            "What chemical element gives Mars its rusty reddish color?",
            listOf("Iron", "Fe", "Iron oxide", "Rust", "Ferric oxide"),
            "It's the same metal that turns reddish-orange when an old bicycle is left out in the rain.",
        ),
        QuizQuestion(
            "What is the study of weather and the atmosphere called?",
            listOf("Meteorology", "Weather science", "Atmospheric science"),
            "TV forecasters who track hurricanes, cold fronts, and rain clouds are trained in this science.",
        ),
        QuizQuestion(
            "Which ocean is the largest and deepest on Earth?",
            listOf("Pacific", "Pacific Ocean", "The Pacific", "The Pacific Ocean", "Pacific sea"),
            "It covers nearly a third of the entire globe and hides the Mariana Trench, the deepest spot on the planet.",
        ),
        QuizQuestion(
            "What is the name of the deepest known trench in Earth's oceans?",
            listOf("Mariana Trench", "Mariana", "Marianas Trench", "Marianas", "Challenger Deep", "Marianna Trench"),
            "Located in the western Pacific, Mount Everest could drop to its bottom and still have over a mile of water above the peak.",
        ),
        QuizQuestion(
            "What is the only planet in our solar system not named after a Greek or Roman god?",
            listOf("Earth", "Planet Earth", "Our Earth"),
            "You're standing on it right now — its name comes from old Germanic and English words meaning ground or soil.",
        ),
        QuizQuestion(
            "What gas gives rotten eggs their famous stinky smell?",
            listOf("Hydrogen sulfide", "H2S", "Hydrogen sulphide", "Rotten egg gas", "Sulfur gas", "Sulphur gas", "H2 S"),
            "Volcanoes and hot springs also release this foul-smelling sulfur compound.",
        ),
        QuizQuestion(
            "How long does it take sunlight to travel from the Sun to Earth (in minutes)?",
            listOf("8", "Eight", "8 minutes", "8 min", "8 mins", "8.3 minutes", "8 minutes 20 seconds", "Eight minutes", "About 8 minutes", "Around 8 minutes"),
            "Even zooming at 300,000 kilometers per second, a photon takes just under ten minutes to cross 150 million km of space.",
        ),
        QuizQuestion(
            "What is the name of the protective gas layer in the stratosphere that blocks harmful UV rays?",
            listOf("Ozone", "Ozone layer", "O3", "Ozone gas", "The ozone layer"),
            "Each molecule is made of three oxygen atoms (O3) acting like Earth's invisible sunscreen.",
        ),
        QuizQuestion(
            "What do you call a scientist who studies earthquakes?",
            listOf("Seismologist", "Seismologists", "Earthquake scientist", "Seismology"),
            "They read squiggly shockwave graphs from instruments that detect trembling tectonic plates.",
        ),
        QuizQuestion(
            "What is the unit used to measure electrical resistance?",
            listOf("Ohm", "Ohms", "Resistance ohm", "Ohm unit"),
            "Represented by the Greek letter omega (Ω), it's named after a German physicist who discovered V = I × R.",
        ),
        QuizQuestion(
            "Which planet has the fastest winds in our solar system, reaching over 2,000 km/h?",
            listOf("Neptune", "Planet Neptune"),
            "It's the deep blue eighth and farthest major planet from the Sun, named after the Roman god of the sea.",
        ),
        QuizQuestion(
            "Which metal is the best conductor of electricity at room temperature?",
            listOf("Silver", "Ag", "Pure silver", "Element silver"),
            "Even slightly better than copper, this shiny precious metal is rarely used in house wiring because it's expensive and tarnishes.",
        ),
        QuizQuestion(
            "What do we call rocks from space that survive falling through the atmosphere and land on Earth?",
            listOf("Meteorite", "Meteorites", "Meteor", "Meteors", "Shooting star", "Space rock", "Falling star"),
            "While streaking brightly through the sky it's a meteor, but once you can pick it up off the ground it gains three letters at the end.",
        ),
        QuizQuestion(
            "What is the name of the natural light produced by living creatures like fireflies and anglerfish?",
            listOf("Bioluminescence", "Bio-luminescence", "Bioluminescent", "Biological light"),
            "A chemical reaction inside their bodies creates cold glow-in-the-dark flashes without producing heat.",
        ),
        QuizQuestion(
            "Which animal can survive being frozen solid and even the vacuum of outer space?",
            listOf("Tardigrade", "Tardigrades", "Water bear", "Water bears", "Moss piglet", "Moss piglets", "Tardigrade bear"),
            "Nicknamed 'moss piglets', these microscopic eight-legged critters curl into a dry ball to outlast boiling heat and radiation.",
        ),
        QuizQuestion(
            "What is the chemical element that diamonds and pencil graphite are both made of?",
            listOf("Carbon", "C", "Pure carbon", "Element carbon", "Carbon element"),
            "Atomic number 6 is the ultimate Lego brick of life — arrange its atoms one way for soft gray lead, another way for a sparkling gem.",
        ),
        QuizQuestion(
            "What is the phenomenon where a liquid rises up a narrow tube against gravity?",
            listOf("Capillary action", "Capillarity", "Capillary", "Wicking", "Capillary effect"),
            "It's how paper towels soak up spills and how tall redwood trees pull moisture upward through microscopic vessels.",
        ),
        QuizQuestion(
            "Which famous comet swings past Earth roughly every 75 to 76 years?",
            listOf("Halley", "Halley's Comet", "Halleys Comet", "Comet Halley", "Halleys", "Halley Comet", "1P/Halley"),
            "Mark Twain was born when it appeared in 1835 and passed away when it returned in 1910; it will visit again in 2061.",
        ),
        QuizQuestion(
            "What is the name of the imaginary line around the middle of Earth equidistant from both poles?",
            listOf("Equator", "The equator", "Earth's equator"),
            "Standing on this 0-degree latitude line, you are spinning eastward at roughly 1,670 km/h with Earth's rotation!",
        ),
        QuizQuestion(
            "What causes the sky to look blue during a sunny day?",
            listOf("Rayleigh scattering", "Scattering", "Light scattering", "Rayleigh", "Atmospheric scattering", "Mie scattering", "Blue light scattering"),
            "Shorter, bluer wavelengths of sunlight bounce off tiny air molecules in every direction much more than longer red waves do.",
        ),
        QuizQuestion(
            "What is the tallest mountain in the entire solar system (located on Mars)?",
            listOf("Olympus Mons", "Mount Olympus", "Olympus", "Olympus volcano"),
            "This colossal shield volcano is nearly three times taller than Mount Everest and named after the home of the Greek gods.",
        ),
        QuizQuestion(
            "What is the name of the boundary around a black hole beyond which nothing can escape?",
            listOf("Event horizon", "Schwarzschild radius", "Black hole boundary"),
            "Cross this invisible one-way point of no return and even a beam of flashlight can never climb back out.",
        ),
        QuizQuestion(
            "What is the name of the process by which a liquid slowly turns into a gas below its boiling point?",
            listOf("Evaporation", "Evaporate", "Evaporating", "Water evaporation"),
            "It's why wet clothes dry on a clothesline and why puddles disappear after the sun comes out.",
        ),
        QuizQuestion(
            "What is the name of the process where water vapor cools and turns back into liquid droplets?",
            listOf("Condensation", "Condense", "Condensing", "Water condensation"),
            "Watch the outside of an ice-cold soda can on a humid summer day and you'll see beads of moisture forming from thin air.",
        ),
        QuizQuestion(
            "Which planet has a giant moon called Titan that has lakes of liquid methane?",
            listOf("Saturn", "Planet Saturn"),
            "This ringed gas giant hosts more than 140 moons, including one with a thick hazy orange atmosphere.",
        ),
        QuizQuestion(
            "What is the name of Jupiter's icy moon thought to hide a vast salty ocean beneath its frozen crust?",
            listOf("Europa", "Moon Europa", "Europa moon", "Jupiter Europa"),
            "Named after a figure from Greek mythology, astrobiologists consider it one of the best places to search for alien microbes.",
        ),
        QuizQuestion(
            "Who formulated the three laws of motion and the law of universal gravitation?",
            listOf("Isaac Newton", "Newton", "Sir Isaac Newton", "Sir Newton", "Newton Isaac", "Sir Isaac"),
            "This 17th-century English physicist also split sunlight with a glass prism and gave his name to the SI unit of force.",
        ),
        QuizQuestion(
            "Who developed the theory of relativity and the famous equation E = mc²?",
            listOf("Albert Einstein", "Einstein", "Professor Einstein", "A Einstein", "A. Einstein"),
            "Famous for his wild white hair and playful tongue-out photo, he won the 1921 Nobel Prize in Physics.",
        ),
        QuizQuestion(
            "Who was the first person to win two Nobel Prizes in two different sciences (Physics and Chemistry)?",
            listOf("Marie Curie", "Curie", "Madame Curie", "Maria Sklodowska Curie", "Mme Curie", "Marie Sklodowska-Curie"),
            "She pioneered research on radioactivity and discovered the elements polonium and radium.",
        ),
        QuizQuestion(
            "What is the SI unit of force?",
            listOf("Newton", "Newtons", "N", "kg m/s2", "Newton force"),
            "One of these units is the push needed to accelerate a 1-kilogram mass by 1 meter per second squared — named after a legendary apple-watching physicist.",
        ),
        QuizQuestion(
            "What is the SI unit of electrical power?",
            listOf("Watt", "Watts", "W", "Joule per second", "Kilowatt"),
            "You see it printed on light bulbs and microwaves, named after the Scottish engineer who revolutionized the steam engine.",
        ),
        QuizQuestion(
            "What is the name of the scale used to measure how acidic or basic a liquid is?",
            listOf("pH", "pH scale", "Acidity scale", "Power of hydrogen", "Potential of hydrogen"),
            "Running from 0 to 14, pure neutral water sits right in the middle at 7, lemon juice is low, and baking soda is high.",
        ),
        QuizQuestion(
            "What is the name of the giant cloud of gas and dust in space where new stars are born?",
            listOf("Nebula", "Nebulae", "Stellar nursery", "Star nursery", "Molecular cloud", "Gas nebula"),
            "The Crab and Orion versions look like glowing cosmic paintings in Hubble and James Webb telescope photos.",
        ),
        QuizQuestion(
            "What do we call the sudden explosive death of a massive star?",
            listOf("Supernova", "Supernovae", "Super novas", "Supernova explosion", "Hypernova"),
            "For a few weeks, this cosmic blast can outshine an entire galaxy and forge heavy elements like gold and silver.",
        ),
        QuizQuestion(
            "What is the chemical symbol for potassium?",
            listOf("K", "K symbol", "Kalium"),
            "Just one letter — it comes from the Neo-Latin word 'kalium', derived from alkali.",
        ),
        QuizQuestion(
            "What is the chemical symbol for sodium?",
            listOf("Na", "NA symbol", "Natrium"),
            "Its two-letter abbreviation comes from the Latin 'natrium', and this soft metal fizzes wildly if dropped into water.",
        ),
        QuizQuestion(
            "What is the name of the phenomenon where an ambulance siren sounds higher approaching and lower passing?",
            listOf("Doppler effect", "Doppler shift", "Doppler", "Doppler frequency shift", "Frequency shift", "Redshift"),
            "Moving waves bunch up in front of a speeding vehicle and stretch out behind it; astronomers use the same trick with starlight.",
        ),
        QuizQuestion(
            "What is the only rock that humans regularly eat as a seasoning?",
            listOf("Salt", "Halite", "Rock salt", "Table salt", "NaCl", "Sodium chloride", "Sea salt", "Edible salt"),
            "Mined from ancient dried-up seas or evaporated from ocean brine, you sprinkle these tiny cubic crystals on fries.",
        ),
        QuizQuestion(
            "What is the name of the glowing tail-forming icy body that orbits the Sun from the outer solar system?",
            listOf("Comet", "Comets", "Icy comet", "Space comet", "Dirty snowball"),
            "Often called a 'dirty snowball', it grows a bright streaming plume whenever solar heat vaporizes its frozen surface.",
        ),
        QuizQuestion(
            "What is the name of the giant tectonic belt around the Pacific Ocean where most earthquakes and volcanoes occur?",
            listOf("Ring of Fire", "Pacific Ring of Fire", "The Ring of Fire", "Circum-Pacific belt", "Pacific belt"),
            "Shaped like a horseshoe, this fiery zone is home to roughly 75% of the world's active volcanoes.",
        ),
        QuizQuestion(
            "What is the name of the glass-like volcanic rock formed when lava cools super quickly?",
            listOf("Obsidian", "Volcanic glass", "Black obsidian", "Obsidian rock"),
            "Jet-black and razor-sharp, ancient peoples chipped it into arrowheads — and Minecraft players mine it with a diamond pickaxe!",
        ),
        QuizQuestion(
            "What is the name of the bright star that stays almost directly above Earth's North Pole?",
            listOf("Polaris", "North Star", "Northstar", "The North Star", "Alpha Ursae Minoris", "Pole star", "Lodestar"),
            "Sailors and hikers have used this steady beacon at the tip of the Little Dipper's handle to navigate for centuries.",
        ),
        QuizQuestion(
            "What is the name of the giant storm system that forms over warm tropical oceans?",
            listOf("Hurricane", "Typhoon", "Cyclone", "Tropical cyclone", "Tropical storm", "Super typhoon", "Hurricanes", "Typhoons", "Cyclones"),
            "Known by different regional names in the Atlantic, Pacific, and Indian Oceans, it spins around a calm central 'eye'.",
        ),
        QuizQuestion(
            "What is the name of the space telescope launched on Christmas Day 2021 to peer deep into infrared space?",
            listOf("James Webb", "JWST", "James Webb Space Telescope", "NASA James Webb", "NASA James Webb Space Telescope", "NASA JWST", "Webb", "Webb telescope", "Webb Space Telescope", "James Webb telescope", "JWST telescope"),
            "Featuring 18 golden hexagonal mirrors unfolded like origami, it orbits a million miles from Earth.",
        ),
        QuizQuestion(
            "Which metal is so light it floats on water and is used in rechargeable phone batteries?",
            listOf("Lithium", "Li", "Lithium metal", "Lithium ion", "Li metal"),
            "Atomic number 3 is the lightest solid element on the entire periodic table.",
        ),

        // 50 Fun Computer Science Facts (Accessible & Fun for Kids & Adults!)
        QuizQuestion(
            "What do programmers call an error in code, nicknamed after a real moth found inside a 1947 computer?",
            listOf("Bug", "Bugs", "Software bug", "Glitch", "Computer bug", "Coding bug", "Program bug", "Code bug"),
            "Engineers literally taped the tiny winged insect into their logbook as the 'first actual case' of a glitch being found!",
        ),
        QuizQuestion(
            "What is the base-2 number system made of only 0s and 1s that all computers think in?",
            listOf("Binary", "Binary code", "Base 2", "Base-2", "Binary system", "Binary numbers", "Binary digits", "Machine code"),
            "Every video, game, and text message on your phone is secretly just billions of tiny on-and-off switches.",
        ),
        QuizQuestion(
            "How many bits make up one byte?",
            listOf("8", "Eight", "8 bits", "Eight bits"),
            "It's the exact same number as the legs on a spider — enough on/off switches to represent 256 different values.",
        ),
        QuizQuestion(
            "What three-letter chip is known as the 'brain' of a computer?",
            listOf("CPU", "Central Processing Unit", "Processor", "Microprocessor", "Main processor"),
            "It fetches instructions from memory, does math at billions of cycles per second, and runs your apps.",
        ),
        QuizQuestion(
            "What three-letter component handles fast short-term memory that clears when you turn off your computer?",
            listOf("RAM", "Random Access Memory", "Memory", "System memory", "Computer memory", "Volatile memory"),
            "Think of it like a desk where you spread out open homework — bigger desks let you keep more apps open at once.",
        ),
        QuizQuestion(
            "What tiny colored dots make up every image on a phone or TV screen?",
            listOf("Pixels", "Pixel", "Screen pixel", "Screen pixels", "Picture element", "Picture elements"),
            "Its name is a mashup of the words 'picture' and 'element', and retro games show them off proudly.",
        ),
        QuizQuestion(
            "What three primary colors of light are combined inside every screen dot to create millions of colors?",
            listOf("RGB", "Red Green Blue", "Red, Green, Blue", "R G B", "Red blue green", "Red, blue, green", "Red green and blue", "Red green blue light"),
            "Mix all three glowing sub-lights at full brightness and your eye sees pure white!",
        ),
        QuizQuestion(
            "Who is widely celebrated as the world's very first computer programmer (from the 1840s)?",
            listOf("Ada Lovelace", "Lovelace", "Ada", "Countess Ada Lovelace", "Ada King", "Augusta Ada King", "Ada Byron"),
            "She wrote an algorithm for Charles Babbage's mechanical Analytical Engine a full century before electronic computers existed.",
        ),
        QuizQuestion(
            "What wireless technology used for headphones was named after a 10th-century Viking king?",
            listOf("Bluetooth", "Blue tooth", "Bluetooth wireless", "BT"),
            "Its iconic blue-and-white logo actually combines the Viking runes for King Harald's initials, H and B!",
        ),
        QuizQuestion(
            "Which popular programming language was named after the British comedy group Monty Python, not the snake?",
            listOf("Python", "Python language", "Python programming", "Python 3"),
            "Even though its logo shows two coiled reptiles, its creator loved watching Flying Circus while designing it.",
        ),
        QuizQuestion(
            "Which programming language has a steaming coffee cup as its logo and was named after Indonesian coffee?",
            listOf("Java", "Java language", "Java programming", "Oracle Java"),
            "Originally called Oak, its creators renamed it while sipping dark roast in a cafe — and Minecraft was built with it!",
        ),
        QuizQuestion(
            "What is a step-by-step recipe of instructions that a computer follows to solve a problem?",
            listOf("Algorithm", "Algorithms", "Algo", "Algos", "Coding algorithm", "Computer algorithm"),
            "Whether sorting a deck of cards or recommending your next YouTube video, computers follow these clear logical steps.",
        ),
        QuizQuestion(
            "What four-letter markup language builds the basic structure of almost every web page?",
            listOf("HTML", "HyperText Markup Language", "HTML5", "Hypertext", "Hyper Text Markup Language"),
            "It uses angle-bracket tags like <head> and <body> to tell your browser where headings, links, and pictures go.",
        ),
        QuizQuestion(
            "What three-letter HTTP error code famously means 'Page Not Found' on the internet?",
            listOf("404", "Error 404", "HTTP 404", "404 Not Found", "404 error", "Not Found"),
            "You've probably seen this number with a funny cartoon whenever you click a broken or deleted link.",
        ),
        QuizQuestion(
            "What are the first six letters on the top-left row of a standard English keyboard called?",
            listOf("QWERTY", "QWERTY keyboard", "QWERTY layout"),
            "Typewriter inventors arranged keys this way in the 1870s so fast typists wouldn't jam nearby metal hammers.",
        ),
        QuizQuestion(
            "What cute animal is the official mascot of the Linux operating system?",
            listOf("Penguin", "Tux", "Linux penguin", "Tux penguin", "Tux the penguin", "A penguin"),
            "Named Tux, this tuxedo-wearing Antarctic bird was chosen because Linux's creator was once playfully nipped by one at a zoo!",
        ),
        QuizQuestion(
            "What do you call the secret scrambling of data so only someone with the right key can read it?",
            listOf("Encryption", "Encrypt", "Cryptography", "Cipher", "End-to-end encryption", "Data encryption"),
            "That little padlock icon in your web browser means your passwords and messages are locked up using this math.",
        ),
        QuizQuestion(
            "What digital security barrier monitors and blocks suspicious traffic entering or leaving a network?",
            listOf("Firewall", "Firewalls", "Network firewall", "Security firewall", "Software firewall"),
            "Named after a brick barrier in buildings that stops flames from spreading, it guards your computer from hackers.",
        ),
        QuizQuestion(
            "What small text file do websites save in your browser to remember your login or shopping cart?",
            listOf("Cookie", "Cookies", "Browser cookie", "Web cookie", "HTTP cookie", "Session cookie"),
            "It shares its name with a chocolate-chip treat — though you definitely can't eat this digital version!",
        ),
        QuizQuestion(
            "What three-letter chip is specialized for drawing 3D game graphics and training AI models?",
            listOf("GPU", "Graphics Processing Unit", "Graphics card", "Video card", "Graphics processor"),
            "Unlike a general-purpose processor, it has thousands of tiny cores that crunch millions of pixels at the exact same time.",
        ),
        QuizQuestion(
            "What three-letter acronym measures how smoothly a video game animates on screen?",
            listOf("FPS", "Frames per second", "Framerate", "Frame rate", "Frames per sec", "Frames/sec"),
            "Movies usually run at 24, while silky-smooth mobile and PC games aim for 60, 120, or even more!",
        ),
        QuizQuestion(
            "What do we call the tiny square barcode you scan with a phone camera to open a menu or website?",
            listOf("QR code", "QR", "Quick response code", "Quick response", "QR barcode"),
            "Invented in Japan in 1994 to track car parts, its two letters stand for 'Quick Response'.",
        ),
        QuizQuestion(
            "What word for unwanted junk email was inspired by a Monty Python comedy sketch about canned meat?",
            listOf("Spam", "Junk mail", "Junk email", "Email spam", "Spam mail", "Spam email"),
            "In the famous skit, Vikings loudly chant the name of the tinned food over and over until nobody can hear anything else.",
        ),
        QuizQuestion(
            "What is the name of the tiny microscopic switch — billions of which sit on a single modern microchip?",
            listOf("Transistor", "Transistors", "Micro transistor", "MOSFET", "Logic switch"),
            "Invented at Bell Labs in 1947, it replaced bulky glowing vacuum tubes and made pocket smartphones possible.",
        ),
        QuizQuestion(
            "What chemical element made from purified sand is used to manufacture almost all computer microchips?",
            listOf("Silicon", "Si", "Silicon wafer", "Pure silicon", "Element silicon"),
            "California's famous tech hub is literally nicknamed a 'Valley' after this shiny semiconductor element.",
        ),
        QuizQuestion(
            "What do we call the main circuit board inside a PC that connects the processor, memory, and storage?",
            listOf("Motherboard", "Mainboard", "Mobo", "System board", "Logic board", "Mother board", "Printed circuit board", "PCB"),
            "Just like a city's highway system, every major hardware component plugs into this big flat board to talk together.",
        ),
        QuizQuestion(
            "What does the 'URL' in a website address stand for (just the three-letter acronym or full name)?",
            listOf("Uniform Resource Locator", "Web address", "URL", "Uniform Resource Link", "Website address", "Link", "Universal Resource Locator"),
            "It's the exact street address you type into a browser bar — like https://example.com — to locate a page on the web.",
        ),
        QuizQuestion(
            "What three-letter connector became the universal plug for charging phones and connecting keyboards?",
            listOf("USB", "Universal Serial Bus", "USB-C", "USB C", "USB port", "USB cable", "USB connector"),
            "Before the reversible Type-C version arrived, people joked it always took three tries to plug it in the right way!",
        ),
        QuizQuestion(
            "What do we call storing files and running apps on remote internet servers instead of your own device?",
            listOf("Cloud", "Cloud computing", "The cloud", "Cloud storage", "Cloud server", "Cloud servers", "Remote server"),
            "Despite its fluffy weather-themed name, your photos actually live inside giant air-conditioned data centers around the world.",
        ),
        QuizQuestion(
            "What software manages a device's hardware and lets you run apps — like Android, iOS, or Windows?",
            listOf("Operating system", "OS", "Operating systems", "Mobile OS", "Desktop OS", "System OS"),
            "Without this master traffic controller, your phone's screen, speakers, and apps wouldn't know how to work together.",
        ),
        QuizQuestion(
            "What term describes tricking people with fake emails or websites to steal their passwords?",
            listOf("Phishing", "Phishing attack", "Phishing scam", "Spear phishing", "Social engineering", "Email scam"),
            "Pronounced just like casting a hook into a lake, scammers dangle convincing bait hoping someone will bite.",
        ),
        QuizQuestion(
            "What do we call software whose source code is publicly shared so anyone can inspect or improve it?",
            listOf("Open source", "FOSS", "Open-source", "Open source software", "OSS", "Libre software", "Free and open source"),
            "Android, Linux, and Blender are famous examples built collaboratively by communities all around the planet.",
        ),
        QuizQuestion(
            "What high-speed temporary storage keeps frequently used data close by so apps load faster?",
            listOf("Cache", "CPU cache", "Memory cache", "Browser cache", "Data cache", "Caching"),
            "Pronounced just like paper money, browsers clear it when a website acts weird or shows outdated images.",
        ),
        QuizQuestion(
            "What is the name of the famous test proposed by Alan Turing to check if a machine can converse like a human?",
            listOf("Turing test", "The Turing test", "Imitation game", "The imitation game"),
            "If a human judge chatting via text can't reliably tell whether they're talking to a person or a computer, the machine passes!",
        ),
        QuizQuestion(
            "What two-letter technology lets computers learn patterns from data to recognize voices, photos, or play chess?",
            listOf("AI", "Artificial intelligence", "Machine learning", "ML", "Gen AI", "Generative AI", "Artificial Intelligence AI"),
            "From voice assistants to game-playing bots, it mimics human problem-solving using math and neural networks.",
        ),
        QuizQuestion(
            "What do we call a unique numerical label assigned to every device connected to the internet?",
            listOf("IP address", "IP", "Internet Protocol address", "Internet Protocol", "IPv4", "IPv6", "IPv4 address", "IPv6 address"),
            "Just like a home mailing address, routers use these four dot-separated numbers to deliver data packets to the right device.",
        ),
        QuizQuestion(
            "What does 'Wi-Fi' connect devices to without any physical cables?",
            listOf("Internet", "Network", "Local network", "WiFi", "Wireless", "Wireless network", "WLAN", "LAN", "The internet", "Local area network", "Router"),
            "Your router broadcasts invisible radio waves across your house so phones and laptops can jump online wirelessly.",
        ),
        QuizQuestion(
            "What puzzle test asks you to pick all traffic lights or type wavy letters to prove you aren't a robot?",
            listOf("CAPTCHA", "reCAPTCHA", "Bot check", "Human verification", "I am not a robot", "Captcha test"),
            "Its acronym stands for 'Completely Automated Public Turing test to tell Computers and Humans Apart'.",
        ),
        QuizQuestion(
            "What tiny Japanese-born pictograms like 😂 and 🚀 became a universal part of digital texting?",
            listOf("Emoji", "Emojis", "Emoticon", "Emoticons", "Unicode emoji", "Emoji icon"),
            "Its name comes from the Japanese words for 'picture' (e) and 'character' (moji) — nothing to do with the word 'emotion'!",
        ),
        QuizQuestion(
            "What fast modern storage drive uses flash memory chips with zero spinning disks inside?",
            listOf("SSD", "Solid state drive", "Solid-state drive", "NVMe", "NVMe SSD", "Flash drive", "Solid state disk"),
            "Because it has no moving mechanical needles, computers equipped with one boot up in just seconds.",
        ),
        QuizQuestion(
            "What do we call the delay in milliseconds it takes for a game signal to travel to a server and back?",
            listOf("Ping", "Latency", "Network latency", "Lag", "RTT", "Round trip time", "Response time"),
            "Gamers love keeping this number super low — named after the sonar sound submarines bounce off underwater objects.",
        ),
        QuizQuestion(
            "What is the name of the world's most popular version-control tool that tracks every change programmers make?",
            listOf("Git", "GitHub", "Git VCS", "Git tool"),
            "Created by Linus Torvalds in 2005, it powers commits, branches, and pushes on sites like GitHub.",
        ),
        QuizQuestion(
            "What famous two-word phrase is traditionally the very first program beginners write in any new coding language?",
            listOf("Hello World", "Hello, World", "Hello, World!", "Hello World!", "Hello world program"),
            "Introduced in a classic 1978 C textbook, printing this friendly greeting proves your code setup works!",
        ),
        QuizQuestion(
            "What do we call a self-replicating malicious program that spreads from computer to computer like an illness?",
            listOf("Virus", "Computer virus", "Worm", "Malware", "Computer worm", "Trojan", "Trojan horse", "Ransomware"),
            "Named after microscopic germs, antivirus apps scan your files to catch and quarantine it.",
        ),
        QuizQuestion(
            "What is a structured digital filing cabinet used by apps to store and search millions of records?",
            listOf("Database", "DB", "Data base", "SQL database", "RDBMS", "Databases"),
            "Every time FlappyTron saves or loads your global leaderboard score, it talks to one of these!",
        ),
        QuizQuestion(
            "What app do you use to surf websites — such as Chrome, Firefox, or Safari?",
            listOf("Browser", "Web browser", "Internet browser", "Web browsers", "Google Chrome", "Chrome", "Firefox", "Safari", "Edge"),
            "It downloads HTML, CSS, and JavaScript from servers and paints interactive pages onto your screen.",
        ),
        QuizQuestion(
            "What keyboard shortcut on Windows (two keys) instantly undoes your last mistake?",
            listOf("Ctrl Z", "Ctrl+Z", "Control Z", "Ctrl + Z", "CTRL-Z", "Cmd Z", "Cmd+Z", "Command Z", "Control + Z", "Control-Z"),
            "Hold the bottom-left Control key and tap the very last letter of the alphabet to turn back time!",
        ),
        QuizQuestion(
            "What three-letter satellite navigation system tells your phone's map app where you are on Earth?",
            listOf("GPS", "Global Positioning System", "Satnav", "Sat nav", "Satellite navigation", "Navstar GPS"),
            "Over two dozen orbiting satellites beam ultra-precise atomic clock signals down to triangulate your exact spot.",
        ),
        QuizQuestion(
            "What unit of digital storage equals roughly one thousand megabytes (about 250 songs or a movie)?",
            listOf("Gigabyte", "GB", "1GB", "1 GB", "1 gigabyte", "GiB", "Gibibyte", "Gig"),
            "Modern smartphones typically come with 128, 256, or 512 of these units for your photos and games.",
        ),
        QuizQuestion(
            "What is the name of the style sheet language that controls colors, fonts, and layouts on web pages?",
            listOf("CSS", "Cascading Style Sheets", "Style sheet", "Stylesheet", "CSS3", "Cascading style sheet"),
            "If HTML is the skeleton of a website, this three-letter language is the clothing, paint, and fashion designer!",
        ),
    )
}
