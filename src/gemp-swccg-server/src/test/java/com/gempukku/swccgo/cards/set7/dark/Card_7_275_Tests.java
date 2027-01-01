package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_275_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("alien", "6_9");
                    put("bay", "12_74");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("coruscant", "7_275");
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CoruscantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("coruscant").getBlueprint();

        assertEquals("Coruscant", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("coruscant")));
        assertEquals(0, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int DrainAmount(VirtualTableScenario scn, String player) {
        return (int) scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("coruscant"), player);
    }

    @Test
    public void CoruscantForceDrainIsPlusOneWhenControlledWithAStarDestroyer() {
        var scn = GetScenario();
        var coruscant = scn.GetDSCard("coruscant");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(coruscant, destroyer);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(coruscant);
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetLSIconsOnLocation(coruscant) + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void CoruscantLightSideForceDrainIsMinusOne() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var coruscant = scn.GetDSCard("coruscant");

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveCardsToLocation(coruscant, xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(coruscant);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void CoruscantKeepsRebelsFromDeployingToRelatedSitesWhileControlledWithAStarDestroyer() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var alien = scn.GetLSCard("alien");
        var bay = scn.GetLSCard("bay");
        var coruscant = scn.GetDSCard("coruscant");
        var destroyer = scn.GetDSCard("destroyer");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(coruscant);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(coruscant, destroyer);
        scn.MoveCardsToLSHand(rebel, alien);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(rebel);
        assertTrue(scn.LSHasCardChoiceNotAvailable(bay));
        assertTrue(scn.LSHasCardChoiceAvailable(lsSite));
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(alien);
        assertTrue(scn.LSHasCardChoiceAvailable(bay));
    }
}
