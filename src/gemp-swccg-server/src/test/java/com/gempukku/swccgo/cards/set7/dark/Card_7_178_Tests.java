package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_178_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("smuggler", "1_11");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("gela", "7_178");
                    put("tie", "4_172");
                    put("system", "1_289");
                    put("dssmuggler", "2_82");
                    put("hound", "4_168");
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
    public void GelaYeensStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gela").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private void CheckDeployCost(VirtualTableScenario scn, PhysicalCardImpl starship, int cost) {
        var gela = scn.GetDSCard("gela");
        var system = scn.GetDSCard("system");
        var hound = scn.GetDSCard("hound");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, starship);
        scn.MoveCardsToDSHand(gela);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(gela);
        scn.DSChooseCard(starship);
        if (starship == hound) {
            scn.DSChoose("Pilot");
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(starship, gela));
        assertEquals(force - cost, scn.GetDSForcePileCount());
    }

    @Test
    public void GelaYeensDeploysFreeToYourIndependentStarship() {
        var scn = GetScenario();
        var hound = scn.GetDSCard("hound");

        scn.StartGame();
        CheckDeployCost(scn, hound, 0);
    }

    @Test
    public void GelaYeensDeploysForThreeForceToOtherStarship() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        CheckDeployCost(scn, tie, 3);
    }

    @Test
    public void GelaYeensAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var gela = scn.GetDSCard("gela");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, tie);
        scn.BoardAsPilot(tie, gela);
        assertEquals(2 + 2, scn.GetPower(tie));
    }

    @Test
    public void GelaYeensIsPowerPlusTwoWhenPresentWithOpponentsSmuggler() {
        var scn = GetScenario();
        //test1: your own smuggler, another Rebel and a smuggler at another site do not count
        //test2: Han Solo here does
        var smuggler = scn.GetLSCard("smuggler");
        var luke = scn.GetLSCard("luke");
        var gela = scn.GetDSCard("gela");
        var dssmuggler = scn.GetDSCard("dssmuggler");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gela, dssmuggler, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), smuggler);
        assertEquals(2, scn.GetPower(gela)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), smuggler);
        assertEquals(2 + 2, scn.GetPower(gela)); //test2
    }

    /** A Rebel trooper fires a blaster at the target and draws 3 for weapon destiny. */
    private void FireAt(VirtualTableScenario scn, PhysicalCardImpl target) {
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetLSCard("trooper");
        var gela = scn.GetDSCard("gela");
        var dssmuggler = scn.GetDSCard("dssmuggler");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gela, dssmuggler, trooper);
        scn.AttachCardsTo(trooper, blaster);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(target);
        scn.PassForceUseResponses();
        scn.PassWeaponFireWithDestinyDraw();
    }

    @Test
    public void GelaYeensSubtractsOneFromWeaponDestinyTargetingHim() {
        var scn = GetScenario();
        //test1: 3 - 1 does not exceed his defense value of 2
        var gela = scn.GetDSCard("gela");

        scn.StartGame();
        FireAt(scn, gela);
        assertFalse(gela.isHit()); //test1
    }

    @Test
    public void GelaYeensDoesNotSubtractFromWeaponDestinyTargetingAnotherCharacter() {
        var scn = GetScenario();
        //test1: 3 exceeds the other alien's defense value of 2
        var dssmuggler = scn.GetDSCard("dssmuggler");

        scn.StartGame();
        FireAt(scn, dssmuggler);
        assertTrue(dssmuggler.isHit()); //test1
    }
}
