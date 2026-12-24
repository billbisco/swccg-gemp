package com.gempukku.swccgo.cards.set8.dark;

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

/** Endor Occupation */
public class Card_8_142_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("first", "7_77"); // Tatooine Celebration
                    put("second", "7_55"); // Cloud City Celebration
                    put("third", "7_57"); // Coruscant Celebration
                    put("firstSystem", "1_127"); // Tatooine
                    put("secondSystem", "5_76"); // Bespin
                    put("thirdSystem", "7_116"); // Coruscant
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("away", "1_124"); // Death Star: Docking Bay 327
                    put("strong", "1_21"); // Obi-Wan Kenobi
                    put("other", "1_28"); // Rebel Trooper
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("card", "8_142"); // Endor Occupation
                    put("forest", "8_158"); // Endor: Ancient Forest
                    put("darkForest", "8_161"); // Endor: Dark Forest
                    put("plain", "8_160"); // Endor: Bunker
                    put("scout", "1_194"); // Stormtrooper
                    put("scout2", "1_194"); // Stormtrooper
                    put("scout3", "1_194"); // Stormtrooper
                    put("scout4", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Endor Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
            scn.AttachCardsTo(scn.GetLSCard(name + "System"), scn.GetLSCard(name));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        if (opponentHoldsSense) {
            scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
            scn.MoveLocationToTable(scn.GetLSCard("away"));
            scn.MoveCardsToLocation(scn.GetLSCard("away"), scn.GetLSCard("strong"));
            scn.MoveLocationToTable(scn.GetDSCard("forest"));
            scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("scout"));
        }
        scn.SkipToDSTurn();
        return scn;
    }

    private void CancelEffect(String name) {
        var scn = GetEffectsOnTable(false);
        scn.DSPlayCard(scn.GetDSCard("card"), scn.GetLSCard(name).getTitle());
        scn.DSChooseCard(scn.GetLSCard(name));
        scn.PassAllResponses();
        for (String other : new String[] {"first", "second", "third"}) {
            if (other.equals(name))
                assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard(other));
            else
                assertTrue(scn.IsAttachedTo(scn.GetLSCard(other + "System"), scn.GetLSCard(other)));
        }
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void EndorOccupationCancelsTatooineCelebration() {
        CancelEffect("first");
    }

    @Test
    public void EndorOccupationCancelsCloudCityCelebration() {
        CancelEffect("second");
    }

    @Test
    public void EndorOccupationCancelsCoruscantCelebration() {
        CancelEffect("third");
    }

    @Test
    public void EndorOccupationCancelsTatooineCelebrationBeingDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("firstSystem"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("strong"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("other"));
        scn.MoveCardsToLSHand(scn.GetLSCard("first"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("first"));
        scn.LSChooseCard(scn.GetLSCard("firstSystem"));
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("first"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    /** You play the Interrupt while your opponent holds Sense and has a character of high ability on table. */
    private boolean SenseMayBePlayed(String action) {
        var scn = GetEffectsOnTable(true);
        scn.DSPlayCard(scn.GetDSCard("card"), action);
        if (action.contains("Tatooine Celebration"))
            scn.DSChooseCard(scn.GetLSCard("first"));
        scn.LSExpectDecision("Optional responses");
        return scn.LSCardPlayAvailable(scn.GetLSCard("sense"));
    }

    @Test
    public void EndorOccupationIsImmuneToSenseOnlyWhenCancelingAnEffect() {
        assertFalse(SenseMayBePlayed("Tatooine Celebration"));
        assertTrue(SenseMayBePlayed("Activate"));
    }

    /** You occupy the given number of Endor battlegrounds, an Endor site that is not a battleground and a battleground that is not on Endor. */
    private VirtualTableScenario GetEndorOccupied(int battlegrounds) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
            scn.MoveLocationToTable(scn.GetDSCard("darkForest"));
        scn.MoveLocationToTable(scn.GetDSCard("plain"));
        if (battlegrounds > 0)
            scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("scout"));
        if (battlegrounds > 1)
            scn.MoveCardsToLocation(scn.GetDSCard("darkForest"), scn.GetDSCard("scout2"));
        scn.MoveCardsToLocation(scn.GetDSCard("plain"), scn.GetDSCard("scout3"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("scout4"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void EndorOccupationActivatesOneForceForEachEndorBattlegroundYouOccupy() {
        var scn = GetEndorOccupied(2);
        scn.SkipToDSTurn();
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void EndorOccupationRequiresYouToOccupyAnEndorBattleground() {
        var scn = GetEndorOccupied(0);
        scn.SkipToDSTurn();
        assertTrue(scn.DSActionAvailable("Activate Force"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void EndorOccupationMayOnlyActivateForceDuringYourActivatePhase() {
        var scn = GetEndorOccupied(1);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
