package com.punctuatah.app.engine

import kotlin.math.abs
import kotlin.random.Random

data class RawNewsArticle(
    val id: String,
    val headline: String,
    val category: NewsCategory,
    val sourceName: String,
    val sourceUrl: String,
    val playDate: String,
    val cleanSummary: String,
    val takeawaySnippet: String
)

object DynamicPuzzleGenerator {

    private data class WordRule(
        val original: String,
        val corrupted: String,
        val distractor2: String,
        val errorType: ErrorType,
        val explanation: String
    )

    private data class BigramRule(
        val original: String,
        val corrupted: String,
        val distractor2: String,
        val errorType: ErrorType,
        val explanation: String
    )

    private data class Candidate(
        val tokenStart: Int,
        val tokenEnd: Int,
        val spec: ErrorSpec
    )

    private val LEADING_PUNCT = setOf('"', '“', '(', '[')
    private val TRAILING_PUNCT = setOf('.', ',', ';', ':', '!', '?', '"', '”', ')', ']')

    private val homophoneRules: Map<String, WordRule> = listOf(
        WordRule("their", "there", "they're", ErrorType.HOMOPHONE, "\"Their\" shows possession, whereas \"there\" refers to a place."),
        WordRule("there", "their", "they're", ErrorType.HOMOPHONE, "\"There\" refers to a place or existence; \"their\" is possessive."),
        WordRule("than", "then", "that", ErrorType.HOMOPHONE, "\"Than\" is used for comparisons, whereas \"then\" relates to time or sequence."),
        WordRule("then", "than", "when", ErrorType.HOMOPHONE, "\"Then\" indicates time or sequence; \"than\" is used in comparisons."),
        WordRule("whether", "weather", "wether", ErrorType.HOMOPHONE, "\"Whether\" introduces alternatives or an indirect question; \"weather\" refers to climate."),
        WordRule("weather", "whether", "wether", ErrorType.HOMOPHONE, "\"Weather\" describes atmospheric conditions; \"whether\" introduces choices."),
        WordRule("affect", "effect", "infect", ErrorType.HOMOPHONE, "\"Affect\" is the verb meaning to influence; \"effect\" is usually a noun meaning a result."),
        WordRule("effect", "affect", "defect", ErrorType.HOMOPHONE, "\"Effect\" means a result or outcome; \"affect\" is typically a verb meaning to influence."),
        WordRule("past", "passed", "pass", ErrorType.HOMOPHONE, "\"Past\" describes time gone by or movement beyond; \"passed\" is the past tense of \"pass.\""),
        WordRule("passed", "past", "pass", ErrorType.HOMOPHONE, "\"Passed\" is the past-tense verb of \"pass,\" not the preposition or adjective \"past.\""),
        WordRule("through", "threw", "thorough", ErrorType.HOMOPHONE, "\"Through\" indicates movement or passage; \"threw\" is the past tense of \"throw.\""),
        WordRule("lose", "loose", "lost", ErrorType.HOMOPHONE, "\"Lose\" is a verb meaning to misplace or fail; \"loose\" is an adjective meaning not tight."),
        WordRule("loose", "lose", "loosen", ErrorType.HOMOPHONE, "\"Loose\" means unfastened or slack; \"lose\" is the verb meaning to misplace."),
        WordRule("whose", "who's", "whos", ErrorType.PUNCTUATION, "\"Whose\" is the possessive form; \"who's\" is a contraction of \"who is\" or \"who has.\""),
        WordRule("principal", "principle", "principals", ErrorType.HOMOPHONE, "\"Principal\" means main or primary; \"principle\" refers to a rule or belief."),
        WordRule("principle", "principal", "principled", ErrorType.HOMOPHONE, "\"Principle\" is a fundamental rule or belief; \"principal\" means main or chief."),
        WordRule("complement", "compliment", "compliant", ErrorType.HOMOPHONE, "\"Complement\" means to enhance or complete; \"compliment\" means to praise."),
        WordRule("site", "sight", "cite", ErrorType.HOMOPHONE, "\"Site\" refers to a physical or web location; \"sight\" refers to vision."),
        WordRule("sites", "sights", "cites", ErrorType.HOMOPHONE, "\"Sites\" are locations; \"sights\" are views or visual scenes."),
        WordRule("council", "counsel", "councel", ErrorType.HOMOPHONE, "\"Council\" is a governing body or committee; \"counsel\" means legal advice or adviser."),
        WordRule("councils", "counsels", "councels", ErrorType.HOMOPHONE, "\"Councils\" are governing assemblies; \"counsels\" are advisers."),
        WordRule("capital", "capitol", "capitle", ErrorType.HOMOPHONE, "\"Capital\" refers to a seat of government, wealth, or main city; \"capitol\" is a legislative building."),
        WordRule("piece", "peace", "peice", ErrorType.HOMOPHONE, "\"Piece\" means a portion or part; \"peace\" means harmony or calm."),
        WordRule("peace", "piece", "pease", ErrorType.HOMOPHONE, "\"Peace\" means freedom from conflict; \"piece\" means a part of something."),
        WordRule("break", "brake", "broke", ErrorType.HOMOPHONE, "\"Break\" means to split or pause; \"brake\" is a device that slows a vehicle."),
        WordRule("allowed", "aloud", "alowed", ErrorType.HOMOPHONE, "\"Allowed\" means permitted; \"aloud\" means spoken audibly."),
        WordRule("role", "roll", "roles", ErrorType.HOMOPHONE, "\"Role\" means a part or function; \"roll\" refers to turning or a list."),
        WordRule("roles", "rolls", "role's", ErrorType.HOMOPHONE, "\"Roles\" are functions or parts played; \"rolls\" refers to rolling or baked goods."),
        WordRule("board", "bored", "broad", ErrorType.HOMOPHONE, "\"Board\" refers to a committee, plank, or boarding; \"bored\" means uninterested."),
        WordRule("peak", "peek", "pique", ErrorType.HOMOPHONE, "\"Peak\" means the highest point; \"peek\" means a quick glance."),
        WordRule("ensure", "insure", "assure", ErrorType.HOMOPHONE, "\"Ensure\" means to make certain; \"insure\" relates to financial insurance coverage."),
        WordRule("fewer", "less", "fewest", ErrorType.GRAMMAR, "Use \"fewer\" for countable items and \"less\" for uncountable quantities."),
        WordRule("beside", "besides", "besided", ErrorType.HOMOPHONE, "\"Beside\" means next to; \"besides\" means in addition to."),
        WordRule("accept", "except", "acsept", ErrorType.HOMOPHONE, "\"Accept\" means to receive or agree to; \"except\" means to exclude."),
        WordRule("except", "accept", "exsept", ErrorType.HOMOPHONE, "\"Except\" means excluding; \"accept\" means to receive willingly."),
        WordRule("where", "wear", "were", ErrorType.HOMOPHONE, "\"Where\" refers to a location; \"wear\" means to have on clothing or erode."),
        WordRule("wear", "where", "ware", ErrorType.HOMOPHONE, "\"Wear\" means to have on or erode; \"where\" refers to a place."),
        WordRule("week", "weak", "weeks", ErrorType.HOMOPHONE, "\"Week\" is a seven-day period; \"weak\" means lacking strength."),
        WordRule("weeks", "weaks", "week's", ErrorType.HOMOPHONE, "\"Weeks\" is the plural of the seven-day period; \"weak\" means fragile."),
        WordRule("new", "knew", "newly", ErrorType.HOMOPHONE, "\"New\" means recent or novel; \"knew\" is the past tense of \"know.\""),
        WordRule("knew", "new", "known", ErrorType.HOMOPHONE, "\"Knew\" is the past tense of \"know\"; \"new\" means recent."),
        WordRule("right", "write", "rite", ErrorType.HOMOPHONE, "\"Right\" means correct, direction, or entitlement; \"write\" means to compose text."),
        WordRule("write", "right", "rite", ErrorType.HOMOPHONE, "\"Write\" means to put words down; \"right\" means correct or a direction."),
        WordRule("scene", "seen", "scenic", ErrorType.HOMOPHONE, "\"Scene\" is a setting or event; \"seen\" is the past participle of \"see.\""),
        WordRule("steel", "steal", "steele", ErrorType.HOMOPHONE, "\"Steel\" is the metal alloy; \"steal\" means to take unlawfully."),
        WordRule("wait", "weight", "waited", ErrorType.HOMOPHONE, "\"Wait\" means to stay in expectation; \"weight\" measures heaviness."),
        WordRule("weight", "wait", "wieght", ErrorType.HOMOPHONE, "\"Weight\" measures heaviness; \"wait\" means to pause or delay."),
        WordRule("patience", "patients", "patiance", ErrorType.HOMOPHONE, "\"Patience\" is calm endurance; \"patients\" are people receiving medical care."),
        WordRule("patients", "patience", "pateints", ErrorType.HOMOPHONE, "\"Patients\" are people receiving care; \"patience\" is calm endurance."),
        WordRule("bare", "bear", "bared", ErrorType.HOMOPHONE, "\"Bare\" means uncovered or minimal; \"bear\" means to carry or refers to the animal."),
        WordRule("bear", "bare", "bore", ErrorType.HOMOPHONE, "\"Bear\" means to carry or endure; \"bare\" means uncovered."),
        WordRule("plane", "plain", "plan", ErrorType.HOMOPHONE, "\"Plane\" refers to an aircraft or flat surface; \"plain\" means simple or flat land."),
        WordRule("plain", "plane", "plaine", ErrorType.HOMOPHONE, "\"Plain\" means clear, simple, or flat land; \"plane\" is an aircraft."),
        WordRule("hear", "here", "heard", ErrorType.HOMOPHONE, "\"Hear\" means to perceive sound; \"here\" refers to this place."),
        WordRule("here", "hear", "heir", ErrorType.HOMOPHONE, "\"Here\" indicates this location; \"hear\" means to perceive sound."),
        WordRule("its", "it's", "its'", ErrorType.PUNCTUATION, "\"Its\" is the possessive pronoun; \"it's\" is a contraction meaning \"it is\" or \"it has.\""),
        WordRule("it's", "its", "its'", ErrorType.PUNCTUATION, "\"It's\" is a contraction of \"it is\" or \"it has,\" requiring an apostrophe."),
        WordRule("they're", "their", "there", ErrorType.PUNCTUATION, "\"They're\" is a contraction of \"they are\"; \"their\" is possessive."),
        WordRule("don't", "dont", "doesn't", ErrorType.PUNCTUATION, "The contraction \"don't\" (do not) requires an apostrophe."),
        WordRule("won't", "wont", "wouldn't", ErrorType.PUNCTUATION, "The contraction \"won't\" (will not) requires an apostrophe."),
        WordRule("can't", "cant", "cannot", ErrorType.PUNCTUATION, "The contraction \"can't\" (cannot) requires an apostrophe."),
        WordRule("didn't", "didnt", "doesn't", ErrorType.PUNCTUATION, "The contraction \"didn't\" (did not) requires an apostrophe."),
        WordRule("isn't", "isnt", "aren't", ErrorType.PUNCTUATION, "The contraction \"isn't\" (is not) requires an apostrophe."),
        WordRule("aren't", "arent", "isn't", ErrorType.PUNCTUATION, "The contraction \"aren't\" (are not) requires an apostrophe."),
        WordRule("wasn't", "wasnt", "weren't", ErrorType.PUNCTUATION, "The contraction \"wasn't\" (was not) requires an apostrophe."),
        WordRule("weren't", "werent", "wasn't", ErrorType.PUNCTUATION, "The contraction \"weren't\" (were not) requires an apostrophe."),
        WordRule("hasn't", "hasnt", "haven't", ErrorType.PUNCTUATION, "The contraction \"hasn't\" (has not) requires an apostrophe."),
        WordRule("haven't", "havent", "hasn't", ErrorType.PUNCTUATION, "The contraction \"haven't\" (have not) requires an apostrophe."),
        WordRule("wouldn't", "wouldnt", "couldn't", ErrorType.PUNCTUATION, "The contraction \"wouldn't\" (would not) requires an apostrophe."),
        WordRule("couldn't", "couldnt", "wouldn't", ErrorType.PUNCTUATION, "The contraction \"couldn't\" (could not) requires an apostrophe.")
    ).associateBy { it.original }

    private val grammarBigrams: List<BigramRule> = listOf(
        BigramRule("has been", "have been", "has being", ErrorType.GRAMMAR, "Singular subjects take \"has been\" rather than the plural \"have been.\""),
        BigramRule("have been", "has been", "have being", ErrorType.GRAMMAR, "Plural subjects require \"have been\" rather than singular \"has been.\""),
        BigramRule("has said", "have said", "has saying", ErrorType.GRAMMAR, "A singular subject pairs with \"has said,\" not \"have said.\""),
        BigramRule("have said", "has said", "have saying", ErrorType.GRAMMAR, "A plural subject pairs with \"have said,\" not \"has said.\""),
        BigramRule("has announced", "have announced", "has announcing", ErrorType.GRAMMAR, "The singular subject takes \"has announced.\""),
        BigramRule("have announced", "has announced", "have announcing", ErrorType.GRAMMAR, "The plural subject takes \"have announced.\""),
        BigramRule("has warned", "have warned", "has warning", ErrorType.GRAMMAR, "The singular subject requires \"has warned.\""),
        BigramRule("have warned", "has warned", "have warning", ErrorType.GRAMMAR, "The plural subject requires \"have warned.\""),
        BigramRule("has become", "have become", "has became", ErrorType.GRAMMAR, "Singular subjects use \"has become\" with the past participle \"become.\""),
        BigramRule("have become", "has become", "have became", ErrorType.GRAMMAR, "Plural subjects use \"have become\" with the past participle \"become.\""),
        BigramRule("has begun", "has began", "have begun", ErrorType.GRAMMAR, "After \"has,\" use the past participle \"begun\" rather than simple past \"began.\""),
        BigramRule("have begun", "have began", "has begun", ErrorType.GRAMMAR, "After \"have,\" use the past participle \"begun\" rather than simple past \"began.\""),
        BigramRule("has grown", "has grew", "have grown", ErrorType.GRAMMAR, "After \"has,\" use the past participle \"grown\" rather than \"grew.\""),
        BigramRule("have grown", "have grew", "has grown", ErrorType.GRAMMAR, "After \"have,\" use the past participle \"grown\" rather than \"grew.\""),
        BigramRule("has shown", "has showed", "have shown", ErrorType.GRAMMAR, "Standard news style uses the past participle \"has shown\" rather than \"has showed.\""),
        BigramRule("have shown", "have showed", "has shown", ErrorType.GRAMMAR, "Standard news style uses the past participle \"have shown.\""),
        BigramRule("has fallen", "has fell", "have fallen", ErrorType.GRAMMAR, "Use the past participle \"fallen\" with \"has,\" not simple past \"fell.\""),
        BigramRule("have fallen", "have fell", "has fallen", ErrorType.GRAMMAR, "Use the past participle \"fallen\" with \"have,\" not simple past \"fell.\""),
        BigramRule("has made", "have made", "has making", ErrorType.GRAMMAR, "The singular subject pairs with \"has made.\""),
        BigramRule("have made", "has made", "have making", ErrorType.GRAMMAR, "The plural subject pairs with \"have made.\""),
        BigramRule("has led", "has lead", "have led", ErrorType.GRAMMAR, "The past participle of \"lead\" is \"led,\" not \"lead.\""),
        BigramRule("have led", "have lead", "has led", ErrorType.GRAMMAR, "The past participle of \"lead\" is \"led,\" not \"lead.\""),
        BigramRule("has reached", "have reached", "has reaching", ErrorType.GRAMMAR, "The singular subject takes \"has reached.\""),
        BigramRule("have reached", "has reached", "have reaching", ErrorType.GRAMMAR, "The plural subject takes \"have reached.\""),
        BigramRule("has built", "have built", "has builded", ErrorType.GRAMMAR, "The singular subject requires \"has built.\""),
        BigramRule("have built", "has built", "have builded", ErrorType.GRAMMAR, "The plural subject requires \"have built.\""),
        BigramRule("has launched", "have launched", "has launching", ErrorType.GRAMMAR, "The singular subject takes \"has launched.\""),
        BigramRule("have launched", "has launched", "have launching", ErrorType.GRAMMAR, "The plural subject takes \"have launched.\""),
        BigramRule("has raised", "have raised", "has risen", ErrorType.GRAMMAR, "The singular subject takes transitive \"has raised.\""),
        BigramRule("have raised", "has raised", "have risen", ErrorType.GRAMMAR, "The plural subject takes transitive \"have raised.\""),
        BigramRule("is expected", "are expected", "is expecting", ErrorType.GRAMMAR, "The singular subject requires singular \"is expected.\""),
        BigramRule("are expected", "is expected", "are expecting", ErrorType.GRAMMAR, "The plural subject requires plural \"are expected.\""),
        BigramRule("is being", "are being", "is been", ErrorType.GRAMMAR, "The singular subject takes \"is being.\""),
        BigramRule("are being", "is being", "are been", ErrorType.GRAMMAR, "The plural subject takes \"are being.\""),
        BigramRule("was found", "were found", "was finding", ErrorType.GRAMMAR, "The singular subject requires \"was found.\""),
        BigramRule("were found", "was found", "were finding", ErrorType.GRAMMAR, "The plural subject requires \"were found.\""),
        BigramRule("was reported", "were reported", "was reporting", ErrorType.GRAMMAR, "The singular subject takes \"was reported.\""),
        BigramRule("were reported", "was reported", "were reporting", ErrorType.GRAMMAR, "The plural subject takes \"were reported.\""),
        BigramRule("are facing", "is facing", "are faced", ErrorType.GRAMMAR, "The plural subject takes \"are facing.\""),
        BigramRule("is facing", "are facing", "is faced", ErrorType.GRAMMAR, "The singular subject takes \"is facing.\""),
        BigramRule("is rising", "are rising", "is raising", ErrorType.GRAMMAR, "The singular subject takes intransitive \"is rising.\""),
        BigramRule("are rising", "is rising", "are raising", ErrorType.GRAMMAR, "The plural subject takes intransitive \"are rising.\""),
        BigramRule("is likely", "are likely", "is like", ErrorType.GRAMMAR, "The singular subject takes \"is likely.\""),
        BigramRule("are likely", "is likely", "are like", ErrorType.GRAMMAR, "The plural subject takes \"are likely.\""),
        BigramRule("does not", "do not", "does no", ErrorType.GRAMMAR, "A third-person singular subject requires \"does not.\""),
        BigramRule("do not", "does not", "do no", ErrorType.GRAMMAR, "A plural subject requires \"do not\" rather than \"does not.\"")
    )

    private val spellingRules: Map<String, WordRule> = listOf(
        WordRule("government", "goverment", "governmant", ErrorType.SPELLING, "\"Government\" keeps the \"n\" from \"govern\" before \"-ment.\""),
        WordRule("officials", "officals", "ofificials", ErrorType.SPELLING, "\"Officials\" keeps the \"i\" before \"-als.\""),
        WordRule("million", "milion", "millon", ErrorType.SPELLING, "\"Million\" is spelled with a double \"l.\""),
        WordRule("millions", "milions", "millons", ErrorType.SPELLING, "\"Millions\" is spelled with a double \"l.\""),
        WordRule("billion", "bilion", "billon", ErrorType.SPELLING, "\"Billion\" is spelled with a double \"l.\""),
        WordRule("billions", "bilions", "billons", ErrorType.SPELLING, "\"Billions\" is spelled with a double \"l.\""),
        WordRule("researchers", "reasearchers", "reserchers", ErrorType.SPELLING, "\"Researchers\" starts with \"re-\" + \"search\" (no \"a\" after \"re-\")."),
        WordRule("scientists", "scentists", "sientists", ErrorType.SPELLING, "\"Scientists\" begins with \"sci-\" (from Latin \"scientia\")."),
        WordRule("separate", "seperate", "seperete", ErrorType.SPELLING, "\"Separate\" has \"a\" in the middle (sep-a-rate)."),
        WordRule("receive", "recieve", "receve", ErrorType.SPELLING, "\"Receive\" follows the rule \"i before e, except after c.\""),
        WordRule("received", "recieved", "receved", ErrorType.SPELLING, "\"Received\" follows \"i before e, except after c.\""),
        WordRule("environment", "enviroment", "environmant", ErrorType.SPELLING, "\"Environment\" keeps the \"n\" before \"-ment.\""),
        WordRule("international", "internationl", "internashional", ErrorType.SPELLING, "\"International\" ends in \"-tional.\""),
        WordRule("committee", "commitee", "comittee", ErrorType.SPELLING, "\"Committee\" doubles all three: double \"m,\" double \"t,\" double \"e.\""),
        WordRule("immediately", "immediatly", "imediately", ErrorType.SPELLING, "\"Immediately\" keeps the \"e\" before \"-ly\" and has a double \"m.\""),
        WordRule("necessary", "neccessary", "necesary", ErrorType.SPELLING, "\"Necessary\" has one \"c\" and a double \"s.\""),
        WordRule("unnecessary", "unecessary", "unneccessary", ErrorType.SPELLING, "\"Unnecessary\" combines \"un-\" + \"necessary\" (double \"n,\" one \"c,\" double \"s\")."),
        WordRule("business", "buisness", "bussiness", ErrorType.SPELLING, "\"Business\" is spelled \"busi-ness\" (from \"busy\")."),
        WordRule("businesses", "buisnesses", "bussinesses", ErrorType.SPELLING, "\"Businesses\" is spelled \"busi-nesses.\""),
        WordRule("different", "diffrent", "diferent", ErrorType.SPELLING, "\"Different\" keeps the \"e\" after double \"f\" (dif-fer-ent)."),
        WordRule("foreign", "foriegn", "forein", ErrorType.SPELLING, "\"Foreign\" is an exception spelled with \"e\" before \"i.\""),
        WordRule("maintenance", "maintainance", "maintenence", ErrorType.SPELLING, "\"Maintenance\" uses \"-ten-\" rather than \"-tain-.\""),
        WordRule("occurred", "occured", "ocurred", ErrorType.SPELLING, "\"Occurred\" doubles both the \"c\" and the \"r.\""),
        WordRule("independent", "independant", "indepedent", ErrorType.SPELLING, "\"Independent\" ends in \"-ent,\" not \"-ant.\""),
        WordRule("parliament", "parliment", "parlament", ErrorType.SPELLING, "\"Parliament\" includes the silent \"a\" after \"i\" (par-lia-ment)."),
        WordRule("satellite", "sattelite", "satelite", ErrorType.SPELLING, "\"Satellite\" has one \"t\" and a double \"l.\""),
        WordRule("development", "developement", "devlopment", ErrorType.SPELLING, "\"Development\" has no \"e\" between \"p\" and \"-ment.\""),
        WordRule("security", "secruity", "secuity", ErrorType.SPELLING, "\"Security\" is spelled \"se-cur-i-ty.\""),
        WordRule("president", "presidant", "presedent", ErrorType.SPELLING, "\"President\" ends in \"-ent.\""),
        WordRule("military", "millitary", "militery", ErrorType.SPELLING, "\"Military\" has a single \"l\" and ends in \"-ary.\""),
        WordRule("campaign", "campain", "campagne", ErrorType.SPELLING, "\"Campaign\" includes the silent \"g\" before \"n.\""),
        WordRule("evidence", "evidance", "evidense", ErrorType.SPELLING, "\"Evidence\" ends in \"-ence.\""),
        WordRule("according", "acording", "accordding", ErrorType.SPELLING, "\"According\" is spelled with a double \"c.\""),
        WordRule("authorities", "authorites", "authorties", ErrorType.SPELLING, "\"Authorities\" ends in \"-ities.\""),
        WordRule("following", "folowing", "followwing", ErrorType.SPELLING, "\"Following\" is spelled with a double \"l.\""),
        WordRule("community", "comunity", "communtiy", ErrorType.SPELLING, "\"Community\" has a double \"m.\""),
        WordRule("communities", "comunities", "communties", ErrorType.SPELLING, "\"Communities\" has a double \"m.\""),
        WordRule("agreement", "agrement", "agreemant", ErrorType.SPELLING, "\"Agreement\" keeps the double \"e\" from \"agree.\""),
        WordRule("financial", "finacial", "finantial", ErrorType.SPELLING, "\"Financial\" keeps the \"n\" before \"-cial.\""),
        WordRule("technology", "tecnology", "technolgy", ErrorType.SPELLING, "\"Technology\" keeps the \"h\" after \"c\" (tech-no-lo-gy)."),
        WordRule("companies", "companys", "compaines", ErrorType.SPELLING, "Nouns ending in a consonant + \"y\" change \"y\" to \"ies\" (\"companies\")."),
        WordRule("emergency", "emergancy", "emargency", ErrorType.SPELLING, "\"Emergency\" is spelled with \"-gen-\" rather than \"-gan-.\""),
        WordRule("hospital", "hospitel", "hosptial", ErrorType.SPELLING, "\"Hospital\" ends in \"-tal.\""),
        WordRule("hospitals", "hospitels", "hosptials", ErrorType.SPELLING, "\"Hospitals\" ends in \"-tals.\""),
        WordRule("climate", "climmate", "climite", ErrorType.SPELLING, "\"Climate\" has a single \"m\" and ends in \"-ate.\""),
        WordRule("european", "europian", "europen", ErrorType.SPELLING, "\"European\" ends in \"-ean,\" not \"-ian.\""),
        WordRule("american", "amercian", "amrican", ErrorType.SPELLING, "\"American\" is spelled \"A-mer-i-can.\""),
        WordRule("americans", "amercians", "amricans", ErrorType.SPELLING, "\"Americans\" is spelled \"A-mer-i-cans.\""),
        WordRule("political", "politcal", "polittical", ErrorType.SPELLING, "\"Political\" keeps the second \"i\" (po-lit-i-cal)."),
        WordRule("department", "departmant", "deparment", ErrorType.SPELLING, "\"Department\" keeps the \"t\" and ends in \"-ment.\""),
        WordRule("university", "univeristy", "univesity", ErrorType.SPELLING, "\"University\" is spelled \"uni-ver-si-ty.\""),
        WordRule("several", "sevral", "severel", ErrorType.SPELLING, "\"Several\" has three syllables: \"sev-er-al.\""),
        WordRule("already", "allready", "alredy", ErrorType.SPELLING, "\"Already\" drops one \"l\" from \"all.\""),
        WordRule("because", "becuase", "becouse", ErrorType.SPELLING, "\"Because\" is spelled \"be-cause.\""),
        WordRule("between", "betwen", "beetween", ErrorType.SPELLING, "\"Between\" has one \"e\" in \"be-\" and a double \"e\" in \"-tween.\""),
        WordRule("against", "aginst", "aganist", ErrorType.SPELLING, "\"Against\" is spelled \"a-gain-st.\""),
        WordRule("country", "contry", "countrey", ErrorType.SPELLING, "\"Country\" keeps the \"u\" after \"o.\""),
        WordRule("countries", "contries", "countrys", ErrorType.SPELLING, "\"Countries\" keeps the \"u\" and changes \"y\" to \"ies.\""),
        WordRule("without", "wihtout", "withot", ErrorType.SPELLING, "\"Without\" combines \"with\" + \"out.\""),
        WordRule("another", "anoter", "annother", ErrorType.SPELLING, "\"Another\" has one \"n\" and keeps the \"h\" in \"other.\""),
        WordRule("however", "howver", "howevr", ErrorType.SPELLING, "\"However\" combines \"how\" + \"ever.\""),
        WordRule("including", "inclding", "includeing", ErrorType.SPELLING, "Drop the silent \"e\" in \"include\" before adding \"-ing\": \"including.\""),
        WordRule("expected", "expeced", "expectted", ErrorType.SPELLING, "\"Expected\" keeps the \"t\" from \"expect.\""),
        WordRule("announced", "anounced", "announsed", ErrorType.SPELLING, "\"Announced\" has a double \"n\" and ends in \"-ced.\""),
        WordRule("reported", "repoted", "reportted", ErrorType.SPELLING, "\"Reported\" keeps the \"r\" in \"report\" without doubling the \"t.\""),
        WordRule("released", "relesed", "releaced", ErrorType.SPELLING, "\"Released\" is spelled with \"-ea-\" and \"s.\""),
        WordRule("decision", "desicion", "decison", ErrorType.SPELLING, "\"Decision\" has \"c\" before \"i\" and \"s\" before \"-ion.\""),
        WordRule("decisions", "desicions", "decisons", ErrorType.SPELLING, "\"Decisions\" has \"c\" before \"i\" and \"s\" before \"-ions.\""),
        WordRule("possible", "posible", "possable", ErrorType.SPELLING, "\"Possible\" has a double \"s\" and ends in \"-ible.\""),
        WordRule("available", "availble", "availible", ErrorType.SPELLING, "\"Available\" ends in \"-able\" (a-vail-a-ble)."),
        WordRule("important", "importent", "improtant", ErrorType.SPELLING, "\"Important\" ends in \"-ant,\" not \"-ent.\""),
        WordRule("national", "natonal", "nashional", ErrorType.SPELLING, "\"National\" keeps the \"i\" before \"-onal.\""),
        WordRule("economic", "econmic", "ecnomic", ErrorType.SPELLING, "\"Economic\" keeps the second \"o\" (e-co-nom-ic)."),
        WordRule("economy", "econmy", "ecomony", ErrorType.SPELLING, "\"Economy\" is spelled \"e-con-o-my.\""),
        WordRule("industry", "industy", "indusrty", ErrorType.SPELLING, "\"Industry\" keeps the \"r\" before \"y.\""),
        WordRule("services", "servces", "servises", ErrorType.SPELLING, "\"Services\" ends in \"-ices.\""),
        WordRule("students", "studnts", "stundents", ErrorType.SPELLING, "\"Students\" is spelled \"stu-dents.\""),
        WordRule("workers", "wrokers", "workres", ErrorType.SPELLING, "\"Workers\" is spelled \"work-ers.\""),
        WordRule("leaders", "leders", "leadders", ErrorType.SPELLING, "\"Leaders\" keeps \"-ea-\" from \"lead.\""),
        WordRule("markets", "makets", "marktes", ErrorType.SPELLING, "\"Markets\" keeps the \"r\" in \"market.\""),
        WordRule("prices", "preices", "prises", ErrorType.SPELLING, "\"Prices\" is spelled with \"i\" and \"c.\""),
        WordRule("system", "sytem", "systme", ErrorType.SPELLING, "\"System\" keeps the \"s\" before \"t.\""),
        WordRule("systems", "sytems", "systmes", ErrorType.SPELLING, "\"Systems\" keeps the \"s\" before \"t.\""),
        WordRule("global", "gobal", "globle", ErrorType.SPELLING, "\"Global\" ends in \"-al.\""),
        WordRule("policy", "polcy", "polisy", ErrorType.SPELLING, "\"Policy\" keeps the \"i\" and ends in \"-cy.\""),
        WordRule("health", "helth", "haelth", ErrorType.SPELLING, "\"Health\" keeps the \"a\" in \"-ea-.\""),
        WordRule("school", "shcool", "schol", ErrorType.SPELLING, "\"School\" starts with \"sch-\" and has a double \"o.\""),
        WordRule("schools", "shcools", "schols", ErrorType.SPELLING, "\"Schools\" starts with \"sch-\" and has a double \"o.\""),
        WordRule("quarter", "quater", "quartar", ErrorType.SPELLING, "\"Quarter\" keeps the first \"r\" (quar-ter)."),
        WordRule("million", "milion", "millon", ErrorType.SPELLING, "\"Million\" has a double \"l.\""),
        WordRule("publicly", "publically", "pubicly", ErrorType.SPELLING, "Unlike most \"-ic\" adjectives, \"publicly\" adds \"-ly\" directly without \"-al-.\""),
        WordRule("calendar", "calender", "calandar", ErrorType.SPELLING, "\"Calendar\" ends in \"-ar\" (a \"calender\" is a paper-pressing machine)."),
        WordRule("eventually", "eventualy", "eventuallly", ErrorType.SPELLING, "\"Eventually\" doubles the \"l\" (eventual + -ly)."),
        WordRule("particularly", "particulary", "particuarly", ErrorType.SPELLING, "\"Particularly\" keeps \"-lar-\" before \"-ly.\""),
        WordRule("specifically", "specificaly", "speciffically", ErrorType.SPELLING, "\"Specifically\" adds \"-ally\" to \"specific.\""),
        WordRule("successfully", "succesfully", "sucessfully", ErrorType.SPELLING, "\"Successfully\" keeps double \"c,\" double \"s,\" and double \"l.\""),
        WordRule("accessible", "accessable", "acessible", ErrorType.SPELLING, "\"Accessible\" has double \"c,\" double \"s,\" and ends in \"-ible.\""),
        WordRule("essential", "esential", "essencial", ErrorType.SPELLING, "\"Essential\" has a double \"s\" and ends in \"-tial.\""),
        WordRule("crucial", "crutial", "crucal", ErrorType.SPELLING, "\"Crucial\" ends in \"-cial.\""),
        WordRule("emissions", "emmisions", "emisions", ErrorType.SPELLING, "\"Emissions\" has one \"m\" and a double \"s.\""),
        WordRule("assumptions", "asumptions", "assummptions", ErrorType.SPELLING, "\"Assumptions\" has a double \"s.\""),
        WordRule("challenge", "chalenge", "challange", ErrorType.SPELLING, "\"Challenge\" has a double \"l\" and ends in \"-enge.\""),
        WordRule("challenges", "chalenges", "challanges", ErrorType.SPELLING, "\"Challenges\" has a double \"l\" and ends in \"-enges.\""),
        WordRule("temporary", "temperary", "temprary", ErrorType.SPELLING, "\"Temporary\" is spelled \"tem-po-rar-y.\""),
        WordRule("temporarily", "temperarily", "temprarily", ErrorType.SPELLING, "\"Temporarily\" keeps the \"o\" after \"p.\""),
        WordRule("immigrant", "imigrant", "immigrent", ErrorType.SPELLING, "\"Immigrant\" has a double \"m\" and ends in \"-ant.\""),
        WordRule("immigrants", "imigrants", "immigrents", ErrorType.SPELLING, "\"Immigrants\" has a double \"m\" and ends in \"-ants.\""),
        WordRule("administration", "adminstration", "administartion", ErrorType.SPELLING, "\"Administration\" keeps the second \"i\" (ad-min-is-tra-tion)."),
        WordRule("significant", "signficant", "significiant", ErrorType.SPELLING, "\"Significant\" keeps the second \"i\" before \"-ficant.\""),
        WordRule("significantly", "signficantly", "significantely", ErrorType.SPELLING, "\"Significantly\" is spelled \"sig-nif-i-cant-ly.\""),
        WordRule("hundreds", "hunderds", "hundreads", ErrorType.SPELLING, "\"Hundreds\" is spelled \"hun-dreds.\""),
        WordRule("thousands", "thousends", "thosands", ErrorType.SPELLING, "\"Thousands\" ends in \"-ands.\""),
        WordRule("decades", "deacdes", "decads", ErrorType.SPELLING, "\"Decades\" ends in \"-ades.\""),
        WordRule("centuries", "centurys", "centures", ErrorType.SPELLING, "\"Centuries\" changes \"y\" to \"ies.\""),
        WordRule("continental", "continetal", "continentel", ErrorType.SPELLING, "\"Continental\" keeps the \"n\" before \"-tal.\""),
        WordRule("cultural", "cultual", "cultrual", ErrorType.SPELLING, "\"Cultural\" keeps the \"r\" (cul-tur-al)."),
        WordRule("archives", "archieves", "arhcives", ErrorType.SPELLING, "\"Archives\" is spelled with \"i\" (not \"ie\")."),
        WordRule("website", "webiste", "webside", ErrorType.SPELLING, "\"Website\" combines \"web\" + \"site.\""),
        WordRule("outages", "outtages", "outags", ErrorType.SPELLING, "\"Outages\" has a single \"t\" (out + -ages)."),
        WordRule("collection", "colection", "collecion", ErrorType.SPELLING, "\"Collection\" has a double \"l.\""),
        WordRule("collections", "colections", "collecions", ErrorType.SPELLING, "\"Collections\" has a double \"l.\""),
        WordRule("customers", "costumers", "customres", ErrorType.SPELLING, "\"Customers\" buy goods; \"costumers\" make costumes."),
        WordRule("enterprise", "enterprize", "enteprize", ErrorType.SPELLING, "\"Enterprise\" ends in \"-ise,\" not \"-ize.\""),
        WordRule("inequality", "ineqaulity", "inequalty", ErrorType.SPELLING, "\"Inequality\" keeps \"-qual-i-ty.\""),
        WordRule("necessities", "neccessities", "necesities", ErrorType.SPELLING, "\"Necessities\" has one \"c\" and a double \"s.\""),
        WordRule("luxuries", "luxurys", "luxries", ErrorType.SPELLING, "\"Luxuries\" changes \"y\" to \"ies.\""),
        WordRule("everyone", "evryone", "everyon", ErrorType.SPELLING, "\"Everyone\" combines \"every\" + \"one.\""),
        WordRule("delivered", "deliverd", "delievered", ErrorType.SPELLING, "\"Delivered\" is spelled \"de-liv-ered.\""),
        WordRule("delivering", "delievering", "delivring", ErrorType.SPELLING, "\"Delivering\" is spelled \"de-liv-er-ing.\""),
        WordRule("warming", "wamring", "warnming", ErrorType.SPELLING, "\"Warming\" is spelled \"warm-ing.\""),
        WordRule("scientists", "scentists", "sientists", ErrorType.SPELLING, "\"Scientists\" starts with \"sci-.\"")
    ).associateBy { it.original }

    fun generate(
        article: RawNewsArticle,
        puzzleNumber: Int,
        otherTakeaways: List<String>
    ): CompiledPuzzle? {
        val rawTokens = article.cleanSummary
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }

        if (rawTokens.size !in 75..160) return null

        // Precompute stripped token frequencies (exact case-sensitive stripped word)
        val strippedTokens = rawTokens.map { stripOuterPunct(it) }
        val exactWordCounts = strippedTokens.groupingBy { it }.eachCount()

        val candidates = mutableListOf<Candidate>()

        // 1. Single-word homophones & contractions
        rawTokens.forEachIndexed { idx, raw ->
            val stripped = strippedTokens[idx]
            if (stripped.isEmpty()) return@forEachIndexed
            if ((exactWordCounts[stripped] ?: 0) != 1) return@forEachIndexed
            val lower = stripped.lowercase()
            val rule = homophoneRules[lower] ?: return@forEachIndexed
            // Avoid matching inside capitalized proper nouns unless at sentence start
            val isCap = stripped[0].isUpperCase()
            if (isCap && idx > 0 && !rawTokens[idx - 1].endsWith('.') && !rawTokens[idx - 1].endsWith('?') && !rawTokens[idx - 1].endsWith('!')) {
                return@forEachIndexed
            }
            val orig = stripped
            val corr = matchCase(rule.corrupted, isCap)
            val dist2 = matchCase(rule.distractor2, isCap)
            if (orig == corr || orig == dist2 || corr == dist2) return@forEachIndexed
            candidates.add(
                Candidate(
                    tokenStart = idx,
                    tokenEnd = idx,
                    spec = ErrorSpec(
                        originalPhrase = orig,
                        corruptedPhrase = corr,
                        errorType = rule.errorType,
                        distractors = listOf(corr, dist2),
                        explanation = rule.explanation
                    )
                )
            )
        }

        // 2. Dynamic singular possessive apostrophes (e.g., "city's" -> "citys", "Europe's" -> "Europes")
        rawTokens.forEachIndexed { idx, raw ->
            val stripped = strippedTokens[idx]
            if ((exactWordCounts[stripped] ?: 0) != 1) return@forEachIndexed
            val lower = stripped.lowercase()
            if (lower in homophoneRules) return@forEachIndexed
            if (stripped.length >= 5 && stripped.endsWith("'s") && stripped.dropLast(2).all { it.isLetter() }) {
                val base = stripped.dropLast(2)
                // Skip ambiguous contractions like "that's", "what's", "there's", "here's", "who's", "he's", "she's"
                val baseLower = base.lowercase()
                if (baseLower in setOf("that", "what", "there", "here", "who", "he", "she", "it", "let", "how", "where", "when")) {
                    return@forEachIndexed
                }
                val corr = "${base}s"
                val dist2 = "${base}s'"
                candidates.add(
                    Candidate(
                        tokenStart = idx,
                        tokenEnd = idx,
                        spec = ErrorSpec(
                            originalPhrase = stripped,
                            corruptedPhrase = corr,
                            errorType = ErrorType.PUNCTUATION,
                            distractors = listOf(corr, dist2),
                            explanation = "Singular possessive \"$stripped\" requires an apostrophe before the \"s.\""
                        )
                    )
                )
            }
        }

        // 3. Clause comma before coordinating conjunctions (", but", ", yet")
        for (idx in 0 until rawTokens.size - 1) {
            val w1 = rawTokens[idx]
            val w2 = rawTokens[idx + 1]
            if (w1.endsWith(",") && w1.length >= 4 && w1.dropLast(1).all { it.isLetter() } &&
                (w2 == "but" || w2 == "yet")
            ) {
                val phrase = "$w1 $w2"
                // Ensure unique bigram
                val count = (0 until rawTokens.size - 1).count { rawTokens[it] == w1 && rawTokens[it + 1] == w2 }
                if (count == 1) {
                    val noComma = "${w1.dropLast(1)} $w2"
                    val semi = "${w1.dropLast(1)}; $w2"
                    candidates.add(
                        Candidate(
                            tokenStart = idx,
                            tokenEnd = idx + 1,
                            spec = ErrorSpec(
                                originalPhrase = phrase,
                                corruptedPhrase = semi,
                                errorType = ErrorType.PUNCTUATION,
                                distractors = listOf(semi, noComma),
                                explanation = "Use a comma—not a semicolon—before \"$w2\" when linking two clauses."
                            )
                        )
                    )
                }
            }
        }

        // 4. Grammar bigrams (subject-verb agreement & past participles)
        for (rule in grammarBigrams) {
            val parts = rule.original.split(" ")
            val matchIndices = mutableListOf<Int>()
            for (i in 0 until rawTokens.size - 1) {
                if (strippedTokens[i].lowercase() == parts[0] && strippedTokens[i + 1].lowercase() == parts[1]) {
                    matchIndices.add(i)
                }
            }
            if (matchIndices.size == 1) {
                val i = matchIndices.first()
                // Only match if exact stripped tokens have no inner punctuation disrupting phrase
                if (rawTokens[i] != strippedTokens[i]) continue
                val isCap = strippedTokens[i][0].isUpperCase()
                val orig = "${strippedTokens[i]} ${strippedTokens[i + 1]}"
                val corr = matchCase(rule.corrupted, isCap)
                val dist2 = matchCase(rule.distractor2, isCap)
                if (orig != corr && orig != dist2 && corr != dist2) {
                    candidates.add(
                        Candidate(
                            tokenStart = i,
                            tokenEnd = i + 1,
                            spec = ErrorSpec(
                                originalPhrase = orig,
                                corruptedPhrase = corr,
                                errorType = rule.errorType,
                                distractors = listOf(corr, dist2),
                                explanation = rule.explanation
                            )
                        )
                    )
                }
            }
        }

        // 5. Spelling candidates
        rawTokens.forEachIndexed { idx, _ ->
            val stripped = strippedTokens[idx]
            if (stripped.isEmpty()) return@forEachIndexed
            if ((exactWordCounts[stripped] ?: 0) != 1) return@forEachIndexed
            val lower = stripped.lowercase()
            val rule = spellingRules[lower] ?: return@forEachIndexed
            val isCap = stripped[0].isUpperCase()
            val orig = stripped
            val corr = matchCase(rule.corrupted, isCap)
            val dist2 = matchCase(rule.distractor2, isCap)
            if (orig == corr || orig == dist2 || corr == dist2) return@forEachIndexed
            candidates.add(
                Candidate(
                    tokenStart = idx,
                    tokenEnd = idx,
                    spec = ErrorSpec(
                        originalPhrase = orig,
                        corruptedPhrase = corr,
                        errorType = ErrorType.SPELLING,
                        distractors = listOf(corr, dist2),
                        explanation = rule.explanation
                    )
                )
            )
        }

        // Deterministically select 5 well-spaced errors adhering to ~70/30 context-heavy mix
        val rng = Random(article.id.hashCode() * 31 + 7)
        val contextPool = candidates.filter { it.spec.errorType.isContextHeavy }.shuffled(rng)
        val spellingPool = candidates.filter { !it.spec.errorType.isContextHeavy }.shuffled(rng)

        val chosen = mutableListOf<Candidate>()

        fun canAdd(cand: Candidate, minGap: Int): Boolean {
            return chosen.none { existing ->
                val overlaps = !(cand.tokenEnd < existing.tokenStart || cand.tokenStart > existing.tokenEnd)
                val tooClose = abs(cand.tokenStart - existing.tokenStart) < minGap
                overlaps || tooClose
            }
        }

        // Try to pick diverse context-heavy errors first (up to 4, aiming for variety across types)
        val desiredOrder = listOf(ErrorType.HOMOPHONE, ErrorType.GRAMMAR, ErrorType.PUNCTUATION, ErrorType.HOMOPHONE)
        for (targetType in desiredOrder) {
            if (chosen.size >= 4) break
            val pick = contextPool.firstOrNull { it.spec.errorType == targetType && canAdd(it, minGap = 6) }
            if (pick != null) chosen.add(pick)
        }
        // Fill context-heavy up to 3–4
        for (cand in contextPool) {
            if (chosen.size >= 4) break
            if (canAdd(cand, minGap = 5)) chosen.add(cand)
        }
        // Add 1–2 spelling errors to hit 5 total (targeting ~70/30 mix)
        for (cand in spellingPool) {
            if (chosen.size >= 5) break
            if (canAdd(cand, minGap = 5)) chosen.add(cand)
        }
        // If still under 5, relax gap slightly across remaining candidates
        for (cand in (contextPool + spellingPool)) {
            if (chosen.size >= 5) break
            if (canAdd(cand, minGap = 3)) chosen.add(cand)
        }

        if (chosen.size < 4) return null

        // Build comprehension bonus question from real takeaway + 2 distinct takeaways from other stories
        val bonusQuestion = buildBonusQuestion(article, otherTakeaways, rng)

        val def = PuzzleDefinition(
            id = article.id,
            number = puzzleNumber,
            playDate = article.playDate,
            headline = article.headline,
            category = article.category,
            sourceName = article.sourceName,
            sourceUrl = article.sourceUrl,
            cleanSummary = article.cleanSummary,
            errors = chosen.map { it.spec },
            bonusQuestion = bonusQuestion
        )

        return runCatching { PuzzleEngine.compile(def) }.getOrNull()
    }

    private fun buildBonusQuestion(
        article: RawNewsArticle,
        otherTakeaways: List<String>,
        rng: Random
    ): BonusQuestion {
        val correctText = cleanOptionText(article.takeawaySnippet)
        val distractors = otherTakeaways
            .map { cleanOptionText(it) }
            .filter { it.length >= 25 && !it.equals(correctText, ignoreCase = true) }
            .distinct()
            .shuffled(rng)
            .take(2)

        val finalDistractors = if (distractors.size == 2) {
            distractors
        } else {
            val fallbacks = listOf(
                "Regulators postponed all international policy decisions until next autumn",
                "Analysts reported no measurable change in consumer or public activity"
            )
            (distractors + fallbacks).take(2)
        }

        val combined = listOf(correctText to true, finalDistractors[0] to false, finalDistractors[1] to false)
            .shuffled(rng)

        return BonusQuestion(
            prompt = "Which takeaway accurately matches this news brief?",
            options = combined.map { it.first },
            correctIndex = combined.indexOfFirst { it.second }
        )
    }

    private fun cleanOptionText(raw: String): String {
        val normalized = raw.trim().replace(Regex("\\s+"), " ")
        return if (normalized.length <= 130) {
            normalized
        } else {
            val cut = normalized.substring(0, 127)
            val lastSpace = cut.lastIndexOf(' ')
            (if (lastSpace > 80) cut.substring(0, lastSpace) else cut).trimEnd(',', ';', ':') + "…"
        }
    }

    private fun stripOuterPunct(token: String): String {
        var start = 0
        while (start < token.length && token[start] in LEADING_PUNCT) start++
        var end = token.length
        while (end > start && token[end - 1] in TRAILING_PUNCT) end--
        return token.substring(start, end)
    }

    private fun matchCase(word: String, capitalizeFirst: Boolean): String {
        if (!capitalizeFirst || word.isEmpty()) return word
        return word.replaceFirstChar { it.uppercase() }
    }
}
