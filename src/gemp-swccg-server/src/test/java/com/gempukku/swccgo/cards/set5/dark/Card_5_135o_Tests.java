package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Dark Strike */
public class Card_5_135o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("swing", "5_72"); // Swing-And-A-Miss
                    put("dantooine", "1_122"); // Dantooine
                }},
                new HashMap<>() {{
                    put("card", "5_135o"); // Dark Strike
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DarkStrikePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dark Strike", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final String ADD = "Add 3";

    /** Vader swings a lightsaber at Luke (defense value 4), drawing the two destinies; Dark Side holds Dark Strike. */
    private VirtualTableScenario GetFired(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassForceUseResponses();
        return scn;
    }

    /** Passes responses until Dark Strike's action is offered, or no responses are left. */
    private boolean PassUntilOffered(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            if (scn.DSDecisionAvailable("esponses") && scn.DSCardPlayAvailable(scn.GetDSCard("card"), text)) return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
    @Test
    public void DarkStrikePrintedAddsExactlyThreeToTotalWeaponDestinyWhenYouTargetWithLightsaber() {
        for (int second : new int[] {0, 1}) {
            var scn = GetFired(1, second);
            assertTrue(PassUntilOffered(scn, ADD));
            scn.DSPlayCard(scn.GetDSCard("card"), ADD);
            scn.PassAllResponses();
            assertEquals(1 + second + 3 > 4, scn.GetLSCard("luke").isHit());
            assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
        }
    }
    @Test
    public void DarkStrikePrintedMakesJustHitCharacterImmediatelyLostForOneForce() {
        var scn = GetFired(6, 5);
        int lost = scn.GetDSLostPileCount();
        assertTrue(PassUntilOffered(scn, "lost"));
        scn.DSPlayCard(scn.GetDSCard("card"), "lost");
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
        assertEquals(lost + 1 + 1, scn.GetDSLostPileCount());
    }
    @Test
    public void DarkStrikePrintedMayNotMakeCharacterLostThatWasNotHit() {
        var scn = GetFired(1, 2);
        assertFalse(PassUntilOffered(scn, "lost"));
    }
    @Test
    public void DarkStrikePrintedCancelsSwingAndAMiss() {
        var scn = GetScenario();
        scn.MoveCardsToLSHand(scn.GetLSCard("swing"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("swing"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        if (scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 60 && !(scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("swing"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("swing"));
        assertTrue(PassUntilOffered(scn, "Cancel"));
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("swing"));
        assertTrue(scn.GetLSCard("luke").isHit());
    }
}
