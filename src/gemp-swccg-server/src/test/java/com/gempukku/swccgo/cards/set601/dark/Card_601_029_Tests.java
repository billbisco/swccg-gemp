package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Wookiee Slaving Operation */
public class Card_601_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("depths", "215_13");
                }},
                new HashMap<>() {{
                    put("scum", "6_149");
                    put("slaver1", "6_126");
                    put("slaver2", "6_126");
                    put("bossk", "4_92");
                    put("camp", "601_16");
                    put("guard", "1_194");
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
    public void WookieeSlavingOperationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Wookiee Slaving Operation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final StartingSetup SlavingOperation = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "601_29");
                put("kashyyyk", "2_146"); // Kashyyyk
                put("headquarters", "601_15"); // Kashyyyk: Slaving Camp Headquarters
                put("den", "601_5"); // Den Of Thieves & Special Delivery
            }};
        }

        public void Setup(VirtualTableScenario scn) { DeployObjectiveCards(scn); }
    };

    /** Takes the first choice offered until every card that the Objective deploys is on the table. */
    private static void DeployObjectiveCards(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.DSAnyDecisionsAvailable(); i++) {
            var parameters = scn.GetAwaitingDecisionParams(VirtualTableScenario.DS);
            if (scn.DSDecisionAvailable("Activate action"))
                return;
            if (scn.DSDecisionAvailable("On which side"))
                scn.DSChoose("Left");
            else if (parameters.containsKey("cardId") && !parameters.containsKey("selectable"))
                scn.DSDecided(parameters.get("cardId")[0]);
            else if (parameters.containsKey("selectable") && scn.DSGetSelectableCount() > 0)
                scn.DSDecided(parameters.get("cardId")[java.util.Arrays.asList(parameters.get("selectable")).indexOf("true")]);
            else
                return;
        }
    }

    @Test
    public void WookieeSlavingOperationDeploysKashyyykSlavingCampHeadquartersAndSpecialDelivery() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kashyyyk"), scn.GetDSCard("headquarters"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("den"));
        assertFalse(scn.GetDSCard("card").isFlipped());
    }

    @Test
    public void WookieeSlavingOperationYourTrandoshansAreSlavers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("slaver1"), scn.GetDSCard("bossk"), scn.GetDSCard("guard"));
        assertTrue(Filters.slaver.accepts(scn.game(), scn.GetDSCard("slaver1")));
        assertTrue(Filters.slaver.accepts(scn.game(), scn.GetDSCard("bossk")));
        assertFalse(Filters.slaver.accepts(scn.game(), scn.GetDSCard("guard")));
    }

    @Test
    public void WookieeSlavingOperationScumAndVillainyDeploysOnSlavingCampHeadquartersAndMayNotBeCanceledWhileYouOccupyIt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("scum"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("scum"));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("headquarters")))
            scn.DSChooseCard(scn.GetDSCard("headquarters"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("headquarters"), scn.GetDSCard("scum")));
        assertFalse(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.game().getGameState(), scn.GetDSCard("scum")));
        scn.MoveCardsToLocation(scn.GetDSCard("headquarters"), scn.GetDSCard("guard"));
        assertTrue(scn.game().getModifiersQuerying().mayNotBeCanceled(scn.game().getGameState(), scn.GetDSCard("scum")));
    }

    @Test
    public void WookieeSlavingOperationNonUniqueSlaversAreImmuneToGrimtaashWithFewerThanThirteenCardsInHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("slaver1"), scn.GetDSCard("bossk"), scn.GetDSCard("guard"));
        assertTrue(Filters.immuneToCardTitle(Title.Grimtaash).accepts(scn.game(), scn.GetDSCard("slaver1")));
        assertFalse(Filters.immuneToCardTitle(Title.Grimtaash).accepts(scn.game(), scn.GetDSCard("bossk")));
        assertFalse(Filters.immuneToCardTitle(Title.Grimtaash).accepts(scn.game(), scn.GetDSCard("guard")));
        for (int i = 1; scn.GetDSHandCount() < 13; i++)
            scn.MoveCardsToDSHand(scn.GetDSFiller(i));
        assertFalse(Filters.immuneToCardTitle(Title.Grimtaash).accepts(scn.game(), scn.GetDSCard("slaver1")));
    }

    /** Dark Side has these characters at two battlegrounds, the Slaving Camp and the Forest Depths; a Rebel may control a third Kashyyyk location. Does the Objective flip? */
    private boolean Flips(String atCamp, String atDepths, boolean rebelAtKashyyyk) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.MoveLocationToTable(scn.GetLSCard("depths"));
        scn.MoveCardsToLocation(scn.GetDSCard("camp"), scn.GetDSCard(atCamp));
        scn.MoveCardsToLocation(scn.GetLSCard("depths"), scn.GetDSCard(atDepths));
        if (rebelAtKashyyyk)
            scn.MoveCardsToLocation(scn.GetDSCard("kashyyyk"), scn.GetLSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetDSCard("card").isFlipped();
    }

    @Test
    public void WookieeSlavingOperationFlipsWhenSlaversControlTwoKashyyykBattlegroundsAndOpponentControlsNoKashyyykLocation() {
        assertTrue(Flips("slaver1", "slaver2", false));
        assertFalse(Flips("slaver1", "guard", false));
        assertFalse(Flips("slaver1", "slaver2", true));
    }
}
