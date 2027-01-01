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

public class Card_9_065_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("squadron", "9_65");
                    put("bwing1", "7_140");
                    put("bwing2", "7_140");
                    put("bwing3", "7_140");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("tatooine", "1_127");
                    put("torpedoes", "1_158");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void BWingAttackSquadronStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("squadron").getBlueprint();

        assertEquals("B-wing Attack Squadron", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(12, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(12, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.SQUADRON, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.B_WING); }});
    }

    @Test
    public void BWingAttackSquadronReplacesThreeBWingsAtOneLocation() {
        var scn = GetScenario();
        var squadron = scn.GetLSCard("squadron");
        var bwing1 = scn.GetLSCard("bwing1");
        var bwing2 = scn.GetLSCard("bwing2");
        var bwing3 = scn.GetLSCard("bwing3");
        var yavin = scn.GetLSCard("yavin");
        var tatooine = scn.GetLSCard("tatooine");
        //test1: at the system where three B-wings are
        //test2: the B-wings go to the Used Pile
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(yavin, bwing1, bwing2, bwing3);
        scn.MoveCardsToLSHand(squadron);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(squadron, "Replace cards");
        scn.LSChooseCard(yavin);
        scn.LSChooseCards(bwing1, bwing2, bwing3);
        scn.LSChooseCard(bwing1);
        scn.LSChooseCard(bwing2);
        scn.PassAllResponses();
        assertAtLocation(yavin, squadron); //test1
        assertTrue(scn.GetLSUsedPile().containsAll(java.util.List.of(bwing1, bwing2, bwing3))); //test2
    }

    @Test
    public void BWingAttackSquadronCannotReplaceTwoBWingsAndAnXWingOrBWingsAtTwoLocations() {
        var scn = GetScenario();
        var squadron = scn.GetLSCard("squadron");
        var bwing1 = scn.GetLSCard("bwing1");
        var bwing2 = scn.GetLSCard("bwing2");
        var bwing3 = scn.GetLSCard("bwing3");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var tatooine = scn.GetLSCard("tatooine");
        //test1: an X-wing instead of the third B-wing
        //test2: the third B-wing elsewhere
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(yavin, bwing1, bwing2, xwing);
        scn.MoveCardsToLSHand(squadron);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(squadron)); //test1
        scn.MoveCardsToLocation(tatooine, bwing3);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(squadron)); //test2
    }

    @Test
    public void BWingAttackSquadronPermanentPilotsProvideTotalAbilityOfThree() {
        var scn = GetScenario();
        var squadron = scn.GetLSCard("squadron");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, squadron);
        assertEquals(3, scn.GetLSAbilityAtLocation(yavin));
        assertEquals(3, scn.GetIconCount(squadron, Icon.PILOT));
        assertEquals(3, scn.GetIconCount(squadron, Icon.NAV_COMPUTER));
        assertEquals(3, scn.GetIconCount(squadron, Icon.SCOMP_LINK));
    }

    /** The starship fires Proton Torpedoes at the TIE. Is it hit (destiny 3 against defense value 3)? */
    private boolean TIEIsHit(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var yavin = scn.GetLSCard("yavin");
        var torpedoes = scn.GetLSCard("torpedoes");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, starship, tie);
        scn.AttachCardsTo(starship, torpedoes);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(yavin);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(torpedoes);
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
        return tie.isHit();
    }

    @Test
    public void BWingAttackSquadronAddsOneToEachOfItsWeaponDestinyDraws() {
        var scn = GetScenario();
        assertTrue(TIEIsHit(scn, scn.GetLSCard("squadron")));
        var other = GetScenario();
        assertFalse(TIEIsHit(other, other.GetLSCard("xwing")));
    }
}
