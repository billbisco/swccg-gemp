package com.gempukku.swccgo.cards.set601.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wookiee Subjugation */
public class Card_601_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "601_30");
                    put("slavers", "601_20");
                    put("arrest", "12_135");
                    put("anakin", "11_70");
                    put("rebellion", "9_127");
                    put("rack", "1_211");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("601_15"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void WookieeSubjugationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Wookiee Subjugation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WookieeSubjugationStartingDeploysMercenarySlaversAndUpToTwoFreeEffectsImmuneToAlter() {
        //Insignificant Rebellion costs 2 Force, Blaster Rack is not immune to Alter
        var scn = GetScenario();
        scn.StartGame();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("slavers")));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("arrest"), scn.GetDSCard("anakin")));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("arrest"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("anakin"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("arrest"), scn.GetDSCard("anakin"));
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("card")));
    }

    /** Wookiee Slaving Operation, which makes your Trandoshans slavers, with the cards it deploys. */
    private static final StartingSetup SlavingOperation = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operation", "601_29"); // Wookiee Slaving Operation
                put("kashyyyk", "2_146"); // Kashyyyk
                put("headquarters", "601_15"); // Kashyyyk: Slaving Camp Headquarters
                put("den", "601_5"); // Den Of Thieves & Special Delivery
            }};
        }

        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 20 && scn.DSAnyDecisionsAvailable() && !scn.DSDecisionAvailable("Activate action"); i++) {
                var parameters = scn.GetAwaitingDecisionParams(VirtualTableScenario.DS);
                if (scn.GetCurrentDecision().getText().contains("On which side"))
                    scn.DSChoose("Left");
                else if (parameters.containsKey("cardId") && !parameters.containsKey("selectable"))
                    scn.DSDecided(parameters.get("cardId")[0]);
                else if (parameters.containsKey("selectable") && scn.DSGetSelectableCount() > 0)
                    scn.DSDecided(parameters.get("cardId")[java.util.Arrays.asList(parameters.get("selectable")).indexOf("true")]);
                else
                    return;
            }
        }
    };

    /** Without the Slaving Camp Headquarters start, so that Fear Is My Ally does not get in the way of the starting Interrupt. */
    private VirtualTableScenario GetEnslavingScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "15_16");
                }},
                new HashMap<>() {{
                    put("card", "601_30");
                    put("platform", "601_14"); // Kashyyyk: Skyhook Platform
                    put("slaver", "6_126"); // Trandoshan
                    put("vader", "15_165");
                    put("fear", "13_69"); // Fear Is My Ally
                    put("shield", "13_54"); // Battle Order
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                SlavingOperation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void WookieeSubjugationUsedPlaysDefensiveShieldWhenCharacterWasJustEnslaved() {
        var scn = GetEnslavingScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("platform"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("fear"));
        scn.StackCardsOn(scn.GetDSCard("fear"), scn.GetDSCard("shield"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("slaver"), scn.GetDSCard("vader"), scn.GetLSCard("wedge"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("wedge"));
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("den"), "'Enslave' character")); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        scn.DSUseCardAction(scn.GetDSCard("den"), "'Enslave' character");
        for (int i = 0; i < 10 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("shield"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("shield"));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }
}
