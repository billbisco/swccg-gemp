package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("mara", "200_86");
                    put("camp", "1_293");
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
    public void MaraJadeWithLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mara").getBlueprint();

        assertEquals("Mara Jade With Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PREMIUM);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private int MoveCost(boolean lukeOnTable) {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var camp = scn.GetDSCard("camp");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, mara);
        if (lukeOnTable) scn.MoveCardsToLocation(elsewhere, luke);
        assertEquals(lukeOnTable ? 5 : 4, scn.GetPower(mara));
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(mara, camp);
        scn.PassAllResponses();
        assertAtLocation(camp, mara);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void MaraJadeWithLightsaberGainsPowerAndMovesFreeWhileLukeOnTable() {
        assertEquals(0, MoveCost(true));
        assertEquals(1, MoveCost(false));
    }

    private VirtualTableScenario SwingAtLuke(int first, int second) {
        var scn = GetScenario();
        var mara = scn.GetDSCard("mara");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, mara, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(first);
        scn.PrepareDSDestiny(second);
        scn.DSUseCardAction(mara, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MaraJadeWithLightsaberLightsaberHitsAndMakesForfeitZeroWhenTotalDestinyExceedsDefenseValue() {
        var scn = SwingAtLuke(2, 3);
        var luke = scn.GetLSCard("luke");
        assertTrue(luke.isHit());
        assertEquals(0, scn.GetForfeit(luke));
        assertFalse(SwingAtLuke(1, 3).GetLSCard("luke").isHit());
    }
}
