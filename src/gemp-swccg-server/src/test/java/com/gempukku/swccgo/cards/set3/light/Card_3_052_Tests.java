package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Who's Scruffy-Looking? */
public class Card_3_052_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("who", "3_52"); // Who's Scruffy-Looking?
                    put("rennek", "6_35"); // Rennek
                    put("smuggler", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("ketMaliss", "1_221"); // Ket Maliss
                    put("deathMark", "3_99"); // Death Mark
                    put("wrong", "3_112"); // This Is Just Wrong
                    put("furry", "3_125"); // Furry Fury
                    put("kiss", "3_127"); // I'd Just As Soon Kiss A Wookiee
                    put("herder", "3_133"); // Scruffy-Looking Nerf Herder
                    put("camp", "1_292"); // Tatooine: Jawa Camp
                    put("greedo", "2_89"); // Greedo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WhosScruffyLookingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("who").getBlueprint();

        assertEquals("Who's Scruffy-Looking?", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WhosScruffyLookingCancelsNamedCardsOnTable() {
        for (String name : new String[]{"ketMaliss", "deathMark", "wrong"}) {
            var scn = GetScenario();
            var card = scn.GetDSCard(name);
            var who = scn.GetLSCard("who");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("greedo"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("smuggler"));
            // deployed the way a player would, so that a Utinni Effect has its target
            scn.MoveCardsToDSHand(card);
            scn.DSActivateForceCheat(3);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(card);
            scn.DSChooseCard(name.equals("deathMark") ? scn.GetDSCard("camp") : scn.GetDSCard("greedo"));
            if (scn.DSDecisionAvailable("target"))
                scn.DSChooseCard(scn.GetLSCard(name.equals("wrong") ? "leia" : "smuggler"));
            scn.PassAllResponses();
            assertTrue(card.getZone().isInPlay());

            scn.MoveCardsToLSHand(who);
            scn.DSPass();
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSPass();
            assertTrue(scn.LSCardPlayAvailable(who, "Cancel"));
            scn.LSPlayCard(who, "Cancel");
            if (scn.LSHasCardChoiceAvailable(card))
                scn.LSChooseCard(card);
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, card);
            assertInZone(Zone.TOP_OF_USED_PILE, who);
        }
    }

    @Test
    public void WhosScruffyLookingCancelsIdJustAsSoonKissAWookieeBeingPlayed() {
        var scn = GetScenario();
        var kiss = scn.GetDSCard("kiss");
        var who = scn.GetLSCard("who");
        var trooper = scn.GetLSFiller(1);
        scn.StartGame();
        scn.MoveCardsToDSHand(kiss);
        scn.MoveCardsToLSHand(who, trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        while (!scn.DSDecisionAvailable("just deployed") && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(kiss)))
            scn.PassResponses();
        scn.DSPlayCard(kiss);
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(who, "Cancel"));
        scn.LSPlayCard(who, "Cancel");
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, kiss);
        assertAtLocation(scn.GetLSStartingLocation(), trooper);
    }

    @Test
    public void WhosScruffyLookingDoublesRennekPowerUntilEndOfTurn() {
        var scn = GetScenario();
        var rennek = scn.GetLSCard("rennek");
        var who = scn.GetLSCard("who");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rennek);
        scn.MoveCardsToLSHand(who);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        assertEquals(1, scn.GetPower(rennek));
        // his own text raises his power by 1 first
        scn.LSUseCardAction(rennek);
        scn.PassAllResponses();
        assertEquals(2, scn.GetPower(rennek));
        scn.DSPass();

        scn.LSPlayCard(who, "Double");
        if (scn.LSHasCardChoiceAvailable(rennek))
            scn.LSChooseCard(rennek);
        scn.PassAllResponses();
        assertEquals(4, scn.GetPower(rennek));
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(4, scn.GetPower(rennek));
        scn.SkipToDSTurn();
        assertEquals(1, scn.GetPower(rennek));
    }

    @Test
    public void WhosScruffyLookingMayNotBePlayedWithNothingToCancelAndNoRennek() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("who"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("who")));
    }
}
