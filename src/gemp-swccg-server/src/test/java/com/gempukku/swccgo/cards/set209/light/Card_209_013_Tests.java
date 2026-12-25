package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Taidu Sefla */
public class Card_209_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_13"); // Taidu Sefla
                    put("leia", "1_17"); // Leia Organa
                    put("bothan", "7_5"); // Bothan Spy
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TaiduSeflaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Taidu Sefla", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.TROOPER);
        }});
    }

    @Test
    public void TaiduSeflaDrawsBottomCardOfUsedPileWhenDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnUsedPile(scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfOwnUsedPile(scn.GetLSFiller(1));
        var bottom = scn.GetLSUsedPile().getLast();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Draw bottom")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        bottom = scn.GetLSUsedPile().getLast();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Draw bottom");
        scn.PassAllResponses();
        assertEquals(Zone.HAND, bottom.getZone());
    }

    @Test
    public void TaiduSeflaDrawsBottomCardOfUsedPileWhenLost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.MoveCardsToTopOfOwnUsedPile(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Draw bottom")); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        var bottom = scn.GetLSUsedPile().getLast();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Draw bottom");
        scn.PassAllResponses();
        assertEquals(Zone.HAND, bottom.getZone());
    }

    @Test
    public void TaiduSeflaSubtractsNumberOfYourSpiesOutOfPlayFromBattleDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveOutOfPlay(scn.GetLSCard("leia"));
        scn.MoveOutOfPlay(scn.GetLSCard("bothan"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))); ++i) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Subtract 2");
        scn.PassAllResponses();
        assertEquals(5 + 1 - 2, scn.GetDSTotalDestiny());
    }

    @Test
    public void TaiduSeflaMakesYourSpiesHereImmuneToNevarYalnal() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("leia"), Title.Nevar_Yalnal));
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("luke"), Title.Nevar_Yalnal));
    }
}
