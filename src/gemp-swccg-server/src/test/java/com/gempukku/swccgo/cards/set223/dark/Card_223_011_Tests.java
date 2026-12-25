package com.gempukku.swccgo.cards.set223.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_223_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("card", "223_11");
                    put("walker", "3_157");
                    put("cannon", "3_158");
                    put("generator", "3_115");
                    put("vader", "1_168");
                    put("plains", "3_148");
                    put("perimeter", "3_144");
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
    public void ElectroRangefinderVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Electro-Rangefinder", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.VIRTUAL_SET_23);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ElectroRangefinderVDeploysOnATATAndTakesCannonOrHothEpicEventFromUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("walker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("cannon"), scn.GetDSCard("generator"), scn.GetDSCard("vader"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("walker"));
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("cannon"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("walker"), scn.GetDSCard("card")));
    }
}
