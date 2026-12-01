package lt.kodari.pasiekimai;

import java.util.HashMap;
import java.util.Map;

public final class AchievementTranslations {

    private static final Map<String, String[]> TRANSLATIONS = new HashMap<>();

    static {
        add("story/root", "Nuotykių pradžia", "Įeik į pasaulį ir pradėk savo išlikimo kelionę.");
        add("story/mine_stone", "Akmens amžius", "Iškask akmenį naudodamas medinį arba geresnį įrankį.");
        add("story/upgrade_tools", "Patobulinti įrankiai", "Pasigamink akmeninį kirtiklį.");
        add("story/smelt_iron", "Geležies amžius", "Išlydyk geležies rūdą krosnyje.");
        add("story/obtain_armor", "Apsirenk", "Pasigamink ir užsidėk geležinius šarvus.");
        add("story/obtain_iron", "Geležies paieškos", "Gauk geležies luitą.");
        add("story/lava_bucket", "Karštas daiktas", "Pasiimk lavos į kibirą.");
        add("story/iron_tools", "Geležiniai įrankiai", "Pasigamink visus pagrindinius geležinius įrankius.");
        add("story/deflect_arrow", "Atmušta strėlė", "Skydu atmušk skeleto paleistą strėlę.");
        add("story/form_obsidian", "Ledo kibiro iššūkis", "Gauk obsidianą.");
        add("story/mine_diamond", "Deimantai!", "Iškask deimantą.");
        add("story/enter_the_nether", "Turime eiti giliau", "Sukurk ir įeik į Netherio portalą.");
        add("story/shiny_gear", "Blizganti įranga", "Užsidėk bet kokį deimantinį šarvą.");
        add("story/enchant_item", "Užburk", "Užburk daiktą prie užkerėjimų stalo.");
        add("story/cure_zombie_villager", "Daktaras zombis", "Išgydyk zombį kaimietį.");
        add("story/follow_ender_eye", "Sek akį", "Sek Enderio akies kryptimi.");
        add("story/enter_the_end", "Įeik į Pabaigą", "Įeik į Endo dimensiją.");

        add("nether/root", "Netheris", "Įeik į Netherio dimensiją.");
        add("nether/return_to_sender", "Grąžinimas siuntėjui", "Atmušk ghasto ugnies kamuolį ir juo nukauk ghastą.");
        add("nether/find_bastion", "Kiaulės ir griuvėsiai", "Surask bastiono liekanas.");
        add("nether/obtain_ancient_debris", "Paslėpta gelmėse", "Iškask senovės nuolaužą.");
        add("nether/fast_travel", "Greita kelionė", "Naudok Netherio portalą, kad nukeliautum bent 7 kilometrus Pasaulyje.");
        add("nether/find_fortress", "Baisioji tvirtovė", "Surask Netherio tvirtovę.");
        add("nether/uneasy_alliance", "Nerami sąjunga", "Išgelbėk ghastą iš Netherio ir saugiai nuvežk jį į Pasaulį.");
        add("nether/loot_bastion", "Iššvaistyti likučiai", "Išplėšk skrynią bastiono liekanose.");
        add("nether/use_lodestone", "Kelionės akmuo", "Naudok kompasą su lodestone akmeniu.");
        add("nether/charge_respawn_anchor", "Kas čia galėtų nutikti?", "Įkrauk respawn inkarą.");
        add("nether/ride_strider", "Ši valtis turi kojas", "Jok strideriu ant lavos ežero.");
        add("nether/explore_nether", "Netherio turistas", "Aplankyk visas Netherio biomų rūšis.");
        add("nether/netherite_armor", "Uždenkite mane nuolaužomis", "Užsidėk visus netherito šarvus.");
        add("nether/get_wither_skull", "Kaukolės šiurpas", "Gauk wither skeleto kaukolę.");
        add("nether/summon_wither", "Atnešk pabaigą", "Iškviesk Witherį.");
        add("nether/all_potions", "Vietinis alaus darytojas", "Išgerk visų rūšių gėrimus.");
        add("nether/create_beacon", "Švyturys", "Sukurk ir pastatyk švyturį.");
        add("nether/all_effects", "Ar tu gali tai padaryti?", "Vienu metu turėk visus įmanomus efektus.");
        add("nether/create_full_beacon", "Švyturys iki galo", "Pastatyk pilnai sukonstruotą švyturį.");
        add("nether/bring_home_brew", "Atnešk namo alaus", "Parsinešk Netherio gėrimą į Pasaulį.");
        add("nether/this_boat_has_legs", "Ši valtis turi kojas", "Jok strideriu naudodamas iškreiptą grybą ant meškerės.");
        add("nether/war_pigs", "Karo kiaulės", "Išplėšk retą lobį iš bastiono liekanų skrynios.");
        add("nether/oh_shiny", "O, kaip blizga!", "Atitrauk pigliną auksiniu daiktu.");
        add("nether/cover_me_in_debris", "Uždenkite mane nuolaužomis", "Užsidėk pilną netherito šarvų komplektą.");

        add("end/root", "Pabaiga?", "Įeik į Endo dimensiją.");
        add("end/dragon_egg", "Kita karta", "Gauk drakono kiaušinį.");
        add("end/enter_end_gateway", "Toli, toli", "Įeik į Endo vartus.");
        add("end/respawn_dragon", "Atgaivink pabaigą", "Atgaivink Endo drakoną.");
        add("end/dragon_breath", "Reikia mėtų", "Surink drakono kvėpavimą į buteliuką.");
        add("end/find_end_city", "Dangaus miestas", "Surask Endo miestą.");
        add("end/levitate", "Nežemiškai aukštai", "Levitacijos efektu pakilk bent 50 blokų.");
        add("end/kill_dragon", "Atlaisvink pabaigą", "Nugalėk Endo drakoną.");

        add("adventure/root", "Nuotykiai", "Atrask pasaulį, kovok ir įveik iššūkius.");
        add("adventure/voluntary_exile", "Savanoriška tremtis", "Nugalėk reidą pradėjusį reidų vadą.");
        add("adventure/kill_a_mob", "Monstrų medžiotojas", "Nukauk bet kokį priešišką padarą.");
        add("adventure/trade", "Gera kaina", "Sėkmingai išmainyk daiktą su kaimiečiu.");
        add("adventure/ol_betsy", "Senoji Betsė", "Nukauk padarą naudodamas arbaletą.");
        add("adventure/sleep_in_bed", "Saldi svajonė", "Miegok lovoje ir nustatyk atgimimo vietą.");
        add("adventure/hero_of_the_village", "Kaimo didvyris", "Laimėk reidą ir tapk kaimo didvyriu.");
        add("adventure/honey_block_slide", "Lipnus nusileidimas", "Nuslysk medaus bloku.");
        add("adventure/throw_trident", "Ne visai aštuoniolika", "Nukauk padarą tridančiu.");
        add("adventure/shoot_arrow", "Taiklus šūvis", "Nukauk padarą lanku arba arbaletu.");
        add("adventure/spyglass_at_parrot", "Ar tai papūga?", "Pažvelk į papūgą pro žiūroną.");
        add("adventure/summon_iron_golem", "Pagalba iš geležies", "Sukurk geležinį golemą.");
        add("adventure/adventuring_time", "Nuotykių metas", "Aplankyk visus pasaulio biomus.");
        add("adventure/whos_the_pillager_now", "Kas dabar plėšikas?", "Nukauk plėšiką jo paties arbaletu.");
        add("adventure/arbalistic", "Arbalistinis", "Vienu arbaleto šūviu nukauk penkis skirtingus padarus.");
        add("adventure/two_birds_one_arrow", "Du paukščiai vienu šūviu", "Vienu arbaleto šūviu nukauk du phantoms.");
        add("adventure/very_very_frightening", "Labai labai baugu", "Žaibolaidžiu trenk žaibą kaimiečiui.");
        add("adventure/sniper_duel", "Snaiperių dvikova", "Nukauk skeletą iš bent 50 blokų atstumo.");
        add("adventure/bullseye", "Į dešimtuką", "Iš bent 30 blokų pataikyk į taikinio centrą.");
        add("adventure/surge_protector", "Apsauga nuo žaibo", "Apsaugok kaimietį nuo žaibo naudodamas žaibolaidį.");
        add("adventure/surprise_hero", "Siurprizas herojui", "Nukauk reido vadą, neįsitraukdamas į reidą.");
        add("adventure/kill_mob_near_sculk_catalyst", "Sculk energija", "Nukauk padarą šalia sculk katalizatoriaus.");
        add("adventure/avoid_vibration", "Tylus žingsnis", "Nueik šalia sculk sensoriaus jo nesuaktyvinęs.");
        add("adventure/play_jukebox_in_meadows", "Muzika pievose", "Paleisk muzikos diską pievų biome.");
        add("adventure/lightning_rod_with_villager_no_fire", "Apsaugos nuo žaibo priemonė", "Žaibolaidžiu apsaugok kaimietį nuo žaibo.");
        add("adventure/trim_with_any_armor_pattern", "Stilingas šarvas", "Papuošk šarvą bet kokiu šarvų raštu.");
        add("adventure/trim_with_all_exclusive_armor_patterns", "Visi raštai", "Papuošk šarvus visais išskirtiniais šarvų raštais.");
        add("adventure/craft_a_new_look", "Naujas įvaizdis", "Papuošk šarvą kalvėje naudodamas šarvų raštą.");
        add("adventure/lighten_up", "Apšviesk kelią", "Naudok kirvį, kad pašalintum vašką nuo varinio žibinto.");
        add("adventure/under_lock_and_key", "Po užraktu ir raktu", "Atidaryk užrakintą vaultą su tinkamu raktu.");
        add("adventure/revaulting", "Dar vienas lobis", "Atidaryk vaultą, kuris jau buvo atidarytas kito žaidėjo.");
        add("adventure/blowback", "Atatranka", "Nukauk Breeze naudodamas jo paties vėjo užtaisą.");
        add("adventure/who_needs_rockets", "Kam tie fejerverkai?", "Naudok fejerverkus, kad pakiltum su elytromis.");
        add("adventure/heart_transplanter", "Širdies persodinimas", "Perkelk dekoruotą širdies formos puodą naudodamas tinkamą įrankį.");
        add("adventure/brush_armadillo", "Švelnus prisilietimas", "Nušukuok šarvuotį šepečiu.");
        add("adventure/salvage_sherd", "Vertingas radinys", "Iš archeologinio bloko iškask keramikos šukę naudodamas šepetį.");
        add("adventure/crafters_crafting_crafters", "Kūrėjų kūrėjai", "Naudok crafterius, kad vienas crafteris pagamintų kitą.");
        add("adventure/minecraft_trials", "Išbandymų rūmai", "Įeik į išbandymų rūmus.");
        add("adventure/overoverkill", "Per daug jėgos", "Vienu smūgiu padaryk bent 50 žalos.");

        add("husbandry/root", "Gyvulininkystė", "Pasirūpink gyvūnais ir augalais.");
        add("husbandry/safely_harvest_honey", "Saugus medaus derlius", "Surink medų iš avilio nesupykdęs bičių.");
        add("husbandry/breed_an_animal", "Meilė sklinda ore", "Sėkmingai suporuok bet kuriuos du gyvūnus.");
        add("husbandry/allay_deliver_item_to_player", "Draugiškas pasiuntinys", "Duok allay daiktą ir leisk jam parnešti tokį patį daiktą.");
        add("husbandry/allay_deliver_cake_to_note_block", "Draugas muzikantas", "Leisk allay pristatyti pyragą prie natų bloko.");
        add("husbandry/tame_an_animal", "Draugas žmogui", "Prisijaukink gyvūną.");
        add("husbandry/fishy_business", "Žuvingas reikalas", "Pagauk žuvį.");
        add("husbandry/silk_touch_nest", "Bitės namai", "Pasiimk bičių lizdą su bitėmis naudodamas Silk Touch.");
        add("husbandry/bred_all_animals", "Subalansuota mityba", "Sėkmingai suporuok visų rūšių gyvūnus.");
        add("husbandry/complete_catalogue", "Katinų katalogas", "Prisijaukink visas kačių rūšis.");
        add("husbandry/tadpole_in_a_bucket", "Mažytė varlė", "Pasiimk buožgalvį į kibirą.");
        add("husbandry/obtain_sniffer_egg", "Užuosk praeitį", "Gauk snifferio kiaušinį.");
        add("husbandry/feed_snifflet", "Maža nosytė", "Pamaitink sniferiuką.");
        add("husbandry/plant_any_sniffer_seed", "Sėja iš praeities", "Pasėk bet kurią snifferio sėklą.");
        add("husbandry/ride_a_boat_with_a_goat", "Ožka valtyje", "Plauk valtimi kartu su ožka.");
        add("husbandry/make_a_sign_glow", "Švytintis ženklas", "Apšviesk ženklą švytinčiu rašalo maišeliu.");
        add("husbandry/axolotl_in_a_bucket", "Pati mieliausia plėšrūnė", "Pasiimk aksolotlį į kibirą.");
        add("husbandry/obtain_netherite_hoe", "Rimtas įsipareigojimas", "Pasigamink netherito kaplį.");
        add("husbandry/balanced_diet", "Subalansuota mityba", "Suvalgyk visų rūšių maistą.");
        add("husbandry/plant_seed", "Sėjos metas", "Pasėk bet kurią sėklą.");
        add("husbandry/froglights", "Šviesūs varlių prisiminimai", "Gauk visų trijų rūšių froglight blokus.");
        add("husbandry/leash_all_frogs", "Atsargiai, trapu", "Pririšk visas varlių rūšis.");
        add("husbandry/wax_on", "Vaškas užteptas", "Užtepk vaško ant vario bloko.");
        add("husbandry/wax_off", "Vaškas nuvalytas", "Nuvalyk vašką nuo vario bloko.");
        add("husbandry/repair_wolf_armor", "Vilko priežiūra", "Pamaitink vilką, kad pataisytum jo šarvus.");
        add("husbandry/remove_wolf_armor", "Be šarvų", "Nuimk šarvuoto vilko šarvus naudodamas žirkles.");
        add("husbandry/scrape_wolf_armor", "Nublizgintas šarvas", "Nuvalyk vilko šarvų oksidaciją.");
        add("husbandry/whole_bundle", "Pilnas ryšulys", "Ryšulyje turėk po vieną kiekvienos rūšies daiktą.");
    }

    private AchievementTranslations() {
    }

    private static void add(String key, String title, String description) {
        TRANSLATIONS.put(key, new String[]{title, description});
    }

    public static String title(String key, String fallback) {
        String[] translation = TRANSLATIONS.get(localKey(key));
        return translation == null ? fallback : translation[0];
    }

    public static String description(String key, String fallback) {
        String[] translation = TRANSLATIONS.get(localKey(key));
        return translation == null ? fallback : translation[1];
    }

    private static String localKey(String key) {
        return key.startsWith("minecraft:")
                ? key.substring("minecraft:".length())
                : key;
    }
}