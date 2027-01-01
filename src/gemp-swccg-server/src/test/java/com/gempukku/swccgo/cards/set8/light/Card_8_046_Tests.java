package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Endor Celebration */
public class Card_8_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_46"); // Endor Celebration
                    put("firstSystem", "1_127"); // Tatooine
                    put("secondSystem", "5_76"); // Bespin
                    put("thirdSystem", "1_135"); // Yavin 4
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("away", "1_124"); // Death Star: Docking Bay 327
                    put("scout", "1_28"); // Rebel Trooper
                    put("scout2", "1_28"); // Rebel Trooper
                    put("scout3", "1_28"); // Rebel Trooper
                    put("scout4", "1_28"); // Rebel Trooper
                    put("plain", "8_71"); // Endor: Chief Chirpa's Hut
                }},
                new HashMap<>() {{
                    put("first", "7_244"); // Tatooine Occupation
                    put("second", "7_223"); // Cloud City Occupation
                    put("third", "7_237"); // Rebel Base Occupation
                    put("strong", "1_168"); // Darth Vader
                    put("other", "1_194"); // Stormtrooper
                    put("sense", "1_267"); // Sense
                    put("forest", "8_158"); // Endor: Ancient Forest
                    put("darkForest", "8_161"); // Endor: Dark Forest
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorCelebrationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor Celebration", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your opponent's three Effects are on their systems, and you hold the Interrupt in your activate phase. */
    private VirtualTableScenario GetEffectsOnTable(boolean opponentHoldsSense) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : new String[] {"first", "second", "third"}) {
            scn.MoveLocationToTable(scn.GetLSCard(name + "System"));
            scn.AttachCardsTo(scn.GetLSCard(name + "System"), scn.GetDSCard(name));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (opponentHoldsSense) {
            scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
            scn.MoveLocationToTable(scn.GetLSCard("away"));
            scn.MoveCardsToLocation(scn.GetLSCard("away"), scn.GetDSCard("strong"));
            scn.MoveLocationToTable(scn.GetDSCard("forest"));
            scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("scout"));
        }
        scn.SkipToLSTurn();
        return scn;
    }

    private void CancelEffect(String name) {
        var scn = GetEffectsOnTable(false);
        scn.LSPlayCard(scn.GetLSCard("card"), scn.GetDSCard(name).getTitle());
        scn.LSChooseCard(scn.GetDSCard(name));
        scn.PassAllResponses();
        for (String other : new String[] {"first", "second", "third"}) {
            if (other.equals(name))
                assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard(other));
            else
                assertTrue(scn.IsAttachedTo(scn.GetLSCard(other + "System"), scn.GetDSCard(other)));
        }
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void EndorCelebrationCancelsTatooineOccupation() {
        CancelEffect("first");
    }

    @Test
    public void EndorCelebrationCancelsCloudCityOccupation() {
        CancelEffect("second");
    }

    @Test
    public void EndorCelebrationCancelsRebelBaseOccupation() {
        CancelEffect("third");
    }

    @Test
    public void EndorCelebrationCancelsTatooineOccupationBeingDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("firstSystem"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("strong"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetDSCard("other"));
        scn.MoveCardsToDSHand(scn.GetDSCard("first"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("first"));
        scn.DSChooseCard(scn.GetLSCard("firstSystem"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("first"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    /** You play the Interrupt while your opponent holds Sense and has a character of high ability on table. */
    private boolean SenseMayBePlayed(String action) {
        var scn = GetEffectsOnTable(true);
        scn.LSPlayCard(scn.GetLSCard("card"), action);
        if (action.contains("Tatooine Occupation"))
            scn.LSChooseCard(scn.GetDSCard("first"));
        scn.DSExpectDecision("Optional responses");
        return scn.DSCardPlayAvailable(scn.GetDSCard("sense"));
    }

    @Test
    public void EndorCelebrationIsImmuneToSenseOnlyWhenCancelingAnEffect() {
        assertFalse(SenseMayBePlayed("Tatooine Occupation"));
        assertTrue(SenseMayBePlayed("Activate"));
    }

    /** You occupy the given number of Endor battlegrounds, an Endor site that is not a battleground and a battleground that is not on Endor. */
    private VirtualTableScenario GetEndorOccupied(int battlegrounds) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
            scn.MoveLocationToTable(scn.GetDSCard("darkForest"));
        scn.MoveLocationToTable(scn.GetLSCard("plain"));
        if (battlegrounds > 0)
            scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("scout"));
        if (battlegrounds > 1)
            scn.MoveCardsToLocation(scn.GetDSCard("darkForest"), scn.GetLSCard("scout2"));
        scn.MoveCardsToLocation(scn.GetLSCard("plain"), scn.GetLSCard("scout3"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("scout4"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void EndorCelebrationActivatesOneForceForEachEndorBattlegroundYouOccupy() {
        var scn = GetEndorOccupied(2);
        scn.SkipToLSTurn();
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void EndorCelebrationRequiresYouToOccupyAnEndorBattleground() {
        var scn = GetEndorOccupied(0);
        scn.SkipToLSTurn();
        assertTrue(scn.LSActionAvailable("Activate Force"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void EndorCelebrationMayOnlyActivateForceDuringYourActivatePhase() {
        var scn = GetEndorOccupied(1);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
