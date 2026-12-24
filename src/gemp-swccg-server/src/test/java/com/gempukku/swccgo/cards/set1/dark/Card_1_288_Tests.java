package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_288_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red1", "1_144");
                    put("luke", "1_19");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("run", "1_52");
                }},
                new HashMap<>() {{
                    put("card", "1_288");
                    put("destroyer", "1_302");
                    put("tyrant", "3_153");
                    put("tarkin", "1_179");
                    put("tie", "1_304");
                }},
                15, 15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DSStartingLocation("1_288"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KesselDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("card"), Icon.LIGHT_FORCE));
        assertEquals(8, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int DSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        if (target != null) {
            scn.DSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.LSPass();
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void KesselDarkMakesYourStarshipsDeployForOneLessOrTwoWithTarkinAboardOneHere() {
        var scn = GetScenario();
        //test1: Tyrant 7 - 1
        //test2: Star Destroyer 8 - 2 with Tarkin aboard Tyrant
        var kessel = scn.GetDSStartingLocation();
        var destroyer = scn.GetDSCard("destroyer");
        var tyrant = scn.GetDSCard("tyrant");

        scn.StartGame();
        scn.MoveCardsToDSHand(destroyer, tyrant);
        scn.EnsureDSForcePile(14);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(6, DSForceSpentToDeploy(scn, tyrant, kessel)); //test1
        scn.BoardAsPilot(tyrant, scn.GetDSCard("tarkin"));
        assertEquals(6, DSForceSpentToDeploy(scn, destroyer, kessel)); //test2
    }

    private int LSBattleDestinies(VirtualTableScenario scn, boolean withHan) {
        var kessel = scn.GetDSStartingLocation();
        var red1 = scn.GetLSCard("red1");
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("destroyer"), red1);
        scn.BoardAsPilot(red1, scn.GetLSCard("luke"));
        if (withHan) {
            scn.MoveCardsToLocation(kessel, falcon);
            scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        }
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(kessel);
        scn.SkipToPowerSegment();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void KesselDarkRequiresOpponentToHaveAbilitySixToDrawBattleDestiny() {
        //test1: Luke alone (4) draws none
        //test2: Luke and Han (7) draw one
        var scn = GetScenario();
        assertEquals(0, LSBattleDestinies(scn, false)); //test1
        var scn2 = GetScenario();
        assertEquals(1, LSBattleDestinies(scn2, true)); //test2
    }

    @Test
    public void KesselDarkCancelsKesselRunOnceYouControl() {
        var scn = GetScenario();
        //test1: stays while uncontrolled
        //test2: canceled when controlled
        var kessel = scn.GetDSStartingLocation();
        var run = scn.GetLSCard("run");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToLSHand(run);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(run);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, run)); //test1
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(kessel, run)); //test1
        scn.MoveCardsToLocation(kessel, scn.GetDSCard("tyrant"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, run); //test2
    }
}
