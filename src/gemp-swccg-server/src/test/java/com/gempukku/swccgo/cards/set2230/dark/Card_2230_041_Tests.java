package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Dead Ewok (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_41. */
public class Card_2230_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ewok", "2230_41");
                }},
                10, 10,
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
        assertEquals(CardSubtype.USED, card.getCardSubtype());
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
    public void DeadEwokIsAUsedInterruptInHand() {
        var scn = GetScenario();
        var ewok = scn.GetDSCard("ewok");
        scn.StartGame();
        scn.MoveCardsToDSHand(ewok);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, ewok.getZone());
        assertEquals(5, scn.GetDestiny(ewok), scn.epsilon);
    }

    private VirtualTableScenario GetGameplayScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spearman", "8_12");
                    put("sentry", "8_11");
                    put("catapult", "8_88");
                    put("madak", "1_49");
                    put("trooper", "1_28");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("deadEwok", "2230_41");
                    put("vader", "1_168");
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

    private VirtualTableScenario startWithDeadEwokInHand(int force) {
        var scn = GetGameplayScenario();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("spearman"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("deadEwok"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void DeadEwokUsesTwoForceToCancelTheGameTextOfAnOpponentsAlien() {
        var scn = startWithDeadEwokInHand(2);
        var deadEwok = scn.GetDSCard("deadEwok");
        var spearman = scn.GetLSCard("spearman");

        scn.DSPlayCard(deadEwok, "Cancel opponent's alien game text");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.DSChooseCard(spearman);
        scn.PassAllResponses();

        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(spearman.isGameTextCanceled());
        assertInZone(Zone.USED_PILE, deadEwok);
        scn.LSPass();
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(spearman.isGameTextCanceled());
        scn.SkipToPhase(Phase.ACTIVATE);
        assertFalse(spearman.isGameTextCanceled());
    }

    @Test
    public void DeadEwokCannotCancelGameTextWithOnlyOneForce() {
        var scn = startWithDeadEwokInHand(1);

        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("deadEwok"), "Cancel opponent's alien game text"));
    }

    @Test
    public void DeadEwokMakesAnEwokPowerAndForfeitZeroForRemainderOfTurn() {
        var scn = startWithDeadEwokInHand(0);
        var spearman = scn.GetLSCard("spearman");
        int power = scn.GetPower(spearman);
        int forfeit = scn.GetForfeit(spearman);

        assertTrue(power > 0);
        scn.DSPlayCard(scn.GetDSCard("deadEwok"), "Reset an Ewok's power and forfeit to 0");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.DSChooseCard(spearman);
        scn.PassAllResponses();
        assertEquals(0, scn.GetPower(spearman));
        assertEquals(0, scn.GetForfeit(spearman));

        scn.LSPass();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(power, scn.GetPower(spearman));
        assertEquals(forfeit, scn.GetForfeit(spearman));
    }

    @Test
    public void DeadEwokPlacesAnEwokCatapultInOpponentsUsedPile() {
        var scn = GetGameplayScenario();
        var deadEwok = scn.GetDSCard("deadEwok");
        var catapult = scn.GetLSCard("catapult");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), catapult);
        scn.MoveCardsToDSHand(deadEwok);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(deadEwok, "Place Ewok Catapult in Used Pile");
        scn.DSChooseCard(catapult);
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, catapult);
        assertTrue(scn.GetLSUsedPile().contains(catapult));
    }

    @Test
    public void DeadEwokCancelsEllorrsMadakAndIsImmuneToSense() {
        var scn = GetGameplayScenario();
        var deadEwok = scn.GetDSCard("deadEwok");
        var madak = scn.GetLSCard("madak");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.AttachCardsTo(trooper, madak);
        scn.MoveCardsToDSHand(deadEwok);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(deadEwok, "Cancel Ellorrs Madak");
        scn.DSChooseCard(madak);
        scn.LSExpectDecision("Playing");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, madak);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2230_41");
                    put("current", "1230_41");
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
    public void DeadEwokIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Cancel Ellorrs Madak. (Immune to Sense.) OR Use 2 Force to cancel the game text of an opponent's alien for remainder of turn. OR Place an Ewok Catapult in opponent's Used Pile. OR Make an Ewok power and forfeit = 0 for remainder of turn.",
                "1230_41", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }
}
