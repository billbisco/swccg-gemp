package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.function.Function;

import static org.junit.Assert.assertEquals;

/**
 * Decipher cards that showed other words than the picture of the card although they play the same (docs/legacy-versions.md
 * "Text states"). The printed words are kept, misprints too ("transfered", "When and player", "may plays", "amd", "with with").
 * An errata card has the words of its own picture (1_53 "Dejarik of", 1_216 "governors", 2_124 "embed").
 * Same kind of table as {@link BaseCardPrintTests}. How each card plays is tested in its own class.
 */
public class PrintedWordsTests {
    private static final String[][] LORE = {
            {"1_18", "Representative of armored mining/demolition droids. Converted for military duty. Sets and defuses mines and explosives. LIN-V8K was refurbished by Jawas."},
            {"1_27", "Lt. Wenton Chan, from Corulag, is typical of the raw pilots who volunteer for dangerous duty in the Rebellion. Few have Academy training. Most learn piloting on skyhoppers."},
            {"1_53", "Dejarik of venomous swamp creature from Noe'ha'on. Keen senses of smell and vision. Dangerous hunter. Lays eggs - hundreds of ravenously hungry hatchlings."},
            {"1_80", "Overcrowding in heavy fire zones increases chances of accidently shooting one's own comrades. Stormtroopers never let accuracy get in the way of victory."},
            {"1_170", "Elite soldiers trained in combat techniques and weapons skills. Trooper Devin Cant augmented security personnel guarding Princess Leia in Detention Block AA-23."},
            {"1_173", "Pilot DS-61-2. Vader's left wingman. Flies Black 2. Specially trained pilot held in reserve for missions with Vader. Nicknamed 'Mauler Mithel.'"},
            {"1_174", "Pilot DS-61-3. Vader's right wingman. Flies Black 3. Reputation for ferocity in combat. Corellian pilot with excellent skills. Nicknamed 'Backstabber.'"},
            {"1_187", "Female H'nemthe, a species whose females ritually kill their mates. Stranded on Tatooine due to questionable passage tax. Razor-sharp tongue. M'iiyoom means, 'nightlily'."},
            {"1_192", "Typical of old model astromechs still used on capital starships and large freighters. Has armored Mark II reactor drone shell. R1-G4 was abandoned after owner was captured."},
            {"1_206", "Standard-issue Imperial equipment with full survival and encampment gear, storage, plus ammunition and food for an extended deployment. Makes each trooper self-sufficient."},
            {"1_216", "'The regional governors now have direct control over their territories. Fear will keep the local systems in line. Fear of this battle station.'"},
            {"1_239", "Imperial leaders are ruthlessly effective when working together. Tarkin, Motti amd Tagge presented a deadly combination as they plotted to, 'crush the Rebellion.'"},
            {"1_243", "A Givin pilot who can seal his joints to withstand the vacuum of space. Makes slaving and spice runs to Kala'uun. Has made many special modifications to his ship, the Hinthra."},
            {"1_258", "Though generally deployed in squads, all Imperial warriors are trained in close combat techniques and have a reputation for ferocity when cornered."},
            {"1_260", "A ruthless ruler of the Outer Rim Territories, Grand Moff Tarkin used the Death Star to destroy Alderaan, creating the doctrine of rule by fear."},
            {"1_261", "Immense Ranat scavenger from Aralia. Slyly spies for anyone willing to pay his price. Outcast. Works as laborer for Hrchek, the Saurin droid trader."},
            {"1_264", "Darth Vader often used physical means of 'persuasion' to gain information. Captain Antilles of Tantive IV chose to die rather than reveal the location of the stolen Death Star plans."},
            {"2_1", "Unut Poll is a typical male Arcona. Unlike many other Arconas, he has avoided salt. Scout known to cooperate with Alliance operatives."},
            {"2_25", "Among the various special devices on droids like R2 units are gas-based fire extinguishers. Effective against electrical fires and can cause confusion during battles."},
            {"2_77", "Hand-crafted weapon of choice among Wookiees. Fires explosive 'quarrels' (which look like blaster bolts). Requires great strength to use. Extra ammo carried on bandoliers."},
            {"2_94", "Bith mercenary. Male back-up Kloo Horn player in Figrin D'an's band. Only musician, besides Doikk, who has not lost ownership of his instrument to Figrin."},
            {"2_109", "Multi-armed maintenence droid fiercely loyal to the Empire. Specializes in extending effective operational life of Imperial resources. Nicknamed for an insect from Eriadu."},
            {"2_124", "Imperial slicers embed a secret command in a droid's primary performance banks. A predetermined trigger causes a power overload, destroying the droid and anything nearby."},
            {"2_153", "Imperial strategy relies on quantity over quality. Although many of their pilots have low motivation, this is compensated for by 'wolfpack' group tactics."},
            {"2_159", "Built from scavenged parts, Jawa blasters are not required to adhere to any design standards. An etching on the stock warns 'datinni greb zroom.'"},
            {"3_2", "An expert Scout originally from Kal'Shebbol in the Kathol sector. Served with Bren Derlin for many years. Patrols the outer perimeter of Echo Base."},
            {"3_69", "Modified Incom T-47 airspeeder. Enclosed. Adapted to the cold by installation of repulsor coil heaters. Rebels typically nickname converted speeders after the intended environment."},
            {"3_80", "BlasTech Ax-108 'Ground Buzzer' blaster cannon. Designed to drop from a concealed gun pod on a starship. Targets using proximity motion sensors. Has 360° firing arc."},
            {"3_122", "Snowspeeders move much faster than AT-AT cannons can track, but, if approaching on a poor attack vector, the snowspeeder is at the mercy of a well-trained AT-AT gunner."},
            {"5_21", "Imperial recruits are repeatedly assured that small cracks between the plates of their armor pose little risk from baster fire. Their first day of battle often tells a different story."},
            {"5_54", "'Aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa...'"},
            {"5_109", "Contains wrist lasers, rocket dart launchers, a flame projector, a projectable grappling hook, a concussion grenade launcher, four kinds of sensors and a broad band antenna."},
            {"5_155", "Oouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioouioo-"},
            {"6_16", "Wol Cabasshite. Immobile. Species evolved from parasites. Mistakenly left in Jabba's palace. No one suspects his intelligence. Often tries to lick passersby."},
            {"6_20", "Good natured, optimistic herders from Ithor. Plant trees and reforest areas. Sided with the Rebellion at great risk to their home planet."},
            {"6_48", "Large, froglike creature often used by Jawas and other Tatooine denizens as guards. Keeps raiding parties and other unwelcome guests at bay."},
            {"6_60", "'He says that our instructions are to give it only to Jabba himself. I'm terribly sorry. I'm afraid he's ever so stubborn about these sort of things.'"},
            {"6_94", "Aqualish originate from Ando. Continually at war. Reached the stars by eliminating the crew of the first ship that landed on their planet. Often seen on Cloud City."},
            {"6_96", "Male Klatooinian in charge of Jabba's repulsorpool. Sold into slavery and won by Jabba in sabacc. Responsible for maintenance and supplies for Jabba's vehicles."},
            {"6_117", "Kajain'sa'Nikto. Fiercely loyal to Jabba. Stands guard over the sail barge during the Hutt's many trips into Mos Eisley."},
            {"6_124", "Instigator of several Sand People raids on Tatooine. Keeps the Tusken Raiders well supplied so they can keep the local authorities distracted from Jabba's activities."},
            {"6_132", "Patient and quiet. Jabba uses many of his Weequay henchmen as assassins. Use womp rats for target practice during religious ceremonies."},
            {"8_19", "Scout who served under General Veers' command. Defected and was recruited for General Madine's commando organization. Works closely with Colonel Cracken."},
            {"12_1", "Captain of the Radiant VII. Has gained her rank through consistently excellent performance, and has one of the finest service records of all Republic officers."},
            {"14_17", "Became a member of Bravo Flight after embarrassing himself in front of Amidala as a guard. Has redeemed himself by becoming an expert in defensive aviation tactics."},
            {"14_70", "Infantry battle droid programmed with anti-Jedi combat tactics by the blockade flagship. Was to begin uploading his program to the rest of his unit when the Jedi escaped."},
            {"14_100", "Used to monitor and record events inside the Galactic Senate. Hovercams are required to be present in every Senate session, a law Senator Palpatine opposed."},
            {"14_129", "Standard weapon equipped on a Single Trooper Aerial Platform. STAP blaster cannons can be devastating due to the high speed of the STAP itself."},
            {"102_2", "Corellian. Graduated with honors from the Imperial Academy. Dishonorably discharged. Wanders the galaxy building a reputation as a gambler and hot-shot pilot."},
    };

    private static final String[][] GAME_TEXT = {
            {"1_46", "Deploy on any Death Star site (except docking bay). Target one of your droids, not on Death Star. When target reaches Utinni Effect, 'steal' plans. If target then moves to any Yavin 4 site, draw three destiny. Retrieve that much lost Force. Lose Utinni Effect."},
            {"1_52", "Deploy on Kessel. Target one of your smugglers at another system. X=parsec distance between the two systems. When target reaches Kessel, opponent draws destiny. If = 0, starship lost. Otherwise, by returning to first system, 'retrieve' X Lost Force. Lose Utinni Effect."},
            {"1_101", "Use 1 Force and target one Rebel (on table) of ability > 2. Choose a number from 1 to 6. You may retrieve that amount from your Lost Pile if you now draw one destiny > chosen number. If you fail, Rebel is lost."},
            {"1_114", "Use 1 Force during opponent's control phase if you have a droid on table and were drained of at least 5 Force. Draw destiny. That number of cards are randomly selected and retrieved from your Lost Pile."},
            {"1_116", "If Luke and an Imperial with ability > 2 are involved in the same battle, you may add one battle destiny (add two destiny if Imperial is Vader)."},
            {"1_170", "Deploy only on Death Star, but may move elsewhere. Power -1 when at a site other than a Death Star site."},
            {"1_171", "Power +1 for each [Dark Side Force] icon present, +2 under 'nighttime conditions.' Immune to attrition < 3."},
            {"1_183", "Immediately lost if at same site as overprotective mother, Kal'Falnl C'ndros. Cannot board starfighters or enclosed vehicles."},
            {"1_200", "Deploy on any Imperial or Jawa. During your control phase, may steal one droid at same site if it is controlled by a Restraining Bolt. After droid is stolen, Restraining Bolt returns to owner's hand."},
            {"1_205", "Deploy on any droid at any site. Droid cannot move and cannot utilize its 'game text.' During your deploy phase, Restraining Bolt may be transfered (for free) to another droid at same site."},
            {"1_226", "Deploy on any Yavin 4 site. Target one Imperial. When Imperial reaches same site, 'steal' necklace. Whenever necklace is present during Force drain: add 1 to Force drain and may then pass (for free) to an adjacent site you control (if any), and so on."},
            {"1_227", "Deploy on any location to add one [Dark Side Force] icon and one [Light Side Force] icon."},
            {"3_34", "Deploy on Main Power Generators if you occupy at least three Echo sites. At every system location, your deploy is -1, your Force drains are +2 and your total power is +3 in battles. Effect canceled if opponent occupies five Hoth sites. (Immune to Alter.)"},
            {"3_53", "If Vader is on table when opponent has just initiated a battle, target one opponent's leader of ability < 6 involved in that battle. If opponent does not win battle, target is forfeit = 0 and is immediately lost (placed out of play if Ozzel)."},
            {"5_133", "Just after the weapons phase of a battle, use 2 Force to cause each player to target one of that player's characters involved in the battle. Target characters cannot apply ability toward drawing battle destiny this turn."},
            {"6_60", "If you are about to draw a battle destiny, instead use the destiny number of one of your droids in that battle. OR Add 1 to attrition against opponent for each droid you have in a battle. OR If R2-D2 and C-3PO are in battle together, opponent draws no battle destiny."},
            {"6_149", "Deploy on Audience Chamber. While all your ability on table is provided only by aliens and [Independent Starship] starship pilots, your aliens and starships deploy -1 and you retrieve 2 Force when you initiate battle. (Immune to Alter if you control at least three Jabba's Palace sites.)"},
            {"7_137_BACK", "While this side up, opponent's Force drains are -1. You may retrieve 1 Force whenever you deploy a matching operative to the Subjugated planet. Your matching operatives on that planet are each forfeit +2 and, when at same site as an Imperial or AT-AT, are each power +2. When you have at least one matching operative in a battle on the Subjugated planet, you may add one battle destiny. Flip this card if you do not occupy at least two battleground sites related to the Subjugated planet."},
            {"7_138_BACK", "Immediately retrieve 10 Force and place destiny card from Jedi Test #5 on that Jedi Test. While this side up, during your move phase, may use 3 Force to take Luke into hand from a location you control (cards on Luke go to owner's Used Pile). Luke's Jedi Tests are suspended (not lost) whenever Luke not on table. Luke may ignore location deployment restrictions. Opponent may not play Sense or Alter. Place out of play if you Force drain at Dagobah or if Luke is placed out of play. Cancel Luke's Jedi Tests."},
            {"7_255", "If your bounty hunter just fired a character weapon during a battle, add one battle destiny. OR During your deploy phase, deploy on your bounty hunter one character weapon from Reserve Deck; reshuffle."},
            {"7_303", "Permanent pilots are •Darth Vader, •DS-61-2 and •DS-61-3, who provide total ability of 10 and add 9 to total power of •Vader's Custom TIE, •Black 2 and •Black 3."},
            {"9_73", "Deploy -2 to Sullust or same system or sector as Green Leader. Permanent pilot provides ability of 2 and adds 2 to power. Power -1 when opponent has a starfighter present with higher maneuver."},
            {"10_13", "Once per game, target one non-unique character on table. Draw destiny. If destiny < X, retrieve X Force, where X equals the number of copies of that card you have on table (Immune to Sense). OR Take one non-unique alien into hand from Reserve Deck; reshuffle. OR If opponent just initiated a battle with more than double your total power, search your Reserve Deck. Any one character you find there may deploy as a 'react;' reshuffle."},
            {"12_30", "Agendas: justice, order. While in a senate majority, once per turn may use 2 Force to cancel a just drawn battle destiny at another site where you have a Republic Character. Opponent may use X Force; Valorum is politics -X for remainder of turn."},
            {"12_31", "Agendas: justice, order. While in a senate majority, once per turn may use 2 Force to cancel a just drawn battle destiny at another site where you have a Republic Character. Opponent may use X Force; Valorum is politics -X for remainder of turn."},
            {"12_88", "Deploy Galactic Senate and any other [Episode I] location. For remainder of game, Rebel and Imperial leaders of ability < 4 are politics +2. Counter Assault and Surprise Assault are canceled. You may deploy cards on your Political Effects to table. At Galactic Senate, weapon destiny draws are -6, creatures are lost and game text of non-Republic characters is canceled. Flip this card if you have 3 senators (or 2 senators, at least one with with a peace agenda) at Galactic Senate."},
            {"12_105", "Agenda: ambition. While in a senate majority, opponent may not draw more than one battle destiny at battleground sites and you may not cancel opponent's battle destiny draws at sites."},
            {"12_113", "Agendas: taxation, wealth. While in a senate majority, once per turn may take your just drawn battle destiny into hand. During opponent's deploy phase, you may use X Force to place Taa in your Used Pile. (X = cards in opponent's Force Pile.)"},
            {"12_179", "Deploy Galactic Senate and any other [Episode I] location. For remainder of game, Rebel and Imperial leaders of ability < 4 are politics +2. Counter Assault and Surprise Assault are canceled. Your Republic characters are immune to Goo Nee Tay. Cards on your Political Effects may deploy to table. At Galactic Senate, weapon destiny draws are -6, creatures are lost and game text of non-Republic characters is canceled. Flip this card if you have 3 senators (or 2 senators, at least 1 with a blockade agenda) at Galactic Senate."},
            {"12_185", "May add 4 pilots, 4 passengers, 2 vehicles, and 4 starfighters. Permanent pilot provides ability of 2. Has ship-docking capability. While a droid starfighter here, adds one battle destiny."},
            {"13_15", "Plays on table. Sense and Alter are now Lost Interrupts. When and player makes a destiny draw for Sense or Alter, and that destiny draw is successful, that player loses 2 Force."},
            {"13_47", "Plays on table. Your Immediate Effects may plays for free. Whenever opponent cancels your card with Sense or Alter, place that canceled card in Used Pile."},
            {"13_49", "Plays on table. Cancels Scanning Crew. If an 'insert' card was just inserted or revealed, it is canceled."},
            {"14_17", "Adds 2 to power of anything he pilots. While piloting Bravo 4, draws one battle destiny if unable to otherwise, and opponent's droid starfighters are deploy +2 to same system."},
            {"14_75", "Once during your deploy phase, may draw destiny: (0-2) no result; (3-4) for remainder of turn, Askol draws one battle destiny if unable to otherwise; (5+) Askol is power +4 for remainder of turn."},
            {"14_92", "Adds 3 to the power of any AAT he pilots. While piloting an AAT, forfeit +2, draws one battle destiny if unable to otherwise, and your other [Presence] droids at this site are immune to attrition < 4."},
            {"109_3", "Adds 2 to power of anything he pilots. Adds one battle destiny if with your other alien on Cloud City. Permanent weapon is blaster pistol (may target a character for free; draw destiny; target hit, and its forfeit = 0, if destiny +1 > defense value)."},
            {"109_4", "Deploy Bespin system and one Cloud City battleground site. While this side up, once during each of your deploy phases, may use 1 Force to deploy a site (or cloud sector) to Bespin from your Reserve Deck; reshuffle. Opponent loses no more than 1 Force from each of your Force drains at Bespin locations. Flip this card if opponent controls no Bespin locations and you control Bespin: Cloud City and at least two Cloud City sites (one if Lando or Lobot on Cloud City). Place out of play if Bespin is 'blown away'"},
            {"110_4", "Deploy Tatooine: Jabba's Palace and Audience Chamber (with Han frozen there; he may not be moved while frozen). Opponent may deploy up to two aliens to Audience Chamber. While this side up, opponent may not Force drain at Audience Chamber and you may not Force drain at Tatooine locations. You may not play Frozen Assets. Luke, R2-D2 and C-3PO are deploy -2 at Jabba's Palace sites (Master Luke deploys for free instead). Flip this card if Han is on Tatooine and not a captive. Place out of play if Tatooine is 'blown away.'"},
            {"110_4_BACK", "Immediately retrieve 5 Force (or 10 if Han has power < 4) once per game. While this side up, cancels game text of Bad Feeling Have I. Your unpiloted starfighters may deploy to exterior Tatooine locations. During your control phase, opponent loses 1 Force for each battleground location occupied by Han, Luke, Leia, Chewie or your Lando. Flip this card if Han is captured or not on table. Place out of play if Tatooine is 'blown away.'"},
            {"110_5", "Adds 2 to power of anything he pilots. Permanent weapon is •Bossk's Mortar Gun (may fire for free; draw destiny; may add or subtract 1 if at same site as a bounty; choose one character with that destiny number present to be captured)."},
            {"110_6_BACK", "While this side up, once during each of your deploy phases, may deploy Sarlacc, Rancor or Rancor Pit from Reserve Deck; reshuffle. Captives targeted by trap door are immediately relocated to Rancor Pit (do not draw destiny) and Trap Door may not be canceled. Opponent loses Force equal to forfeit value of each opponent's character eaten by a Rancor or Sarlacc (place that character out of play). Flip this card if you have no captives at Tatooine sites and opponent has no characters at same site as Rancor."},
    };

    private static final String[][] DARK_SIDE = {
            {"4_164", "All your troopers are destiny +1 (+2 if you control). Tactical Support is a Used Interrupt."},
            {"7_119", "May not deploy to Bespin, Coruscant, Dagobah, Hoth, Kessel or Naboo. Each of your battle destiny draws is -1 here. Sandwhirl here moves only if on Tatooine."},
            {"7_120", "May not deploy to Bespin, Coruscant, Dagobah, Hoth or Kessel."},
            {"7_121", "May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine."},
            {"7_122", "May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine. Force drain -1 here. Your attrition against opponent is -2 here."},
            {"7_125", "May not deploy to Bespin, Dagobah, Endor, Hoth, Kashyyyk or Yavin 4. If your thief or scout present, Force drain +1 here."},
            {"7_126", "May not deploy to Bespin, Dagobah, Endor, Hoth or Yavin 4. Your docking bay transit from here requires 3 Force. Your pilots deploy +1 here."},
            {"7_127", "May not deploy to Bespin, Dagobah, Endor, Hoth, Kashyyyk or Yavin 4. Imperials are power -1 here."},
            {"7_128", "May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine. To initiate battle here, you must use +3 Force. You may not 'react' to or from here."},
            {"7_286", "Your starships may move as a 'react' (for free) to a battle here."},
    };

    private static final String[][] LIGHT_SIDE = {
            {"4_85", "Your starfighters may deploy and are immune to Awwww, Cannot Get Your Ship Out here."},
            {"7_119", "May not deploy to Bespin, Coruscant, Dagobah, Hoth, Kessel or Naboo. Your Jawas may deploy here. Sandwhirl here moves only if on Tatooine."},
            {"7_120", "May not deploy to Bespin, Coruscant, Dagobah, Hoth or Kessel. During your deploy phase, Hydroponics Station or Vaporator may deploy here from Reserve Deck; reshuffle."},
            {"7_121", "May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine. Your characters present here are immune to attrition."},
            {"7_122", "May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine. Your aliens and creature vehicles are each power +1 here."},
            {"7_125", "May not deploy to Bespin, Dagobah, Endor, Hoth, Kashyyyk or Yavin 4. If you have a non-unique Rebel leader at same or related site, Force drain +1 here."},
            {"7_126", "May not deploy to Bespin, Dagobah, Endor, Hoth or Yavin 4. Your docking bay transit from here requires 2 Force. Your starfighters deploy -1 (or -2 if freighter) here."},
            {"7_127", "May not deploy to Bespin, Dagobah, Endor, Hoth, Kashyyyk or Yavin 4. During your move phase, may move free between here and any related ◇ spaceport site."},
            {"7_128", "May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine. Once during each of your deploy phases, may deploy one creature here from Reserve Deck; reshuffle."},
    };

    /** Older text states that take their lore from the card above. */
    private static final String[] SAME_LORE = {"1_173o", "1_187o", "1_243o", "1_258o", "1_260o", "2_77o", "2_94o", "2_109o", "2_159o", "5_54o", "6_96o"};

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
    }

    private static void check(String[][] table, Function<SwccgCardBlueprint, String> text) {
        for (String[] row : table)
            assertEquals(row[0], row[1], text.apply(library.getSwccgoCardBlueprint(row[0])));
    }

    @Test
    public void LoreIsAsPrinted() {
        check(LORE, SwccgCardBlueprint::getLore);
        for (String id : SAME_LORE)
            assertEquals(id, library.getSwccgoCardBlueprint(id.replace("o", "")).getLore(), library.getSwccgoCardBlueprint(id).getLore());
    }

    @Test
    public void GameTextIsAsPrinted() {
        check(GAME_TEXT, SwccgCardBlueprint::getGameText);
        check(DARK_SIDE, SwccgCardBlueprint::getLocationDarkSideGameText);
        check(LIGHT_SIDE, SwccgCardBlueprint::getLocationLightSideGameText);
    }
}
