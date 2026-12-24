package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("shuttle", "9_156");
                    put("emperor", "9_109");
                    put("devastator", "1_301");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("trooper4", "1_194");
                }},
                20, 20,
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
    public void EmperorsPersonalShuttleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shuttle").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.LAMBDA_CLASS_SHUTTLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void EmperorsPersonalShuttlesPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var shuttle = scn.GetDSCard("shuttle");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shuttle);
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void EmperorsPersonalShuttleHoldsOnePilotAndFourPassengers() {
        var scn = GetScenario();
        //test1: Vader may be the pilot
        //test2: with him and four passengers aboard it is full
        var shuttle = scn.GetDSCard("shuttle");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper1 = scn.GetDSCard("trooper1");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var trooper4 = scn.GetDSCard("trooper4");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shuttle);
        scn.BoardAsPassenger(shuttle, trooper1, trooper2, trooper3);
        scn.MoveCardsToDSHand(vader, tarkin, trooper4);
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vader);
        scn.DSChooseCard(shuttle);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(shuttle, vader)); //test1
        scn.LSPass();
        scn.DSDeployCard(trooper4);
        scn.DSChooseCard(shuttle);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(shuttle, trooper4));
        scn.LSPass();
        assertFalse(scn.DSDeployAvailable(tarkin)); //test2
    }

    @Test
    public void EmperorsPersonalShuttleLetsEmperorDeployForFreeAboard() {
        var scn = GetScenario();
        //test1: without Force he may deploy aboard the shuttle, not aboard the Devastator
        var shuttle = scn.GetDSCard("shuttle");
        var emperor = scn.GetDSCard("emperor");
        var devastator = scn.GetDSCard("devastator");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shuttle, devastator);
        scn.MoveCardsToDSHand(emperor);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(emperor);
        assertTrue(scn.DSHasCardChoiceNotAvailable(devastator)); //test1
        scn.DSChooseCard(shuttle);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(shuttle, emperor));
    }

    @Test
    public void EmperorsPersonalShuttleDoesNotLetOthersDeployForFreeAboard() {
        var scn = GetScenario();
        var shuttle = scn.GetDSCard("shuttle");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shuttle);
        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(vader));
    }

    @Test
    public void EmperorsPersonalShuttleIsImmuneToAttritionOnlyWhileEmperorAboard() {
        var scn = GetScenario();
        //test1: not with Vader aboard
        //test2: with the Emperor aboard
        var shuttle = scn.GetDSCard("shuttle");
        var emperor = scn.GetDSCard("emperor");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        var query = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), shuttle);
        scn.BoardAsPassenger(shuttle, vader);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), shuttle), scn.epsilon); //test1
        scn.BoardAsPassenger(shuttle, emperor);
        assertEquals(Float.MAX_VALUE, query.getImmunityToAttritionLessThan(scn.gameState(), shuttle), scn.epsilon); //test2
    }

    private int DSBattleDestiniesWithAboard(VirtualTableScenario scn, PhysicalCardImpl passenger) {
        var xwing = scn.GetLSCard("xwing");
        var shuttle = scn.GetDSCard("shuttle");
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, shuttle, xwing);
        scn.BoardAsPassenger(shuttle, passenger);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void EmperorsPersonalShuttleAddsOneBattleDestinyWhileEmperorAboard() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(1, DSBattleDestiniesWithAboard(scn, scn.GetDSCard("emperor")));
    }

    @Test
    public void EmperorsPersonalShuttleAddsNoBattleDestinyWithAnotherPassenger() {
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(0, DSBattleDestiniesWithAboard(scn, scn.GetDSCard("vader")));
    }
}
