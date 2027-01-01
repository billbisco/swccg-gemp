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
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_83 (Anything Goes only). */
public class Card_2220_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rogue2", "3_67");
                }},
                new HashMap<>() {{
                    put("cannon", "2220_83");
                    put("atat", "3_155");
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
    public void ATATCannonStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cannon").getBlueprint();

        assertEquals("AT-AT Cannon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.VEHICLE, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.AT_AT_CANNON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ATATCannonHitsCharacterWhenDestinyPlusOneExceedsDefenseValue() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var atat = scn.GetDSCard("atat");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, atat, luke);
        scn.AttachCardsTo(atat, cannon);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(cannon, "Fire"));
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(luke);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(luke.isHit());
    }

    @Test
    public void ATATCannonDoesNotHitCharacterWhenDestinyPlusOneDoesNotExceedDefenseValue() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var atat = scn.GetDSCard("atat");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, atat, luke);
        scn.AttachCardsTo(atat, cannon);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(luke);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertFalse(luke.isHit());
    }

    @Test
    public void ATATCannonIfLostFromTableIsPlacedInUsedPile() {
        var scn = GetScenario();
        var cannon = scn.GetDSCard("cannon");
        var atat = scn.GetDSCard("atat");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, atat);
        scn.AttachCardsTo(atat, cannon);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(cannon, new LoseCardFromTableEffect(new TopLevelGameTextAction(cannon, cannon.getCardId()), cannon));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, cannon);
    }

    private VirtualTableScenario GetWalkerScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("cannon", "2220_83");
                    put("walker", "3_155");
                    put("plaza", "1_295");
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

    private VirtualTableScenario fireAt(String target, String walkerSite, int destiny) {
        var scn = GetWalkerScenario();
        var site = scn.GetDSStartingLocation();
        var plaza = scn.GetDSCard("plaza");

        scn.StartGame();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(site, scn.GetDSCard("walker"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
        assertTrue(scn.IsAdjacentTo(site, plaza));
        if (walkerSite.equals("adjacent"))
            scn.MoveCardsToLocation(plaza, scn.GetDSCard("walker"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.DrainDSForcePileTo(0);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ATATCannonAddsOneToDestinyAgainstACharacter() {
        assertTrue(fireAt("luke", "same", 4).GetLSCard("luke").isHit());
        assertFalse(fireAt("luke", "same", 3).GetLSCard("luke").isHit());
    }

    @Test
    public void ATATCannonAddsTwoToDestinyAgainstAVehicle() {
        assertTrue(fireAt("speeder", "same", 3).GetLSCard("speeder").isHit());
        assertFalse(fireAt("speeder", "same", 2).GetLSCard("speeder").isHit());
    }

    @Test
    public void ATATCannonMayFireIntoABattleAtAnAdjacentSite() {
        assertTrue(fireAt("luke", "adjacent", 4).GetLSCard("luke").isHit());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2220_83");
                    put("current", "1220_83");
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
    public void ATATCannonVersionHasItsTextAndVersionInfo() {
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
        assertEquals("Deploy on your non-[Maintenance] AT-AT. May target a character or vehicle at same or adjacent site for free. Draw destiny. Target hit if destiny +1 (+2 if a vehicle) > defense value. If just lost from table, place this weapon in Used Pile.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1220_83", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
