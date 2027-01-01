package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quiGon", "11_10");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("nute", "12_112");
                    put("destroyer", "12_104");
                    put("battleDroid", "14_73");
                    put("trooper", "1_194");
                    put("flagship", "14_114");
                    put("bridge", "12_164");
                    put("hallway", "13_57");
                    put("swamp", "12_171");
                    put("courtyard", "12_172");
                }},
                20,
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
    public void NuteGunrayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nute").getBlueprint();

        assertEquals("Nute Gunray", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(0, card.getPolitics(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void NuteGunrayAddsOneToForfeitOfYourBattleAndDestroyerDroidsAtSameAndRelatedSites() {
        var scn = GetScenario();
        var nute = scn.GetDSCard("nute");
        var destroyer = scn.GetDSCard("destroyer");
        var battleDroid = scn.GetDSCard("battleDroid");
        var trooper = scn.GetDSCard("trooper");
        var swamp = scn.GetDSCard("swamp");
        var courtyard = scn.GetDSCard("courtyard");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: same site; test2: related site; test3: unrelated site; test4: not a droid
        scn.MoveLocationToTable(swamp);
        scn.MoveLocationToTable(courtyard);
        scn.MoveCardsToLocation(swamp, destroyer, trooper);
        scn.MoveCardsToLocation(courtyard, battleDroid);
        assertEquals(3, scn.GetForfeit(destroyer));
        assertEquals(3, scn.GetForfeit(battleDroid));
        scn.MoveCardsToLocation(swamp, nute);
        assertEquals(4, scn.GetForfeit(destroyer)); //test1
        assertEquals(4, scn.GetForfeit(battleDroid)); //test2
        assertEquals(trooper.getBlueprint().getForfeit(), scn.GetForfeit(trooper), scn.epsilon); //test4
        scn.MoveCardsToLocation(dsSite, destroyer);
        assertEquals(3, scn.GetForfeit(destroyer)); //test3
    }

    @Test
    public void NuteGunrayAboardBlockadeFlagshipKeepsOpponentsJediFromDeployingToBridge() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var rebel = scn.GetLSCard("rebel");
        var nute = scn.GetDSCard("nute");
        var bridge = scn.GetDSCard("bridge");
        var hallway = scn.GetDSCard("hallway");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: not to the Bridge; test2: still to other sites
        scn.MoveLocationToTable(bridge);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, nute);
        scn.MoveCardsToLocation(bridge, rebel);
        scn.MoveCardsToLSHand(quiGon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(quiGon);
        assertFalse(scn.LSHasCardChoiceAvailable(bridge)); //test1
        assertTrue(scn.LSHasCardChoiceAvailable(lsSite)); //test2
    }

    @Test
    public void NuteGunrayElsewhereLetsOpponentsJediDeployToBridge() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var rebel = scn.GetLSCard("rebel");
        var nute = scn.GetDSCard("nute");
        var bridge = scn.GetDSCard("bridge");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bridge);
        scn.MoveCardsToLocation(dsSite, nute);
        scn.MoveCardsToLocation(bridge, rebel);
        scn.MoveCardsToLSHand(quiGon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(quiGon);
        assertTrue(scn.LSHasCardChoiceAvailable(bridge));
    }

    @Test
    public void NuteGunrayAboardBlockadeFlagshipKeepsOpponentsJediFromMovingToBridge() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var nute = scn.GetDSCard("nute");
        var bridge = scn.GetDSCard("bridge");
        var hallway = scn.GetDSCard("hallway");

        scn.StartGame();
        scn.MoveLocationToTable(bridge);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, nute, quiGon);
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(quiGon));
    }

    @Test
    public void NuteGunrayElsewhereLetsOpponentsJediMoveToBridge() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var nute = scn.GetDSCard("nute");
        var bridge = scn.GetDSCard("bridge");
        var hallway = scn.GetDSCard("hallway");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(bridge);
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, quiGon);
        scn.MoveCardsToLocation(dsSite, nute);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(quiGon, bridge);
        scn.PassAllResponses();
        assertAtLocation(bridge, quiGon);
    }

    @Test
    public void NuteGunrayAboardBlockadeFlagshipAddsThreeToDestroyerDroidDrawnForBattleDestiny() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var nute = scn.GetDSCard("nute");
        var destroyer = scn.GetDSCard("destroyer");
        var bridge = scn.GetDSCard("bridge");

        scn.StartGame();
        //test1: Destroyer Droid destiny 2 + 3
        scn.MoveLocationToTable(bridge);
        scn.MoveCardsToLocation(bridge, nute, quiGon);
        scn.DSStartBattleAndSkipToWeaponsSegment(bridge);
        scn.PrepareLSDestiny(0);
        scn.MoveCardsToTopOfDSReserveDeck(destroyer);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5, scn.GetDSTotalDestiny()); //test1
    }

    @Test
    public void NuteGunrayElsewhereDoesNotAddToDestroyerDroidDrawnForBattleDestiny() {
        var scn = GetScenario();
        var quiGon = scn.GetLSCard("quiGon");
        var nute = scn.GetDSCard("nute");
        var destroyer = scn.GetDSCard("destroyer");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, nute, quiGon);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(0);
        scn.MoveCardsToTopOfDSReserveDeck(destroyer);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(2, scn.GetDSTotalDestiny());
    }
}
