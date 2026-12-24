package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1230_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leslomy", "1108_12");
                    put("bay", "1_129");
                    put("forest", "8_72");
                    put("catapult", "8_88");
                    put("tribesman", "8_13");
                    put("madak", "1108_7");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("ewok", "1230_41");
                    put("greedo", "1_177");
                    put("trooper", "1_194");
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
    public void DeadEwokStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ewok").getBlueprint();
        assertEquals("Dead Ewok", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DeadEwokStaysInHandWithItsDestiny() {
        var scn = GetScenario();
        var ewok = scn.GetDSCard("ewok");
        scn.StartGame();
        scn.MoveCardsToDSHand(ewok);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, ewok.getZone());
        assertEquals(5, scn.GetDestiny(ewok), scn.epsilon);
    }

    private VirtualTableScenario ControlPhase(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("leslomy"), scn.GetLSCard("luke"), scn.GetDSCard("greedo"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("tribesman"));
        scn.AttachCardsTo(scn.GetLSCard("forest"), scn.GetLSCard("catapult"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ewok"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void DeadEwokCancelsGameTextOfOpponentsAlienUntilEndOfTurnForTwoForce() {
        var scn = ControlPhase(2);
        assertEquals(1 + 2, scn.GetPower(scn.GetLSCard("leslomy")));
        scn.DSPlayCard(scn.GetDSCard("ewok"), "Cancel opponent's alien game text");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("greedo")));
        scn.DSChooseCard(scn.GetLSCard("leslomy"));
        for (int i = 0; i < 3 && scn.GetDecidingPlayer().equals(scn.LS) && !scn.LSCardPlayAvailable(scn.GetLSCard("sense")); i++) {
            scn.LSPass();
            scn.DSPass();
        }
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetPower(scn.GetLSCard("leslomy")));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("ewok"));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponsesUntil("Activate");
        assertEquals(1 + 2, scn.GetPower(scn.GetLSCard("leslomy")));
    }

    @Test
    public void DeadEwokNeedsTwoForceToCancelGameText() {
        var scn = ControlPhase(1);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("ewok"), "Cancel opponent's alien game text"));
    }

    @Test
    public void DeadEwokPlacesEwokCatapultInUsedPile() {
        var scn = ControlPhase(0);
        scn.DSPlayCard(scn.GetDSCard("ewok"), "Place Ewok Catapult in Used Pile");
        scn.DSChooseCard(scn.GetLSCard("catapult"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("catapult"));
        assertEquals(scn.LS, scn.GetLSCard("catapult").getZoneOwner());
    }

    @Test
    public void DeadEwokMakesAnEwokPowerAndForfeitZeroUntilEndOfTurn() {
        var scn = ControlPhase(0);
        int power = scn.GetPower(scn.GetLSCard("tribesman"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("tribesman"));
        assertTrue(power > 0);
        assertTrue(forfeit > 0);
        scn.DSPlayCard(scn.GetDSCard("ewok"), "Reset an Ewok's power and forfeit to 0");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("leslomy")));
        scn.DSChooseCard(scn.GetLSCard("tribesman"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(scn.GetLSCard("tribesman")));
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("tribesman")));
        scn.SkipToLSTurn();
        assertEquals(power, scn.GetPower(scn.GetLSCard("tribesman")));
        assertEquals(forfeit, scn.GetForfeit(scn.GetLSCard("tribesman")));
    }

    @Test
    public void DeadEwokCancelsEllorrsMadakOnTableImmuneToSense() {
        var scn = ControlPhase(0);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("madak"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPlayCard(scn.GetDSCard("ewok"), "Cancel Ellorrs Madak");
        for (int i = 0; i < 4 && !scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++)
            scn.DSChooseCard(scn.GetLSCard("madak"));
        if (scn.GetDecidingPlayer().equals(scn.LS))
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("madak"));
    }

    @Test
    public void DeadEwokCancelsEllorrsMadakBeingDeployed() {
        var scn = ControlPhase(0);
        scn.MoveCardsToLSHand(scn.GetLSCard("madak"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("madak"));
        scn.DSPlayCard(scn.GetDSCard("ewok"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("madak"), scn.GetDSCard("ewok"));
    }

    @Test
    public void DeadEwokStaysInHandWithItsDestiny() {
        var scn = GetScenario();
        var ewok = scn.GetDSCard("ewok");
        scn.StartGame();
        scn.MoveCardsToDSHand(ewok);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, ewok.getZone());
        assertEquals(5, scn.GetDestiny(ewok), scn.epsilon);
    }
}
