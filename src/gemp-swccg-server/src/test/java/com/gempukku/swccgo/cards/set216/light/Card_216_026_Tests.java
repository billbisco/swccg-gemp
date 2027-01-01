package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Dagobah: Yoda's Hut */
public class Card_216_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_26"); // Yodas Hut
                    put("yoda", "207_10"); // Yoda
                    put("communing", "216_24"); // Communing
                    put("master", "216_38"); // Master Yoda
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("broken", "4_118"); // Broken Concentration
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DagobahYodasHutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dagobah: Yoda's Hut", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBrokenConcentrationPlayed(boolean yodaHere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(yodaHere ? scn.GetLSCard("card") : scn.GetLSStartingLocation(), scn.GetLSCard("yoda"));
        scn.MoveCardsToDSHand(scn.GetDSCard("broken"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("broken"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DagobahYodasHutCancelsBrokenConcentrationIfYodaHere() {
        var scn = GetBrokenConcentrationPlayed(true);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("broken"));
        scn = GetBrokenConcentrationPlayed(false);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("broken"));
    }

    @Test
    public void DagobahYodasHutCancelsBrokenConcentrationOnTableIfSetSixteenYodaCommuning() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("broken"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("master"));
        scn.SkipToLSTurn();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("broken"));
    }

    @Test
    public void DagobahYodasHutOncePerTurnMaySubtractTwoFromAttritionAgainstYouIfYodaHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("yoda"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(0);
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(true);
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reduce attrition")))
            scn.PlayerPass(scn.GetDecidingPlayer());
        float attrition = scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reduce attrition");
        scn.PassAllResponses();
        assertEquals(attrition - 2, scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS), scn.epsilon);
    }
}
