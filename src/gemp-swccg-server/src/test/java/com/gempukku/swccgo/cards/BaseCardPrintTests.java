package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Decipher cards whose class differed from the picture of the card (docs/legacy-versions.md "Text states"). Published
 * spelling is kept ("joing", "as weapons smuggler").
 */
public class BaseCardPrintTests {
    private static final String[][] LORE = {
            {"1_18o", "Representative of armored mining/demolition droids. Converted for military duty. Sets and diffuses mines and explosives. LIN-V8K was refurbished by Jawas."},
            {"1_27o", "Lt. Wenton Chan, from Corulag, is typical of the raw pilots who volunteer for dangerous duty in the Rebellion. Few have Academy training. Most learn piloting on skyhoppers."},
            {"1_55o", "Dejarik game uses holograms of mythological and real creatures from across the galaxy. The hulking Mantellian savrip is a nasty predator from Ord Mantell."},
            {"1_65", "Han's 'special modifications' for Millennium Falcon included security mechanisms, deflector shields, hull plating, faster hyperdrive and enhanced weapons."},
            {"1_73", "'...watch your step. This place can be a little rough.' The Mos Eisley Cantina harbors smugglers, thieves, cutthroats, criminals, mercenaries and bounty hunters!"},
            {"1_84", "A pair of dice dangling above the Millennium Falcon's cockpit, for luck. 'I've never seen anything to make me believe there's one, all-powerful Force controlling everything.'"},
            {"1_154", "BlasTech DL-44 heavy blaster pistol. Short range, but relatively powerful. Carries energy for 25 shots. Illegal or restricted in most systems."},
            {"1_166", "Imperial Security Bureau (ISB) officer assigned to brief Tarkin. Also ordered to ensure absolute loyalty to the Emperor. Leader. Will stop at nothing to fulfill Emperor's will."},
            {"1_194", "One of countless elite shock troops totally loyal to the Emperor. Unquestioningly follow orders. Willing to sacrifice their lives to accomplish a mission. First-strike forces."},
            {"1_196", "'Sand People.' Ride banthas. Wield gaderffii (gaffi) sticks. Wear eye protectors and breath masks. Violent, nomadic, desert survival experts. 'Urrrg! Ur Ur Uur!'"},
            {"1_203o", "Installed at many facilities throughout the Empire to provide power to the Imperial spacefleet. Supplies starships with energy necessary for sub-light and hyperspace travel."},
            {"1_216o", "'The regional governers now have direct control over their territories. Fear will keep the local systems in line. Fear of this battle station.'"},
            {"1_254", "A dejarik of a ferocious creature with incredible healing abilities. Extinct on their homeworld of Kintan, but used as guard beasts by many Hutt gangsters."},
            {"1_256", "'Looks like somebody's beginning to take an interest in your handiwork.' Imperial stormtroopers coerce local residents to assist them in the apprehension of Rebel scum."},
            {"1_322", "A timer-activated explosive device designed to be placed by a mining droid. Originally used in ore and spice mines for demolition. Altered for military applications."},
            {"2_19", "Del Goren, typical expert in communications and scanner jamming, served aboard the Rebel privateer corvette Spiral before joining the Alliance High Command."},
            {"2_19o", "Del Goren, typical expert in communications and scanner jamming, served aboard the Rebel privateer corvette Spiral before joing the Alliance High Command."},
            {"2_23", "Highly decorated Corellian. Piloted Red 2 at the Battle of Yavin. A wealthy orphan, he bought a freighter with his inheritance. First joined the Alliance as weapons smuggler."},
            {"2_25o", "Among the various special devices on droids like R2 units are gas-based fire extinguishers. Effective against electrical fires and can cause confusion during battles."},
            {"2_50", "Dejarik creature. These ferocious-looking beasts are gentle, loyal, and often domesticated as guard animals or pets on Kinyen, the Gran homeworld."},
            {"2_50o", "Dejarik hologram creature. These ferocious-looking beasts are gentle, loyal, and often domesticated as guard animals or pets on Kinyen, the Gran homeworld."},
            {"2_90", "Male scout from Cona. As with many Arconas, Hem has succumbed to the power of salt, an addiction indicated by his gold eye color."},
            {"2_116", "Imperial pilots often target astromechs aboard Rebel starfighters in an attempt to prevent hyper-escapes. Scarcity of undamaged astromechs can delay starfighter deployment."},
            {"2_124o", "Imperial slicers imbed a secret command in a droid's primary performance banks. A predetermined trigger causes a power overload, destroying the droid and anything nearby."},
            {"2_129", "The Empire maintains a network of spies attempting to infiltrate the Rebel Alliance or disinform their operatives."},
            {"2_132o", "Dejarik hologram of creature from Clak'dor VII. Ghhhk rise with the dawn, screeching their mating calls across the jungle. Locals use their skin oils as a healing salve."},
            {"2_136o", "Dejarik hologram of a Ng'ok war beast. Foul temper gives rise to bad feelings. Has razor-sharp retractable claws. Used in many systems to frighten off potential attackers."},
            {"2_137", "Greedo cheskopokuta klees ruya Solo. Hoko yanee boopa gush Cantina. Cheeco wa Solo's anye nyuma Greedo vakee. Jabba kul steeka et an anpaw."},
            {"2_161", "The Death Star has more firepower than the combined might of the entire Imperial fleet. Enormous generators power the devastating planet-destroying weapon."},
            {"3_4o", "Born in an Imperial labor camp on Kalist 6. Joined the Rebellion after his escape. Young student of Commander Skywalker. Experienced crack-shot gunner."},
            {"3_6", "The personnel assigned to protect Echo Base are veteran warriors. Troopers such as Jess Allashane are trained to counter Imperial tactics in cold environments."},
            {"3_16", "A Rebel scout such as Vildar Blin is usually assigned to recon missions. Trained in first-response tactics, many come to the Alliance with prior special forces experience."},
            {"3_40", "Snowspeeder attack plan devised by Commander Skywalker and Rebel tactician Beryl Chiffonage. Single-file formation protects the squadron as the leader draws fire."},
            {"3_69o", "Modified Incom T-47 airspeeder. Enclosed. Adapted to the cold by installation of repulsor coil heaters. Rebels typically nickname converted speeders after the intended environment."},
            {"3_70", "First native creatures found on Hoth. Roam the icy plains in herds. Ill-tempered and easily spooked. Smell bad on the outside. Trained as steeds for Rebel patrols."},
            {"3_87", "General Maximilian Veers is the model of an Imperial Army officer. Cunning, loyal and a ruthlessly efficient leader. In charge of the ground assault troops in Vader's forces."},
            {"3_92", "Elite snowtrooper officers, like all Imperial Army officers, are well versed in Rebel tactics. They serve as infantry liaisons to AT-ATs."},
            {"3_101", "'Luke! Luke! Don't do this, Luke. C'mon, gimme a sign here.'"},
            {"3_116", "Absolute control wielded by the Emperor enables Imperial forces to dominate planetary systems before the Rebel Alliance can gain a foothold."},
            {"4_52", "'This ground sure feels strange. Doesn't feel like rock. I don't know...'"},
            {"4_91", "Information broker. Thief. Overrode and reprogrammed its own self-governing software. Convinced Jabba the Hutt to upgrade its armor and weaponry. Became a bounty hunter."},
            {"4_94", "Chief Hurdiss is one of the Imperial fleet's many communications specialists. Coordinates Star Destroyer fleet movement during challenging tactical situations."},
            {"4_98", "Member of Imperial Intelligence, Internal Security division. Assigned by IntSec to Executor. Responsible for the physical safety of Imperial personnel against Rebel saboteurs."},
            {"4_119", "The interior of a space slug's maw is mildly acidic. Long-term exposure to this corrosive environment can cause considerable damage."},
            {"4_123", "'All his life has he looked away. To the future; to the horizon. Never his mind on where he was! Hmm? What he was doing! Hm.'"},
            {"4_141", "'I'm not afraid.' 'Oh. You will be. You will be.' One of the lessons Luke learned was that fear of the unknown can be stronger than fear of the known."},
            {"4_170", "Commissioned by a group of Gand venture capitalists headed by Zuckuss. Manufactured by Byblos Drive Yards. Uses repulsorlift technology developed for combat cloud cars."},
            {"4_177", "Mennotor DAS-430 electromagnetic projectile launcher. Often mistaken for a blaster rifle. Fires small hollow darts filled with neurotoxin which cause temporary paralysis."},
            {"4_179", "Proton-scattering energy warheads. Especially effective against ray- and energy-shielded targets. Ineffective against particle deflectors."},
            {"5_38", "Weooww-bzzzzt-bzt-bzzzzt-weoww-bzzzt-weoww-weow-bzt-bzt-bzt-weow-bzzzzzt!"},
            {"5_90", "Merr-Sonn Model 57. Part of an arms lot purchased for the Alliance from a black market dealer on Ord Mantell. Carried by Luke as backup for his father's lightsaber."},
            {"5_128", "'He doesn't want you at all, he's after somebody called, uh... Skywalker.' 'Luke?' 'Lord Vader has set a trap for him.' 'And we're the bait!' 'Yeah, well, he's on his way.'"},
            {"6_21", "Popular musician. Often seen with Bib Fortuna. Captivates those around her. Hoping to join a band and leave Jabba's palace."},
            {"6_75", "Han's apprehension toward his mysterious liberator was rather quickly overcome."},
            {"6_124o", "Instigator of several Sand People raids on Tatooine. Keeps the Tusken Raiders well supplied so they can keep the local authorities distracted from Jabba's activities."},
            {"6_132o", "Patient and quiet. Jabba uses many of his Weequay henchmen as assassins. Use womp rats for target practice during religious ceremonies."},
            {"6_151", "The Abyssins are known for their regenerative abilities. Jabba keeps several statue heads of Abyssin creatures on his repulsorsled."},
            {"7_156", "Incom T-47 airspeeder adapted for use in hot, dry conditions. Maximum speed 600 kilometers per hour. Drive section left exposed for easier maintenance. Enclosed."},
            {"7_213", "Fast-moving, insect-like pest. Scavenges in rocky, secluded habitats. Hides in shadows and attacks when surprised. Nearly 1 meter long."},
            {"7_220", "For important Imperial dignitaries, an individual Star Destroyer is placed at their personal disposal."},
            {"7_232", "Company that produces current generation of Star Destroyers, as well as Nebulon-B Frigate. Ship yards are extremely well defended."},
            {"7_241", "Industry leader in fighter production, but produces several other products. Constantly working on advancements to the baseline TIE design."},
            {"7_262", "Imperial battlestations keep squadrons of TIE/lns on constant patrol."},
            {"7_313", "Enclosed armored transport adapted for hot climates by replacing tertiary weapons systems with additional Sienar z23 heat dissipation units."},
            {"8_22", "Native of Chandrila. Leader of the Alliance. A former member of the Imperial Senate where she was a formidable opponent to then-Senator Palpatine. Friend of Bail Organa."},
            {"8_137", "The small blasters used by biker scouts can be fired while piloting a vehicle at high speed."},
            {"8_140", "Stormtroopers rely on an intimidating presence and technological superiority."},
            {"8_153", "Imperial training allows scouts to use speed and stealth to their advantage. On Endor, they were also backed up by Commander Igar's AT-STs."},
            {"9_22", "Dock mechanic. Installs starfighter cannons. Gambler. Followed Lando from Cloud City. Turned down assignment in rear guard in order to work on General Calrissian's starship."},
            {"9_70", "Flown by Lieutenant Telsij as Colonel Salm's wingman. Part of Gray Squadron during the Battle of Endor."},
            {"9_88", "Often modified by Rebellion technicians. Heavy warhead provides increased armor penetration. Decreased maneuverability and effectiveness against starfighters."},
            {"9_104", "Scout. Special forces leader. Convinced superiors that wilderness survival and recon training are necessary for military dominance, despite technological superiority."},
            {"9_116", "Executive officer of 181st Imperial Fighter Wing. Older brother killed by Wedge Antilles at the Battle of Yavin."},
            {"9_121", "Being stationed at Endor during the construction of the second Death Star allowed Imperial pilots time to train in the latest starfighter combat techniques."},
            {"9_137", "The Emperor's high command is subjected to close scrutiny by the Imperial bureaucracy. Despite this apparent lack of trust, many turned out to be fine commanders."},
            {"9_157", "Command ship of the Imperial Fleet at the Battle of Endor. Originally constructed at the Fondor ship yards. Admiral Piett stationed aboard."},
            {"9_169", "TIE fighter garrisoned aboard second Death Star. Part of Scythe Squadron, a TIE group with upgraded SFS P-w702 maneuvering jets to increase performance in tight quarters."},
            {"10_43", "Fiercely devoted Royal Guard. Feels deeply indebted to those that risk their life for him. Unaware of the extent of Palpatine's atrocities and cruelty."},
            {"12_27", "Valorum's female administrative aid who has studied the taxation bills. After Valorum was voted out of his position as Chancellor, Sei chose to leave political life."},
            {"12_32", "Ithorian senator. Called on by his people to represent them in the Senate, even though his heart is not in politics. Voted against the taxation of trade routes."},
            {"12_57", "Qui-Gon's sense of control assisted him in his final confrontation with Darth Maul. The ability to heal one's self in battle, mentally and physically, can be a huge advantage."},
            {"12_90", "Part of the Royal Naboo Security Forces. Designed by Theed Palace Space Vessel Engineering Corps and used in the attack on the Trade Federation Droid Control Ship."},
            {"12_111", "Trade Federation Neimoidian pilots are some of the most desired in the galaxy due to their willingness to follow orders."},
            {"13_53", "Aurra Sing's weapon of choice when she isn't using an opponent's lightsaber against them. Targeting mechanism is so complex only Aurra Sing herself can decipher it."},
            {"14_9", "Knowledgeable animal trainer and herd-master. Collector of Linn'con memorabilia."},
            {"14_69", "Infantry battle droid who assumed command after his regiment's commander fell to Amidala's blaster. Re-routed Droid Control Ship orders to himself in the heat of battle."},
            {"106_13", "Introduced during the Clone Wars. 600 meters long. Some have cargo space converted to TIE hangar bays. Still used to maintain an Imperial presence in the Outer Rim."},
            {"106_15", "Modified TIE fighter. Specially adapted for atmospheric engagement. Some are fitted with high-output solar panels to support improved weaponry."},
            {"109_7", "Darth Vader authorized the bounty hunters to use any means at their disposal to find and capture the Millennium Falcon - not that they needed any encouragement."}
    };

    private static final Map<String, Uniqueness> PRINTED_UNIQUENESS = Map.of("7_68o", Uniqueness.UNRESTRICTED,
            "7_216o", Uniqueness.UNRESTRICTED, "7_236o", Uniqueness.UNRESTRICTED,
            "2_66o", Uniqueness.UNIQUE, "2_149o", Uniqueness.UNIQUE);

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void loadLibrary() {
        library = new SwccgCardBlueprintLibrary();
    }

    /** A printed text state has the lore of the bare card, unless the table above has other printed lore for it. */
    public static void assertPrintedLore(SwccgCardBlueprint bare, SwccgCardBlueprint state) {
        String id = state.getTextState().currentId();
        if (state.getTextState().label().equals("Printed")) {
            for (String[] row : LORE) {
                if (row[0].equals(id + "o")) {
                    assertEquals(row[0], row[1], state.getLore());
                    return;
                }
            }
        }
        assertEquals(id, bare.getLore(), state.getLore());
    }

    /** A printed text state has the uniqueness of the bare card, unless its print has other dots. */
    public static void assertPrintedUniqueness(SwccgCardBlueprint bare, SwccgCardBlueprint state) {
        String id = state.getTextState().currentId();
        boolean printed = state.getTextState().label().equals("Printed");
        assertEquals(id, printed ? PRINTED_UNIQUENESS.getOrDefault(id + "o", bare.getUniqueness()) : bare.getUniqueness(),
                state.getUniqueness());
    }

    @Test
    public void DecipherCardsHaveThePrintedLore() {
        for (String[] row : LORE) {
            assertEquals(row[0], row[1], library.getSwccgoCardBlueprint(row[0]).getLore());
        }
    }

    @Test
    public void HothSentryHasTheSpecialEditionIcon() {
        assertTrue(library.getSwccgoCardBlueprint("7_64").hasIcon(Icon.SPECIAL_EDITION));
    }

    @Test
    public void DesperateTimesKeepsTheEpisodeIIconOnlyAsPrinted() {
        assertFalse(library.getSwccgoCardBlueprint("13_13").hasIcon(Icon.EPISODE_I));
        assertTrue(library.getSwccgoCardBlueprint("13_13o").hasIcon(Icon.EPISODE_I));
    }

    @Test
    public void PrintedCardsHaveTheirPrintedUniqueness() {
        PRINTED_UNIQUENESS.forEach((id, uniqueness) ->
                assertEquals(id, uniqueness, library.getSwccgoCardBlueprint(id).getUniqueness()));
    }

    /** Two Floating Refineries on table; may a third be deployed on the third cloud sector? */
    private static boolean thirdRefineryDeploys(String refineryId) {
        Map<String, String> dark = new HashMap<>(Map.of("bespin", "5_164", "clouds1", "5_174", "clouds2", "5_174", "clouds3", "5_174",
                "refinery1", refineryId, "refinery2", refineryId, "refinery3", refineryId));
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(dark), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveLocationToTable(scn.GetDSCard("bespin"));
        for (int i = 1; i <= 3; ++i) {
            scn.MoveLocationToTable(scn.GetDSCard("clouds" + i));
        }
        scn.AttachCardsTo(scn.GetDSCard("clouds1"), scn.GetDSCard("refinery1"));
        scn.AttachCardsTo(scn.GetDSCard("clouds2"), scn.GetDSCard("refinery2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("refinery3"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.DSCardPlayAvailable(scn.GetDSCard("refinery3"));
    }

    @Test
    public void PrintedFloatingRefineryIsNotRestrictedToTwoOnTable() {
        assertTrue(thirdRefineryDeploys("7_216o"));
        assertFalse(thirdRefineryDeploys("7_216"));
    }
}
