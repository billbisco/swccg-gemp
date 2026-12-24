package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_37");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("core", "1_283");
                    put("deathStar", "2_143");
                    put("tyrant", "3_153");
                    put("anoat", "4_154");
                }},
                15, 15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void R3T2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(1, card.getPower(), scn.epsilon);
        assertTrue(card.hasLandspeedAttribute());
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.NAV_COMPUTER);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASTROMECH);
        }});
    }

    @Test
    public void R3T2HelpsYourCapitalStarshipWhileAboard() {
        var scn = GetScenario();
        //test1: Corellian Corvette is power 5 + 1, hyperspeed 3 + 2 and immune to attrition < 4 only while she is aboard
        var droid = scn.GetLSCard("card");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), corvette);
        assertEquals(5, scn.GetPower(corvette));
        assertEquals(3, scn.GetHyperspeed(corvette));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), corvette), scn.epsilon);
        scn.BoardAsPassenger(corvette, droid);
        assertEquals(6, scn.GetPower(corvette)); //test1
        assertEquals(5, scn.GetHyperspeed(corvette));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), corvette), scn.epsilon);
    }

    @Test
    public void R3T2DoesNotHelpAStarfighter() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        scn.BoardAsPassenger(xwing, scn.GetLSCard("card"));
        assertEquals(3, scn.GetPower(xwing));
        assertEquals(5, scn.GetHyperspeed(xwing));
    }

    private int ForceSpentToMoveDeathStar(VirtualTableScenario scn, PhysicalCardImpl droidSite) {
        var deathStar = scn.GetDSCard("deathStar");
        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveCardsToLocation(droidSite, scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(8);
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(deathStar, "Move");
        System.out.println("DBG " + scn.DescribeDecision(VirtualTableScenario.DS) + java.util.Arrays.toString(scn.DSGetMultipleChoices().toArray()));
        scn.PassAllResponses();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void R3T2AtCentralCoreMakesDeathStarNeedTwoMoreForceToMove() {
        //test1: 2 more with her at Central Core than elsewhere
        var scn = GetScenario();
        var scn2 = GetScenario();
        assertEquals(ForceSpentToMoveDeathStar(scn, scn.GetLSStartingLocation()) + 2,
                ForceSpentToMoveDeathStar(scn2, scn2.GetDSCard("core"))); //test1
    }
}
