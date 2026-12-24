package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blount", "9_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("jerjerrod", "9_117");
                    put("victory", "2_155");
                    put("black", "1_299");
                    put("kessel", "1_288");
                    put("capacitors", "9_143");
                    put("mark", "9_182");
                    put("throne", "9_147");
                    put("trooper_ds", "1_194");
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
    public void MoffJerjerrodStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jerjerrod").getBlueprint();

        assertEquals("Moff Jerjerrod", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MOFF);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void MoffJerjerrodAddsTwoToPowerOfCapitalStarshipOnly() {
        var scn = GetScenario();
        var jerjerrod = scn.GetDSCard("jerjerrod");
        var victory = scn.GetDSCard("victory");
        var black = scn.GetDSCard("black");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, victory, black);
        int power = scn.GetPower(victory);
        scn.BoardAsPilot(victory, jerjerrod);
        assertEquals(power + 2, scn.GetPower(victory));

        var scn2 = GetScenario();
        var black2 = scn2.GetDSCard("black");
        scn2.StartGame();
        scn2.MoveLocationToTable(scn2.GetDSCard("kessel"));
        scn2.MoveCardsToLocation(scn2.GetDSCard("kessel"), black2);
        scn2.BoardAsPilot(black2, scn2.GetDSCard("jerjerrod"));
        assertEquals(1, scn2.GetPower(black2));
    }

    @Test
    public void MoffJerjerrodTakesDeathStarIISectorOrSuperlaserMarkIIIntoHandOnceEachTurn() {
        var scn = GetScenario();
        var jerjerrod = scn.GetDSCard("jerjerrod");
        var capacitors = scn.GetDSCard("capacitors");
        var mark = scn.GetDSCard("mark");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jerjerrod);
        scn.MoveCardsToBottomOfDSReserveDeck(capacitors, mark);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(jerjerrod, "Take card into hand");
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(capacitors);
        scn.PassAllResponses();
        assertInHand(capacitors);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(jerjerrod, "Take card into hand"));
    }

    @Test
    public void MoffJerjerrodKeepsOpponentsSpiesFromDeployingToSameDeathStarIISite() {
        var scn = GetScenario();
        var jerjerrod = scn.GetDSCard("jerjerrod");
        var throne = scn.GetDSCard("throne");
        var blount = scn.GetLSCard("blount");
        var trooper = scn.GetLSCard("trooper");
        var walkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveCardsToLocation(throne, jerjerrod, trooper);
        scn.MoveCardsToLSHand(blount);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(blount);
        assertTrue(scn.LSHasCardChoiceAvailable(walkway));
        assertTrue(scn.LSHasCardChoiceNotAvailable(throne));
    }
}
