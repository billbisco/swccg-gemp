package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

/** Secret Plans */
public class Card_7_240_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("harvest", "7_90"); // Harvest
                    put("owen", "1_22"); // Owen Lars
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "7_240"); // Secret Plans
                    put("shocking", "5_153"); // Shocking Revelation
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SecretPlansStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Secret Plans", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SecretPlansTakesShockingRevelationIntoHandOnceDuringOwnersControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("shocking"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("shocking"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("shocking"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Light Side plays Harvest, with Owen on table, to retrieve one card. */
    private void PlayHarvest(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("owen"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("harvest"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("harvest"), "etrieve");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
    }

    @Test
    public void SecretPlansLetsOpponentUseForceEqualToRetrievalToRetrieve() {
        var scn = GetScenario();
        scn.StartGame();
        PlayHarvest(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void SecretPlansCancelsRetrievalWhenOpponentDeclinesToUseForce() {
        var scn = GetScenario();
        scn.StartGame();
        PlayHarvest(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("trooper")));
    }

    @Test
    public void SecretPlansIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }
}
