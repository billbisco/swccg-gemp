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

public class Card_1_283_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "1_283");
                    put("turn", "1_232");
                    put("bridge", "2_138");
                    put("beam", "2_111");
                    put("bay", "1_285");
                    put("vader", "1_168");
                    put("room", "1_287");
                }},
                15, 15,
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
    public void DeathStarCentralCoreStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(0, scn.GetIconCount(scn.GetDSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarCentralCoreLetsWrongTurnAndRetractTheBridgeDeployFreeWhileYouControl() {
        var scn = GetScenario();
        //test1: Wrong Turn uses 3 Force without control
        //test2: nothing with control
        //test3: so does Retract The Bridge
        var core = scn.GetDSCard("card");
        var turn = scn.GetDSCard("turn");
        var bridge = scn.GetDSCard("bridge");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(scn.GetDSCard("room"));
        scn.MoveCardsToDSHand(turn);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(3, DSForceSpentToDeploy(scn, turn, null)); //test1
        scn.MoveCardsToDSHand(turn, bridge);
        scn.MoveCardsToLocation(core, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(0, DSForceSpentToDeploy(scn, turn, null)); //test2
        int before = scn.GetDSForcePileCount();
        scn.DSPlayCard(bridge);
        scn.PassAllResponses();
        assertEquals(before, scn.GetDSForcePileCount()); //test3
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
    public void DeathStarCentralCoreGivesLightSideOneMoreForceDrainAndCancelsTractorBeamWhenControlled() {
        var scn = GetScenario();
        //test1: the Tractor Beam stays until Light Side controls
        //test2: canceled then
        //test3: Force drain of 1 + 1
        var core = scn.GetDSCard("card");
        var bay = scn.GetDSCard("bay");
        var beam = scn.GetDSCard("beam");
        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(bay);
        scn.AttachCardsTo(bay, beam);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertTrue(scn.IsAttachedTo(bay, beam)); //test1
        scn.MoveCardsToLocation(core, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, beam); //test2
        scn.LSForceDrainAt(core);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test3
    }
}
