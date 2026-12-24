package com.punctuatah.app.engine

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object PuzzleCatalog {

    val definitions: List<PuzzleDefinition> = listOf(
        // 1 — SCIENCE
        PuzzleDefinition(
            id = "sci-001",
            number = 1,
            playDate = "2026-12-24",
            headline = "Deep-Sea Submersible Maps Hydrothermal Vents Beneath Arctic Ice",
            category = NewsCategory.SCIENCE,
            sourceName = "NPR Science",
            sourceUrl = "https://www.npr.org/sections/science/",
            cleanSummary = "An international oceanography team has completed its first autonomous survey of hydrothermal vents hidden beneath thick Arctic sea ice. Guided by acoustic beacons, the robotic submersible descended nearly four kilometers before transmitting high-resolution sonar maps to scientists aboard a Norwegian research vessel. Researchers say the superheated mineral plumes support dense colonies of blind shrimp and tube worms that thrive without sunlight. Because shifting ice sheets have historically blocked ships from studying this ridge, the findings reveal how isolated marine ecosystems adapt to extreme pressure. Teams plan to return next summer to collect water samples and measure whether warming currents affect the vents' chemical output.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "its",
                    corruptedPhrase = "it's",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("it's", "its'"),
                    explanation = "\"Its\" is the possessive pronoun; \"it's\" is a contraction meaning \"it is.\""
                ),
                ErrorSpec(
                    originalPhrase = "descended",
                    corruptedPhrase = "desended",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("desended", "decended"),
                    explanation = "\"Descended\" keeps the silent \"c\" from its Latin root meaning to climb down."
                ),
                ErrorSpec(
                    originalPhrase = "support",
                    corruptedPhrase = "supports",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("supports", "supported"),
                    explanation = "The plural subject \"mineral plumes\" requires the plural verb \"support.\""
                ),
                ErrorSpec(
                    originalPhrase = "whether",
                    corruptedPhrase = "weather",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("weather", "wether"),
                    explanation = "\"Whether\" introduces an indirect question or alternative, whereas \"weather\" refers to atmospheric conditions."
                ),
                ErrorSpec(
                    originalPhrase = "affect",
                    corruptedPhrase = "effect",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("effect", "infect"),
                    explanation = "\"Affect\" is the verb meaning to influence; \"effect\" is usually a noun meaning a result."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Why had scientists previously struggled to study these Arctic hydrothermal vents?",
                options = listOf(
                    "Shifting sea ice blocked research ships from reaching the ridge",
                    "The vents only erupt during brief autumn storms",
                    "Acoustic beacons cannot operate in freezing seawater"
                ),
                correctIndex = 0
            )
        ),

        // 2 — TECH
        PuzzleDefinition(
            id = "tech-001",
            number = 2,
            playDate = "2026-12-23",
            headline = "Open-Source Battery Firmware Doubles Lifespan of Aging City E-Bikes",
            category = NewsCategory.TECH,
            sourceName = "Ars Technica",
            sourceUrl = "https://arstechnica.com/",
            cleanSummary = "A coalition of European transit engineers has released open-source firmware designed to extend the service life of municipal electric bike fleets. Instead of replacing entire battery packs once a single cell degrades, the software isolates weakened modules and balances charging loads across healthier cells. Early trials in Rotterdam and Lyon showed that retrofitted fleets retained ninety percent of their original range after eighteen months of heavy commuter use. City officials praised the project because purchasing fewer replacement packs saves millions in annual maintenance budgets. Several hardware manufacturers initially resisted opening diagnostic protocols, yet growing right-to-repair regulations persuaded them to publish technical documentation.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "has released",
                    corruptedPhrase = "have released",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("have released", "releasing"),
                    explanation = "The singular collective subject \"coalition\" takes the singular verb phrase \"has released.\""
                ),
                ErrorSpec(
                    originalPhrase = "their",
                    corruptedPhrase = "there",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("there", "they're"),
                    explanation = "\"Their\" shows possession belonging to the retrofitted fleets, while \"there\" indicates a place."
                ),
                ErrorSpec(
                    originalPhrase = "fewer",
                    corruptedPhrase = "less",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("less", "fewest"),
                    explanation = "Use \"fewer\" for countable items like replacement packs and \"less\" for uncountable quantities."
                ),
                ErrorSpec(
                    originalPhrase = "maintenance",
                    corruptedPhrase = "maintainance",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("maintainance", "maintenence"),
                    explanation = "Even though it comes from \"maintain,\" \"maintenance\" is spelled with \"ten\" rather than \"tain.\""
                ),
                ErrorSpec(
                    originalPhrase = "protocols, yet",
                    corruptedPhrase = "protocols yet",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("protocols yet", "protocols; yet"),
                    explanation = "A comma precedes the coordinating conjunction \"yet\" when joining two independent clauses."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How does the new firmware extend the lifespan of city e-bike batteries?",
                options = listOf(
                    "By lowering top motor speeds during winter weather",
                    "By isolating weak cells and balancing charge across healthy ones",
                    "By switching fleets to solar-powered docking stations"
                ),
                correctIndex = 1
            )
        ),

        // 3 — WORLD
        PuzzleDefinition(
            id = "world-001",
            number = 3,
            playDate = "2026-12-22",
            headline = "Night Train Network Expands Across Central Europe as Flyers Seek Rail",
            category = NewsCategory.WORLD,
            sourceName = "BBC News",
            sourceUrl = "https://www.bbc.com/news/world",
            cleanSummary = "Rail operators in Austria, Switzerland, and Italy unveiled three new overnight sleeper routes linking Alpine capitals with Mediterranean ports. Demand for night trains has surged over the past two years as business travelers and families look for lower-emission alternatives to short-haul flights. Each modernized carriage features quieter braking systems, private mini-cabins, and reliable wireless internet across border crossings. Transport analysts warn that aging track infrastructure and mismatched signaling standards still slow down cross-border schedules. Even so, ticket bookings for the winter season have already surpassed last year's totals, prompting national railways to order forty additional sleeping coaches for delivery in 2028.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "past",
                    corruptedPhrase = "passed",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("passed", "pass"),
                    explanation = "\"Past\" is an adjective describing elapsed time; \"passed\" is the past-tense verb of \"pass.\""
                ),
                ErrorSpec(
                    originalPhrase = "quieter",
                    corruptedPhrase = "quiter",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("quiter", "quietter"),
                    explanation = "\"Quieter\" is the comparative form of \"quiet,\" keeping the \"e\" before \"-ter.\""
                ),
                ErrorSpec(
                    originalPhrase = "still slow",
                    corruptedPhrase = "still slows",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("still slows", "still slowed"),
                    explanation = "The compound subject \"infrastructure and standards\" is plural and takes the verb \"slow.\""
                ),
                ErrorSpec(
                    originalPhrase = "year's",
                    corruptedPhrase = "years'",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("years'", "years"),
                    explanation = "Because \"last year\" is singular, the possessive apostrophe belongs before the \"s\" (\"year's\")."
                ),
                ErrorSpec(
                    originalPhrase = "forty",
                    corruptedPhrase = "fourty",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("fourty", "fortie"),
                    explanation = "Unlike \"four\" and \"fourteen,\" the standard English spelling of 40 drops the \"u\": \"forty.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "What remains a key obstacle for Europe's expanding overnight train schedules?",
                options = listOf(
                    "A shortage of travelers willing to book sleeper cabins",
                    "Aging tracks and mismatched cross-border signaling standards",
                    "New airport taxes that subsidize short-haul flights"
                ),
                correctIndex = 1
            )
        ),

        // 4 — CLIMATE
        PuzzleDefinition(
            id = "clim-001",
            number = 4,
            playDate = "2026-12-21",
            headline = "Coastal Towns Restore Kelp Forests to Buffer Storms and Revive Fisheries",
            category = NewsCategory.CLIMATE,
            sourceName = "Reuters",
            sourceUrl = "https://www.reuters.com/sustainability/",
            cleanSummary = "Along the Pacific Northwest coast, marine biologists and local fishers are reseeding underwater kelp forests decimated by recent marine heatwaves. Divers attach tiny kelp spores to biodegradable twine anchored along rocky reefs, where mature fronds can grow more than thirty centimeters a day. Dense canopies slow incoming swells during winter storms, reducing shoreline erosion without costly concrete seawalls. Equally important, the restored beds provide shelter for juvenile rockfish and crabs whose populations fell sharply over the previous decade. Project leaders note that keeping hungry sea urchins in check remains essential, because unchecked urchin barrens can strip a newly planted reef bare within weeks.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "than",
                    corruptedPhrase = "then",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("then", "that"),
                    explanation = "\"Than\" is used for comparisons (\"more than\"), whereas \"then\" refers to sequence or time."
                ),
                ErrorSpec(
                    originalPhrase = "provide",
                    corruptedPhrase = "provides",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("provides", "providing"),
                    explanation = "The plural subject \"restored beds\" requires the plural verb \"provide.\""
                ),
                ErrorSpec(
                    originalPhrase = "whose",
                    corruptedPhrase = "who's",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("who's", "whos"),
                    explanation = "\"Whose\" is the possessive form; \"who's\" is a contraction of \"who is\" or \"who has.\""
                ),
                ErrorSpec(
                    originalPhrase = "essential",
                    corruptedPhrase = "esential",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("esential", "essencial"),
                    explanation = "\"Essential\" is spelled with a double \"s\" and ends in \"-tial.\""
                ),
                ErrorSpec(
                    originalPhrase = "bare",
                    corruptedPhrase = "bear",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("bear", "bared"),
                    explanation = "\"Bare\" means uncovered or stripped clean; \"bear\" means to carry or refers to the animal."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Why must restoration teams monitor sea urchin populations around newly planted kelp?",
                options = listOf(
                    "Sea urchins compete with crabs for concrete seawall space",
                    "Unchecked urchins can eat and strip a new kelp reef within weeks",
                    "Urchin shells block sunlight from reaching biodegradable twine"
                ),
                correctIndex = 1
            )
        ),

        // 5 — BUSINESS
        PuzzleDefinition(
            id = "biz-001",
            number = 5,
            playDate = "2026-12-20",
            headline = "Independent Bookstores Report Record Holiday Sales Driven by Local Events",
            category = NewsCategory.BUSINESS,
            sourceName = "AP News",
            sourceUrl = "https://apnews.com/business",
            cleanSummary = "Independent bookshops across the United States posted their strongest fourth-quarter revenue in more than a decade, according to a national booksellers' trade survey. Owners credit curated staff recommendations, evening author talks, and neighborhood book clubs for drawing younger shoppers away from purely algorithmic online storefronts. While rising commercial rents and shipping fees continue to squeeze profit margins, stores that expanded into stationery, board games, and espresso counters saw steadier weekday foot traffic. Industry analysts point out that readers are willing to pay full cover price when a shop feels like a community hub. Several publishers have responded by dedicating exclusive signed editions specifically to brick-and-mortar retailers.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "booksellers'",
                    corruptedPhrase = "bookseller's",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("bookseller's", "booksellers"),
                    explanation = "A national trade survey represents multiple booksellers, so the plural possessive \"booksellers'\" is required."
                ),
                ErrorSpec(
                    originalPhrase = "recommendations",
                    corruptedPhrase = "recomendations",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("recomendations", "reccommendations"),
                    explanation = "\"Recommendations\" has one \"c\" and a double \"m\" (re- + commend)."
                ),
                ErrorSpec(
                    originalPhrase = "continue",
                    corruptedPhrase = "continues",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("continues", "continuing"),
                    explanation = "The compound subject \"rising commercial rents and shipping fees\" is plural and takes \"continue.\""
                ),
                ErrorSpec(
                    originalPhrase = "saw",
                    corruptedPhrase = "seen",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("seen", "seeing"),
                    explanation = "Simple past tense requires \"saw\"; \"seen\" needs a helping verb such as \"have\" or \"had.\""
                ),
                ErrorSpec(
                    originalPhrase = "specifically",
                    corruptedPhrase = "specificaly",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("specificaly", "speciffically"),
                    explanation = "Adverbs formed from adjectives ending in \"-ic\" add \"-ally\" (\"specifically\")."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "What helped many independent bookstores boost weekday foot traffic despite higher rents?",
                options = listOf(
                    "Discounting hardcovers below online warehouse prices",
                    "Adding stationery, board games, and espresso counters",
                    "Replacing author events with automated checkout kiosks"
                ),
                correctIndex = 1
            )
        ),

        // 6 — HEALTH
        PuzzleDefinition(
            id = "hlth-001",
            number = 6,
            playDate = "2026-12-19",
            headline = "Short Brisk Walks After Meals Sharply Reduce Blood Sugar Spikes, Study Finds",
            category = NewsCategory.HEALTH,
            sourceName = "NPR Health",
            sourceUrl = "https://www.npr.org/sections/health/",
            cleanSummary = "A clinical trial published this week suggests that walking briskly for just twelve minutes after dinner lowers post-meal glucose spikes more effectively than a single longer workout in the morning. Researchers tracked two hundred adults wearing continuous glucose monitors across six weeks of varied activity schedules. When participants strolled soon after eating, active leg muscles absorbed circulating sugar directly from the bloodstream, easing demand on the pancreas. Lead investigators emphasized that the habit requires no specialized equipment and fits easily into busy workdays. Clinicians caution that brief walks complement rather than replace prescribed diabetes therapies, yet they view the routine as an accessible first step for preventive care.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "lowers",
                    corruptedPhrase = "lower",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("lower", "lowered"),
                    explanation = "The singular gerund subject \"walking briskly\" takes the singular verb \"lowers.\""
                ),
                ErrorSpec(
                    originalPhrase = "effectively",
                    corruptedPhrase = "affectively",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("affectively", "efectively"),
                    explanation = "\"Effectively\" means producing a strong result; \"affectively\" relates to emotions or moods."
                ),
                ErrorSpec(
                    originalPhrase = "eating,",
                    corruptedPhrase = "eating;",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("eating;", "eating:"),
                    explanation = "A comma—not a semicolon—separates an introductory dependent clause from the main clause."
                ),
                ErrorSpec(
                    originalPhrase = "complement",
                    corruptedPhrase = "compliment",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("compliment", "compliant"),
                    explanation = "\"Complement\" means to enhance or go well with something; \"compliment\" means to praise."
                ),
                ErrorSpec(
                    originalPhrase = "accessible",
                    corruptedPhrase = "accessable",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("accessable", "acessible"),
                    explanation = "\"Accessible\" ends in \"-ible\" rather than \"-able.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Why did a short post-dinner walk outperform a longer morning workout for evening glucose control?",
                options = listOf(
                    "Active leg muscles immediately absorbed circulating sugar after the meal",
                    "Evening air temperatures slow digestion inside the stomach",
                    "Continuous glucose monitors read higher values in the morning"
                ),
                correctIndex = 0
            )
        ),

        // 7 — CULTURE
        PuzzleDefinition(
            id = "cult-001",
            number = 7,
            playDate = "2026-12-18",
            headline = "Public Libraries Launch Lending Collections of Vintage Synthesizers and Tools",
            category = NewsCategory.CULTURE,
            sourceName = "The Guardian",
            sourceUrl = "https://www.theguardian.com/culture",
            cleanSummary = "Dozens of municipal library systems across North America are expanding their catalogs far beyond books by lending musical instruments, thermal cameras, and sewing machines. Patrons with a standard library card can borrow a compact analog synthesizer or an infrared leak detector for two weeks free of charge. Librarians report that the new \"library of things\" shelves attract residents who had not visited a branch in years. Funding for the collections often comes from neighborhood foundations and tool-maker donations rather than tax hikes. Although staff members spend extra time inspecting returned gear for missing cables, directors insist the program's broader mission—democratizing creative and practical skills—makes every repair worthwhile.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "their",
                    corruptedPhrase = "there",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("there", "they're"),
                    explanation = "\"Their\" is the possessive pronoun referring to the municipal library systems."
                ),
                ErrorSpec(
                    originalPhrase = "borrow",
                    corruptedPhrase = "lend",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("lend", "loan"),
                    explanation = "Patrons \"borrow\" items from a library, whereas the library \"lends\" items to patrons."
                ),
                ErrorSpec(
                    originalPhrase = "comes",
                    corruptedPhrase = "come",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("come", "coming"),
                    explanation = "The singular uncountable subject \"Funding\" takes the singular verb \"comes.\""
                ),
                ErrorSpec(
                    originalPhrase = "program's",
                    corruptedPhrase = "programs",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("programs", "programs'"),
                    explanation = "An apostrophe is required to form the singular possessive \"program's broader mission.\""
                ),
                ErrorSpec(
                    originalPhrase = "worthwhile",
                    corruptedPhrase = "worthwile",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("worthwile", "worthwhyle"),
                    explanation = "\"Worthwhile\" combines \"worth\" and \"while,\" keeping the \"h\" after \"w.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How are many public libraries funding their new instrument and tool lending shelves?",
                options = listOf(
                    "Through neighborhood foundation grants and manufacturer donations",
                    "By charging weekly rental fees on specialized hardware",
                    "By phasing out printed fiction collections across main branches"
                ),
                correctIndex = 0
            )
        ),

        // 8 — SCIENCE
        PuzzleDefinition(
            id = "sci-002",
            number = 8,
            playDate = "2026-12-17",
            headline = "Astronomers Spot Ancient Star Cluster Formed Shortly After the Big Bang",
            category = NewsCategory.SCIENCE,
            sourceName = "Nature News",
            sourceUrl = "https://www.nature.com/news",
            cleanSummary = "Using infrared instruments aboard the James Webb Space Telescope, astronomers have identified a tightly packed cluster of stars born less than five hundred million years after the Big Bang. Gravitational lensing from a massive foreground galaxy magnified the faint light, allowing researchers to resolve individual stellar nurseries across billions of light-years. Spectral measurements indicate that these early stars contain almost none of the heavy elements forged by later supernovae. Astrophysicists say the discovery challenges assumptions about how quickly the infant universe assembled structured galaxies. Follow-up observations scheduled for April should clarify whether the cluster eventually merged into a larger spiral system or drifted into intergalactic space.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "have identified",
                    corruptedPhrase = "has identified",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("has identified", "identifying"),
                    explanation = "The plural subject \"astronomers\" requires the plural verb \"have identified.\""
                ),
                ErrorSpec(
                    originalPhrase = "light,",
                    corruptedPhrase = "light;",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("light;", "light:"),
                    explanation = "Use a comma before a participial phrase (\"allowing researchers...\"), not a semicolon."
                ),
                ErrorSpec(
                    originalPhrase = "contain",
                    corruptedPhrase = "contains",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("contains", "contained"),
                    explanation = "The plural subject \"early stars\" pairs with the plural verb \"contain.\""
                ),
                ErrorSpec(
                    originalPhrase = "assumptions",
                    corruptedPhrase = "asumptions",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("asumptions", "assummptions"),
                    explanation = "\"Assumptions\" is spelled with a double \"s\" (from \"assume\")."
                ),
                ErrorSpec(
                    originalPhrase = "whether",
                    corruptedPhrase = "weather",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("weather", "wether"),
                    explanation = "\"Whether\" introduces an uncertain alternative; \"weather\" describes climate conditions."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "What allowed the telescope to resolve such faint, distant stars in this ancient cluster?",
                options = listOf(
                    "Gravitational lensing from a massive foreground galaxy magnified the light",
                    "A passing comet reflected infrared light toward Earth",
                    "Astronomers combined radio dishes on the far side of the Moon"
                ),
                correctIndex = 0
            )
        ),

        // 9 — TECH
        PuzzleDefinition(
            id = "tech-002",
            number = 9,
            playDate = "2026-12-16",
            headline = "Subsea Cable Operators Deploy Fiber Sensors to Warn of Coastal Earthquakes",
            category = NewsCategory.TECH,
            sourceName = "Wired",
            sourceUrl = "https://www.wired.com/",
            cleanSummary = "Telecommunications companies and seismologists are turning existing transoceanic fiber-optic cables into real-time earthquake monitors without laying new hardware on the seafloor. By analyzing tiny distortions in light pulses traveling through spare fiber strands, engineers can detect underwater tremors seconds before seismic waves reach populated coastlines. Recent pilots off Japan and Chile demonstrated that the method picks up both fault slips and passing ocean storms with remarkable accuracy. Because maintaining dedicated deep-sea seismometers costs millions each year, repurposing commercial cables offers a practical way to close dangerous blind spots. Regulators are now drafting shared data rules so emergency agencies receive alerts automatically without exposing private network traffic.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "laying",
                    corruptedPhrase = "lying",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("lying", "lain"),
                    explanation = "\"Laying\" takes a direct object (\"laying hardware\"), whereas \"lying\" means reclining or resting."
                ),
                ErrorSpec(
                    originalPhrase = "through",
                    corruptedPhrase = "threw",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("threw", "thorough"),
                    explanation = "\"Through\" is the preposition meaning passing within; \"threw\" is the past tense of \"throw.\""
                ),
                ErrorSpec(
                    originalPhrase = "costs",
                    corruptedPhrase = "cost",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("cost", "costing"),
                    explanation = "The singular gerund phrase \"maintaining dedicated deep-sea seismometers\" takes the singular verb \"costs.\""
                ),
                ErrorSpec(
                    originalPhrase = "year,",
                    corruptedPhrase = "year;",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("year;", "year:"),
                    explanation = "A comma separates the introductory \"Because...\" subordinate clause from the main clause."
                ),
                ErrorSpec(
                    originalPhrase = "receive",
                    corruptedPhrase = "recieve",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("recieve", "receve"),
                    explanation = "Follow the classic rule \"i before e, except after c\" for \"receive.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How do existing undersea fiber cables detect earthquakes?",
                options = listOf(
                    "By measuring tiny distortions in light pulses traveling through spare strands",
                    "By listening to acoustic microphones welded onto repeaters",
                    "By tracking drops in electrical voltage during coastal blackouts"
                ),
                correctIndex = 0
            )
        ),

        // 10 — WORLD
        PuzzleDefinition(
            id = "world-002",
            number = 10,
            playDate = "2026-12-15",
            headline = "Mediterranean Cities Adopt Shaded Corridors to Keep Summer Streets Passable",
            category = NewsCategory.WORLD,
            sourceName = "Reuters",
            sourceUrl = "https://www.reuters.com/world/",
            cleanSummary = "From Seville to Athens, municipal planners are reshaping historic plazas with woven shade sails, reflective limestone paving, and drought-tolerant mulberry trees to combat extreme summer heat. Thermal cameras mounted along renovated pedestrian lanes recorded afternoon surface temperatures up to twelve degrees cooler than on unshaded asphalt blocks nearby. City councils also reopened dozens of stone drinking fountains that had sat dry for decades, giving outdoor workers and elderly residents reliable access to cold water. Urban architects argue that passive cooling strategies work best when paired with stricter building insulation standards. Rather than relying solely on energy-hungry air conditioning, southern Europe's mayors hope street-level design will preserve vibrant outdoor life.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "planners",
                    corruptedPhrase = "planers",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("planers", "plannars"),
                    explanation = "\"Planners\" doubles the \"n\" from \"plan\"; \"planers\" are woodworking tools."
                ),
                ErrorSpec(
                    originalPhrase = "cooler than",
                    corruptedPhrase = "cooler then",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("cooler then", "cooler as"),
                    explanation = "Comparisons like \"cooler than\" require \"than,\" not the time adverb \"then.\""
                ),
                ErrorSpec(
                    originalPhrase = "councils",
                    corruptedPhrase = "counsels",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("counsels", "councels"),
                    explanation = "\"Councils\" are governing assemblies, while \"counsels\" refers to legal advisers or advice."
                ),
                ErrorSpec(
                    originalPhrase = "work",
                    corruptedPhrase = "works",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("works", "worked"),
                    explanation = "The plural subject \"passive cooling strategies\" requires the plural verb \"work.\""
                ),
                ErrorSpec(
                    originalPhrase = "Europe's",
                    corruptedPhrase = "Europes",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("Europes", "Europes'"),
                    explanation = "The singular possessive \"Europe's mayors\" needs an apostrophe before the \"s.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "By how much did shaded pedestrian lanes reduce afternoon surface temperatures compared with unshaded asphalt?",
                options = listOf(
                    "Up to twelve degrees cooler",
                    "About two degrees cooler",
                    "Only during overnight hours after sunset"
                ),
                correctIndex = 0
            )
        ),

        // 11 — CLIMATE
        PuzzleDefinition(
            id = "clim-002",
            number = 11,
            playDate = "2026-12-14",
            headline = "Thermal Sand Batteries Store Surplus Wind Power for Finnish District Heating",
            category = NewsCategory.CLIMATE,
            sourceName = "BBC Future",
            sourceUrl = "https://www.bbc.com/future",
            cleanSummary = "A small town in western Finland has switched on a towering steel silo filled with crushed soapstone and local sand to store surplus wind electricity as heat. Whenever windy nights push wholesale power prices near zero, resistive heaters warm the insulated sand to more than five hundred degrees Celsius. Weeks later, the stored warmth is piped through heat exchangers into the town's district heating network, warming homes, schools, and the municipal swimming pool. Energy engineers note that thermal batteries cannot directly power smartphones, yet they solve a crucial seasonal bottleneck at a fraction of lithium-ion costs. Several Nordic utilities now plan to build similar silos beside retired coal plants.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "has switched",
                    corruptedPhrase = "have switched",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("have switched", "switching"),
                    explanation = "The singular subject \"A small town\" takes the singular verb phrase \"has switched.\""
                ),
                ErrorSpec(
                    originalPhrase = "wholesale",
                    corruptedPhrase = "holesale",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("holesale", "wholesail"),
                    explanation = "\"Wholesale\" refers to bulk trade pricing, combining \"whole\" and \"sale.\""
                ),
                ErrorSpec(
                    originalPhrase = "town's",
                    corruptedPhrase = "towns'",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("towns'", "towns"),
                    explanation = "This refers to a single Finnish town, so the singular possessive \"town's\" is correct."
                ),
                ErrorSpec(
                    originalPhrase = "crucial",
                    corruptedPhrase = "crutial",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("crutial", "crucal"),
                    explanation = "\"Crucial\" is spelled with \"-cial,\" not \"-tial.\""
                ),
                ErrorSpec(
                    originalPhrase = "beside",
                    corruptedPhrase = "besides",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("besides", "besided"),
                    explanation = "\"Beside\" means next to; \"besides\" means in addition to or apart from."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "When does the Finnish sand silo charge itself with heat?",
                options = listOf(
                    "On windy nights when surplus electricity pushes wholesale prices near zero",
                    "During midday solar peaks in late July",
                    "Only when the municipal swimming pool closes for maintenance"
                ),
                correctIndex = 0
            )
        ),

        // 12 — BUSINESS
        PuzzleDefinition(
            id = "biz-002",
            number = 12,
            playDate = "2026-12-13",
            headline = "Cargo Shippers Test Rigid Wind Sails to Cut Transpacific Fuel Consumption",
            category = NewsCategory.BUSINESS,
            sourceName = "Financial Times",
            sourceUrl = "https://www.ft.com/",
            cleanSummary = "Major maritime carriers are retrofitting bulk freighters with towering fiberglass wing sails that fold flat when vessels pass beneath harbor bridges. Controlled by weather-routing software, the automated wings angle into crosswinds to reduce main engine thrust across open-ocean voyages. Data from a six-month grain route between Vancouver and Yokohama showed fuel savings averaging nine percent per crossing, trimming both carbon levies and bunker bills. Shipping executives caution that retrofits make the most financial sense on windy high-latitude corridors rather than calm equatorial lanes. Even with steep upfront installation prices, charterers expect stricter international emissions rules to make wind-assisted propulsion a principal feature of next-generation cargo ships.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "pass",
                    corruptedPhrase = "past",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("past", "passed"),
                    explanation = "\"Pass\" is the present-tense verb meaning to move beneath; \"past\" is a noun, adjective, or preposition."
                ),
                ErrorSpec(
                    originalPhrase = "software,",
                    corruptedPhrase = "software;",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("software;", "software:"),
                    explanation = "A comma separates an introductory participial modifier from the subject it describes."
                ),
                ErrorSpec(
                    originalPhrase = "retrofits make",
                    corruptedPhrase = "retrofits makes",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("retrofits makes", "retrofits making"),
                    explanation = "The plural subject \"retrofits\" requires the plural verb \"make.\""
                ),
                ErrorSpec(
                    originalPhrase = "principal",
                    corruptedPhrase = "principle",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("principle", "principals"),
                    explanation = "\"Principal\" as an adjective means main or primary; \"principle\" is a noun meaning a rule or belief."
                ),
                ErrorSpec(
                    originalPhrase = "emissions",
                    corruptedPhrase = "emmisions",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("emmisions", "emisions"),
                    explanation = "\"Emissions\" has one \"m\" and a double \"s.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How do the towering wing sails clear low harbor bridges?",
                options = listOf(
                    "They fold flat against the deck when approaching bridges",
                    "Tugboats detach the sails outside the harbor mouth",
                    "Ballast tanks sink the hull ten meters deeper in port"
                ),
                correctIndex = 0
            )
        ),

        // 13 — HEALTH
        PuzzleDefinition(
            id = "hlth-002",
            number = 13,
            playDate = "2026-12-12",
            headline = "Rural Clinics Use Smartphone Otoscopes to Speed Up Pediatric Ear Care",
            category = NewsCategory.HEALTH,
            sourceName = "AP Health",
            sourceUrl = "https://apnews.com/health",
            cleanSummary = "Community health centers in rural Montana and Vermont have begun equipping nurse practitioners with clip-on smartphone otoscopes that capture high-definition video of a child's eardrum. Whenever an infection looks ambiguous, clinicians transmit the encrypted clip to a regional pediatric specialist who reviews the case within an hour. Previously, worried parents often drove ninety minutes each way to an urgent-care hospital only to learn their child needed simple monitoring rather than antibiotics. Early audit figures indicate that remote triage cut unnecessary antibiotic prescriptions by nearly a third while improving follow-up compliance. Program coordinators say reliable broadband remains the biggest hurdle in mountainous counties where cellular coverage drops unexpectedly.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "have begun",
                    corruptedPhrase = "have began",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("have began", "has begun"),
                    explanation = "With the helping verb \"have,\" use the past participle \"begun\" rather than the simple past \"began.\""
                ),
                ErrorSpec(
                    originalPhrase = "child's",
                    corruptedPhrase = "childs'",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("childs'", "childs"),
                    explanation = "\"A child's eardrum\" is singular possessive, so the apostrophe goes before the \"s.\""
                ),
                ErrorSpec(
                    originalPhrase = "their",
                    corruptedPhrase = "there",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("there", "they're"),
                    explanation = "\"Their\" shows possession referring to the parents' child."
                ),
                ErrorSpec(
                    originalPhrase = "unnecessary",
                    corruptedPhrase = "unecessary",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("unecessary", "unneccessary"),
                    explanation = "\"Unnecessary\" keeps the prefix \"un-\" plus \"necessary\" (double \"n,\" one \"c,\" double \"s\")."
                ),
                ErrorSpec(
                    originalPhrase = "remains",
                    corruptedPhrase = "remain",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("remain", "remaining"),
                    explanation = "The singular subject \"reliable broadband\" requires the singular verb \"remains.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Besides saving parents long drives, what clinical benefit did remote otoscope triage show?",
                options = listOf(
                    "It reduced unnecessary antibiotic prescriptions by nearly a third",
                    "It replaced routine childhood hearing screenings in schools",
                    "It eliminated the need for nurse practitioners in rural clinics"
                ),
                correctIndex = 0
            )
        ),

        // 14 — CULTURE
        PuzzleDefinition(
            id = "cult-002",
            number = 14,
            playDate = "2026-12-11",
            headline = "Museum Conservators Uncover Hidden Portrait Beneath 17th-Century Seascape",
            category = NewsCategory.CULTURE,
            sourceName = "NPR Arts",
            sourceUrl = "https://www.npr.org/sections/arts/",
            cleanSummary = "Art conservators in Amsterdam announced Thursday that routine X-ray fluorescence scans of a stormy Dutch seascape revealed an unfinished portrait hidden underneath the waves. By mapping traces of lead white and vermilion pigment, specialists reconstructed the outline of a young woman wearing a pleated lace collar popular in the 1640s. Curators believe the painter reused an expensive linen canvas after a commissioned portrait fell through, a frugal practice common among workshop artists. Visitors will not lose access to the gallery's centerpiece during research, because high-resolution spectral projections now hang beside the original frame. Historians hope archival guild ledgers will eventually identify both the forgotten sitter and the apprentice who painted over her.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "canvas",
                    corruptedPhrase = "canvass",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("canvass", "canvis"),
                    explanation = "\"Canvas\" (one \"s\") is heavy woven cloth used for painting; \"canvass\" (two \"s\"s) means to solicit votes or opinions."
                ),
                ErrorSpec(
                    originalPhrase = "lose",
                    corruptedPhrase = "loose",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("loose", "lost"),
                    explanation = "\"Lose\" is a verb meaning to be deprived of; \"loose\" is an adjective meaning not tight."
                ),
                ErrorSpec(
                    originalPhrase = "gallery's",
                    corruptedPhrase = "galleries",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("galleries", "galleries'"),
                    explanation = "\"The gallery's centerpiece\" requires the singular possessive apostrophe before \"s.\""
                ),
                ErrorSpec(
                    originalPhrase = "hang",
                    corruptedPhrase = "hangs",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("hangs", "hung"),
                    explanation = "The plural subject \"high-resolution spectral projections\" takes the plural verb \"hang.\""
                ),
                ErrorSpec(
                    originalPhrase = "eventually",
                    corruptedPhrase = "eventualy",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("eventualy", "eventuallly"),
                    explanation = "Adding \"-ly\" to \"eventual\" produces a double \"l\": \"eventually.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Why do curators think the 17th-century painter covered up the portrait with a seascape?",
                options = listOf(
                    "To reuse an expensive linen canvas after a commission fell through",
                    "To smuggle a banned political painting past port inspectors",
                    "Because storm waves sold faster at winter guild auctions"
                ),
                correctIndex = 0
            )
        ),

        // 15 — SCIENCE
        PuzzleDefinition(
            id = "sci-003",
            number = 15,
            playDate = "2026-12-10",
            headline = "Migrating Songbirds Adjust Flight Altitudes to Ride High-Speed Tailwinds",
            category = NewsCategory.SCIENCE,
            sourceName = "Science News",
            sourceUrl = "https://www.sciencenews.org/",
            cleanSummary = "Miniature barometric loggers strapped to migrating warblers have revealed that tiny songbirds routinely climb above three thousand meters during autumn flights over the Gulf of Mexico. Ornithologists previously assumed the birds stayed near sea level to conserve oxygen, yet pressure readings showed them ascending sharply whenever upper-air winds blew south. Riding a favorable tailwind cuts flight duration by hours and lowers the risk of exhaustion before reaching coastal forests. Researchers also noticed that flocks descend quickly at dawn to avoid daytime hawks patrolling open shorelines. Understanding these shifting flight corridors helps wind-farm operators pause turbines on peak migration nights, protecting millions of travelers without disrupting daytime electricity generation.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "have revealed",
                    corruptedPhrase = "has revealed",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("has revealed", "revealing"),
                    explanation = "The plural subject \"Miniature barometric loggers\" requires the plural verb \"have revealed.\""
                ),
                ErrorSpec(
                    originalPhrase = "oxygen, yet",
                    corruptedPhrase = "oxygen yet",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("oxygen yet", "oxygen; yet"),
                    explanation = "Use a comma before the coordinating conjunction \"yet\" joining two independent clauses."
                ),
                ErrorSpec(
                    originalPhrase = "blew",
                    corruptedPhrase = "blue",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("blue", "blown"),
                    explanation = "\"Blew\" is the past tense of \"blow\"; \"blue\" is the color."
                ),
                ErrorSpec(
                    originalPhrase = "exhaustion",
                    corruptedPhrase = "exaustion",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("exaustion", "exhaussion"),
                    explanation = "\"Exhaustion\" keeps the silent \"h\" after \"ex-\" (from \"exhaust\")."
                ),
                ErrorSpec(
                    originalPhrase = "helps",
                    corruptedPhrase = "help",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("help", "helping"),
                    explanation = "The singular gerund subject \"Understanding these shifting flight corridors\" takes the singular verb \"helps.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Why do the migrating warblers climb above three thousand meters at night?",
                options = listOf(
                    "To ride favorable high-altitude tailwinds that shorten their flight",
                    "To hunt nocturnal insects carried upward by warm currents",
                    "To stay above coastal fog that obscures star navigation"
                ),
                correctIndex = 0
            )
        ),

        // 16 — TECH
        PuzzleDefinition(
            id = "tech-003",
            number = 16,
            playDate = "2026-12-09",
            headline = "Regional Transit Agencies Shift to Tap-to-Pay Fare Capping on Buses and Rail",
            category = NewsCategory.TECH,
            sourceName = "The Verge",
            sourceUrl = "https://www.theverge.com/",
            cleanSummary = "Mid-sized transit agencies across the Midwest are phasing out paper transfers in favor of contactless fare capping on buses and light rail. Riders simply tap a debit card or smartphone each time they board, and the back-office ledger automatically stops charging once daily or weekly limits are reached. Advocacy groups praised the policy because low-income commuters no longer have to pay upfront for monthly passes to earn bulk discounts. Systems engineers spent months testing offline validation rules so buses keep boarding smoothly even inside underground tunnels where cellular signals fade. Early ridership reports show shorter dwell times at busy stops, though agencies still maintain cash fareboxes for riders who prefer paying without bank cards.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "board,",
                    corruptedPhrase = "board;",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("board;", "board:"),
                    explanation = "Use a comma—not a semicolon—before the coordinating conjunction \"and\" linking two independent clauses."
                ),
                ErrorSpec(
                    originalPhrase = "are reached",
                    corruptedPhrase = "is reached",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("is reached", "was reached"),
                    explanation = "The plural subject \"daily or weekly limits\" requires the plural verb \"are reached.\""
                ),
                ErrorSpec(
                    originalPhrase = "longer",
                    corruptedPhrase = "longger",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("longger", "lonnger"),
                    explanation = "\"Longer\" is formed directly from \"long\" + \"-er\" without doubling the \"g.\""
                ),
                ErrorSpec(
                    originalPhrase = "where",
                    corruptedPhrase = "wear",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("wear", "were"),
                    explanation = "\"Where\" refers to a location (inside tunnels); \"wear\" means to have on clothing or erode."
                ),
                ErrorSpec(
                    originalPhrase = "prefer",
                    corruptedPhrase = "prefers",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("prefers", "preferred"),
                    explanation = "The plural antecedent \"riders\" takes the plural verb \"prefer.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "Why do transit advocacy groups especially support contactless fare capping?",
                options = listOf(
                    "Low-income riders get bulk-pass discounts without paying upfront for a monthly pass",
                    "It eliminates all fares on weekend light-rail routes",
                    "It replaces bus drivers with automated turnstiles at street stops"
                ),
                correctIndex = 0
            )
        ),

        // 17 — WORLD
        PuzzleDefinition(
            id = "world-003",
            number = 17,
            playDate = "2026-12-08",
            headline = "Iceland's Geothermal Greenhouses Expand Winter Harvest of Local Produce",
            category = NewsCategory.WORLD,
            sourceName = "BBC News",
            sourceUrl = "https://www.bbc.com/news/world/europe",
            cleanSummary = "Powered by abundant volcanic steam and hydroelectric lighting, Iceland's greenhouse growers now supply more than half of the island's fresh tomatoes and cucumbers even during dark December weeks. Glass domes clustered in southern river valleys circulate naturally heated groundwater through floor pipes, maintaining steady springlike warmth when blizzard winds howl outside. Farmers say expanding domestic production shields grocery shoppers from volatile shipping freight costs and winter port delays. Agronomists have also begun testing dwarf berry bushes and culinary herbs under adjustable LED arrays to diversify local diets. Although electricity tariffs for commercial growers remain a lively debate in parliament, supermarket chains report strong customer loyalty for island-grown produce.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "island's",
                    corruptedPhrase = "islands'",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("islands'", "islands"),
                    explanation = "Iceland is a single island, so the singular possessive \"island's\" is correct."
                ),
                ErrorSpec(
                    originalPhrase = "through",
                    corruptedPhrase = "thorough",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("thorough", "threw"),
                    explanation = "\"Through\" indicates movement inside pipes; \"thorough\" is an adjective meaning complete or careful."
                ),
                ErrorSpec(
                    originalPhrase = "shields",
                    corruptedPhrase = "shield",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("shield", "shielding"),
                    explanation = "The singular gerund subject \"expanding domestic production\" takes the singular verb \"shields.\""
                ),
                ErrorSpec(
                    originalPhrase = "remain",
                    corruptedPhrase = "remains",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("remains", "remained"),
                    explanation = "The plural subject \"electricity tariffs\" takes the plural verb \"remain.\""
                ),
                ErrorSpec(
                    originalPhrase = "parliament",
                    corruptedPhrase = "parliment",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("parliment", "parlament"),
                    explanation = "\"Parliament\" includes the silent \"a\" after \"i\" (par-lia-ment)."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "What economic advantage do Icelandic greenhouse growers offer local grocery shoppers in winter?",
                options = listOf(
                    "Protection from volatile freight shipping costs and winter port delays",
                    "Elimination of all electricity tariffs for rural towns",
                    "Year-round export surpluses of tropical citrus fruits"
                ),
                correctIndex = 0
            )
        ),

        // 18 — CLIMATE
        PuzzleDefinition(
            id = "clim-003",
            number = 18,
            playDate = "2026-12-07",
            headline = "Beavers Reintroduced to Scottish Watersheds Cut Downstream Flood Peaks",
            category = NewsCategory.CLIMATE,
            sourceName = "The Guardian",
            sourceUrl = "https://www.theguardian.com/environment",
            cleanSummary = "Hydrologists monitoring river basins in Scotland report that wetlands engineered by reintroduced beavers reduced peak downstream flood surges by up to thirty percent during autumn downpours. Rather than rushing straight into valley towns, stormwater pools behind leaky timber dams and seeps gradually into surrounding soil. Satellite imagery also shows the slow-moving ponds trapping agricultural silt before it reaches salmon spawning beds downstream. Farmers once worried that burrowing animals would flood low-lying pastures, yet wildlife trusts now pay for flow-control pipes and relocate problem lodges quickly. Conservationists view the partnerships as proof that natural watershed restoration can work alongside working farmland when landowners receive timely support.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "pools",
                    corruptedPhrase = "pool",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("pool", "pooling"),
                    explanation = "The singular uncountable subject \"stormwater\" takes the singular verb \"pools.\""
                ),
                ErrorSpec(
                    originalPhrase = "Satellite",
                    corruptedPhrase = "Sattelite",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("Sattelite", "Satelite"),
                    explanation = "\"Satellite\" has one \"t\" and a double \"l.\""
                ),
                ErrorSpec(
                    originalPhrase = "it reaches",
                    corruptedPhrase = "they reach",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("they reach", "it reach"),
                    explanation = "The pronoun refers to the singular uncountable noun \"agricultural silt,\" so \"it reaches\" is required."
                ),
                ErrorSpec(
                    originalPhrase = "pastures, yet",
                    corruptedPhrase = "pastures yet",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("pastures yet", "pastures; yet"),
                    explanation = "A comma precedes \"yet\" when joining two independent clauses."
                ),
                ErrorSpec(
                    originalPhrase = "receive",
                    corruptedPhrase = "recieve",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("recieve", "receeve"),
                    explanation = "\"Receive\" follows the \"i before e, except after c\" spelling pattern."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How did wildlife trusts address Scottish farmers' concerns about flooded pastures?",
                options = listOf(
                    "By funding flow-control pipes and relocating problem lodges",
                    "By replacing timber dams with concrete retaining walls",
                    "By restricting beavers strictly to fenced national parks"
                ),
                correctIndex = 0
            )
        ),

        // 19 — BUSINESS
        PuzzleDefinition(
            id = "biz-003",
            number = 19,
            playDate = "2026-12-06",
            headline = "Modular Timber Offices Gain Ground as Builders Cut Construction Emissions",
            category = NewsCategory.BUSINESS,
            sourceName = "Reuters Business",
            sourceUrl = "https://www.reuters.com/business/",
            cleanSummary = "Commercial developers in Toronto and Portland are increasingly erecting mid-rise offices from cross-laminated timber beams fabricated off-site to millimeter precision. Because wooden panels arrive pre-cut with window openings and utility channels already milled, small assembly crews can frame an entire floor in four days with far quieter job sites. Structural engineers note that thick engineered timber chars slowly in fire tests, meeting stringent urban building codes without steel skeletons. Although raw lumber prices fluctuate more sharply than concrete, faster schedules trim financing interest and let tenants move in months earlier. Architecture firms expect mass timber's warm interior aesthetic to stay in demand as employers compete to draw staff back to offices.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "sites",
                    corruptedPhrase = "sights",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("sights", "cites"),
                    explanation = "\"Sites\" refers to physical locations (job sites); \"sights\" refers to views or vision."
                ),
                ErrorSpec(
                    originalPhrase = "chars",
                    corruptedPhrase = "char",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("char", "charring"),
                    explanation = "The singular uncountable subject \"thick engineered timber\" takes the singular verb \"chars.\""
                ),
                ErrorSpec(
                    originalPhrase = "than",
                    corruptedPhrase = "then",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("then", "that"),
                    explanation = "Use \"than\" for comparisons (\"more sharply than\"), not \"then.\""
                ),
                ErrorSpec(
                    originalPhrase = "millimeter",
                    corruptedPhrase = "milimeter",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("milimeter", "millimetter"),
                    explanation = "\"Millimeter\" uses the metric prefix \"milli-\" with a double \"l.\""
                ),
                ErrorSpec(
                    originalPhrase = "timber's",
                    corruptedPhrase = "timbers",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("timbers", "timbers'"),
                    explanation = "The possessive \"mass timber's warm interior aesthetic\" requires an apostrophe before \"s.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How can modular timber construction offset fluctuating raw lumber prices for developers?",
                options = listOf(
                    "Faster on-site assembly reduces financing interest and lets tenants move in earlier",
                    "Timber buildings do not require municipal fire inspections",
                    "Off-site mills eliminate the need for architectural plans"
                ),
                correctIndex = 0
            )
        ),

        // 20 — HEALTH
        PuzzleDefinition(
            id = "hlth-003",
            number = 20,
            playDate = "2026-12-05",
            headline = "Hospital Kitchens Partner With Regional Farms to Overhaul Patient Menus",
            category = NewsCategory.HEALTH,
            sourceName = "NPR Food & Health",
            sourceUrl = "https://www.npr.org/sections/health/",
            cleanSummary = "A growing network of teaching hospitals is replacing prepackaged cafeteria trays with freshly cooked meals sourced from regional vegetable farms and bakeries. Dietitians collaborated with restaurant chefs to redesign low-sodium broths, roasted grains, and herb-seasoned fish so recovering patients actually finish their plates. Pilot wards in Boston and Minneapolis saw plate waste drop by nearly forty percent while patients reported noticeably better energy during physical therapy. Hospital administrators initially worried that scratch cooking would overwhelm tight budgets, yet purchasing seasonal surplus produce directly from growers kept per-meal costs nearly flat. Nutrition researchers now plan a multi-year study measuring whether higher-quality hospital food shortens recovery stays and lowers readmission rates.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "is replacing",
                    corruptedPhrase = "are replacing",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("are replacing", "replacing"),
                    explanation = "The singular head noun \"network\" takes the singular verb \"is replacing.\""
                ),
                ErrorSpec(
                    originalPhrase = "their",
                    corruptedPhrase = "there",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("there", "they're"),
                    explanation = "\"Their\" is the possessive pronoun referring to the recovering patients."
                ),
                ErrorSpec(
                    originalPhrase = "noticeably",
                    corruptedPhrase = "noticably",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("noticably", "noticeabley"),
                    explanation = "\"Noticeably\" keeps the \"e\" after \"c\" so the \"c\" retains its soft \"s\" sound."
                ),
                ErrorSpec(
                    originalPhrase = "budgets, yet",
                    corruptedPhrase = "budgets yet",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("budgets yet", "budgets; yet"),
                    explanation = "Place a comma before \"yet\" when connecting two independent clauses."
                ),
                ErrorSpec(
                    originalPhrase = "whether",
                    corruptedPhrase = "weather",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("weather", "wether"),
                    explanation = "\"Whether\" introduces an indirect question being measured; \"weather\" refers to atmospheric conditions."
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How did hospitals keep scratch-cooked meal budgets from ballooning?",
                options = listOf(
                    "By buying seasonal surplus produce directly from regional growers",
                    "By shrinking portion sizes across outpatient cafeterias",
                    "By eliminating hot breakfast options on surgical wards"
                ),
                correctIndex = 0
            )
        ),

        // 21 — CULTURE
        PuzzleDefinition(
            id = "cult-003",
            number = 21,
            playDate = "2026-12-04",
            headline = "Community Darkrooms See Surge in Young Photographers Shooting Film",
            category = NewsCategory.CULTURE,
            sourceName = "AP Lifestyle",
            sourceUrl = "https://apnews.com/lifestyle",
            cleanSummary = "Across college towns and arts districts, cooperative photo darkrooms are expanding evening hours to keep up with young photographers eager to develop black-and-white film by hand. Members say stepping away from instant digital screens forces them to slow down, study natural light, and compose each frame with deliberate patience. Instructors who once feared silver-gelatin printing might vanish now lead packed weekend workshops on dodging, burning, and archival washing. Although film rolls and chemical baths cost noticeably more than zero-cost smartphone shots, shared memberships split equipment upkeep among dozens of hobbyists. Gallery owners add that tactile handmade prints draw strong interest from collectors seeking artwork with unmistakable physical craft.",
            errors = listOf(
                ErrorSpec(
                    originalPhrase = "patience",
                    corruptedPhrase = "patients",
                    errorType = ErrorType.HOMOPHONE,
                    distractors = listOf("patients", "patiance"),
                    explanation = "\"Patience\" means calm deliberation; \"patients\" are people receiving medical treatment."
                ),
                ErrorSpec(
                    originalPhrase = "lead",
                    corruptedPhrase = "led",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("led", "leads"),
                    explanation = "With \"now,\" present tense requires \"lead\" rather than past-tense \"led.\""
                ),
                ErrorSpec(
                    originalPhrase = "shots,",
                    corruptedPhrase = "shots;",
                    errorType = ErrorType.PUNCTUATION,
                    distractors = listOf("shots;", "shots:"),
                    explanation = "Use a comma—not a semicolon—after an introductory \"Although...\" subordinate clause."
                ),
                ErrorSpec(
                    originalPhrase = "split",
                    corruptedPhrase = "splits",
                    errorType = ErrorType.GRAMMAR,
                    distractors = listOf("splits", "splitting"),
                    explanation = "The plural subject \"shared memberships\" takes the plural verb \"split.\""
                ),
                ErrorSpec(
                    originalPhrase = "unmistakable",
                    corruptedPhrase = "unmistakeable",
                    errorType = ErrorType.SPELLING,
                    distractors = listOf("unmistakeable", "unmistakible"),
                    explanation = "Drop the silent \"e\" in \"mistake\" before adding \"-able\": \"unmistakable.\""
                )
            ),
            bonusQuestion = BonusQuestion(
                prompt = "How do cooperative darkrooms make analog film printing more affordable for young members?",
                options = listOf(
                    "Shared memberships split equipment upkeep costs among dozens of hobbyists",
                    "Local colleges donate expired cinema reels each semester",
                    "Digital scanners replace chemical baths during weekend classes"
                ),
                correctIndex = 0
            )
        )
    )

    val compiledPuzzles: List<CompiledPuzzle> by lazy {
        definitions.map { PuzzleEngine.compile(it) }
    }

    /**
     * Deterministically selects today's featured daily puzzle based on local calendar date,
     * rotating cleanly across the catalog so each day brings a fresh headline.
     */
    fun dailyPuzzleFor(date: LocalDate = LocalDate.now()): CompiledPuzzle {
        return dailyEditionFor(date, count = 7).first()
    }

    /**
     * Builds an offline daily bundle of [count] stories across diverse categories for [date].
     */
    fun dailyEditionFor(date: LocalDate = LocalDate.now(), count: Int = 7): List<CompiledPuzzle> {
        val anchor = LocalDate.of(2026, 12, 24)
        val daysBetween = ChronoUnit.DAYS.between(anchor, date)
        val size = compiledPuzzles.size
        val startIndex = (((daysBetween * count) % size) + size).toInt() % size
        return (0 until count.coerceAtMost(size)).map { offset ->
            compiledPuzzles[(startIndex + offset) % size]
        }
    }

    fun byId(id: String): CompiledPuzzle? = compiledPuzzles.firstOrNull { it.definition.id == id }
}
