package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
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

/** Lando, Hero of the Rebellion */
public class Card_216_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "216_35"); // Lando, Hero of the Rebellion
                    put("chewie", "2_3"); // Chewbacca
                    put("rebel", "1_28"); // Rebel Trooper
                    put("xwing", "1_146"); // X-wing
                    put("cruiser", "9_79"); // Mon Calamari Star Cruiser
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("tie", "1_303"); // TIE Advanced x1
                    put("tatooine", "1_289"); // Tatooine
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
    public void LandoHeroOfTheRebellionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lando, Hero of the Rebellion", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.RESISTANCE);
            add(Icon.VIRTUAL_SET_16);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.RESISTANCE_AGENT);
        }});
        assertTrue(card.hasPersona(Persona.LANDO));
    }

    @Test
    public void LandoHeroOfTheRebellionAddsOneDestinyToTotalPowerWithChewie() {
        var scn = GetScenario();


        assertEquals(2 + 6 + 5 - 1, BattleDamageAgainstTrooper(scn, "chewie"));
    }

    @Test
    public void LandoHeroOfTheRebellionAddsNoDestinyToTotalPowerWithoutChewieOrJannah() {
        var scn = GetScenario();


        assertEquals(2 + 1 - 1, BattleDamageAgainstTrooper(scn, "rebel"));
    }

    @Test
    public void LandoHeroOfTheRebellionAddsOneDestinyToTotalPowerWhilePiloting() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, falcon, tie);
        scn.BoardAsPilot(falcon, card);
        int power = scn.GetPower(falcon);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(5);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        assertEquals(power + 5 - 2, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void LandoHeroOfTheRebellionTakesStarshipOfLowDeployCostFromTopThreeCardsIntoHandOncePerTurn() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var chewie = scn.GetLSCard("chewie");
        var xwing = scn.GetLSCard("xwing");
        var cruiser = scn.GetLSCard("cruiser");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(xwing, cruiser, chewie);
        scn.LSUseCardAction(card, "Reveal");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertInHand(xwing);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    private int BattleDamageAgainstTrooper(VirtualTableScenario scn, String companion) {
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, scn.GetLSCard("card"), scn.GetLSCard(companion), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(5);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.LSExpectDecision("Do you want to draw 1 battle destiny?");
        scn.LSChooseNo();
        scn.PassAllResponses();
        return scn.GetUnpaidDSBattleDamage();
    }
}
