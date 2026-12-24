package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class Card_1220_045B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("oldben", "1_100");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("delivery", "1220_45");
                    put("chamber", "5_166");
                    put("console", "5_107");
                    put("effect", "1_211");
                    put("effect2", "6_143");
                    put("notEffect", "1_194");
                    put("vader", "1_168");
                    put("corridor", "1_284");
                    put("tower", "5_172");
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
    public void SpecialDeliveryStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("delivery").getBlueprint();

        assertEquals("Special Delivery", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SpecialDeliveryDeploysOnTable() {
        var scn = GetScenario();
        var delivery = scn.GetDSCard("delivery");

        scn.StartGame();
        scn.MoveCardsToDSHand(delivery);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(delivery));
        scn.DSPlayCard(delivery);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, delivery);
    }

    private VirtualTableScenario DeployPhase(boolean console) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("delivery"));
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        if (console)
            scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("console"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("effect"), scn.GetDSCard("effect2"), scn.GetDSCard("notEffect"));
        return scn;
    }

    @Test
    public void SpecialDeliveryDeploysAnEffectFromReserveDeckForOneForceOncePerDeployPhase() {
        var scn = DeployPhase(true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("delivery"), "Deploy an Effect from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("effect2")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("notEffect")));
        scn.DSChooseCard(scn.GetDSCard("effect"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("effect"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("delivery")));
    }

    @Test
    public void SpecialDeliveryDoesNotDeployAnEffectWithoutCarboniteChamberConsole() {
        var scn = DeployPhase(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("delivery")));
    }

    private void PassUntilAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        fail();
    }

    /** Your Vader beats the trooper at Marketplace; the forfeited trooper is about to be revived by Old Ben. */
    private VirtualTableScenario Revived(String... prisons) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("delivery"));
        for (String prison : prisons)
            scn.MoveLocationToTable(scn.GetDSCard(prison));
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("oldben"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.DrainDSForcePileTo(1);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertEquals(0, scn.GetDSForcePileCount());
        for (int i = 0; i < 10 && !scn.AwaitingLSBattleDamagePayment(); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        // Battle damage 5: 3 from Reserve Deck, then the trooper is forfeited for 2
        for (int i = 0; i < 3; i++) {
            scn.LSPayBattleDamageFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        PassUntilAvailable(scn, scn.LS, scn.GetLSCard("oldben"));
        scn.LSPlayCard(scn.GetLSCard("oldben"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        PassUntilAvailable(scn, scn.DS, scn.GetDSCard("delivery"));
        return scn;
    }

    private void Capture(VirtualTableScenario scn) {
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("delivery"), "Capture");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void SpecialDeliveryImprisonsCharacterWithoutNeedingUsableForceAndNeverSeizes() {
        var scn = Revived("corridor");
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetDSCard("notEffect"));
        Capture(scn);
        assertFalse(scn.DSChoiceAvailable("Seize"));
        scn.DSChooseOption("Imprison");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("trooper").isCaptive());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("corridor"), scn.GetLSCard("trooper")));
    }

    @Test
    public void SpecialDeliveryLetsYouChooseThePrison() {
        var scn = Revived("corridor", "tower");
        Capture(scn);
        scn.DSChooseCard(scn.GetDSCard("tower"));
        scn.PassAllResponses();
        scn.DSChooseOption("Imprison");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tower"), scn.GetLSCard("trooper")));
    }

    @Test
    public void SpecialDeliveryMayLetCharacterEscape() {
        var scn = Revived("corridor");
        Capture(scn);
        scn.DSChooseOption("Escape");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("trooper"));
    }

    @Test
    public void SpecialDeliveryOnlyLetsCharacterEscapeWithoutPrison() {
        var scn = Revived();
        Capture(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("trooper"));
    }

    @Test
    public void SpecialDeliveryCaptureMayBeDeclined() {
        var scn = Revived("corridor");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
    }
}
