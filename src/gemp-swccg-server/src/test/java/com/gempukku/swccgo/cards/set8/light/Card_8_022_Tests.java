package com.gempukku.swccgo.cards.set8.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_8_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("monMothma", "8_22");
                    put("warRoom", "1_139");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("recruit", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
                    put("vader", "1_168");
                    put("emperor", "9_109");
                    put("dsWarRoom", "3_145");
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
    public void MonMothmaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("monMothma").getBlueprint();

        assertEquals("Mon Mothma", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.SENATOR);
        }});
    }

    @Test
    public void MonMothmaAddsTwoToForfeitOfNonUniqueRebelsAtYourWarRoom() {
        var scn = GetScenario();
        var monMothma = scn.GetLSCard("monMothma");
        var warRoom = scn.GetLSCard("warRoom");
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var dsWarRoom = scn.GetDSCard("dsWarRoom");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: at your war room; test2: unique Rebels; test3: at opponent's war room; test4: elsewhere
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(dsWarRoom);
        scn.MoveCardsToLocation(lsSite, rebel, luke, monMothma);
        assertEquals(2, scn.GetForfeit(rebel)); //test4
        scn.MoveCardsToLocation(dsWarRoom, monMothma);
        assertEquals(2, scn.GetForfeit(rebel)); //test3
        scn.MoveCardsToLocation(warRoom, monMothma);
        assertEquals(4, scn.GetForfeit(rebel)); //test1
        assertEquals(7, scn.GetForfeit(luke)); //test2
    }

    private int OpponentsBattleDestinyOfFive(boolean atSystem) {
        var scn = GetScenario();
        var monMothma = scn.GetLSCard("monMothma");
        var warRoom = scn.GetLSCard("warRoom");
        var rebel = scn.GetLSCard("rebel");
        var xwing = scn.GetLSCard("xwing");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");
        var vader = scn.GetDSCard("vader");
        var emperor = scn.GetDSCard("emperor");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(warRoom, monMothma);
        scn.MoveCardsToLocation(tatooine, destroyer, xwing);
        scn.BoardAsPilot(destroyer, vader);
        scn.MoveCardsToLocation(lsSite, emperor, rebel);
        scn.DSStartBattleAndSkipToWeaponsSegment(atSystem ? tatooine : lsSite);
        scn.PrepareDSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        System.out.println("DBG " + scn.GetDSTotalDestiny() + " " + scn.GetForfeit(rebel) + " " + scn.GetDSUsedPile() + " drawn " + scn.gameState().getBattleState().getNumBattleDestinyDrawn(scn.DS) + scn.game().getModifiersQuerying().getModifiersAffecting(scn.gameState(), atSystem ? tatooine : lsSite).stream().map(m -> m.getText(scn.gameState(), scn.game().getModifiersQuerying(), tatooine)).toList());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void MonMothmaSubtractsOneFromOpponentsBattleDestinyAtSystemsOnly() {
        //test1: at a system; test2: at a site
        int atSystem = OpponentsBattleDestinyOfFive(true);
        int atSite = OpponentsBattleDestinyOfFive(false);
        assertEquals(4, atSystem); //test1
        assertEquals(5, atSite); //test2
    }

    @Test
    public void MonMothmaDeploysNonUniqueRebelFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var monMothma = scn.GetLSCard("monMothma");
        var luke = scn.GetLSCard("luke");
        var recruit = scn.GetLSCard("recruit");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, monMothma);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(luke, recruit);
        scn.LSUseCardAction(monMothma, "Deploy card");
        assertEquals("false", scn.LSGetADParam("selectable")[scn.LSGetBPChoices().indexOf("1_19")]);
        scn.LSChooseCard(recruit);
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        assertAtLocation(lsSite, recruit);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(monMothma));
    }
}
