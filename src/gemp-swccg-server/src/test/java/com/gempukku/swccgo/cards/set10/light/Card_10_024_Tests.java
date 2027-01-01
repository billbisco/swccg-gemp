package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("system", "1_127");
                    put("ship", "1_147");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("card", "10_24");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void TalonKarrdeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Talon Karrde", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.INFORMATION_BROKER);
        }});
    }


    @Test
    public void TalonKarrdeAdds2ToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("ship"));
        int power = scn.GetPower(scn.GetLSCard("ship"));
        scn.BoardAsPilot(scn.GetLSCard("ship"), scn.GetLSCard("card"));
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ship")));
    }

    @Test
    public void TalonKarrdeYourSmugglersAtSameLocationAreForfeitAndDefenseValuePlus2() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("luke"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("han"));
        int defense = scn.GetDefense(scn.GetLSCard("han"));
        int lukeForfeit = scn.GetForfeit(scn.GetLSCard("luke"));
        int lukeDefense = scn.GetDefense(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"));
        assertEquals(forfeit + 2, scn.GetForfeit(scn.GetLSCard("han")));
        assertEquals(defense + 2, scn.GetDefense(scn.GetLSCard("han")));
        assertEquals(6, scn.GetForfeit(scn.GetLSCard("card")));
        assertEquals(lukeForfeit, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals(lukeDefense, scn.GetDefense(scn.GetLSCard("luke")));
    }

    private VirtualTableScenario yourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void TalonKarrdePeeksAtTopCardOfOpponentsReserveDeckOnceDuringYourControlPhase() {
        var scn = GetScenario();
        scn = yourControlPhase();
        var top = scn.GetTopOfDSReserveDeck();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peek at top of opponent's Reserve Deck");
        scn.PassAllResponses();
        assertTrue(scn.LSGetBPChoices().contains(top.getBlueprintId(true)));
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertSame(top, scn.GetTopOfDSReserveDeck());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void TalonKarrdePeeksAtOneCardInOpponentsHandInstead() {
        var scn = GetScenario();
        scn = yourControlPhase();
        int hand = scn.GetDSHandCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Peek at card in opponent's hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetBPChoices().size());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(hand, scn.GetDSHandCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
