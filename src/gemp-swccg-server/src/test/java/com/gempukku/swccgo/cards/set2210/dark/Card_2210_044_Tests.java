package com.gempukku.swccgo.cards.set2210.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_44 (Anything Goes only). */
public class Card_2210_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "7_4");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("lukeCall", "2210_44");
                    put("stormtrooper", "1_194");
                    put("pilot", "1_174"); // DS-61-3
                    put("walker", "3_154"); // enclosed vehicle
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
    public void LukeLuuuukeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lukeCall").getBlueprint();

        assertEquals("Luke? Luuuuke!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LukeLuuuukeDeploysOnYourNonDroidAtABattlegroundSiteAndTargetsAJedi() {
        var scn = GetScenario();
        var lukeCall = scn.GetDSCard("lukeCall");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ben = scn.GetLSCard("ben");

        scn.StartGame();
        var dsSite = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(dsSite, stormtrooper);
        scn.MoveCardsToLocation(farm, ben);
        scn.MoveCardsToDSHand(lukeCall);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);

        assertTrue(scn.DSCardPlayAvailable(lukeCall));
        scn.DSPlayCard(lukeCall);
        scn.DSChooseCard(stormtrooper);
        scn.DSChooseCard(ben);
        scn.PassAllResponses();

        assertEquals(stormtrooper, lukeCall.getAttachedTo());
    }

    @Test
    public void LukeLuuuukeMayNotDeployOnACharacterInsideAnEnclosedVehicle() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(site, walker, scn.GetDSCard("pilot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lukeCall"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("lukeCall")));
        scn.BoardAsPilot(walker, scn.GetDSCard("pilot"));
        scn.SkipToDSTurn();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("lukeCall")));
    }

    @Test
    public void LukeLuuuukeHostMayNotBeCarriedAwayByAVehicle() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var pilot = scn.GetDSCard("pilot");
        var lukeCall = scn.GetDSCard("lukeCall");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("farm"));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), walker);
        scn.BoardAsPilot(walker, pilot);
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), walker));
        scn.AttachCardsTo(pilot, lukeCall);
        lukeCall.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, scn.GetLSCard("ben"), Filters.Jedi);
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), walker));
    }

    @Test
    public void LukeLuuuukeHostMayNotMove() {
        var scn = GetScenario();
        var lukeCall = scn.GetDSCard("lukeCall");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ben = scn.GetLSCard("ben");

        scn.StartGame();
        var dsSite = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(dsSite, stormtrooper);
        scn.MoveCardsToLocation(farm, ben);
        scn.AttachCardsTo(stormtrooper, lukeCall);
        lukeCall.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, ben, Filters.Jedi);

        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), stormtrooper));
    }

    @Test
    public void LukeLuuuukeLimitsForceLossFromForceDrainsAtTheJediLocationToOne() {
        var scn = GetScenario();
        var lukeCall = scn.GetDSCard("lukeCall");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ben = scn.GetLSCard("ben");

        scn.StartGame();
        var dsSite = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        var lsSite = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(dsSite, stormtrooper);
        scn.MoveCardsToLocation(lsSite, ben);
        scn.AttachCardsTo(stormtrooper, lukeCall);
        lukeCall.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, ben, Filters.Jedi);

        scn.SkipToLSTurn(Phase.CONTROL);
        int lifeBefore = scn.GetDSLifeForceRemaining();
        assertTrue(scn.LSForceDrainAvailable(lsSite));
        scn.LSForceDrainAt(lsSite);
        scn.PassForceDrainStartResponses();
        scn.DSExpectDecision("Choose Force to lose");
        if (scn.GetDSForcePileCount() > 0) {
            scn.DSChooseCard(scn.GetTopOfDSForcePile());
        } else {
            scn.DSChooseCard(scn.GetTopOfDSReserveDeck());
        }
        scn.PassForceDrainEndResponses();

        assertTrue(scn.GetDSLifeForceRemaining() < lifeBefore);
        assertTrue(lifeBefore - scn.GetDSLifeForceRemaining() <= 1);
    }

    @Test
    public void LukeLuuuukeIsCanceledWhenReachedByTarget() {
        var scn = GetScenario();
        var lukeCall = scn.GetDSCard("lukeCall");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ben = scn.GetLSCard("ben");

        scn.StartGame();
        var dsSite = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(dsSite, stormtrooper);
        scn.MoveCardsToLocation(farm, ben);
        scn.AttachCardsTo(stormtrooper, lukeCall);
        lukeCall.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, 0, ben, Filters.Jedi);

        scn.MoveCardsToLocation(dsSite, ben);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, lukeCall);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_44");
                    put("current", "1210_44");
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
    public void LukeLuuuukeVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on your non-droid character present at a battleground site; character may not be carried from here or move. Target a Jedi at a site. You lose no more than 1 Force to Force drains at target's location. This Utinni Effect canceled when reached by target.",
                card.getGameText());
        assertNotEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1210_44", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 8, 27), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
