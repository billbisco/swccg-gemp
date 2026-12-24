package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Vedain */
public class Card_6_127_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "6_127"); // Vedain
                    put("market", "12_176"); // Tatooine: Marketplace
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("6_162"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void VedainStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vedain", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.GAMBLER);
        }});
        assertEquals(Species.NIKTO, card.getSpecies());
    }

    @Test
    public void VedainDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("market"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetDSCard("market")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    /** Vedain makes a wager at the Audience Chamber; -1 means that the player's Reserve Deck is empty. */
    private VirtualTableScenario Wager(int dark, int light) {
        var scn = GetScenario();
        var vedain = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vedain);
        scn.SkipToDSTurn(Phase.CONTROL);
        if (dark < 0)
            scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        else
            scn.PrepareDSDestiny(dark);
        if (light < 0)
            scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        else
            scn.PrepareLSDestiny(light);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(vedain, "wager");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void VedainPlayerWithLowerNumberLosesOneForce() {
        var lightLoses = Wager(4, 3);
        assertTrue(lightLoses.AwaitingLSForceLossPayment());
        lightLoses.LSPayForceLossFromReserveDeck();
        lightLoses.PassAllResponses();
        assertFalse(lightLoses.AwaitingLSForceLossPayment());
        assertEquals(1, lightLoses.GetLSLostPileCount());
        assertTrue(Wager(3, 4).AwaitingDSForceLossPayment());
    }

    @Test
    public void VedainNobodyLosesForceWhenTheNumbersAreEqual() {
        var scn = Wager(3, 3);
        assertFalse(scn.AwaitingDSForceLossPayment() || scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void VedainPlayerWhoseDestinyDrawFailsLosesEvenAgainstZero() {
        assertTrue(Wager(-1, 0).AwaitingDSForceLossPayment());
        assertTrue(Wager(0, -1).AwaitingLSForceLossPayment());
    }

    @Test
    public void VedainWagersOnlyOnceDuringYourControlPhaseAtAJabbasPalaceSite() {
        var scn = Wager(3, 3);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        var elsewhere = GetScenario();
        elsewhere.StartGame();
        elsewhere.MoveLocationToTable(elsewhere.GetDSCard("market"));
        elsewhere.MoveCardsToLocation(elsewhere.GetDSCard("market"), elsewhere.GetDSCard("card"));
        elsewhere.SkipToDSTurn(Phase.CONTROL);
        assertFalse(elsewhere.DSCardActionAvailable(elsewhere.GetDSCard("card")));
    }
}
