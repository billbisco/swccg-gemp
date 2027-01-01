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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("lom", "4_91");
                    put("zuckuss", "4_107");
                    put("droid", "1_186");
                    put("ponda", "1_190");
                }}
        );
    }

    @Test
    public void FourLOMStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lom").getBlueprint();

        assertEquals("4-LOM", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.WARRIOR);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.THIEF);
            add(Keyword.BOUNTY_HUNTER);
        }});
        assertEquals(3, card.getArmor(), scn.epsilon);
    }

    @Test
    public void FourLOMAddsOneToTotalPowerForEachAlienAndDroidPair() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var lom = scn.GetDSCard("lom");
        var zuckuss = scn.GetDSCard("zuckuss");
        var droid = scn.GetDSCard("droid");
        var ponda = scn.GetDSCard("ponda");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: one pair with one alien and two droids
        //test2: two pairs
        scn.MoveCardsToLocation(dsSite, lom, droid, ponda, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(scn.GetPower(lom) + scn.GetPower(droid) + scn.GetPower(ponda) + 1, scn.GetDSTotalPower()); //test1
        scn.MoveCardsToLocation(dsSite, zuckuss);
        assertEquals(2, Math.round(scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), dsSite, scn.DS, false, false)) - scn.GetPower(lom) - scn.GetPower(droid) - scn.GetPower(ponda) - scn.GetPower(zuckuss)); //test2
    }

    @Test
    public void FourLOMMayInitiateBattleAndBeBattledAlone() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var lom = scn.GetDSCard("lom");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, lom, trooper);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(dsSite));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(dsSite));
    }

    @Test
    public void FourLOMNeedsZuckussPresentToSearchUsedPile() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var lom = scn.GetDSCard("lom");
        var ponda = scn.GetDSCard("ponda");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, lom, ponda, luke);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnUsedPile(trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertFalse(scn.DSCardActionAvailable(lom));
    }

    @Test
    public void FourLOMMovesCharacterFromAnyUsedPileToLostPileWithZuckuss() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var lom = scn.GetDSCard("lom");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only a character, for 1 Force
        //test2: once each battle
        scn.MoveCardsToLocation(dsSite, lom, scn.GetDSCard("zuckuss"), scn.GetLSCard("luke"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassBattleStartResponses();
        scn.MoveCardsToTopOfOwnUsedPile(trooper);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(lom);
        scn.DSChooseCard(trooper); //the Used Pile
        scn.PassAllResponses();
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(lom)); //test2
    }
}
