package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_60_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sullust", "9_60");
                    put("xwing", "1_146");
                    put("moncal", "9_59");
                }},
                new HashMap<>() {{
                    put("tiescout", "1_305");
                    put("endor", "8_157");
                    put("deathstar", "9_142");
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
    public void SullustStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sullust").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void CheckMoveCost(VirtualTableScenario scn, PhysicalCardImpl from, PhysicalCardImpl to, int cost) {
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(from, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, "hyperspeed");
        scn.LSChooseCard(to);
        scn.PassAllResponses();
        assertAtLocation(to, xwing);
        assertEquals(force - cost, scn.GetLSForcePileCount());
    }

    @Test
    public void SullustYourStarshipMovesFreeToMonCalamari() {
        var scn = GetScenario();
        var sullust = scn.GetLSCard("sullust");
        var moncal = scn.GetLSCard("moncal");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(moncal);
        CheckMoveCost(scn, sullust, moncal, 0);
    }

    @Test
    public void SullustYourStarshipMovesFreeFromMonCalamari() {
        var scn = GetScenario();
        var sullust = scn.GetLSCard("sullust");
        var moncal = scn.GetLSCard("moncal");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(moncal);
        CheckMoveCost(scn, moncal, sullust, 0);
    }

    @Test
    public void SullustYourStarshipMovesForOneLessToSystemOrbitedByDeathStarII() {
        var scn = GetScenario();
        //test1: Endor itself makes it cost 2
        var sullust = scn.GetLSCard("sullust");
        var endor = scn.GetDSCard("endor");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(deathstar);
        assertEquals(endor.getTitle(), deathstar.getSystemOrbited());
        CheckMoveCost(scn, sullust, endor, 1);
    }

    @Test
    public void SullustYourStarshipMovesFreeToDeathStarII() {
        var scn = GetScenario();
        var sullust = scn.GetLSCard("sullust");
        var endor = scn.GetDSCard("endor");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(deathstar);
        CheckMoveCost(scn, sullust, deathstar, 0);
    }

    @Test
    public void SullustYourStarshipPaysFullToMoveToEndorWithoutDeathStarII() {
        var scn = GetScenario();
        //test1: Endor itself makes it cost 2
        var sullust = scn.GetLSCard("sullust");
        var endor = scn.GetDSCard("endor");

        scn.StartGame();

        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(endor);
        CheckMoveCost(scn, sullust, endor, 2);
    }

    @Test
    public void SullustOpponentsStarshipPaysToMoveToMonCalamari() {
        var scn = GetScenario();
        var sullust = scn.GetLSCard("sullust");
        var moncal = scn.GetLSCard("moncal");
        var tiescout = scn.GetDSCard("tiescout");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(moncal);
        scn.MoveCardsToLocation(sullust, tiescout);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(tiescout, "hyperspeed");
        scn.DSChooseCard(moncal);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void SullustOpponentsStarshipsDeployPlusOneHere() {
        var scn = GetScenario();
        //test1: TIE Scout costs 2 + 1
        var sullust = scn.GetLSCard("sullust");
        var tiescout = scn.GetDSCard("tiescout");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveCardsToDSHand(tiescout);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tiescout);
        scn.DSChooseCard(sullust);
        scn.PassAllResponses();
        assertAtLocation(sullust, tiescout);
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test1
    }

    @Test
    public void SullustOpponentsStarshipsDeployForPrintedCostElsewhereAndYoursHere() {
        var scn = GetScenario();
        var sullust = scn.GetLSCard("sullust");
        var xwing = scn.GetLSCard("xwing");
        var moncal = scn.GetLSCard("moncal");
        var tiescout = scn.GetDSCard("tiescout");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(moncal);
        scn.MoveCardsToLSHand(xwing);
        scn.MoveCardsToDSHand(tiescout);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(tiescout);
        scn.DSChooseCard(moncal);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(sullust);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void SullustHasTwoLightAndOneDarkForceIcon() {
        var scn = GetScenario();
        var sullust = scn.GetLSCard("sullust");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        assertEquals(2, scn.GetLSIconsOnLocation(sullust));
        assertEquals(1, scn.GetDSIconsOnLocation(sullust));
    }
}
