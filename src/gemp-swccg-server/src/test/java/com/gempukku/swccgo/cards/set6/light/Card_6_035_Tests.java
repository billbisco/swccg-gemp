package com.gempukku.swccgo.cards.set6.light;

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
import static org.junit.Assert.assertFalse;

public class Card_6_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rennek", "6_35");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bubo", "6_138");
                    put("tk", "1_194");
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
    public void RennekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rennek").getBlueprint();

        assertEquals("Rennek", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RennekAddsOneToHisPowerUpToThreeTimesPerTurnForOneForceEach() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rennek"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(0);
        scn.LSActivateForceCheat(5);
        for (int i = 1; i <= 3; ++i) {
            scn.LSUseCardAction(scn.GetLSCard("rennek"));
            scn.PassAllResponses();
            assertEquals(1 + i, scn.GetPower(scn.GetLSCard("rennek")));
            assertEquals(5 - i, scn.GetLSForcePileCount());
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("rennek")));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetPower(scn.GetLSCard("rennek")));
    }

    @Test
    public void RennekStopsOpponentsCreatureAtSameSiteFromAttackingYourCharacters() {
        for (boolean rennek : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("bubo"));
            if (rennek)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rennek"));
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(!rennek, scn.DSActionAvailable("Initiate attack"));
        }
    }

    @Test
    public void RennekStopsCreatureAtSameSiteFromBeingAttacked() {
        for (boolean rennek : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("bubo"));
            if (rennek)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rennek"));
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(!rennek, scn.LSCardActionAvailable(scn.GetDSStartingLocation(), "attack"));
        }
    }
}
