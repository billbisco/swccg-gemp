package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;

/** There Is No Conflict */
public class Card_11_088_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("conflict", "9_34"); // I Feel The Conflict
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "11_88"); // There Is No Conflict
                    put("vader", "1_168"); // Darth Vader
                    put("stacked", "1_304"); // TIE Fighter
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThereIsNoConflictStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("There Is No Conflict", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBattle(String imperial, String rebel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("conflict"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("conflict"), scn.GetDSCard("stacked"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(imperial), scn.GetLSCard(rebel));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void ThereIsNoConflictUsedTakesCardStackedOnIFeelTheConflictIntoHandAfterWinningBattle() {
        var scn = GetBattle("tarkin", "trooper");
        scn.SkipToDamageSegment(false);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("stacked"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void ThereIsNoConflictLostSubtractsTwoFromOpponentsBattleDestinyWhenVaderInBattle() {
        var scn = GetBattle("vader", "luke");
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(true);
        assertEquals(5 - 2, scn.GetLSTotalDestiny());
        assertEquals(5 + 1, scn.GetDSTotalDestiny());
    }

    @Test
    public void ThereIsNoConflictLostRequiresVaderInBattle() {
        var scn = GetBattle("tarkin", "luke");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
