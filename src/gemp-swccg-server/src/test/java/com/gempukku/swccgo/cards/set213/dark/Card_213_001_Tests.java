package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Admiral Ozzel */
public class Card_213_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ltatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "213_1"); // Admiral Ozzel
                    put("vengeance", "7_310"); // Vengeance
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("trooper", "1_194"); // Stormtrooper
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AdmiralOzzelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Admiral Ozzel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_13);
            add(Icon.PILOT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
            add(Keyword.DEATH_SQUADRON);
        }});
        assertTrue(card.hasPersona(Persona.OZZEL));
    }

    @Test
    public void AdmiralOzzelDrawsTopCardInsteadOfForceDraining() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var vengeance = scn.GetDSCard("vengeance");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vengeance);
        scn.BoardAsPilot(vengeance, card);
        assertEquals(8 + 2, scn.GetPower(vengeance));
        assertTrue(scn.IsMatchingPilot(vengeance, card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(trooper);
        assertTrue(scn.DSForceDrainAvailable(dsSite));
        scn.DSUseCardAction(card, "Draw top card");
        scn.PassAllResponses();
        assertInHand(trooper);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSForceDrainAvailable(dsSite));
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void AdmiralOzzelNeedsDeathSquadronStarDestroyer() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var destroyer = scn.GetDSCard("destroyer");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, destroyer);
        scn.BoardAsPilot(destroyer, card);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSForceDrainAvailable(dsSite));
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void AdmiralOzzelRaisesConvertedLocationInsteadOfForceDraining() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var ltatooine = scn.GetLSCard("ltatooine");
        var vengeance = scn.GetDSCard("vengeance");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLSHand(ltatooine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployLocation(ltatooine);
        scn.PassAllResponses();
        assertEquals(Zone.CONVERTED_LOCATIONS, tatooine.getZone());
        scn.MoveCardsToLocation(ltatooine, vengeance);
        scn.BoardAsPilot(vengeance, card);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(card, "Raise");
        scn.DSChooseCard(ltatooine);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, tatooine.getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, ltatooine.getZone());
    }
}
