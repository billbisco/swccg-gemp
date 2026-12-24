package com.gempukku.swccgo.cards.set1210.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_1210_175_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("merc", "1210_175");
                    put("ooc", "2_54");
                    put("junk", "1_3");
                    put("junk2", "1_28");
                    put("farm", "1_132"); // two Light Side icons
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("dsjunk", "1_177");
                    put("dsjunk2", "1_179");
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
    public void MercSunletStatsIconsAndLoreAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("merc").getBlueprint();

        assertEquals("Merc Sunlet", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("A crafty purloiner from Tirac Munda with a heart of gold. Often hired to advise the wealthy on how to protect their own property. Well traveled and skilled in many languages.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void MercSunletDeploysOnTable() {
        var scn = GetScenario();
        var merc = scn.GetLSCard("merc");

        scn.StartGame();
        scn.MoveCardsToLSHand(merc);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(merc);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, merc);
    }

    /** Dark Side Force drains for 2; the Lost Piles hold the given numbers of cards. */
    private VirtualTableScenario forceDrain(int lightLostCards, int darkLostCards, int lightForce) {
        var scn = GetScenario();
        var site = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("merc"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        String[] junk = {"junk", "junk2"};
        String[] dsjunk = {"dsjunk", "dsjunk2"};
        for (int i = 0; i < lightLostCards; i++)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard(junk[i]));
        for (int i = 0; i < darkLostCards; i++)
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard(dsjunk[i]));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(lightForce);
        scn.DrainLSForcePileTo(lightForce);
        scn.DSForceDrainAt(site);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        return scn;
    }

    private boolean reductionOffered(VirtualTableScenario scn) {
        return scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("merc"), "Reduce Force loss");
    }

    @Test
    public void MercSunletUsesTwoForceAndTwoLostCardsToReduceLossByTwo() {
        var scn = forceDrain(2, 0, 3);
        var junk = scn.GetLSCard("junk");
        var junk2 = scn.GetLSCard("junk2");
        int life = scn.GetLSLifeForceRemaining();
        assertEquals(2, scn.GetForceDrainTotal());
        assertTrue(reductionOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("merc"), "Reduce Force loss");
        scn.LSDecided(2);
        scn.PassAllResponses();
        scn.LSChooseCards(junk, junk2);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, junk, junk2);
        assertEquals(1, scn.GetLSForcePileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(life, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void MercSunletWithXOfOneLeavesTheRestOfTheLoss() {
        var scn = forceDrain(2, 0, 3);
        var junk = scn.GetLSCard("junk");
        var junk2 = scn.GetLSCard("junk2");
        int life = scn.GetLSLifeForceRemaining();
        assertTrue(reductionOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("merc"), "Reduce Force loss");
        scn.LSDecided(1);
        scn.PassAllResponses();
        scn.LSChooseCard(junk);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, junk);
        assertInZone(Zone.LOST_PILE, junk2);
        assertEquals(2, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void MercSunletMayBeDeclined() {
        var scn = forceDrain(1, 0, 2);
        int life = scn.GetLSLifeForceRemaining();
        assertTrue(reductionOffered(scn));
        scn.LSPass();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("junk"));
        assertEquals(life - 2, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void MercSunletMayBeUsedWhenLostPilesAreEqual() {
        assertTrue(reductionOffered(forceDrain(1, 1, 2)));
    }

    @Test
    public void MercSunletMayNotBeUsedWhenOpponentHasMoreCardsInLostPile() {
        assertFalse(reductionOffered(forceDrain(1, 2, 2)));
    }

    @Test
    public void MercSunletMayNotBeUsedWithoutForceToUse() {
        assertFalse(reductionOffered(forceDrain(1, 0, 0)));
    }

    @Test
    public void MercSunletCancelsOutOfCommissionAsItIsPlayed() {
        var scn = GetScenario();
        var ooc = scn.GetLSCard("ooc");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("merc"));
        scn.MoveCardsToTopOfDSLostPile(trooper);
        scn.MoveCardsToLSHand(ooc);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(ooc);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper, ooc);
    }
}
