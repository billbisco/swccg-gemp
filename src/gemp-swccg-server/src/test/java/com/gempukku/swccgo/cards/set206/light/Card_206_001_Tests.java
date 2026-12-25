package com.gempukku.swccgo.cards.set206.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bodhi", "206_1");
                    put("rogue", "206_7");
                    put("red6", "2_72");
                    put("trooper", "1_28");
                    put("camp", "1_131");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void BodhiRookStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bodhi").getBlueprint();

        assertEquals("Bodhi Rook", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_6);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SPY);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private int PowerPilotedByBodhi(String name) {
        var scn = GetScenario();
        var bodhi = scn.GetLSCard("bodhi");
        var tatooine = scn.GetLSCard("tatooine");
        var ship = scn.GetLSCard(name);
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, ship);
        scn.BoardAsPilot(ship, bodhi);
        return scn.GetPower(ship);
    }

    @Test
    public void BodhiRookAddsTwoToPowerOfAnythingHePilotsOrThreeToRogueOne() {
        assertEquals(5, PowerPilotedByBodhi("red6"));
        assertEquals(5, PowerPilotedByBodhi("rogue"));
    }

    @Test
    public void BodhiRookPeeksAtOpponentsHandDuringBattleOncePerGame() {
        var scn = GetScenario();
        var bodhi = scn.GetLSCard("bodhi");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, bodhi, vader);
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(bodhi));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSUseCardAction(bodhi, "Peek at opponent's hand");
        scn.PassAllResponses();
        assertTrue(scn.LSGetBPChoices().contains(stormtrooper.getBlueprintId(true)));
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(bodhi));
    }

    @Test
    public void BodhiRookAboutToBeLostMovesRebelAtRelatedSite() {
        var scn = GetScenario();
        var bodhi = scn.GetLSCard("bodhi");
        var trooper = scn.GetLSCard("trooper");
        var camp = scn.GetLSCard("camp");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, bodhi, vader);
        scn.MoveCardsToLocation(camp, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(bodhi);
        scn.LSUseCardAction(bodhi, "Move a Rebel");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(site, trooper);
    }
}
