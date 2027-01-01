package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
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

/** Our Only Hope */
public class Card_9_053_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("lost", "1_152"); // Blaster
                    put("xwing", "1_146"); // X-wing
                    put("card", "9_53"); // Our Only Hope
                }},
                new HashMap<>() {{
                    put("ir", "9_127"); // Insignificant Rebellion
                    put("motti", "1_164"); // Admiral Motti
                    put("vader", "1_168"); // Darth Vader
                    put("sense", "1_267"); // Sense
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OurOnlyHopeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Our Only Hope", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Light Side wins a battle with the given character; a card is stacked on Insignificant Rebellion. */
    private VirtualTableScenario WinBattle(String rebel) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ir"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("ir"), scn.GetLSCard("lost"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetDSCard("motti"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(false);
        return scn;
    }

    @Test
    public void OurOnlyHopeTakesAStackedCardIntoHandAfterAWonBattle() {
        var scn = WinBattle("obi");
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        // Immune to Sense
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetDSCard("sense")));
        assertInHand(scn.GetLSCard("lost"));
        assertEquals(0, scn.GetStackedCards(scn.GetDSCard("ir")).size());
    }

    private VirtualTableScenario GetBattle(boolean withVader) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("emperor"));
        if (withVader)
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OurOnlyHopeSubtractsTwoFromOpponentsBattleDestinyDraws() {
        var scn = GetBattle(false);
        scn.LSPlayLostInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        assertEquals(3, Math.round(scn.GetDSTotalDestiny()));
    }

    @Test
    public void OurOnlyHopeMayNotBePlayedWithVaderInTheBattle() {
        var scn = GetBattle(true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
