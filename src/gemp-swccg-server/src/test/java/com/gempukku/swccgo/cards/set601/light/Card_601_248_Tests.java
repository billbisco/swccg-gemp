package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Gold Leader In Gold 1 (V) */
public class Card_601_248_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_248"); // Gold Leader In Gold 1
                    put("xwing", "1_146"); // X-wing
                    put("dutch", "1_8"); // Dutch
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("onyx", "200_136"); // Onyx 2
                    put("vader", "1_168"); // Darth Vader
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GoldLeaderInGold1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gold Leader In Gold 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
    }

    @Test
    public void GoldLeaderInGold1PermanentPilotIsDutch() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
        scn.MoveCardsToLSHand(scn.GetLSCard("dutch"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("dutch")));
    }

    private VirtualTableScenario GetDestinyPrompt(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetDSCard("isd"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.EnsureDSForcePile(force);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("battle destiny?"); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        return scn;
    }

    @Test
    public void GoldLeaderInGold1MakesOpponentUseOneForceToDrawBattleDestinyHere() {
        var scn = GetDestinyPrompt(2);
        scn.PassAllResponsesUntil("use 1 Force");
        scn.DSExpectDecision("Do you want to use 1 Force");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount());
        assertEquals(3 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void GoldLeaderInGold1StopsBattleDestinyWhenOpponentHasNoForce() {
        var scn = GetDestinyPrompt(0);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    private boolean MayReact(boolean gold1Here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(gold1Here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("onyx"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(6);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        return scn.DSCardActionAvailable(scn.GetDSCard("onyx"), "react");
    }

    @Test
    public void GoldLeaderInGold1StopsOpponentReactingToHere() {
        assertFalse(MayReact(true));
        assertTrue(MayReact(false));
    }
}
