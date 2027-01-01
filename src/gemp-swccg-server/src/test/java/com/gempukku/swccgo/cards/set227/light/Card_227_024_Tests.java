package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Force Will Be With You, Always */
public class Card_227_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "227_24"); // The Force Will Be With You, Always
                    put("communing", "216_24"); // Communing
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("temple", "219_31"); // Coruscant: Jedi Temple
                    put("copy", "227_24"); // The Force Will Be With You, Always
                    put("rebel", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheForceWillBeWithYouAlwaysStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Force Will Be With You, Always", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Communing is on table, with Qui-Gon Jinn 'communing' if asked. */
    private VirtualTableScenario GetToTable(boolean communing) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("communing"));
        if (communing)
            scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("quigon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("copy"));
        return scn;
    }

    @Test
    public void TheForceWillBeWithYouAlwaysTakesCoruscantJediTempleIntoHandFromReserveDeckIfJediCommuning() {
        var scn = GetToTable(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("rebel"), scn.GetLSCard("temple"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Take Jedi Temple");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("temple"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("temple"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        scn = GetToTable(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void TheForceWillBeWithYouAlwaysDrawsBottomCardOfForcePileOncePerGame() {
        var scn = GetToTable(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        var bottom = (PhysicalCardImpl) scn.GetLSForcePile().getLast();
        scn.LSPlayCard(scn.GetLSCard("card"), "Draw bottom card");
        scn.PassAllResponses();
        assertInHand(bottom);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("copy"), "Take Jedi Temple"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("copy"), "Draw bottom card"));
    }

    @Test
    public void TheForceWillBeWithYouAlwaysTakesJustDrawnDestinyIntoHandAndRedrawsIt() {
        var scn = GetToTable(true);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseYes();
        PassUntilActionAvailable(scn, scn.LS, scn.GetLSCard("card"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSDestiny(2));
        assertEquals(5, scn.GetUnpaidDSAttrition());
        assertEquals(3 + 5 - 1, scn.GetUnpaidDSBattleDamage());
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
