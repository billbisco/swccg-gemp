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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_58 (Anything Goes only). */
public class Card_2220_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fire", "2220_58");
                    put("dengar", "1105_34");
                    put("carbine", "4_176");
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
    public void DefensiveFireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fire").getBlueprint();

        assertEquals("Defensive Fire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_2);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DefensiveFireIsPlayableWhenOpponentInitiatesBattleWithANonLightsaberWeaponPresent() {
        var scn = GetScenario();
        var fire = scn.GetDSCard("fire");
        var dengar = scn.GetDSCard("dengar");
        var carbine = scn.GetDSCard("carbine");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, dengar, luke);
        scn.AttachCardsTo(dengar, carbine);
        scn.MoveCardsToDSHand(fire);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.DSCardPlayAvailable(fire));
    }

    private VirtualTableScenario GetFiringScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("biggs", "1_3");
                    put("dodonna", "1_10");
                }},
                new HashMap<>() {{
                    put("fire", "2220_58");
                    put("vader", "1_168");
                    put("tarkin", "1_171");
                    put("rifle", "1_312");
                    put("lightsaber", "1_324");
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
    public void DefensiveFireFiresForFreeWithEachWeaponDestinyPlusTwoAndTheWeaponMayFireAgainNormally() {
        var scn = GetFiringScenario();
        var fire = scn.GetDSCard("fire");
        var rifle = scn.GetDSCard("rifle");
        var biggs = scn.GetLSCard("biggs");
        var dodonna = scn.GetLSCard("dodonna");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tarkin"), scn.GetDSCard("vader"), biggs, dodonna);
        scn.AttachCardsTo(scn.GetDSCard("vader"), rifle);
        scn.MoveCardsToDSHand(fire);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DrainDSForcePileTo(2);

        assertEquals(2, scn.GetAbility(biggs));
        scn.DSPlayCard(fire);
        scn.DSChooseCard(rifle);
        scn.PassCardPlayResponses();
        scn.PrepareDSDestiny(1);
        scn.DSChooseCard(biggs);
        scn.PassAllResponses();
        assertTrue(biggs.isHit());
        assertEquals(2, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, fire);

        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(rifle, "Fire"));
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(dodonna);
        scn.PrepareDSDestiny(1);
        scn.PassAllResponses();
        assertFalse(dodonna.isHit());
        assertEquals(0, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(rifle, "Fire"));
    }

    @Test
    public void DefensiveFireMayNotFireALightsaber() {
        var scn = GetFiringScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("biggs"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("lightsaber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fire"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("BATTLE_INITIATED");

        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("fire")));
    }

    @Test
    public void DefensiveFireMayNotBePlayedWhenYouInitiateTheBattle() {
        var scn = GetFiringScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("biggs"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("fire"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("BATTLE_INITIATED");

        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("fire")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2220_58");
                    put("current", "1220_58");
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
    public void DefensiveFireVersionHasItsTextAndVersionInfo() {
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
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("If opponent just initiated battle, immediately fire a non-lightsaber, non-[Permanent Weapon] weapon present (for free and each weapon destiny is +2). That weapon may fire again this battle.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1220_58", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
