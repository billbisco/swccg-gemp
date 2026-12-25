package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_183_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mother", "1_15");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("kitik", "1_183");
                    put("scout", "8_172");
                    put("bantha", "1_307");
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
    public void KitikKeedkakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kitik").getBlueprint();

        assertEquals("Kitik Keed'kak", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void KitikKeedkakIsLostAtSameSiteAsKalFalnlCndros() {
        var scn = GetScenario();
        var kitik = scn.GetDSCard("kitik");
        var mother = scn.GetLSCard("mother");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), kitik, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), mother);
        scn.SkipToPhase(Phase.CONTROL);
        assertAtLocation(scn.GetDSStartingLocation(), kitik);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mother);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, kitik);
        assertAtLocation(scn.GetDSStartingLocation(), mother);
    }

    @Test
    public void KitikKeedkakMayNotBoardEnclosedVehicle() {
        var scn = GetScenario();
        var kitik = scn.GetDSCard("kitik");
        var scout = scn.GetDSCard("scout");
        var bantha = scn.GetDSCard("bantha");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scout, bantha);
        scn.MoveCardsToDSHand(kitik);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(kitik);
        assertTrue(scn.DSHasCardChoicesAvailable(site, bantha));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scout));
    }
}
