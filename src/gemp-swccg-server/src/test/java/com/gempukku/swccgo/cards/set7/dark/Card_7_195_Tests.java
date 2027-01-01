package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_195_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sanctuary", "4_17");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "7_195");
                    put("punishing", "4_171");
                    put("tyrant", "3_153");
                    put("black3", "1_300");
                    put("anoat", "4_154");
                    put("field", "4_155");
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
    public void OuterRimScoutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(2, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void OuterRimScoutDeploysForOneLessToYourIndependentStarship() {
        var scn = GetScenario();
        //test1: 2 - 1 aboard Punishing One
        //test2: 2 aboard Tyrant
        var scout = scn.GetDSCard("card");
        var punishing = scn.GetDSCard("punishing");
        var tyrant = scn.GetDSCard("tyrant");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), punishing, tyrant);
        scn.MoveCardsToDSHand(scout);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scout);
        scn.DSChooseCard(punishing);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(punishing, scout));
        assertEquals(1, before - scn.GetDSForcePileCount()); //test1
        scn.MoveCardsToDSHand(scout);
        scn.SkipToDSTurn(Phase.DEPLOY);
        before = scn.GetDSForcePileCount();
        scn.DSDeployCard(scout);
        scn.DSChooseCard(tyrant);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(2, before - scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void OuterRimScoutAddsThreeToPowerOfIndependentStarship() {
        var scn = GetScenario();
        //test1: Punishing One 2 + 3
        var scout = scn.GetDSCard("card");
        var punishing = scn.GetDSCard("punishing");
        var tyrant = scn.GetDSCard("tyrant");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), punishing, tyrant);
        scn.BoardAsPilot(punishing, scout);
        assertEquals(2 + 3, scn.GetPower(punishing)); //test1
    }

    @Test
    public void OuterRimScoutAddsTwoToPowerOfOtherStarship() {
        var scn = GetScenario();
        var tyrant = scn.GetDSCard("tyrant");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tyrant);
        scn.BoardAsPilot(tyrant, scn.GetDSCard("card"));
        assertEquals(8 + 2, scn.GetPower(tyrant));
    }

    private int DSBattleDestiniesWithScoutAboard(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, starship, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(starship, scn.GetDSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void OuterRimScoutDrawsOneBattleDestinyWhenPilotingIndependentStarship() {
        //test1: ability 2, aboard Punishing One, draws one
        //test2: the same scout aboard Black 3, draws none
        var scn = GetScenario();
        assertEquals(1, DSBattleDestiniesWithScoutAboard(scn, scn.GetDSCard("punishing"))); //test1
        var scn2 = GetScenario();
        assertEquals(0, DSBattleDestiniesWithScoutAboard(scn2, scn2.GetDSCard("black3"))); //test2
    }

    /** Light Side's Asteroid Sanctuary is on the only asteroid sector at Anoat; returns whether Dark Side must lose Force. */
    private boolean SanctuaryCausesForceLossWithScoutAt(VirtualTableScenario scn, PhysicalCardImpl system) {
        var punishing = scn.GetDSCard("punishing");
        var anoat = scn.GetDSCard("anoat");
        var field = scn.GetDSCard("field");

        scn.StartGame();
        scn.MoveLocationToTable(anoat);
        scn.MoveCardsToDSHand(field);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(field);
        scn.DSChooseCard(anoat);
        scn.PassAllResponses();
        scn.AttachCardsTo(field, scn.GetLSCard("sanctuary"));
        scn.MoveCardsToLocation(system, punishing);
        scn.BoardAsPilot(punishing, scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassControlActions();
        scn.PassAllResponses();
        return scn.AwaitingDSForceLossPayment();
    }

    @Test
    public void OuterRimScoutSuspendsAsteroidSanctuaryAtRelatedSector() {
        //test1: the scout at the related system
        //test2: the scout at another system
        var scn = GetScenario();
        assertFalse(SanctuaryCausesForceLossWithScoutAt(scn, scn.GetDSCard("anoat"))); //test1
        var scn2 = GetScenario();
        assertTrue(SanctuaryCausesForceLossWithScoutAt(scn2, scn2.GetDSStartingLocation())); //test2
    }
}
