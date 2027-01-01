package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Wooof */
public class Card_6_136_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "6_136"); // Wooof
                    put("jabba", "6_109"); // Jabba The Hutt
                    put("cruiser", "7_304"); // Jabba's Space Cruiser
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("audience", "6_162"); // Jabba's Palace: Audience Chamber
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
    public void WooofStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Wooof", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        assertEquals(Species.NIKTO, card.getSpecies());
    }

    @Test
    public void WooofDeploysOnlyAtTatooine() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoiceNotAvailable(lsSite));
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
    }

    @Test
    public void WooofAddsTwoToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPilot(destroyer, card);
        assertEquals(8 + 2, scn.GetPower(destroyer));
    }

    @Test
    public void WooofAddsThreeToPowerOfIndependentStarship() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var cruiser = scn.GetDSCard("cruiser");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, cruiser);
        scn.BoardAsPilot(cruiser, card);
        assertEquals(5 + 3, scn.GetPower(cruiser));
    }

    @Test
    public void WooofAddsThreeToPowerWhenJabbaIsAboard() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var jabba = scn.GetDSCard("jabba");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.BoardAsPilot(destroyer, card);
        scn.BoardAsPassenger(destroyer, jabba);
        assertEquals(8 + 3, scn.GetPower(destroyer));
    }

    @Test
    public void WooofIsPowerPlusTwoOnlyWhenDefendingAtJabbasPalaceSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var audience = scn.GetDSCard("audience");

        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(audience, card, rebel);
        assertEquals(2, scn.GetPower(card));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(audience);
        assertEquals(2 + 2, scn.GetPower(card));
    }

    @Test
    public void WooofGetsNoPowerWhenInitiatingAtJabbasPalaceSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var audience = scn.GetDSCard("audience");

        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(audience, card, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(audience);
        assertEquals(2, scn.GetPower(card));
    }

    @Test
    public void WooofGetsNoPowerWhenDefendingElsewhere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var rebel = scn.GetLSCard("rebel");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, rebel);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(2, scn.GetPower(card));
    }
}
