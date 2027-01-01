package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_173_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("mine", "9_91");
                    put("mine2", "9_91");
                }},
                new HashMap<>() {{
                    put("bomber", "4_173");
                    put("run", "4_117");
                    put("tatooine", "1_289");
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
    public void TIEBomberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bomber").getBlueprint();

        assertEquals("TIE Bomber", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_SA);
        }});
    }

    @Test
    public void TIEBomberPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, bomber);
        assertEquals(1, scn.GetDSAbilityAtLocation(tatooine));
    }

    @Test
    public void TIEBomberAddsTwoToPowerDuringBombingRunBattle() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var bomber = scn.GetDSCard("bomber");
        var run = scn.GetDSCard("run");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        //test1: before the battle; test2: during it
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.AttachCardsTo(dsSite, run);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.MoveCardsToLocation(dsSite, han);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(bomber, "Start Bombing Run");
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertEquals(1, scn.GetPower(bomber)); //test1
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassAllResponses();
        assertEquals(3, scn.GetPower(bomber)); //test2
    }

    @Test
    public void TIEBomberDefusesOrbitalMinePresentToLostPile() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var mine2 = scn.GetLSCard("mine2");
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");

        //test1: costs 1 Force; test2: one mine each turn
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(tatooine, mine, mine2);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(bomber, "(lose)");
        scn.DSChooseCard(mine);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, mine);
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bomber)); //test2
    }

    @Test
    public void TIEBomberDefusesOrbitalMinePresentToOwnersHand() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(tatooine, mine);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(bomber, "(return to hand)");
        scn.DSChooseCard(mine);
        scn.PassAllResponses();
        assertInHand(mine);
        assertTrue(scn.GetLSHand().contains(mine));
    }

    @Test
    public void TIEBomberMayNotDefuseOrbitalMineDuringOpponentsTurn() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(tatooine, mine);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSExpectDecision("ontrol");
        assertFalse(scn.DSCardActionAvailable(bomber));
    }
}
