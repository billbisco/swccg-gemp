package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Blockade Flagship */
public class Card_14_114_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("pilot", "12_111"); // Neimoidian Pilot
                    put("nute", "12_112"); // Nute Gunray
                    put("droid", "12_181"); // Droid Starfighter
                    put("tie", "1_304"); // TIE Fighter
                    put("card", "14_114"); // Blockade Flagship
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
    public void BlockadeFlagshipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blockade Flagship", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(7, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.STARSHIP);
            add(Icon.THEED_PALACE);
            add(Icon.TRADE_FEDERATION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DROID_CONTROL_SHIP);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TRADE_FEDERATION_BATTLESHIP);
        }});
    }
    @Test
    public void BlockadeFlagshipDeploysNeimoidianPilotAboardFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("pilot"), scn.GetDSCard("nute"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("pilot"));
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("card"), scn.GetDSCard("pilot")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Deploy"));
    }

    @Test
    public void BlockadeFlagshipCarriesDroidStarfightersButNotTIEs() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("droid"), scn.GetDSCard("tie"));
        assertEquals(4, scn.GetPassengerCapacity(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("droid"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
        scn.DSDecided("");
        scn.DSDeployCard(scn.GetDSCard("tie"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }
}
