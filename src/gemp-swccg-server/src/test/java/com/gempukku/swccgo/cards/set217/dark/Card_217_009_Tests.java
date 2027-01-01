package com.gempukku.swccgo.cards.set217.dark;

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

public class Card_217_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("eriadu", "217_9");
                    put("tarkin", "1_179");
                    put("destroyer", "1_302");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("mosEisley", "1_295");
                    put("dbay", "1_291");
                    put("alien", "6_126");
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
    public void EriaduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("eriadu").getBlueprint();

        assertEquals("Eriadu", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("eriadu")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("eriadu")));
        assertEquals(1, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_17);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetXwingDeployCost(boolean tarkinHere) {
        var scn = GetScenario();
        var eriadu = scn.GetDSCard("eriadu");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(eriadu);
        scn.MoveCardsToLocation(eriadu, destroyer);
        if (tarkinHere)
            scn.BoardAsPilot(destroyer, scn.GetDSCard("tarkin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("xwing"), eriadu);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EriaduYourStarshipsDeployPlusOneHereForLightSideWhileTarkinHere() {
        assertEquals(3, GetXwingDeployCost(true));
        assertEquals(2, GetXwingDeployCost(false));
    }

    @Test
    public void EriaduForceDrainIsPlusOneIfImperialsControlThreeBattlegrounds() {
        var scn = GetScenario();
        var eriadu = scn.GetDSCard("eriadu");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var mosEisley = scn.GetDSCard("mosEisley");
        var dbay = scn.GetDSCard("dbay");
        var alien = scn.GetDSCard("alien");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eriadu);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveLocationToTable(dbay);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToLocation(mosEisley, trooper2);
        scn.MoveCardsToLocation(dbay, alien);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), eriadu, scn.DS), scn.epsilon);
        scn.MoveCardsToLocation(dbay, tarkin);
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), eriadu, scn.DS), scn.epsilon);
    }
}
