package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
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
import static org.junit.Assert.assertTrue;

public class Card_6_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_48");
                    put("rebel", "1_28");
                    put("desert", "7_130");
                    put("hoth", "3_58");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                }},
                60, 60,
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
    public void WorrtStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Worrt", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getFerocity(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.GUARD);
        }});
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void WorrtDeploysToPlanetSitesExceptHoth() {
        var scn = GetScenario();
        var hoth = scn.GetLSCard("hoth");
        var card = scn.GetLSCard("card");
        var dsite = scn.GetDSStartingLocation();
        var lsite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(3);
        scn.LSDeployCard(card);
        assertTrue(scn.LSHasCardChoiceAvailable(dsite));
        assertFalse(scn.LSHasCardChoiceAvailable(hoth));
        assertFalse(scn.LSHasCardChoiceAvailable(lsite)); //a mobile site
    }

    @Test
    public void WorrtKeepsOpponentsCharactersPresentAtATatooineSiteFromUsingLandspeed() {
        var scn = GetScenario();
        var desert = scn.GetLSCard("desert");
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(dsite, card, trooper);
        scn.MoveCardsToLocation(desert, trooper2);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(trooper2));
        assertFalse(scn.DSMoveAvailable(trooper));
    }

    @Test
    public void WorrtLeavesYourOwnCharactersFreeToMoveAndNeverAttacksThem() {
        var scn = GetScenario();
        var desert = scn.GetLSCard("desert");
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(dsite, card, rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(card, "Initiate attack"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(rebel));
    }

    @Test
    public void WorrtAttacksOpponentsCharacter() {
        var scn = GetScenario();
        var dsite = scn.GetDSStartingLocation();
        var card = scn.GetLSCard("card");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(dsite, card, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCardActionAvailable(card, "Initiate attack"));
        scn.LSUseCardAction(card, "Initiate attack");
        dbg(scn);
    }

    private static void dbg(VirtualTableScenario scn) {
        for (String p : new String[]{scn.DS, scn.LS}) {
            var d = scn.GetAwaitingDecision(p);
            if (d == null) continue;
            var a = d.getDecisionParameters();
            var b = new StringBuilder();
            for (String k : new String[]{"actionText", "results", "cardId", "blueprintId", "selectable", "max"}) if (a.get(k) != null) b.append(" ").append(k).append("=").append(String.join(",", a.get(k)));
            System.out.println("DBG " + scn.GetCurrentPhase() + " " + p + " " + d.getText() + b);
        }
    }
}
