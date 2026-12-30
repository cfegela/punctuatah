import { compile, findMatches, hashString, seededRandom, shuffled, stripOuterPunct, tokenize } from './engine';
import { ERROR_TYPES, type BonusQuestion, type CompiledPuzzle, type ErrorSpec, type ErrorType, type PuzzleDefinition } from './models';

type Rule = [original: string, corrupted: string, distractor: string, type: ErrorType, explanation: string];

const H = 'HOMOPHONE', G = 'GRAMMAR', P = 'PUNCTUATION', S = 'SPELLING';

const contraction = (word: string, full: string, alt: string): Rule => [
  word, word.replace("'", ''), alt, P, `The contraction "${word}" (${full}) requires an apostrophe.`,
];

const HOMOPHONE_RULES: Rule[] = [
  ['their', 'there', "they're", H, '"Their" shows possession, whereas "there" refers to a place.'],
  ['there', 'their', "they're", H, '"There" refers to a place or existence; "their" is possessive.'],
  ['than', 'then', 'that', H, '"Than" is used for comparisons, whereas "then" relates to time or sequence.'],
  ['then', 'than', 'when', H, '"Then" indicates time or sequence; "than" is used in comparisons.'],
  ['whether', 'weather', 'wether', H, '"Whether" introduces alternatives or an indirect question; "weather" refers to climate.'],
  ['weather', 'whether', 'wether', H, '"Weather" describes atmospheric conditions; "whether" introduces choices.'],
  ['affect', 'effect', 'infect', H, '"Affect" is the verb meaning to influence; "effect" is usually a noun meaning a result.'],
  ['effect', 'affect', 'defect', H, '"Effect" means a result or outcome; "affect" is typically a verb meaning to influence.'],
  ['past', 'passed', 'pass', H, '"Past" describes time gone by or movement beyond; "passed" is the past tense of "pass."'],
  ['passed', 'past', 'pass', H, '"Passed" is the past-tense verb of "pass," not the preposition or adjective "past."'],
  ['through', 'threw', 'thorough', H, '"Through" indicates movement or passage; "threw" is the past tense of "throw."'],
  ['lose', 'loose', 'lost', H, '"Lose" is a verb meaning to misplace or fail; "loose" is an adjective meaning not tight.'],
  ['loose', 'lose', 'loosen', H, '"Loose" means unfastened or slack; "lose" is the verb meaning to misplace.'],
  ['whose', "who's", 'whos', P, '"Whose" is the possessive form; "who\'s" is a contraction of "who is" or "who has."'],
  ['principal', 'principle', 'principals', H, '"Principal" means main or primary; "principle" refers to a rule or belief.'],
  ['principle', 'principal', 'principled', H, '"Principle" is a fundamental rule or belief; "principal" means main or chief.'],
  ['complement', 'compliment', 'compliant', H, '"Complement" means to enhance or complete; "compliment" means to praise.'],
  ['site', 'sight', 'cite', H, '"Site" refers to a physical or web location; "sight" refers to vision.'],
  ['sites', 'sights', 'cites', H, '"Sites" are locations; "sights" are views or visual scenes.'],
  ['council', 'counsel', 'councel', H, '"Council" is a governing body or committee; "counsel" means legal advice or adviser.'],
  ['councils', 'counsels', 'councels', H, '"Councils" are governing assemblies; "counsels" are advisers.'],
  ['capital', 'capitol', 'capitle', H, '"Capital" refers to a seat of government, wealth, or main city; "capitol" is a legislative building.'],
  ['piece', 'peace', 'peice', H, '"Piece" means a portion or part; "peace" means harmony or calm.'],
  ['peace', 'piece', 'pease', H, '"Peace" means freedom from conflict; "piece" means a part of something.'],
  ['break', 'brake', 'broke', H, '"Break" means to split or pause; "brake" is a device that slows a vehicle.'],
  ['allowed', 'aloud', 'alowed', H, '"Allowed" means permitted; "aloud" means spoken audibly.'],
  ['role', 'roll', 'roles', H, '"Role" means a part or function; "roll" refers to turning or a list.'],
  ['roles', 'rolls', "role's", H, '"Roles" are functions or parts played; "rolls" refers to rolling or baked goods.'],
  ['board', 'bored', 'broad', H, '"Board" refers to a committee, plank, or boarding; "bored" means uninterested.'],
  ['peak', 'peek', 'pique', H, '"Peak" means the highest point; "peek" means a quick glance.'],
  ['ensure', 'insure', 'assure', H, '"Ensure" means to make certain; "insure" relates to financial insurance coverage.'],
  ['fewer', 'less', 'fewest', G, 'Use "fewer" for countable items and "less" for uncountable quantities.'],
  ['beside', 'besides', 'besided', H, '"Beside" means next to; "besides" means in addition to.'],
  ['accept', 'except', 'acsept', H, '"Accept" means to receive or agree to; "except" means to exclude.'],
  ['except', 'accept', 'exsept', H, '"Except" means excluding; "accept" means to receive willingly.'],
  ['where', 'wear', 'were', H, '"Where" refers to a location; "wear" means to have on clothing or erode.'],
  ['wear', 'where', 'ware', H, '"Wear" means to have on or erode; "where" refers to a place.'],
  ['week', 'weak', 'weeks', H, '"Week" is a seven-day period; "weak" means lacking strength.'],
  ['weeks', 'weaks', "week's", H, '"Weeks" is the plural of the seven-day period; "weak" means fragile.'],
  ['new', 'knew', 'newly', H, '"New" means recent or novel; "knew" is the past tense of "know."'],
  ['knew', 'new', 'known', H, '"Knew" is the past tense of "know"; "new" means recent.'],
  ['right', 'write', 'rite', H, '"Right" means correct, direction, or entitlement; "write" means to compose text.'],
  ['write', 'right', 'rite', H, '"Write" means to put words down; "right" means correct or a direction.'],
  ['scene', 'seen', 'scenic', H, '"Scene" is a setting or event; "seen" is the past participle of "see."'],
  ['steel', 'steal', 'steele', H, '"Steel" is the metal alloy; "steal" means to take unlawfully.'],
  ['wait', 'weight', 'waited', H, '"Wait" means to stay in expectation; "weight" measures heaviness.'],
  ['weight', 'wait', 'wieght', H, '"Weight" measures heaviness; "wait" means to pause or delay.'],
  ['patience', 'patients', 'patiance', H, '"Patience" is calm endurance; "patients" are people receiving medical care.'],
  ['patients', 'patience', 'pateints', H, '"Patients" are people receiving care; "patience" is calm endurance.'],
  ['bare', 'bear', 'bared', H, '"Bare" means uncovered or minimal; "bear" means to carry or refers to the animal.'],
  ['bear', 'bare', 'bore', H, '"Bear" means to carry or endure; "bare" means uncovered.'],
  ['plane', 'plain', 'plan', H, '"Plane" refers to an aircraft or flat surface; "plain" means simple or flat land.'],
  ['plain', 'plane', 'plaine', H, '"Plain" means clear, simple, or flat land; "plane" is an aircraft.'],
  ['hear', 'here', 'heard', H, '"Hear" means to perceive sound; "here" refers to this place.'],
  ['here', 'hear', 'heir', H, '"Here" indicates this location; "hear" means to perceive sound.'],
  ['its', "it's", "its'", P, '"Its" is the possessive pronoun; "it\'s" is a contraction meaning "it is" or "it has."'],
  ['were', 'where', "we're", H, '"Were" is the past tense of "are"; "where" asks about or refers to a place.'],
  ['whole', 'hole', 'wholly', H, '"Whole" means entire or complete; "hole" is an opening or gap.'],
  ['died', 'dyed', 'dead', H, '"Died" means stopped living; "dyed" means colored with dye.'],
  ['would', 'wood', 'woud', H, '"Would" is a verb expressing likelihood or condition; "wood" is timber.'],
  ['led', 'lead', 'leaded', G, 'The past tense of "lead" is "led"; "lead" (rhymes with "bed") is the metal.'],
  ["it's", 'its', "its'", P, '"It\'s" is a contraction of "it is" or "it has," requiring an apostrophe.'],
  ["they're", 'their', 'there', P, '"They\'re" is a contraction of "they are"; "their" is possessive.'],
  contraction("don't", 'do not', "doesn't"),
  contraction("won't", 'will not', "wouldn't"),
  contraction("can't", 'cannot', "ca'nt"),
  contraction("didn't", 'did not', "doesn't"),
  contraction("isn't", 'is not', "aren't"),
  contraction("aren't", 'are not', "isn't"),
  contraction("wasn't", 'was not', "weren't"),
  contraction("weren't", 'were not', "wasn't"),
  contraction("hasn't", 'has not', "haven't"),
  contraction("haven't", 'have not', "hasn't"),
  contraction("wouldn't", 'would not', "couldn't"),
  contraction("couldn't", 'could not', "wouldn't"),
];

const agreement = (sing: string, plural: string, participle: string, singAlt: string, pluralAlt: string, note?: string): Rule[] => [
  [`${sing} ${participle}`, `${plural} ${participle}`, singAlt, G, note ?? `A singular subject takes "${sing} ${participle}," not "${plural} ${participle}."`],
  [`${plural} ${participle}`, `${sing} ${participle}`, pluralAlt, G, note ?? `A plural subject takes "${plural} ${participle}," not "${sing} ${participle}."`],
];

const participle = (aux: string, right: string, wrong: string, otherAux: string): Rule => [
  `${aux} ${right}`, `${aux} ${wrong}`, `${otherAux} ${right}`, G, `After "${aux}," use the past participle "${right}" rather than "${wrong}."`,
];

const GRAMMAR_BIGRAMS: Rule[] = [
  ...agreement('has', 'have', 'been', 'has being', 'have being'),
  ...agreement('has', 'have', 'said', 'has saying', 'have saying'),
  ...agreement('has', 'have', 'announced', 'has announcing', 'have announcing'),
  ...agreement('has', 'have', 'warned', 'has warning', 'have warning'),
  ...agreement('has', 'have', 'become', 'has became', 'have became'),
  ...agreement('has', 'have', 'made', 'has making', 'have making'),
  ...agreement('has', 'have', 'reached', 'has reaching', 'have reaching'),
  ...agreement('has', 'have', 'built', 'has builded', 'have builded'),
  ...agreement('has', 'have', 'launched', 'has launching', 'have launching'),
  ...agreement('has', 'have', 'raised', 'has risen', 'have risen'),
  participle('has', 'begun', 'began', 'have'),
  participle('have', 'begun', 'began', 'has'),
  participle('has', 'grown', 'grew', 'have'),
  participle('have', 'grown', 'grew', 'has'),
  participle('has', 'shown', 'showed', 'have'),
  participle('have', 'shown', 'showed', 'has'),
  participle('has', 'fallen', 'fell', 'have'),
  participle('have', 'fallen', 'fell', 'has'),
  participle('has', 'led', 'lead', 'have'),
  participle('have', 'led', 'lead', 'has'),
  participle('has', 'taken', 'took', 'have'),
  participle('have', 'taken', 'took', 'has'),
  participle('has', 'chosen', 'chose', 'have'),
  participle('has', 'written', 'wrote', 'have'),
  ...agreement('is', 'are', 'expected', 'is expecting', 'are expecting'),
  ...agreement('is', 'are', 'being', 'is been', 'are been'),
  ...agreement('was', 'were', 'found', 'was finding', 'were finding'),
  ...agreement('was', 'were', 'reported', 'was reporting', 'were reporting'),
  ...agreement('is', 'are', 'facing', 'is faced', 'are faced'),
  ...agreement('is', 'are', 'rising', 'is raising', 'are raising'),
  ...agreement('is', 'are', 'likely', 'is like', 'are like'),
  ...agreement('was', 'were', 'killed', 'was killing', 'were killing'),
  ...agreement('was', 'were', 'arrested', 'was arresting', 'were arresting'),
  ['does not', 'do not', 'does no', G, 'A third-person singular subject requires "does not."'],
  ['do not', 'does not', 'do no', G, 'A plural subject requires "do not" rather than "does not."'],
];

const sp = (word: string, wrong: string, alt: string, explanation: string): Rule => [word, wrong, alt, S, explanation];

const SPELLING_RULES: Rule[] = [
  sp('government', 'goverment', 'governmant', '"Government" keeps the "n" from "govern" before "-ment."'),
  sp('officials', 'officals', 'ofificials', '"Officials" keeps the "i" before "-als."'),
  sp('million', 'milion', 'millon', '"Million" is spelled with a double "l."'),
  sp('millions', 'milions', 'millons', '"Millions" is spelled with a double "l."'),
  sp('billion', 'bilion', 'billon', '"Billion" is spelled with a double "l."'),
  sp('billions', 'bilions', 'billons', '"Billions" is spelled with a double "l."'),
  sp('researchers', 'reasearchers', 'reserchers', '"Researchers" starts with "re-" + "search."'),
  sp('scientists', 'scentists', 'sientists', '"Scientists" begins with "sci-" (from Latin "scientia").'),
  sp('separate', 'seperate', 'seperete', '"Separate" has "a" in the middle (sep-a-rate).'),
  sp('receive', 'recieve', 'receve', '"Receive" follows the rule "i before e, except after c."'),
  sp('received', 'recieved', 'receved', '"Received" follows "i before e, except after c."'),
  sp('environment', 'enviroment', 'environmant', '"Environment" keeps the "n" before "-ment."'),
  sp('international', 'internationl', 'internashional', '"International" ends in "-tional."'),
  sp('committee', 'commitee', 'comittee', '"Committee" doubles all three: double "m," double "t," double "e."'),
  sp('immediately', 'immediatly', 'imediately', '"Immediately" keeps the "e" before "-ly" and has a double "m."'),
  sp('necessary', 'neccessary', 'necesary', '"Necessary" has one "c" and a double "s."'),
  sp('unnecessary', 'unecessary', 'unneccessary', '"Unnecessary" combines "un-" + "necessary."'),
  sp('business', 'buisness', 'bussiness', '"Business" is spelled "busi-ness" (from "busy").'),
  sp('businesses', 'buisnesses', 'bussinesses', '"Businesses" is spelled "busi-nesses."'),
  sp('different', 'diffrent', 'diferent', '"Different" keeps the "e" after double "f" (dif-fer-ent).'),
  sp('foreign', 'foriegn', 'forein', '"Foreign" is an exception spelled with "e" before "i."'),
  sp('maintenance', 'maintainance', 'maintenence', '"Maintenance" uses "-ten-" rather than "-tain-."'),
  sp('occurred', 'occured', 'ocurred', '"Occurred" doubles both the "c" and the "r."'),
  sp('independent', 'independant', 'indepedent', '"Independent" ends in "-ent," not "-ant."'),
  sp('parliament', 'parliment', 'parlament', '"Parliament" includes the silent "a" after "i" (par-lia-ment).'),
  sp('satellite', 'sattelite', 'satelite', '"Satellite" has one "t" and a double "l."'),
  sp('development', 'developement', 'devlopment', '"Development" has no "e" between "p" and "-ment."'),
  sp('security', 'secruity', 'secuity', '"Security" is spelled "se-cur-i-ty."'),
  sp('president', 'presidant', 'presedent', '"President" ends in "-ent."'),
  sp('military', 'millitary', 'militery', '"Military" has a single "l" and ends in "-ary."'),
  sp('campaign', 'campain', 'campagne', '"Campaign" includes the silent "g" before "n."'),
  sp('evidence', 'evidance', 'evidense', '"Evidence" ends in "-ence."'),
  sp('according', 'acording', 'accordding', '"According" is spelled with a double "c."'),
  sp('authorities', 'authorites', 'authorties', '"Authorities" ends in "-ities."'),
  sp('following', 'folowing', 'followwing', '"Following" is spelled with a double "l."'),
  sp('community', 'comunity', 'communtiy', '"Community" has a double "m."'),
  sp('communities', 'comunities', 'communties', '"Communities" has a double "m."'),
  sp('agreement', 'agrement', 'agreemant', '"Agreement" keeps the double "e" from "agree."'),
  sp('financial', 'finacial', 'finantial', '"Financial" keeps the "n" before "-cial."'),
  sp('technology', 'tecnology', 'technolgy', '"Technology" keeps the "h" after "c" (tech-no-lo-gy).'),
  sp('companies', 'companys', 'compaines', 'Nouns ending in a consonant + "y" change "y" to "ies" ("companies").'),
  sp('emergency', 'emergancy', 'emargency', '"Emergency" is spelled with "-gen-" rather than "-gan-."'),
  sp('hospital', 'hospitel', 'hosptial', '"Hospital" ends in "-tal."'),
  sp('hospitals', 'hospitels', 'hosptials', '"Hospitals" ends in "-tals."'),
  sp('climate', 'climmate', 'climite', '"Climate" has a single "m" and ends in "-ate."'),
  sp('european', 'europian', 'europen', '"European" ends in "-ean," not "-ian."'),
  sp('american', 'amercian', 'amrican', '"American" is spelled "A-mer-i-can."'),
  sp('americans', 'amercians', 'amricans', '"Americans" is spelled "A-mer-i-cans."'),
  sp('political', 'politcal', 'polittical', '"Political" keeps the second "i" (po-lit-i-cal).'),
  sp('department', 'departmant', 'deparment', '"Department" keeps the "t" and ends in "-ment."'),
  sp('university', 'univeristy', 'univesity', '"University" is spelled "uni-ver-si-ty."'),
  sp('several', 'sevral', 'severel', '"Several" has three syllables: "sev-er-al."'),
  sp('already', 'allready', 'alredy', '"Already" drops one "l" from "all."'),
  sp('because', 'becuase', 'becouse', '"Because" is spelled "be-cause."'),
  sp('between', 'betwen', 'beetween', '"Between" has one "e" in "be-" and a double "e" in "-tween."'),
  sp('against', 'aginst', 'aganist', '"Against" is spelled "a-gain-st."'),
  sp('country', 'contry', 'countrey', '"Country" keeps the "u" after "o."'),
  sp('countries', 'contries', 'countrys', '"Countries" keeps the "u" and changes "y" to "ies."'),
  sp('without', 'wihtout', 'withot', '"Without" combines "with" + "out."'),
  sp('another', 'anoter', 'annother', '"Another" has one "n" and keeps the "h" in "other."'),
  sp('however', 'howver', 'howevr', '"However" combines "how" + "ever."'),
  sp('including', 'inclding', 'includeing', 'Drop the silent "e" in "include" before adding "-ing": "including."'),
  sp('expected', 'expeced', 'expectted', '"Expected" keeps the "t" from "expect."'),
  sp('announced', 'anounced', 'announsed', '"Announced" has a double "n" and ends in "-ced."'),
  sp('reported', 'repoted', 'reportted', '"Reported" keeps the "r" in "report" without doubling the "t."'),
  sp('released', 'relesed', 'releaced', '"Released" is spelled with "-ea-" and "s."'),
  sp('decision', 'desicion', 'decison', '"Decision" has "c" before "i" and "s" before "-ion."'),
  sp('decisions', 'desicions', 'decisons', '"Decisions" has "c" before "i" and "s" before "-ions."'),
  sp('possible', 'posible', 'possable', '"Possible" has a double "s" and ends in "-ible."'),
  sp('available', 'availble', 'availible', '"Available" ends in "-able" (a-vail-a-ble).'),
  sp('important', 'importent', 'improtant', '"Important" ends in "-ant," not "-ent."'),
  sp('national', 'natonal', 'nashional', '"National" keeps the "i" before "-onal."'),
  sp('economic', 'econmic', 'ecnomic', '"Economic" keeps the second "o" (e-co-nom-ic).'),
  sp('economy', 'econmy', 'ecomony', '"Economy" is spelled "e-con-o-my."'),
  sp('industry', 'industy', 'indusrty', '"Industry" keeps the "r" before "y."'),
  sp('services', 'servces', 'servises', '"Services" ends in "-ices."'),
  sp('students', 'studnts', 'stundents', '"Students" is spelled "stu-dents."'),
  sp('workers', 'wrokers', 'workres', '"Workers" is spelled "work-ers."'),
  sp('leaders', 'leders', 'leadders', '"Leaders" keeps "-ea-" from "lead."'),
  sp('markets', 'makets', 'marktes', '"Markets" keeps the "r" in "market."'),
  sp('system', 'sytem', 'systme', '"System" keeps the "s" before "t."'),
  sp('systems', 'sytems', 'systmes', '"Systems" keeps the "s" before "t."'),
  sp('global', 'gobal', 'globle', '"Global" ends in "-al."'),
  sp('policy', 'polcy', 'polisy', '"Policy" keeps the "i" and ends in "-cy."'),
  sp('health', 'helth', 'haelth', '"Health" keeps the "a" in "-ea-."'),
  sp('school', 'shcool', 'schol', '"School" starts with "sch-" and has a double "o."'),
  sp('schools', 'shcools', 'schols', '"Schools" starts with "sch-" and has a double "o."'),
  sp('quarter', 'quater', 'quartar', '"Quarter" keeps the first "r" (quar-ter).'),
  sp('publicly', 'publically', 'pubicly', 'Unlike most "-ic" adjectives, "publicly" adds "-ly" directly.'),
  sp('calendar', 'calender', 'calandar', '"Calendar" ends in "-ar."'),
  sp('eventually', 'eventualy', 'eventuallly', '"Eventually" doubles the "l" (eventual + -ly).'),
  sp('particularly', 'particulary', 'particuarly', '"Particularly" keeps "-lar-" before "-ly."'),
  sp('specifically', 'specificaly', 'speciffically', '"Specifically" adds "-ally" to "specific."'),
  sp('successfully', 'succesfully', 'sucessfully', '"Successfully" keeps double "c," double "s," and double "l."'),
  sp('accessible', 'accessable', 'acessible', '"Accessible" has double "c," double "s," and ends in "-ible."'),
  sp('essential', 'esential', 'essencial', '"Essential" has a double "s" and ends in "-tial."'),
  sp('crucial', 'crutial', 'crucal', '"Crucial" ends in "-cial."'),
  sp('emissions', 'emmisions', 'emisions', '"Emissions" has one "m" and a double "s."'),
  sp('challenge', 'chalenge', 'challange', '"Challenge" has a double "l" and ends in "-enge."'),
  sp('challenges', 'chalenges', 'challanges', '"Challenges" has a double "l" and ends in "-enges."'),
  sp('temporary', 'temperary', 'temprary', '"Temporary" is spelled "tem-po-rar-y."'),
  sp('temporarily', 'temperarily', 'temprarily', '"Temporarily" keeps the "o" after "p."'),
  sp('immigrant', 'imigrant', 'immigrent', '"Immigrant" has a double "m" and ends in "-ant."'),
  sp('immigrants', 'imigrants', 'immigrents', '"Immigrants" has a double "m" and ends in "-ants."'),
  sp('administration', 'adminstration', 'administartion', '"Administration" keeps the second "i" (ad-min-is-tra-tion).'),
  sp('significant', 'signficant', 'significiant', '"Significant" keeps the second "i" before "-ficant."'),
  sp('significantly', 'signficantly', 'significantely', '"Significantly" is spelled "sig-nif-i-cant-ly."'),
  sp('hundreds', 'hunderds', 'hundreads', '"Hundreds" is spelled "hun-dreds."'),
  sp('thousands', 'thousends', 'thosands', '"Thousands" ends in "-ands."'),
  sp('decades', 'deacdes', 'decads', '"Decades" ends in "-ades."'),
  sp('centuries', 'centurys', 'centures', '"Centuries" changes "y" to "ies."'),
  sp('cultural', 'cultual', 'cultrual', '"Cultural" keeps the "r" (cul-tur-al).'),
  sp('website', 'webiste', 'webside', '"Website" combines "web" + "site."'),
  sp('collection', 'colection', 'collecion', '"Collection" has a double "l."'),
  sp('customers', 'costumers', 'customres', '"Customers" buy goods; "costumers" make costumes.'),
  sp('inequality', 'ineqaulity', 'inequalty', '"Inequality" keeps "-qual-i-ty."'),
  sp('everyone', 'evryone', 'everyon', '"Everyone" combines "every" + "one."'),
  sp('delivered', 'deliverd', 'delievered', '"Delivered" is spelled "de-liv-ered."'),
  sp('warming', 'wamring', 'warnming', '"Warming" is spelled "warm-ing."'),
  sp('definitely', 'definately', 'definitly', '"Definitely" comes from "finite" — no "a."'),
  sp('beginning', 'begining', 'beginnig', '"Beginning" doubles the "n" before "-ing."'),
  sp('believe', 'beleive', 'belive', '"Believe" follows "i before e."'),
  sp('environmental', 'enviromental', 'environmentel', '"Environmental" keeps the "n" before "-ment."'),
  sp('recommended', 'recomended', 'reccommended', '"Recommended" has one "c" and a double "m."'),
  sp('withdrawal', 'withdrawl', 'withdrawel', '"Withdrawal" ends in "-wal."'),
  sp('occasionally', 'occasionaly', 'ocasionally', '"Occasionally" has double "c," one "s," and double "l."'),
  sp('tomorrow', 'tommorow', 'tomorow', '"Tomorrow" has one "m" and a double "r."'),
];

/** Verbs whose form fixes the subject's number; swapping them breaks agreement. */
const AGREEMENT_RULES: Rule[] = [
  ['says', 'say', 'sayed', G, 'A singular subject takes "says"; "say" goes with plural subjects.'],
  ['has', 'have', 'haves', G, 'A singular subject takes "has"; "have" goes with plural subjects.'],
  ['have', 'has', 'haves', G, 'This subject is plural (or follows a helper verb like "would"), so it takes "have," not "has."'],
  ['does', 'do', 'dose', G, 'A singular subject takes "does"; "do" goes with plural subjects.'],
];

const byOriginal = (rules: Rule[]) => new Map(rules.map((r) => [r[0], r]));
const HOMOPHONES = byOriginal(HOMOPHONE_RULES);
const SPELLINGS = byOriginal(SPELLING_RULES);
const AGREEMENTS = byOriginal(AGREEMENT_RULES);

const CONTRACTION_BASES = new Set(['that', 'what', 'there', 'here', 'who', 'he', 'she', 'it', 'let', 'how', 'where', 'when']);

const capFirst = (w: string, cap: boolean) => (cap && w ? w[0].toUpperCase() + w.slice(1) : w);

interface Candidate {
  start: number;
  end: number;
  spec: ErrorSpec;
  /** Mechanical rules that could repeat many times; at most one per family per story. */
  family?: 'possessive' | 'semicolon' | 'article' | 'to' | 'agreement';
}

/**
 * Picks 4–5 well-spaced, verifiable errors for [summary], aiming for the ~70/30
 * context-heavy vs. spelling mix. Returns null if not enough candidates exist.
 */
export function pickErrors(summary: string, seedKey: string): ErrorSpec[] | null {
  const raw = tokenize(summary);
  const stripped = raw.map(stripOuterPunct);
  const counts = new Map<string, number>();
  stripped.forEach((w) => counts.set(w.toLowerCase(), (counts.get(w.toLowerCase()) ?? 0) + 1));
  // Case-insensitive, so "Researchers" and "researchers" never both become errors.
  const unique = (w: string) => counts.get(w.toLowerCase()) === 1;
  const sentenceStart = (idx: number) => idx === 0 || /[.!?]["”]?$/.test(raw[idx - 1]);

  const candidates: Candidate[] = [];
  const add = (start: number, end: number, spec: ErrorSpec, family?: Candidate['family']) => {
    const opts = new Set([spec.originalPhrase, ...spec.distractors]);
    if (opts.size !== 3 || spec.originalPhrase === spec.corruptedPhrase) return;
    const matches = findMatches(raw, tokenize(spec.originalPhrase), spec.errorType === 'PUNCTUATION');
    if (matches.length !== 1 || matches[0].start !== start) return;
    candidates.push({ start, end, spec, family });
  };
  const fromRule = (rule: Rule, original: string, cap: boolean): ErrorSpec => ({
    originalPhrase: original,
    corruptedPhrase: capFirst(rule[1], cap),
    errorType: rule[3],
    distractors: [capFirst(rule[1], cap), capFirst(rule[2], cap)],
    explanation: rule[4],
  });

  raw.forEach((_, idx) => {
    const w = stripped[idx];
    if (!w || !unique(w)) return;
    const lower = w.toLowerCase();
    const cap = w[0] !== w[0].toLowerCase();

    // 1. Homophones & contractions (skip capitalized proper nouns mid-sentence, e.g. "Bear Stearns").
    const h = HOMOPHONES.get(lower);
    if (h && (!cap || sentenceStart(idx))) add(idx, idx, fromRule(h, w, cap));

    const agr = AGREEMENTS.get(lower);
    if (agr && !cap) add(idx, idx, fromRule(agr, w, cap), 'agreement');

    // 2. Singular possessive apostrophes ("city's" → "citys").
    if (!h && w.length >= 5 && w.endsWith("'s") && /^[A-Za-z]+$/.test(w.slice(0, -2))) {
      const base = w.slice(0, -2);
      if (!CONTRACTION_BASES.has(base.toLowerCase())) {
        add(idx, idx, {
          originalPhrase: w,
          corruptedPhrase: `${base}s`,
          errorType: 'PUNCTUATION',
          distractors: [`${base}s`, `${base}s'`],
          explanation: `The possessive "${w}" needs an apostrophe before the "s"; "${base}s" is just a plural.`,
        }, 'possessive');
      }
    }

    // 5. Spelling slips.
    const s = SPELLINGS.get(lower);
    if (s && (!cap || sentenceStart(idx) || ['european', 'american', 'americans'].includes(lower))) {
      add(idx, idx, { ...fromRule(s, w, cap), errorType: 'SPELLING' });
    }
  });

  // 3. Comma before a coordinating conjunction → semicolon.
  for (let i = 0; i < raw.length - 1; i++) {
    const w1 = raw[i];
    const w2 = raw[i + 1];
    if (/^[A-Za-z]{3,},$/.test(w1) && (w2 === 'but' || w2 === 'yet' || w2 === 'so')) {
      const bare = w1.slice(0, -1);
      add(i, i + 1, {
        originalPhrase: `${w1} ${w2}`,
        corruptedPhrase: `${bare}; ${w2}`,
        errorType: 'PUNCTUATION',
        distractors: [`${bare}; ${w2}`, `${bare} ${w2}`],
        explanation: `Use a comma—not a semicolon—before "${w2}" when it links two independent clauses.`,
      }, 'semicolon');
    }
  }

  // 3b. Article agreement ("an increase" → "a increase") and to/too, on unique bigrams.
  const bigramCount = (i: number) =>
    raw.reduce((n, _, k) => n + (k < raw.length - 1 && raw[k] === raw[i] && raw[k + 1] === raw[i + 1] ? 1 : 0), 0);
  for (let i = 0; i < raw.length - 1; i++) {
    const [w1, w2] = [raw[i], raw[i + 1]];
    if (!/^[a-z]+[,.;:]?$/i.test(w2) || bigramCount(i) !== 1) continue;
    const next = stripOuterPunct(w2);
    if (w1 === 'an' && /^[aeio]/i.test(next)) {
      add(i, i + 1, {
        originalPhrase: `an ${next}`,
        corruptedPhrase: `a ${next}`,
        errorType: 'GRAMMAR',
        distractors: [`a ${next}`, `and ${next}`],
        explanation: `Use "an" before a vowel sound: "an ${next}."`,
      }, 'article');
    } else if (w1 === 'a' && /^[bcdfgjklmnpqrstvwxz][a-z]/.test(next)) {
      add(i, i + 1, {
        originalPhrase: `a ${next}`,
        corruptedPhrase: `an ${next}`,
        errorType: 'GRAMMAR',
        distractors: [`an ${next}`, `and ${next}`],
        explanation: `Use "a" before a consonant sound: "a ${next}."`,
      }, 'article');
    } else if (w1 === 'to' && /^[a-z]{3,}$/.test(next)) {
      add(i, i + 1, {
        originalPhrase: `to ${next}`,
        corruptedPhrase: `too ${next}`,
        errorType: 'HOMOPHONE',
        distractors: [`too ${next}`, `two ${next}`],
        explanation: '"To" introduces a verb or a direction; "too" means "also" or "excessively."',
      }, 'to');
    }
  }

  // 4. Grammar bigrams (agreement & past participles).
  for (const rule of GRAMMAR_BIGRAMS) {
    const [a, b] = rule[0].split(' ');
    const hits: number[] = [];
    for (let i = 0; i < raw.length - 1; i++) {
      if (stripped[i].toLowerCase() === a && stripped[i + 1].toLowerCase() === b) hits.push(i);
    }
    if (hits.length !== 1) continue;
    const i = hits[0];
    if (raw[i] !== stripped[i]) continue;
    const cap = stripped[i][0] !== stripped[i][0].toLowerCase();
    add(i, i + 1, fromRule(rule, `${stripped[i]} ${stripped[i + 1]}`, cap));
  }

  const rng = seededRandom(hashString(seedKey));
  // a/an and to/too are so common they would appear in every story; use them only as fillers.
  const isFiller = (c: Candidate) => c.family === 'article' || c.family === 'to';
  const context = shuffled(candidates.filter((c) => ERROR_TYPES[c.spec.errorType].contextHeavy), rng);
  const contextPool = context.filter((c) => !isFiller(c));
  const fillerPool = context.filter(isFiller);
  const spellingPool = shuffled(candidates.filter((c) => !ERROR_TYPES[c.spec.errorType].contextHeavy), rng);
  const chosen: Candidate[] = [];
  const canAdd = (c: Candidate, gap: number) =>
    !(c.family && chosen.some((e) => e.family === c.family)) &&
    chosen.every(
      (e) =>
        (c.end < e.start || c.start > e.end) &&
        Math.abs(c.start - e.start) >= gap &&
        e.spec.originalPhrase.toLowerCase() !== c.spec.originalPhrase.toLowerCase(),
    );

  for (const type of ['HOMOPHONE', 'GRAMMAR', 'PUNCTUATION', 'HOMOPHONE'] as ErrorType[]) {
    if (chosen.length >= 4) break;
    const pick = contextPool.find((c) => c.spec.errorType === type && !chosen.includes(c) && canAdd(c, 6));
    if (pick) chosen.push(pick);
  }
  for (const c of contextPool) {
    if (chosen.length >= 4) break;
    if (!chosen.includes(c) && canAdd(c, 5)) chosen.push(c);
  }
  for (const c of fillerPool) {
    if (chosen.length >= 3) break;
    if (canAdd(c, 5)) chosen.push(c);
  }
  // Keep the ~70/30 mix: at most 2 spelling slips, unless more are needed to reach the 4-error minimum.
  const spellingCount = () => chosen.filter((c) => !ERROR_TYPES[c.spec.errorType].contextHeavy).length;
  for (const gap of [5, 3]) {
    for (const c of spellingPool) {
      if (chosen.length >= 5 || (spellingCount() >= 2 && chosen.length >= 4)) break;
      if (!chosen.includes(c) && canAdd(c, gap)) chosen.push(c);
    }
  }

  return chosen.length >= 4 ? chosen.map((c) => c.spec) : null;
}

export interface ArticleInput {
  id: string;
  headline: string;
  category: PuzzleDefinition['category'];
  sourceName: string;
  sourceUrl: string;
  playDate: string;
  cleanSummary: string;
  summarySource: 'ai' | 'extract';
}

export function buildPuzzle(article: ArticleInput, number: number, bonusQuestion: BonusQuestion): CompiledPuzzle | null {
  const errors = pickErrors(article.cleanSummary, article.id);
  if (!errors) return null;
  try {
    return compile({ ...article, number, errors, bonusQuestion });
  } catch {
    return null;
  }
}
