package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_179_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("bombs", "4_179");
                    put("bomber", "4_173");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("cantina", "1_290");
                    put("run", "4_117");
                    put("evazan", "1_172");
                }}
        );
    }

    @Test
    public void ProtonBombsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bombs").getBlueprint();

        assertEquals("Proton Bombs", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void ProtonBombsDeploysOnlyOnYourBomber() {
        var scn = GetScenario();
        var bombs = scn.GetDSCard("bombs");
        var bomber = scn.GetDSCard("bomber");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, bomber, tie);
        scn.MoveCardsToDSHand(bombs);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(bombs);
        assertFalse(scn.DSHasCardChoiceAvailable(tie));
        scn.DSChooseCard(bomber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bomber, bombs));
    }

    @Test
    public void ProtonBombsCollapseRelatedInteriorSiteWithDestinyOfFive() {
        var scn = GetScenario();
        var bombs = scn.GetDSCard("bombs");
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(bomber, bombs);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tatooine);
        scn.LSPass();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(bombs);
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite));
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertTrue(cantina.isCollapsed());
    }

    @Test
    public void ProtonBombsDoNotCollapseSiteWithDestinyOfFour() {
        var scn = GetScenario();
        var bombs = scn.GetDSCard("bombs");
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(bomber, bombs);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tatooine);
        scn.LSPass();
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(bombs);
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite));
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertFalse(cantina.isCollapsed());
    }

    @Test
    public void ProtonBombsMakeCardsWithDrawnDestinyNumberLostInBombingRunBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var bombs = scn.GetDSCard("bombs");
        var bomber = scn.GetDSCard("bomber");
        var tatooine = scn.GetDSCard("tatooine");
        var run = scn.GetDSCard("run");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: every card of destiny 1 at the site
        //test2: other destiny numbers stay
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, bomber);
        scn.AttachCardsTo(bomber, bombs);
        scn.AttachCardsTo(dsSite, run);
        scn.MoveCardsToLocation(dsSite, luke, trooper, evazan);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(bomber);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, bomber);
        scn.LSPass();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassBattleStartResponses();
        scn.LSPass();
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(bombs);
        scn.PassAllResponsesUntil("Choose card to be lost");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke, trooper); //test1
        assertAtLocation(dsSite, evazan); //test2
    }
}
