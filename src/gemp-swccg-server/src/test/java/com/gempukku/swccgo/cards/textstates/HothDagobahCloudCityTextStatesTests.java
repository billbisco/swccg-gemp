package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * Text, statistics and text-state information of the Hoth, Dagobah and Cloud City text states whose texts play
 * differently from the current cards (docs/legacy-versions.md, "Text states"). The expected texts are those read from
 * the printed cards and Decipher's errata, not from the card classes. Played tests of each clause:
 * {@link HothPrintedTextStatesGameplayTests}, {@link DagobahPrintedTextStatesGameplayTests} and
 * {@link DagobahCreatureTextStatesGameplayTests}.
 */
public class HothDagobahCloudCityTextStatesTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    /** Id, title, first day in force, day superseded, text. */
    private static final String[][] STATES = {
            {"3_91o", "Snowtrooper", "1996,11,1", "1998,11,1",
                    "Deploy only on Hoth, but may move elsewhere. Power -1 when at a site other than a Hoth site."},
            {"3_102o", "Frozen Dinner", "1996,11,1", "1998,11,1",
                    "Deploy on any character alone at Wampa Cave. Character is power = 0 and may not move. May be canceled if opponent has a lightsaber or total ability > 4 present. If character eaten by a creature, cumulatively adds 2 to ferocity."},
            {"3_109o", "Responsibility Of Command", "1996,11,1", "1998,11,1",
                    "Use 2 Force to deploy on any war room at a Rebel Base. Target a Rebel with forfeit > 4 or an opponent's leader. Opponent may not initiate a battle or a Force drain where target is present. Utinni Effect canceled when reached by target."},
            {"3_120o", "Crash Landing", "1996,11,1", "1998,11,1",
                    "If you have a piloted AT-AT at a site, target a non-creature vehicle at same or adjacent exterior site. Draw destiny. If that AT-AT has a vehicle weapon, add 1 to destiny draw. Target 'crashes' if total destiny > 3."},
            {"3_127o", "I'd Just As Soon Kiss A Wookiee", "1996,11,1", "1998,11,1",
                    "If opponent just deployed a card, use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, that card must be deployed (if possible) to same location (for free)."},
            {"3_130o", "Oh, Switch Off", "1996,11,1", "1998,11,1",
                    "Cancel any attempt to steal, destroy or capture one of your droids. Droid is protected for remainder of this turn. OR Switch OFF any binary droid for remainder of this turn."},
            {"3_134o", "Self-Destruct Mechanism", "1996,11,1", "1998,11,1",
                    "Sacrifice (forfeit) a droid to cancel all attrition against you at same site this turn. OR Re-target an opponent's weapon to one of your droids at same site. If droid is lost, use original target's forfeit number."},
            {"3_138o", "Trample", "1996,11,1", "1998,11,1",
                    "Target a character, 'crashed' vehicle or unpiloted vehicle with maneuver at same exterior site as one of your piloted AT-ATs or AT-STs. Draw destiny. Character lost if destiny > ability. Vehicle lost if destiny < 7."},
            {"3_140o", "Walker Barrage", "1996,11,1", "1998,11,1",
                    "If you have a piloted AT-AT at a site, target an artillery weapon at same or adjacent exterior site. Draw destiny. Target lost if destiny +1 > forfeit. Also, one opponent's character at same site as target (random selection) lost if destiny +1 > 6."},
            {"3_141o", "Wall Of Fire", "1996,11,1", "1998,11,1",
                    "If you have a piloted AT-AT at a site, target as many troopers together at same or adjacent exterior site as desired. Draw destiny. If destiny > the number of troopers you targeted, they are immediately lost."},
            {"3_160o", "Infantry Mine", "1996,11,1", "1998,11,1",
                    "Deploy at same exterior site as one of your mining droids. 'Explodes' if a character deploys or moves (without using a vehicle or starfighter) to same site. Draw destiny. Character lost if destiny +2 > ability. Infantry Mine is also lost."},
            {"4_1o", "Son Of Skywalker", "1997,4,1", "1998,11,1",
                    "Deploys only on Dagobah or Cloud City, but may move elsewhere. Adds 2 to power of any starship he pilots. Once per game, a lightsaber may deploy here (for free) directly from Reserve Deck. Shuffle, cut and replace. Immune to attrition < 4."},
            {"4_3d", "Bog-wing", "2002,1,29", "2013,4,16",
                    "Ferocity = destiny -1. Habitat: exterior sites on Dagobah. Attacks a character by grabbing and carrying it as far as possible (up to two sites away)."},
            {"4_3o", "Bog-wing", "1997,4,1", "2002,1,29",
                    "* Ferocity = destiny - 1. Habitat: exterior sites on Endor, Yavin 4 and Dagobah. Instead of attacking a character, grabs that character and carries it as far as possible (up to two sites away)."},
            {"4_108d", "Bog-wing", "2002,1,29", "2013,4,16",
                    "Ferocity = destiny -1. Habitat: exterior sites on Dagobah. Attacks a character by grabbing and carrying it as far as possible (up to two sites away)."},
            {"4_108o", "Bog-wing", "1997,4,1", "2002,1,29",
                    "*Ferocity = destiny - 1. Habitat: exterior sites on Endor, Yavin 4 and Dagobah. Instead of attacking a character, grabs that character and carries it as far as possible (up to two sites away)."},
            {"4_4d", "Mynock", "2002,1,29", "2013,4,16",
                    "Habitat: unrestricted. Moves like a starfighter. May attack starfighters, and must attack one if present by attaching to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1)."},
            {"4_4o", "Mynock", "1997,4,1", "2002,1,29",
                    "Habitat: unrestricted. May move like a starfighter. If starfighter present, instead of attacking, randomly attaches to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1)."},
            {"4_110d", "Mynock", "2002,1,29", "2013,4,16",
                    "Habitat: unrestricted. Moves like a starfighter. May attack starfighters, and must attack one if present by attaching to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1)."},
            {"4_110o", "Mynock", "1997,4,1", "2002,1,29",
                    "Habitat: unrestricted. May move like a starfighter. If starfighter present, instead of attacking, randomly attaches to cumulatively reduce power and hyperspeed by 2 (detaches only when both < 1)."},
            {"4_7d", "Vine Snake", "2002,1,29", "2013,4,16",
                    "Habitat: planet sites (except Hoth). Attacks a character by attaching. X starts at 0. Every move phase, draw destiny; each time destiny > ability, add 1 to X. Character is power -X (eaten if power = 0)."},
            {"4_7o", "Vine Snake", "1997,4,1", "2002,1,29",
                    "Habitat: planet sites (except Hoth). Attacks by attaching to character. X = 0. Every move phase, draw destiny; each time destiny > ability, add 1 to X. Character is power -X (eaten if power = 0)."},
            {"4_113d", "Vine Snake", "2002,1,29", "2013,4,16",
                    "Habitat: planet sites (except Hoth). Attacks a character by attaching. X starts at 0. Every move phase, draw destiny; each time destiny > ability, add 1 to X. Character is power -X (eaten if power = 0)."},
            {"4_113o", "Vine Snake", "1997,4,1", "2002,1,29",
                    "Habitat: planet sites (except Hoth). Attacks by attaching to character. X = 0. Every move phase, draw destiny; each time destiny > ability, add 1 to X. Character is power -X (eaten if power = 0)."},
            {"4_10o", "Han's Toolkit", "1997,4,1", "2002,1,29",
                    "Use 1 Force to deploy on one of your characters, vehicles or starships (free on Millennium Falcon or Han). While aboard a vehicle or starship, you may use 1 Force to cancel any Interrupt or Effect which targets that vehicle or starship."},
            {"4_14d", "Rebel Flight Suit", "1998,11,1", "2013,4,16",
                    "Deploy on your pilot character. While piloting any starfighter, combat vehicle or shuttle vehicle, that character is considered to be the \"matching pilot\" (pilot adds at least 2 to maneuver and draws one battle destiny if not able to otherwise)."},
            {"4_14o", "Rebel Flight Suit", "1997,4,1", "1998,11,1",
                    "Deploy on any pilot. While aboard any starfighter, that character is considered to be the 'matching pilot' (pilot adds at least 2 to maneuver and draws one battle destiny if not able to otherwise)."},
            {"4_15o", "Retractable Arm", "1997,4,1", "2013,4,16",
                    "Deploy on any R-unit droid to give that droid thief skill. Once during each of your control phases, you may use 1 Force to target a weapon or device present. Draw destiny. If destiny > 2, target is 'stolen.' Target may then be transferred for free. Droid is immune to Disarmed."},
            {"4_17o", "Asteroid Sanctuary", "1997,4,1", "1998,11,1",
                    "Deploy on any asteroid sector. During each of opponent's control phases, opponent loses X Force, where X = total number of asteroid sectors at same system that are not occupied by opponent. Effect canceled if opponent controls this location."},
            {"4_20o", "Descent Into The Dark", "1997,4,1", "2002,1,29",
                    "If either player just placed a card in a Used Pile, deploy on table. All Used Piles are immediately re-circulated. When any player places one or more cards in a Used Pile, those cards are immediately re-circulated."},
            {"4_39o", "Stone Pile", "1997,4,1", "2013,4,16",
                    "Use 2 Force to deploy on any Dagobah site. Randomly select two cards from opponent's hand and place them, unseen, face down beneath Stone Pile. If opponent occupies this site, Effect canceled. If Effect canceled, cards return to opponent's hand."},
            {"4_49o", "Effective Repairs", "1997,4,1", "2002,1,29",
                    "USED: Cancel Limited Resources. LOST: Use 3 Force to search your Lost Pile and take one Effect, Utinni Effect, Mobile Effect or Immediate Effect into hand."},
            {"4_50o", "Egregious Pilot Error", "1997,4,1", "1998,11,1",
                    "During opponent's control phase, if opponent has two or more capital starships at same system, draw destiny. If destiny -1 < number of opponent's capital starships there, those starships may not move or participate in battle until end of your next turn."},
            {"4_57o", "Moving To Attack Position", "1997,4,1", "2017,5,31",
                    "Target one starfighter participating in a battle at a system. For remainder of turn, starfighter may not move, is immune to attrition and, if piloted by any Corellian, is power +2."},
            {"4_84o", "Dagobah", "1997,4,1", "2002,1,29",
                    null},
            {"4_92o", "Bossk", "1997,4,1", "1998,11,1",
                    "Adds 2 to power of any starship he pilots. On Hound's Tooth, draws one battle destiny if not able to otherwise. Adds 1 to attrition against opponent in battles at same site. May reduce Chewie's forfeit to zero while present."},
            {"4_93d", "Captain Needa", "1998,11,1", "2022,12,23",
                    "Adds 2 to power of anything he pilots. When piloting Avenger, that starship is also immune to attrition < 4. You may re-target applicable Utinni Effects to Needa. If in a battle where you choose to forfeit characters, you must forfeit Needa first."},
            {"4_93o", "Captain Needa", "1997,4,1", "1998,11,1",
                    "Adds 2 to power of any starship he pilots. If on Avenger, starship is also immune to attrition < 4. You may re-target applicable Utinni Effects to Needa. If in a battle where you choose to forfeit characters, you must forfeit Needa first."},
            {"4_120o", "Failure At The Cave", "1997,4,1", "2002,1,29",
                    "Deploy on Dagobah: Cave. Target an apprentice. All Jedi Test game text is suspended. If target present during any battle phase, opponent draws destiny. If destiny < 4, you retrieve 2 Force (also, if destiny = 0, target is lost). Otherwise, Utinni Effect canceled."},
            {"4_126o", "Location, Location, Location", "1997,4,1", "2013,4,16",
                    "Deploy on table. During each player's deploy phase, that player must choose to either deploy a location or lose 1 Force. Effect canceled if any player deploys three or more locations in a single turn."},
            {"4_127o", "Lost In Space", "1997,4,1", "2013,4,16",
                    "Deploy on one pilot aboard a starfighter just lost at a system. Pilot 'drifts' without presence at that system (until captured or rescued by a capital starship) and does not participate in battles or attacks, but may be targeted by starship weapons (maneuver = 0)."},
            {"4_142d", "Frustration", "1998,11,1", "2017,5,31",
                    "During your control phase, peek at opponent's hand and target one non-Interrupt card you find there that has a deploy cost < total number of [Light Side Force] icons on table. Opponent must deploy target by the end of your next turn, or it is lost (if still in hand)."},
            {"4_142o", "Frustration", "1997,4,1", "1998,11,1",
                    "During your control phase, glance at opponent's hand and target one non-Interrupt card you find there that has a deploy cost < total number of [Light Side Force] icons on table. Opponent must deploy target by the end of your next turn, or it is lost."},
            {"5_1o", "Captain Han Solo", "1997,11,1", "1998,11,1",
                    "Deploys only on Falcon, Hoth or Cloud City, but may move elsewhere. Adds 3 to power of any starship he pilots. On Falcon, adds one battle destiny and 2 to maneuver. During battle, may use 2 Force to cancel one opponent's destiny draw and cause a re-draw."},
            {"5_20o", "Civil Disorder", "1997,11,1", "2013,4,16",
                    "Deploy on opponent's side of table. During opponent's deploy phase, opponent must choose to deploy a card with ability or lose 2 Force. Effect lost if opponent has more cards with ability on table than you. (Immune to Alter.)"},
    };

    /** Id and lore of the states whose lore was read from the printed card and differs from the current card's in GEMP. */
    private static final Map<String, String> PRINTED_LORE = Map.of(
            "3_134o", "''Fraid there's not much left...I didn't hit it that hard; it musta had a self-destruct.'",
            "4_15o", "2 kilo lifting capacity and .85 meter reach. Better than 1 micrometer placement accuracy. Feisty Rebel droids can use this tool for sneaky purposes.",
            "4_39o", "'Use the Force. Yes. . . Now, the stone. Feel it.'",
            "4_108o", "Avian jungle-dweller. Fiercely territorial. Uses powerful talons to pick up and bear off victims. Carries up to nine times its own body weight. Feeds primarily on root lizards and vine snakes.",
            "4_108d", "Avian jungle-dweller. Fiercely territorial. Uses powerful talons to pick up and bear off victims. Carries up to nine times its own body weight. Feeds primarily on root lizards and vine snakes.",
            "4_110o", "Silicon-based spaceborne lifeform. Frequently called a 'power sucker.' Feeds on energy such as stellar radiation and electrical discharges. Absorbs minerals from starship hulls.",
            "4_110d", "Silicon-based spaceborne lifeform. Frequently called a 'power sucker.' Feeds on energy such as stellar radiation and electrical discharges. Absorbs minerals from starship hulls.");

    private static LocalDate date(String date) {
        String[] parts = date.split(",");
        return LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    @Test
    public void TextStatesHaveTheirPublishedTextAndDates() throws Exception {
        for (String[] state : STATES) {
            String id = state[0];
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
            assertEquals(id, state[1], card.getTitle());
            TextState textState = card.getTextState();
            assertEquals(id, id.substring(0, id.length() - 1), textState.currentId());
            assertEquals(id, id.endsWith("o") ? "Printed" : "D-E1", textState.label());
            assertEquals(id, date(state[2]), textState.printedOn());
            assertEquals(id, date(state[3]), textState.supersededOn());
            if (state[4] != null) {
                assertEquals(id, state[4], card.getGameText());
                assertNotEquals(id, state[4], LIBRARY.getSwccgoCardBlueprint(textState.currentId()).getGameText());
            }
        }
    }

    @Test
    public void TextStatesKeepTheStatisticsOfTheCurrentCard() throws Exception {
        for (String[] state : STATES) {
            String id = state[0];
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
            SwccgCardBlueprint current = LIBRARY.getSwccgoCardBlueprint(id.substring(0, id.length() - 1));
            assertEquals(id, current.getSide(), card.getSide());
            assertEquals(id, current.getUniqueness(), card.getUniqueness());
            assertEquals(id, current.getCardTypes(), card.getCardTypes());
            assertEquals(id, current.getCardSubtype(), card.getCardSubtype());
            assertEquals(id, current.getDestiny(), card.getDestiny());
            assertEquals(id, PRINTED_LORE.getOrDefault(id, current.getLore()), card.getLore());
            assertEquals(id, current.getExpansionSet(), card.getExpansionSet());
            assertEquals(id, current.getRarity(), card.getRarity());
        }
    }

    @Test
    public void DagobahPrintedHasItsPrintedTextOnBothSides() throws Exception {
        SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint("4_84o");
        assertEquals("Opponent's Force drains here are canceled. You may not Force drain here.", card.getLocationDarkSideGameText());
        assertEquals("During your deploy phase, you may deploy one Dagobah site directly from Reserve Deck. Shuffle, cut and replace.", card.getLocationLightSideGameText());
    }
}
