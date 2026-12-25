package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_210_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cantina", "1_128");
                    put("narrow", "1_98");
                    put("door", "2_45");
                    put("barrier", "1_105");
                    put("obi", "1_21");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("controls", "1_210");
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void BlastDoorControlsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("controls").getBlueprint();

        assertEquals("Blast Door Controls", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Panels control blast doors and key security lock-downs during alerts. Luke destroyed one, locking Imperial forces out of Hangar Bay 327.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
    }

    private VirtualTableScenario dsBattle(boolean controlsOnTable, String card) {
        var scn = GetScenario();
        var site = scn.GetLSCard("cantina");
        scn.StartGame();
        if(controlsOnTable)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("controls"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.LSActivateForceCheat(3);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void BlastDoorControlsCancelsRebelBarrierJustPlayed() {
        var scn = GetScenario();
        var barrier = scn.GetLSCard("barrier");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("controls"));
        scn.MoveCardsToLSHand(barrier);
        scn.MoveCardsToDSHand(vader);
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"));
        scn.DSActivateForceCheat(8);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vader);
        scn.DSChooseCard(site);
        scn.PassForceUseResponses();
        scn.LSPlayCard(barrier);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(site));
    }

    @Test
    public void BlastDoorControlsCancelsNarrowEscapeJustPlayed() {
        var scn = dsBattle(true, "narrow");
        scn.LSPlayCard(scn.GetLSCard("narrow"));
        scn.LSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("obi"), scn.GetLSCard("han")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("narrow"));
    }

    @Test
    public void BlastDoorControlsCancelsBlastTheDoorKidJustPlayed() {
        var scn = dsBattle(true, "door");
        scn.LSPlayCard(scn.GetLSCard("door"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("obi"), scn.GetLSCard("han"), scn.GetDSCard("vader")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("door"));
    }

    @Test
    public void BlastDoorControlsAbsentLetsBlastTheDoorKidExcludeCharacters() {
        var scn = dsBattle(false, "door");
        scn.LSPlayCard(scn.GetLSCard("door"));
        scn.PassAllResponses();
        assertFalse(scn.gameState().isDuringBattle() && scn.IsParticipatingInBattle(scn.GetLSCard("obi")));
    }
}
