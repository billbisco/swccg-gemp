package com.gempukku.swccgo.cards.set2210.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_84 (Anything Goes only). */
public class Card_2210_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hanpw", "108_1");
                    put("han", "1_11");
                    put("theron", "1210_113");
                }},
                new HashMap<>() {{
                    put("seeker", "2210_84");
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
    public void HanSeekerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("seeker").getBlueprint();

        assertEquals("Han Seeker", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SEEKER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void HanSeekerDeploysToAnUnoccupiedSiteUsingOneForce() {
        var scn = GetScenario();
        var seeker = scn.GetDSCard("seeker");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(seeker);
        scn.EnsureDSForcePile(2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        assertTrue(scn.DSDeployAvailable(seeker));
        scn.DSDeployCardAndPassResponses(seeker, site);
        assertAtLocation(site, seeker);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void HanSeekerLosesPermanentWeaponHanAndItself() {
        var scn = GetScenario();
        var seeker = scn.GetDSCard("seeker");
        var hanpw = scn.GetLSCard("hanpw");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, seeker);
        scn.MoveCardsToLSHand(hanpw);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(hanpw);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.LSChooseCard(hanpw);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, hanpw);
        assertInZone(Zone.LOST_PILE, seeker);
    }

    @Test
    public void HanSeekerLosesASmugglerOfAbilityLessThanThreeAndItself() {
        var scn = GetScenario();
        var seeker = scn.GetDSCard("seeker");
        var theron = scn.GetLSCard("theron");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, seeker);
        scn.MoveCardsToLSHand(theron);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(theron);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.LSChooseCard(theron);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, theron);
        assertInZone(Zone.LOST_PILE, seeker);
    }

    @Test
    public void HanSeekerDoesNotMakePremiereHanLost() {
        var scn = GetScenario();
        var seeker = scn.GetDSCard("seeker");
        var han = scn.GetLSCard("han");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, seeker, han);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertAtLocation(site, han);
        assertAtLocation(site, seeker);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_84");
                    put("current", "1210_84");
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
    public void HanSeekerVersionHasItsTextAndVersionInfo() {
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
        assertEquals("Use 1 Force to deploy to an unoccupied site. Deploys and moves like an Undercover spy. If present with a smuggler of ability < 3 or [Permanent Weapon] Han, this weapon and that character are lost ('all cards' situation).",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_84", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
