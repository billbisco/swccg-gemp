package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_246_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shaddaa", "601_246");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("tibrin", "6_87");
                    put("toolkit", "4_10"); // Han's Toolkit
                }},
                new HashMap<>() {{
                    put("hutta", "6_168"); // Nal Hutta
                    put("slave", "5_177"); // Slave I
                    put("fett", "5_91"); // Boba Fett (bounty hunter)
                    put("piett", "9_98");
                    put("fettInSlave", "109_8"); // Boba Fett In Slave I
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void NarShaddaaStatsAreCorrect() {
        /**
         * Title: Nar Shaddaa
         * Side: Light
         * Type: Location
         * Subtype: System
         * Uniqueness: Unique
         * Destiny: 0
         * Parsec: 3
         * Icons: Dark Force 1, Light Force 2, Coruscant, Planet, Legacy Block 8
         * Set: Virtual Block 8
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("shaddaa").getBlueprint();
        assertEquals("Nar Shaddaa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getParsec());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("shaddaa")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("shaddaa")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CORUSCANT);
            add(Icon.PLANET);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario AtShaddaa() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("shaddaa"));
        scn.MoveLocationToTable(scn.GetDSCard("hutta"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        return scn;
    }

    private float Drain(String player, String ship) {
        var scn = AtShaddaa();
        scn.MoveCardsToLocation(scn.GetLSCard("shaddaa"), player.equals(VirtualTableScenario.LS) ? scn.GetLSCard(ship) : scn.GetDSCard(ship));
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("shaddaa"), player);
    }

    @Test
    public void NarShaddaaLightSideForceDrainIsPlusOne() {
        //test1: 1 Dark Side icon + 1; test2: Dark Side drains for its 2 Light Side icons only
        assertEquals(1 + 1, Drain(VirtualTableScenario.LS, "xwing"), 0.01); //test1
        assertEquals(2, Drain(VirtualTableScenario.DS, "destroyer"), 0.01); //test2
    }

    @Test
    public void NarShaddaaTakesHansToolkitIntoHandOncePerGameIfYouControl() {
        //test1: not without control; test2: taken; test3: once per game
        var scn = AtShaddaa();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shaddaa"), "Toolkit")); //test1
        scn.MoveCardsToLocation(scn.GetLSCard("shaddaa"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("shaddaa"), "Toolkit");
        scn.LSChooseCard(scn.GetLSCard("toolkit"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("toolkit")); //test2
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("shaddaa"), "Toolkit")); //test3
    }

    @Test
    public void NarShaddaaAddsOneToPowerOfStarshipsPilotedByBountyHunters() {
        //test1: piloted by a bounty hunter; test2: by another pilot; test3: only here
        var scn = AtShaddaa();
        var shaddaa = scn.GetLSCard("shaddaa");
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveCardsToLocation(tibrin, scn.GetDSCard("slave"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("fett"));
        int slave = scn.GetPower(scn.GetDSCard("slave")); //test3
        scn.MoveCardsToLocation(shaddaa, scn.GetDSCard("slave"));
        assertEquals(slave + 1, scn.GetPower(scn.GetDSCard("slave"))); //test1
        scn.MoveCardsToLocation(tibrin, scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("piett"));
        int destroyer = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(shaddaa, scn.GetDSCard("destroyer"));
        assertEquals(destroyer, scn.GetPower(scn.GetDSCard("destroyer"))); //test2
    }

    private boolean MayReact(boolean lightStarship, String from, String to) {
        var scn = AtShaddaa();
        PhysicalCardImpl start = from.equals("hutta") ? scn.GetDSCard("hutta") : scn.GetLSCard(from);
        PhysicalCardImpl battle = to.equals("hutta") ? scn.GetDSCard("hutta") : scn.GetLSCard(to);
        scn.MoveCardsToLocation(battle, scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        PhysicalCardImpl mover = lightStarship ? scn.GetLSCard("xwing2") : scn.GetDSCard("fettInSlave");
        scn.MoveCardsToLocation(start, mover);
        String player = lightStarship ? VirtualTableScenario.LS : VirtualTableScenario.DS;
        scn.LSActivateForceCheat(4);
        scn.DSActivateForceCheat(4);
        if (lightStarship) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(battle, "Initiate battle");
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(battle, "Initiate battle");
        }
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions() && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            var decision = scn.GetAwaitingDecision(player);
            if (decision != null && scn.GetAvailableActions(player).stream().anyMatch(x -> x.contains("react"))) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void NarShaddaaLetsStarshipsOfBothPlayersReactToAndFromNalHutta() {
        //test1: either player's starship from Nal Hutta; test2: from here to Nal Hutta; test3: not from another system
        assertTrue(MayReact(true, "hutta", "shaddaa")); //test1
        assertTrue(MayReact(false, "hutta", "shaddaa"));
        assertTrue(MayReact(true, "shaddaa", "hutta")); //test2
        assertTrue(MayReact(false, "shaddaa", "hutta"));
        assertFalse(MayReact(true, "tibrin", "shaddaa")); //test3
        assertFalse(MayReact(false, "tibrin", "shaddaa"));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
