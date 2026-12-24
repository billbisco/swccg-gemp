package com.gempukku.swccgo.cards.set2220.dark;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_64 (Anything Goes only). */
public class Card_2220_064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("anger", "2220_64");
                    put("powers", "1_280");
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
    public void ReleaseYourAngerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anger").getBlueprint();

        assertEquals("Release Your Anger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ReleaseYourAngerTakesYourPowersAreWeakOldManIntoHand() {
        var scn = GetScenario();
        var anger = scn.GetDSCard("anger");
        var powers = scn.GetDSCard("powers");

        scn.StartGame();
        scn.MoveCardsToDSHand(anger);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(powers);

        assertTrue(scn.DSCardPlayAvailable(anger, "Take Your Powers Are Weak, Old Man into hand"));
        scn.DSPlayCard(anger, "Take Your Powers Are Weak, Old Man into hand");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(powers);
        scn.PassAllResponses();
        assertInHand(powers);
        assertInZone(Zone.USED_PILE, anger);
    }

    private VirtualTableScenario GetLostCharacterScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("anger", "2220_64");
                    put("motti", "1_164");
                    put("lightsaber", "1_314");
                    put("blaster", "1_312");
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

    /** Dark Side forfeits Motti armed with the given weapon, with no Force left to use. */
    private VirtualTableScenario forfeitMottiArmedWith(String weapon) {
        var scn = GetLostCharacterScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetDSCard("motti"), scn.GetDSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("anger"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.DrainDSForcePileTo(0);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.LSPass();
        return scn;
    }

    @Test
    public void ReleaseYourAngerMayLoseOneForceToTakeAJustLostCharacterArmedWithALightsaberIntoHand() {
        var scn = forfeitMottiArmedWith("lightsaber");
        var anger = scn.GetDSCard("anger");
        var motti = scn.GetDSCard("motti");
        int reserve = scn.GetDSReserveDeckCount();

        assertTrue(scn.DSCardPlayAvailable(anger, "Take character or lightsaber into hand"));
        scn.DSPlayCard(anger, "Take character or lightsaber into hand");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.PassResponses("ABOUT_TO_LOSE_FORCE");
        scn.DSPayForceLossFromReserveDeck();
        assertEquals(reserve - 1, scn.GetDSReserveDeckCount());
        scn.PassAllResponses();
        scn.DSChooseCard(motti);
        scn.PassAllResponses();

        assertInHand(motti);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("lightsaber"));
        assertInZone(Zone.LOST_PILE, anger);
    }

    @Test
    public void ReleaseYourAngerMayTakeTheLightsaberInsteadOfTheCharacter() {
        var scn = forfeitMottiArmedWith("lightsaber");
        var anger = scn.GetDSCard("anger");

        scn.DSPlayCard(anger, "Take character or lightsaber into hand");
        scn.PassResponses("FORCE_LOSS_INITIATED");
        scn.PassResponses("ABOUT_TO_LOSE_FORCE");
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("lightsaber"));
        scn.PassAllResponses();

        assertFalse(scn.DSDecisionAvailable("Choose card to take into hand"));
        assertInHand(scn.GetDSCard("lightsaber"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("motti"));
    }

    @Test
    public void ReleaseYourAngerDoesNotTakeACharacterArmedWithABlaster() {
        var scn = forfeitMottiArmedWith("blaster");

        assertInZone(Zone.LOST_PILE, scn.GetDSCard("motti"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("anger")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2220_64");
                    put("current", "1220_64");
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
    public void ReleaseYourAngerVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Destiny +2 with drawn for lightsaber combat or weapon destiny. USED: Take Your Powers Are Weak, Old Man into hand from Reserve Deck; reshuffle. LOST: If you just lost a character armed with a non-[Permanent Weapon] lightsaber, lose 1 Force to take that character (or lightsaber) into hand.",
                card.getGameText());
        assertNotEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_64", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
