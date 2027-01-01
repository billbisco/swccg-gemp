package com.gempukku.swccgo.cards.set1.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                    put("mos", "1_295");
                }},
                40, 40,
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
    public void ObiWanKenobiStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("obi").getBlueprint();

        assertEquals("Obi-Wan Kenobi", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    private void battleWithObiWan(VirtualTableScenario scn, int force) {
        var here = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        scn.MoveCardsToLocation(here, scn.GetLSCard("obi"), scn.GetDSCard("trooper"), scn.GetDSCard("tarkin"));
        scn.SkipToPhase(Phase.BATTLE);
        if (force > 0) scn.LSActivateForceCheat(force); else scn.DrainLSForcePileTo(0);
        scn.DSInitiateBattle(here);
    }


    @Test
    public void ObiWanKenobiMakesACharacterOfAbilityOneMoveAwayForOneForce() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetDSCard("trooper");
        var mos = scn.GetDSCard("mos");
        battleWithObiWan(scn, 2);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(obi, "Make a character move away or be lost");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(mos, trooper);
        assertFalse(scn.IsParticipatingInBattle(trooper));
    }

    @Test
    public void ObiWanKenobiMakesACharacterWhoDoesNotMoveAwayLost() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetDSCard("trooper");
        battleWithObiWan(scn, 2);
        scn.LSUseCardAction(obi, "Make a character move away or be lost");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
    }

    @Test
    public void ObiWanKenobiMayLeaveTheCharacterAlone() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetDSCard("trooper");
        battleWithObiWan(scn, 2);
        assertTrue(scn.LSCardActionAvailable(obi));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper));
    }

    @Test
    public void ObiWanKenobiNeedsOneForce() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        battleWithObiWan(scn, 0);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ObiWanKenobiDoesNothingToCharactersOfHigherAbility() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var tarkin = scn.GetDSCard("tarkin");
        var here = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(here, obi, tarkin);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(here);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ObiWanKenobiDoesNothingForABattleElsewhere() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, obi);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ObiWanKenobiIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), obi);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obi), scn.epsilon);
    }
}
