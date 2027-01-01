package com.gempukku.swccgo.cards.set204.light;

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

public class Card_204_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jakku", "204_26");
                    put("falcon", "206_8");
                    put("otherFalcon", "1_143");
                    put("rebel", "1_11");
                }},
                new HashMap<>() {{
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
    public void JakkuStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("jakku").getBlueprint();

        assertEquals("Jakku", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("jakku")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("jakku")));
        assertEquals(4, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JakkuForceDrainIsPlusOneIfEpisodeVIIFalconHere() {
        var scn = GetScenario();
        var jakku = scn.GetLSCard("jakku");
        var falcon = scn.GetLSCard("falcon");
        var otherFalcon = scn.GetLSCard("otherFalcon");

        scn.StartGame();
        scn.MoveLocationToTable(jakku);
        scn.MoveCardsToLocation(jakku, otherFalcon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), jakku, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(jakku, falcon);
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), jakku, scn.LS), scn.epsilon);
    }

    @Test
    public void JakkuImperialStarshipsDeployForOneMoreHere() {
        var scn = GetScenario();
        var jakku = scn.GetLSCard("jakku");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(jakku);
        scn.MoveCardsToDSHand(tie);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(tie, jakku);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }
}
