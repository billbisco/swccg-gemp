package com.gempukku.swccgo.cards.set1.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lin", "1_18");
                    put("restraining_bolt", "1_38");
                }},
                new HashMap<>() {{
                    put("ds_droid", "1_192");
                }},
                10,
                10,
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
    public void RestrainingBoltStatsAndKeywordsAreCorrect() {
        /**
         * Title: Restraining Bolt
         * Uniqueness: Unrestricted
         * Side: Light
         * Type: Device
         * Destiny: 6
         */

        var scn = GetScenario();
        var card = scn.GetLSCard("restraining_bolt").getBlueprint();

        assertEquals("Restraining Bolt", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
        }});
        assertEquals(6, card.getDestiny(), scn.epsilon);
    }

    @Test
    public void RestrainingBoltStopsADroidFromMovingAndMayBeTransferredForFree() {
        var scn = GetScenario();
        var lin = scn.GetLSCard("lin");
        var bolt = scn.GetLSCard("restraining_bolt");
        var dsDroid = scn.GetDSCard("ds_droid");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, lin, dsDroid);
        scn.MoveCardsToLSHand(bolt);
        scn.SkipToLSTurn(Phase.DEPLOY);

        //test1: deploys on the opponent's droid, which may not move
        scn.LSDeployCard(bolt);
        scn.LSChooseCard(dsDroid);
        scn.PassAllResponses();
        assertEquals(dsDroid, bolt.getAttachedTo()); //test1
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), dsDroid)); //test1

        //test2: transferred to the other droid there, for free
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(bolt, "Transfer");
        scn.LSChooseCard(lin);
        scn.PassAllResponses();
        assertEquals(lin, bolt.getAttachedTo()); //test2
        assertEquals(force, scn.GetLSForcePileCount()); //test2
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), dsDroid)); //test2
    }
}
