package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.collection.TextStateCardPool;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * White-border Decipher reprints whose text plays differently (docs/legacy-versions.md, "White-border reprints"): ids
 * 5x_, 6x_ and 71_ are text states of the black-border card with the same number. The expected texts are those read from
 * the reprinted cards. Played tests: {@link WhiteBorderReprintsGameplayTests}.
 */
public class WhiteBorderReprintsTests {
    private static SwccgCardBlueprintLibrary library;
    private static SwccgoFormatLibrary formats;

    /** Id, title, first day in force, day superseded, text. */
    private static final String[][] REPRINTS = {
            {"51_142", "Gold 5", "1996,4,1", "2017,5,31",
                    "May add 2 pilots or passengers, and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed."},
            {"51_145", "Red 3", "1996,4,1", "2017,5,31",
                    "May add 1 pilot and 1 astromech. Must have pilot aboard to use power, maneuver or hyperspeed."},
            {"53_44", "It Can Wait", "1998,10,1", "1998,11,1",
                    "If opponent just deployed a card (except an Immediate Effect), use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, if possible, opponent must redeploy that card (for free) using same target(s)."},
            {"53_127", "I'd Just As Soon Kiss A Wookiee", "1998,10,1", "1998,11,1",
                    "If opponent just deployed a card (except an Immediate Effect), use 3 Force to return it to opponent's hand. Any Force used to deploy that card remains used. On opponent's next turn, if possible, opponent must redeploy that card (for free) using same target(s)."},
            {"52_80", "Motti Seeker", "1998,9,1", "2013,4,16",
                    "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase (like a character) at normal use of the Force. When present with Motti or a pilot of ability < 3, choose one to be lost. Seeker also lost."},
            {"52_160", "Leia Seeker", "1998,9,1", "2013,4,16",
                    "Use 1 Force to deploy on opponent's side at any unoccupied site. Moves during your control phase, like a character, at normal use of the Force. When present with Leia or a warrior of ability < 3, choose one to be lost. Seeker also lost."},
            {"52_125", "Spice Mines Of Kessel", "1998,9,1", "2017,3,1",
                    "Deploy on Kessel (may not be moved). Target one captive and one trooper to escort captive. When targets reach Utinni Effect, retrieve Force equal to captive's forfeit (captive and Utinni Effect lost)."},
            {"53_28", "Artillery Remote", "1998,10,1", "2023,10,7",
                    "Use 2 Force to deploy on your warrior. Your artillery weapons anywhere on same planet may fire without a warrior present. Also, once during each of your control phases, one of your artillery weapons on same planet may be fired."},
            {"53_31", "R2 Sensor Array", "1998,10,1", null,
                    "Deploy on your R-unit droid. Your characters present may move as a 'react' from a creature attack. Also, adds 3 to search party destiny draws at same and adjacent sites."},
            {"54_57", "Moving To Attack Position", "1999,12,1", "2017,5,31",
                    "Target your starfighter participating in a battle at a system or sector. For remainder of turn, starfighter may not move, is immune to attrition and, if piloted by a Corellian, is power +2."},
            {"54_69", "We Can Still Outmaneuver Them", "1999,12,1", "2013,4,16",
                    "USED: Take one Collision! or Egregious Pilot Error into hand from Reserve Deck; reshuffle. LOST: If opponent just initiated a battle with at least two capital starships where you have a lone starfighter, add two battle destiny."},
            {"54_123", "He Is Not Ready", "1999,12,1", "2013,4,16",
                    "Deploy on opponent's character. Subtracts 2 from that character's training destiny draws. OR Deploy on an opponent's pilot at a site. During each of opponent's move phases, opponent must choose to move that character, lose that character or lose 1 Force."},
            {"54_125", "Knowledge And Defense", "1999,12,1", "2002,1,29",
                    "Insert in opponent's Reserve Deck. When Effect reaches top it is lost, but opponent may not initiate any battles (no locations are considered to be battlegrounds) for remainder of turn. (Immune to Alter.)"},
            {"54_127", "Lost In Space", "1999,12,1", "2013,4,16",
                    "If a starfighter was just lost at a system or sector, return one of its pilots there (deploy on pilot until captured or rescued by a capital starship). Has no presence. Does not participate in battles or attacks. Targetable by starship weapons (defense value = 0)."},
            {"54_132", "Sudden Impact", "1999,12,1", "2013,4,16",
                    "Deploy on any Effect or Utinni Effect (except those immune to Alter). Once during each of owner's draw phases, if you occupy an asteroid sector, owner must choose to either lose 1 Force or lose that Effect or Utinni Effect. (Immune to Alter.)"},
            {"54_143", "HoloNet Transmission", "1999,12,1", "2002,1,29",
                    "USED: Cancel Transmission Terminated. LOST: Take one Imperial or Visage Of The Emperor into hand from Reserve Deck; reshuffle."},
            {"54_172", "TIE Avenger", "1999,12,1", "2013,4,16",
                    "Deploys -1 to same location as your Imperial capital starship. May add 1 pilot. Boosted TIE Cannon may deploy aboard."},
            {"54_178", "IG-88's Pulse Cannon", "1999,12,1", "2013,4,16",
                    "Use 1 Force to deploy on IG-88, 4 on your other warrior. Adds 2 to power. May target X non-droid characters using X Force. Draw destiny for each. If destiny = 0, character is power -1 and forfeit -1 until end of turn. If destiny -1 > defense value, target hit."},
    };

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
        formats = new SwccgoFormatLibrary(library);
    }

    private static LocalDate date(String date) {
        if (date == null)
            return null;
        String[] parts = date.split(",");
        return LocalDate.of(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
    }

    private static String bareId(String id) {
        return id.substring(1);
    }

    @Test
    public void WhiteBorderIdsAreTextStatesOfTheBlackBorderCard() {
        assertEquals("1_164", TextState.currentIdOf("51_164"));
        assertEquals("1_164", TextState.currentIdOf("51_164o"));
        assertEquals("2_80", TextState.currentIdOf("52_80"));
        assertEquals("3_44", TextState.currentIdOf("53_44*"));
        assertEquals("4_127", TextState.currentIdOf("54_127^"));
        assertEquals("3_126", TextState.currentIdOf("63_126"));
        assertEquals("1_12", TextState.currentIdOf("71_12"));
        assertEquals(TextState.REPRINT, TextState.stateOf("53_44"));
        assertEquals("o", TextState.stateOf("51_164o"));
        // The anthology previews keep their aliases to 105_ and 107_; black-border ids and other sets are no reprints
        for (String id : new String[]{"57_12", "58_22", "59_79", "3_44", "5_44", "1_53", "253_4", "53_x", "53"})
            assertNull(id, TextState.currentIdOf(id));
        // A reprint without a card of its own (it plays as the black-border card) is an unknown card
        assertNull(library.getSwccgoCardBlueprint("53_45"));
        assertNull(library.getSwccgoCardBlueprint("51_164"));
    }

    @Test
    public void ReprintsHaveTheirPublishedTextAndAreTheSameCard() {
        for (String[] reprint : REPRINTS) {
            String id = reprint[0];
            SwccgCardBlueprint card = library.getSwccgoCardBlueprint(id);
            SwccgCardBlueprint current = library.getSwccgoCardBlueprint(bareId(id));
            assertEquals(id, reprint[1], card.getTitle());
            assertEquals(id, reprint[4], card.getGameText());
            assertEquals(id, bareId(id), card.getTextState().currentId());
            String label = id.startsWith("51_") ? "Unlimited" : "Revised";
            assertEquals(id, label, card.getTextState().label());
            assertEquals(id, date(reprint[2]), card.getTextState().printedOn());
            assertEquals(id, date(reprint[3]), card.getTextState().supersededOn());
            assertEquals(id, reprint[1] + " [" + label + "]", GameUtils.getFullName(card).replace("\u2022", ""));
            assertEquals(id, current.getDestiny(), card.getDestiny());
            assertEquals(id, current.getCardSubtype(), card.getCardSubtype());
            assertEquals(id, id.equals("54_123") ? Uniqueness.UNRESTRICTED : current.getUniqueness(), card.getUniqueness());
            assertTrue(id, TextStateCardPool.implementedIds(library).contains(id));
        }
        SwccgCardBlueprint commStation = library.getSwccgoCardBlueprint("54_159");
        assertEquals("If you occupy with Tarkin, Piett or any admiral, your starships may 'react' to Executor's location.", commStation.getLocationDarkSideGameText());
        assertEquals("If you control, your starships may move away from battle at Executor's location as a 'react.'", commStation.getLocationLightSideGameText());
    }

    private static SwccgDeck deck(String... cards) {
        SwccgDeck deck = new SwccgDeck("white border");
        for (String card : cards)
            deck.addCard(card);
        while (deck.getCards().size() < 60)
            deck.addCard("1_28"); // Rebel Trooper
        return deck;
    }

    @Test
    public void ReprintsAreLegalOnlyWhereTextStatesAreLegal() throws DeckInvalidException {
        formats.getFormat("anything_goes").validateDeck(deck("53_44", "3_44o", "3_44", "54_57"));
        for (String id : List.of("53_44", "54_57")) {
            try {
                formats.getFormat("open").validateCard(id, false);
                fail(id + " must not be legal in Open");
            } catch (DeckInvalidException expected) {
                assertTrue(expected.getMessage(), expected.getMessage().contains("older text"));
            }
        }
    }
}
