package com.gempukku.swccgo.cards.set12.dark;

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

public class Card_12_139_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("han", "1_11");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("menace", "12_139");
                    put("maul", "11_54");
                    put("pilot", "12_111");
                    put("vader", "1_168");
                    put("waters", "1_227");
                }}
        );
    }

    @Test
    public void ThePhantomMenaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("menace").getBlueprint();

        assertEquals("The Phantom Menace", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    @Test
    public void ThePhantomMenaceDeploysNeimoidianOncePerTurnWhileMaulIsOnTable() {
        var scn = GetScenario();
        var menace = scn.GetDSCard("menace");
        var maul = scn.GetDSCard("maul");
        var pilot = scn.GetDSCard("pilot");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not without Maul
        //test2: only a Neimoidian
        //test3: once per turn
        scn.MoveCardsToDSSideOfTable(menace);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(menace)); //test1
        scn.MoveCardsToLocation(dsSite, maul);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(vader, pilot);
        scn.DSUseCardAction(menace);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount()); //test2
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, pilot);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(menace)); //test3
    }

    @Test
    public void ThePhantomMenaceStrengthensMaulWhilePresentWithOpponentsJedi() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");
        var luke = scn.GetLSCard("luke");
        var menace = scn.GetDSCard("menace");
        var maul = scn.GetDSCard("maul");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not with Luke, who is no Jedi
        //test2: with Qui-Gon
        scn.MoveCardsToLocation(dsSite, maul, luke);
        int defense = scn.GetDefense(maul);
        scn.MoveCardsToDSSideOfTable(menace);
        assertEquals(defense, scn.GetDefense(maul)); //test1
        assertFalse(scn.IsImmuneToAttrition(maul)); //test1
        scn.MoveCardsToLocation(dsSite, quigon);
        assertEquals(defense + 2, scn.GetDefense(maul)); //test2
        assertTrue(scn.IsImmuneToAttrition(maul)); //test2
    }

    @Test
    public void ThePhantomMenaceGoesToUsedPileWhenMaulIsLost() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var han = scn.GetLSCard("han");
        var menace = scn.GetDSCard("menace");
        var maul = scn.GetDSCard("maul");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, maul, luke, chewie, han);
        scn.MoveCardsToDSSideOfTable(menace);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(maul);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, maul);
        assertInZone(Zone.TOP_OF_USED_PILE, menace);
    }

    @Test
    public void ThePhantomMenaceIsImmuneToAlter() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var menace = scn.GetDSCard("menace");
        var waters = scn.GetDSCard("waters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToDSSideOfTable(menace);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
        scn.AttachCardsTo(dsSite, waters);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(alter));
    }
}
