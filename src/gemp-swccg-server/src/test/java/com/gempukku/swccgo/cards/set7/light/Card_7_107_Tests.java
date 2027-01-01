package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_7_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("formation", "7_107");
                    put("speeder1", "3_69");
                    put("speeder2", "3_69");
                    put("speeder3", "3_69");
                    put("ridge", "3_62");
                    put("trench", "3_63");
                    put("perimeter", "3_56");
                    put("duneSea", "1_130");
                    put("jawaCamp", "1_131");
                    put("hutt", "6_86");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                10,
                20,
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
    public void T47BattleFormationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("formation").getBlueprint();

        assertEquals("T-47 Battle Formation", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void T47BattleFormationAddsTwoToForceDrainsAtHothForThisTurnOnly() {
        var scn = GetScenario();
        var formation = scn.GetLSCard("formation");
        var speeder1 = scn.GetLSCard("speeder1");
        var speeder2 = scn.GetLSCard("speeder2");
        var speeder3 = scn.GetLSCard("speeder3");
        var ridge = scn.GetLSCard("ridge");
        var trench = scn.GetLSCard("trench");
        var perimeter = scn.GetLSCard("perimeter");

        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(trench);
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(ridge, speeder1);
        scn.MoveCardsToLocation(trench, speeder2);
        scn.MoveCardsToLocation(perimeter, speeder3);
        scn.MoveCardsToLSHand(formation);
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSPlayCard(formation, "Add to Force drains");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, formation);
        scn.DSPass();
        scn.LSForceDrainAt(ridge);
        scn.PassAllResponses();
        assertEquals(3, scn.GetForceDrainTotal(), scn.epsilon);
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
        }
        scn.PassAllResponses();

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(ridge);
        scn.PassAllResponses();
        assertEquals(1, scn.GetForceDrainTotal(), scn.epsilon);
    }

    @Test
    public void T47BattleFormationAddsOneToForceDrainsAwayFromHoth() {
        var scn = GetScenario();
        var formation = scn.GetLSCard("formation");
        var speeder1 = scn.GetLSCard("speeder1");
        var speeder2 = scn.GetLSCard("speeder2");
        var speeder3 = scn.GetLSCard("speeder3");
        var duneSea = scn.GetLSCard("duneSea");
        var jawaCamp = scn.GetLSCard("jawaCamp");
        var hutt = scn.GetLSCard("hutt");

        scn.StartGame();
        scn.MoveLocationToTable(duneSea);
        scn.MoveLocationToTable(jawaCamp);
        scn.MoveLocationToTable(hutt);
        scn.MoveCardsToLocation(duneSea, speeder1);
        scn.MoveCardsToLocation(jawaCamp, speeder2);
        scn.MoveCardsToLocation(hutt, speeder3);
        scn.MoveCardsToLSHand(formation);
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSPlayCard(formation, "Add to Force drains");
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(duneSea);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal(), scn.epsilon);
    }

    @Test
    public void T47BattleFormationNeedsThreeSitesOnTheSamePlanet() {
        var scn = GetScenario();
        var formation = scn.GetLSCard("formation");
        var speeder1 = scn.GetLSCard("speeder1");
        var speeder2 = scn.GetLSCard("speeder2");
        var speeder3 = scn.GetLSCard("speeder3");
        var ridge = scn.GetLSCard("ridge");
        var trench = scn.GetLSCard("trench");
        var duneSea = scn.GetLSCard("duneSea");

        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(trench);
        scn.MoveLocationToTable(duneSea);
        scn.MoveCardsToLocation(ridge, speeder1);
        scn.MoveCardsToLocation(trench, speeder2);
        scn.MoveCardsToLocation(duneSea, speeder3);
        scn.MoveCardsToLSHand(formation);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(formation));
    }

    @Test
    public void T47BattleFormationCancelsForceDrainAtSiteAdjacentToYourT47() {
        var scn = GetScenario();
        var formation = scn.GetLSCard("formation");
        var speeder1 = scn.GetLSCard("speeder1");
        var ridge = scn.GetLSCard("ridge");
        var trench = scn.GetLSCard("trench");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(trench);
        assertTrue(scn.IsAdjacentTo(ridge, trench));
        scn.MoveCardsToLocation(ridge, trooper);
        scn.MoveCardsToLocation(trench, speeder1);
        scn.MoveCardsToLSHand(formation);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(ridge);
        int lifeForce = scn.GetLSLifeForceRemaining();
        scn.LSPlayCard(formation, "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lifeForce, scn.GetLSLifeForceRemaining());
        assertInZone(Zone.LOST_PILE, formation);
    }

    @Test
    public void T47BattleFormationCannotCancelForceDrainAtNonAdjacentSite() {
        var scn = GetScenario();
        var formation = scn.GetLSCard("formation");
        var speeder1 = scn.GetLSCard("speeder1");
        var ridge = scn.GetLSCard("ridge");
        var duneSea = scn.GetLSCard("duneSea");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveLocationToTable(duneSea);
        assertFalse(scn.IsAdjacentTo(ridge, duneSea));
        scn.MoveCardsToLocation(ridge, trooper);
        scn.MoveCardsToLocation(duneSea, speeder1);
        scn.MoveCardsToLSHand(formation);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(ridge);
        assertTrue(scn.LSAnyDecisionsAvailable());
        assertFalse(scn.LSCardPlayAvailable(formation));
    }
}
