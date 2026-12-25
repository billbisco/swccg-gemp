package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The Garbage Will Do */
public class Card_204_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_22");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("graveyard", "204_14");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheGarbageWillDoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Garbage Will Do", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheGarbageWillDoAddsDestinyOfTopCardOfLostPileToTotalPowerInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("xwing"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSPlayCard(scn.GetLSCard("card"), "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("xwing"));
        assertEquals(1 + 2, scn.GetLSTotalPower());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void TheGarbageWillDoTakesOrStealsStarfighterFromGraveyardOfGiantsIntoHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("graveyard"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("graveyard"), scn.GetLSCard("luke"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("tie"));
        assertEquals(VirtualTableScenario.LS, scn.GetDSCard("tie").getOwner());
    }
}
