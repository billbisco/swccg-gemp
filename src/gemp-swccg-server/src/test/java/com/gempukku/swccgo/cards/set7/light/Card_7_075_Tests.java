package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_075_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sfoils", "7_75");
                    put("xwing", "1_146");
                    put("bwing", "7_140");
                    put("awing", "9_62");
                    put("leader", "1_29");
                    put("torpedoes", "9_88");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void SFoilsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sfoils").getBlueprint();

        assertEquals("S-foils", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SFoilsForOneForceMakesOwnXwingsAndBwingsPowerPlusTwoAndHyperspeedZeroUntilYourNextTurn() {
        var scn = GetScenario();
        //test1: X-wing and B-wing change, 1 Force used
        //test2: another starfighter does not
        //test3: still in effect during opponent's turn
        //test4: over at the beginning of your next turn
        var sfoils = scn.GetLSCard("sfoils");
        var xwing = scn.GetLSCard("xwing");
        var bwing = scn.GetLSCard("bwing");
        var awing = scn.GetLSCard("awing");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, bwing, awing);
        scn.MoveCardsToLSSideOfTable(sfoils);
        int xwingPower = scn.GetPower(xwing);
        int bwingPower = scn.GetPower(bwing);
        int awingPower = scn.GetPower(awing);
        int awingHyperspeed = scn.GetHyperspeed(awing);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(sfoils);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        assertEquals(xwingPower + 2, scn.GetPower(xwing)); //test1
        assertEquals(bwingPower + 2, scn.GetPower(bwing)); //test1
        assertEquals(0, scn.GetHyperspeed(xwing)); //test1
        assertEquals(0, scn.GetHyperspeed(bwing)); //test1
        assertEquals(awingPower, scn.GetPower(awing)); //test2
        assertEquals(awingHyperspeed, scn.GetHyperspeed(awing)); //test2
        scn.SkipToDSTurn(Phase.DRAW);
        assertEquals(xwingPower + 2, scn.GetPower(xwing)); //test3
        scn.SkipToLSTurn();
        assertEquals(xwingPower, scn.GetPower(xwing)); //test4
        assertEquals(5, scn.GetHyperspeed(xwing)); //test4
    }

    @Test
    public void SFoilsMayBeUsedOnlyOnceInYourControlPhase() {
        var scn = GetScenario();
        var sfoils = scn.GetLSCard("sfoils");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(sfoils);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(sfoils)); //opponent's control phase
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(sfoils));
        scn.LSUseCardAction(sfoils);
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(sfoils)); //once
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(sfoils));
    }

    /** The X-wing fires Enhanced Proton Torpedoes at a TIE Fighter (defense value 3) with destiny 4, which counts as 3. */
    private void FireAtTie(VirtualTableScenario scn, boolean lockSFoils) {
        var sfoils = scn.GetLSCard("sfoils");
        var xwing = scn.GetLSCard("xwing");
        var torpedoes = scn.GetLSCard("torpedoes");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, tie);
        scn.AttachCardsTo(xwing, torpedoes);
        scn.MoveCardsToLSSideOfTable(sfoils);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        if (lockSFoils) {
            scn.LSUseCardAction(sfoils);
            scn.PassAllResponses();
            scn.DSPass();
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(torpedoes);
        scn.LSChooseCard(tie);
        scn.PassAllResponses();
    }

    @Test
    public void SFoilsAddsOneToEachWeaponDestinyOfYourXwing() {
        var scn = GetScenario();
        //test1: 4 - 1 = 3 does not hit defense value 3
        //test2: 4 - 1 + 1 = 4 does
        FireAtTie(scn, false);
        assertFalse(scn.GetDSCard("tie").isHit()); //test1
        scn = GetScenario();
        FireAtTie(scn, true);
        assertTrue(scn.GetDSCard("tie").isHit()); //test2
    }

    @Test
    public void SFoilsIsImmuneToAlterOnlyIfRedLeaderOnTable() {
        var scn = GetScenario();
        var sfoils = scn.GetLSCard("sfoils");
        var leader = scn.GetLSCard("leader");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSSideOfTable(sfoils);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(alter));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leader);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
