package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** JS-1975 */
public class Card_223_015_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grogu", "216_29"); // Grogu
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("blaster2", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "223_15"); // JS-1975
                    put("bike", "8_169"); // Speeder Bike
                    put("bike2", "8_169"); // Speeder Bike
                    put("biker", "8_92"); // Biker Scout Trooper
                    put("gideon", "212_2"); // Moff Gideon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JS1975StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("JS-1975", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_23);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BIKER_SCOUT);
            add(Keyword.IMPERIAL_REMNANT);
        }});
    }

    @Test
    public void JS1975AddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("bike")));
    }

    @Test
    public void JS1975MayTakeGideonIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("gideon"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand");
        scn.DSChooseCard(scn.GetDSCard("gideon"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("gideon"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void JS1975GroguIsForfeitMinusTwoHereWhilePilotingSpeederBike() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike"), scn.GetLSCard("grogu"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("grogu"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("card"));
        assertEquals(forfeit - 2, scn.GetForfeit(scn.GetLSCard("grogu")));
    }

    private boolean HitsSpeederBike(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bike2"), scn.GetLSCard("trooper"));
        scn.BoardAsPilot(scn.GetDSCard("bike2"), scn.GetDSCard("biker"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("bike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("bike2"));
        scn.PassAllResponses();
        return scn.GetDSCard("bike2").isHit();
    }

    @Test
    public void JS1975SubtractsOneFromOpponentsWeaponDestinyTargetingYourSpeederBikesHereOnly() {
        assertFalse(HitsSpeederBike(true));
        assertTrue(HitsSpeederBike(false));
    }
}
