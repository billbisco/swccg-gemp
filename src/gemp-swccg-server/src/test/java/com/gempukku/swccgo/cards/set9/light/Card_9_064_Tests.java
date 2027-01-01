package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bwing", "9_64");
                    put("roche", "7_124");
                    put("torpedoes", "1_158");
                    put("ion", "2_81");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tie", "1_304");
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
    public void BlueSquadronBWingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bwing").getBlueprint();

        assertEquals("Blue Squadron B-wing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.B_WING); }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLUE_SQUADRON);
        }});
    }

    @Test
    public void BlueSquadronBWingDeploysForTwoLessToRoche() {
        var scn = GetScenario();
        var bwing = scn.GetLSCard("bwing");
        var roche = scn.GetLSCard("roche");

        scn.StartGame();
        scn.MoveLocationToTable(roche);
        scn.MoveCardsToLSHand(bwing);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(4);
        scn.LSDeployCard(bwing);
        assertTrue(scn.LSHasCardChoiceAvailable(roche));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(roche);
        scn.PassAllResponses();
        assertAtLocation(roche, bwing);
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void BlueSquadronBWingPermanentPilotProvidesAbilityOfTwoAndAddsOneToPower() {
        var scn = GetScenario();
        var bwing = scn.GetLSCard("bwing");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bwing);
        assertEquals(5, scn.GetPower(bwing));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
    }

    @Test
    public void BlueSquadronBWingFiresTwoWeaponsInBattleAndAddsTwoToEachWeaponDestinyDraw() {
        var scn = GetScenario();
        //test1: torpedoes 5 + 2 > 6: hit
        //test2: the other weapon may still fire
        var bwing = scn.GetLSCard("bwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var ion = scn.GetLSCard("ion");
        var destroyer = scn.GetDSCard("destroyer");

        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, bwing, destroyer);
        scn.AttachCardsTo(bwing, torpedoes, ion);
        scn.LSActivateForceCheat(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(torpedoes, "Fire");
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(destroyer.isHit()); //test1
        scn.DSPass();
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(ion, "Fire"); //test2
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertEquals(0, scn.GetArmor(destroyer));
    }

    @Test
    public void BlueSquadronBWingAddsOnlyTwoToWeaponDestinyDraw() {
        var scn = GetScenario();
        //test1: 4 + 2 is not more than 6
        var bwing = scn.GetLSCard("bwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var destroyer = scn.GetDSCard("destroyer");

        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, bwing, destroyer);
        scn.AttachCardsTo(bwing, torpedoes);
        scn.LSActivateForceCheat(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(torpedoes, "Fire");
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertFalse(destroyer.isHit()); //test1
    }
}
