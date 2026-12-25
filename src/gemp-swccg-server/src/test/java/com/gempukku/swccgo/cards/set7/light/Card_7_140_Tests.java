package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** B-wing Attack Fighter */
public class Card_7_140_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mine", "9_91"); // Orbital Mine
                    put("torps", "1_158"); // Proton Torpedoes
                    put("ion", "2_81"); // SW-4 Ion Cannon
                    put("card", "7_140"); // B-wing Attack Fighter
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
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
    public void BWingAttackFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("B-wing Attack Fighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void BWingAttackFighterPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void BWingAttackFighterFiresTwoWeaponsInBattleWithEachWeaponDestinyPlusOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("torps"), scn.GetLSCard("ion"));
        scn.EnsureLSForcePile(5);
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        //test1: 3 + 1 is exactly one more than needed to exceed the TIE's defense value of 3
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("ion"));
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetManeuver(scn.GetDSCard("tie"))); //test1
        scn.DSPass();
        //test2: another weapon may still be fired
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("torps")); //test2
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tie").isHit());
    }

    @Test
    public void BWingAttackFighterDefusesOrbitalMinePresentForOneForceDuringYourTurnOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("mine"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Defuse");
        scn.LSChooseCard(scn.GetLSCard("mine"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("mine"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void BWingAttackFighterMayNotDefuseOrbitalMineAtAnotherSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mine"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
