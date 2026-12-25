package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bow To The First Order */
public class Card_204_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "204_47");
                    put("finalizer", "204_54");
                    put("kylo", "204_43");
                    put("phasma", "204_38");
                    put("vader", "1_168");
                    put("guard", "1_194");
                    put("site", "204_53");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BowToTheFirstOrderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bow To The First Order", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BowToTheFirstOrderDeploysOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }

    @Test
    public void BowToTheFirstOrderTakesFinalizerIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetDSCard("finalizer"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("finalizer"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose card"))
            scn.DSChooseCard(scn.GetDSCard("finalizer"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("finalizer"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void BowToTheFirstOrderTakesCardFromUsedPileOncePerCharacterDeployedToEpisodeVIIBattleground() {
        //test1: Kylo at an [Episode VII] battleground; test2: not Kylo again; test3: not at a battleground without that icon
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("kylo"), scn.GetDSCard("phasma"));
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("guard"), scn.GetDSCard("vader"));
        scn.DSDeployCard(scn.GetDSCard("kylo"));
        scn.DSChooseCard(scn.GetDSCard("site"));
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader")); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("kylo"));
        scn.EnsureDSForcePile(12);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(12);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("vader"));
        scn.DSDeployCard(scn.GetDSCard("kylo"));
        scn.DSChooseCard(scn.GetDSCard("site"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").getZone() == Zone.HAND); //test2
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSCard("phasma"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("vader").getZone() == Zone.HAND); //test3
    }
}
