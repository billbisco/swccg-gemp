package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_100o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("deathSquadron", "3_100o");
                    put("devastator", "1_301");
                    put("avenger", "4_166");
                    put("system", "1_289");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void DeathSquadronPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("deathSquadron").getBlueprint();

        assertEquals("Death Squadron", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void DeathSquadronPrintedDeploysOnASystemOnly() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var deathSquadron = scn.GetDSCard("deathSquadron");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToDSHand(deathSquadron);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(deathSquadron);
        assertTrue(scn.DSHasCardChoiceAvailable(system));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(system, deathSquadron));
    }

    @Test
    public void DeathSquadronPrintedAddsNumberOfYourStarshipsPresentToYourTotalPowerThere() {
        //test1: 2 starships, total power +2
        //test2: opponent's total power is not changed
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var devastator = scn.GetDSCard("devastator");
        var avenger = scn.GetDSCard("avenger");
        var xwing = scn.GetLSCard("xwing");
        var deathSquadron = scn.GetDSCard("deathSquadron");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, devastator, avenger, xwing);
        int power = scn.GetPower(devastator) + scn.GetPower(avenger);
        int xwingPower = scn.GetPower(xwing);
        scn.AttachCardsTo(system, deathSquadron);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(power + 2, scn.GetDSTotalPower()); //test1
        assertEquals(xwingPower, scn.GetLSTotalPower()); //test2
    }

    @Test
    public void DeathSquadronPrintedLetsYourTroopersShuttleToRelatedSitesForFree() {
        //test1: a stormtrooper may shuttle with no Force, Vader may not
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var devastator = scn.GetDSCard("devastator");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        var deathSquadron = scn.GetDSCard("deathSquadron");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, devastator);
        scn.BoardAsPassenger(devastator, stormtrooper, vader);
        scn.AttachCardsTo(system, deathSquadron);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(vader, "Shuttle")); //test1
        scn.DSUseCardAction(stormtrooper, "Shuttle");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), stormtrooper);
    }
}
