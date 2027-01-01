package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("speeder", "1_149");
                    put("rider", "1_28");
                }},
                new HashMap<>() {{
                    put("missile", "1230_60");
                    put("jango", "601_13");
                    put("boba", "5_91");
                    put("dengar", "4_100");
                    put("pack", "6_140");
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

    @Test
    public void Sd17HomingMissileStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("missile").getBlueprint();
        assertEquals("SD-17 Homing Missile", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.WEAPON); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{ add(Keyword.MISSILE); }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Sd17HomingMissileDeploysOnBobaFettOrYourCharacterWithAJetPack() {
        var scn = GetScenario();
        var missile = scn.GetDSCard("missile");
        var boba = scn.GetDSCard("boba");
        var dengar = scn.GetDSCard("dengar");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), boba, scn.GetDSCard("vader"), dengar);
        scn.MoveCardsToDSHand(missile);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(missile);
        assertTrue(scn.DSHasCardChoiceAvailable(boba));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertFalse(scn.DSHasCardChoiceAvailable(dengar));
        scn.DSChooseCard(boba);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(boba, missile));
    }

    @Test
    public void Sd17HomingMissileDeploysOnDengarWithAJetPack() {
        var scn = GetScenario();
        var missile = scn.GetDSCard("missile");
        var dengar = scn.GetDSCard("dengar");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dengar);
        scn.AttachCardsTo(dengar, scn.GetDSCard("pack"));
        scn.MoveCardsToDSHand(missile);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(missile);
        scn.DSChooseCard(dengar);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dengar, missile));
    }

    /** Boba Fett fires the missile at Luke (defense value 4) or a landspeeder (maneuver 5). */
    private void fire(VirtualTableScenario scn, String targetKey, int destiny) {
        var site = scn.GetDSStartingLocation();
        var boba = scn.GetDSCard("boba");
        var missile = scn.GetDSCard("missile");
        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, scn.GetLSCard("luke"), scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("rider"));
        scn.AttachCardsTo(boba, missile);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(missile, "Fire");
        scn.DSChooseCard(scn.GetLSCard(targetKey));
        scn.PassAllResponses();
        assertTrue(scn.GetDSUsedPile().contains(missile));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void Sd17HomingMissileMakesACharacterLostWhenDestinyMinusOneExceedsDefenseValue() {
        var scn = GetScenario();
        fire(scn, "luke", 6);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
    }

    @Test
    public void Sd17HomingMissileMissesACharacterWhenDestinyMinusOneEqualsDefenseValue() {
        var scn = GetScenario();
        fire(scn, "luke", 5);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void Sd17HomingMissileHitsAVehicleWhenDestinyPlusTwoExceedsDefenseValue() {
        var scn = GetScenario();
        fire(scn, "speeder", 4);
        assertTrue(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void Sd17HomingMissileMissesAVehicleWhenDestinyPlusTwoEqualsDefenseValue() {
        var scn = GetScenario();
        fire(scn, "speeder", 3);
        assertFalse(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void Sd17HomingMissileCannotBeFiredWithOneForce() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var boba = scn.GetDSCard("boba");
        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, scn.GetLSCard("luke"));
        scn.AttachCardsTo(boba, scn.GetDSCard("missile"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DrainDSForcePileTo(2);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("missile"), "Fire"));
    }

    /** Jango Fett, The Assassin fires the missile at Luke (defense value 4) for free. */
    private VirtualTableScenario jangoFires(boolean toLostPile) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var jango = scn.GetDSCard("jango");
        var missile = scn.GetDSCard("missile");
        scn.StartGame();
        scn.MoveCardsToLocation(site, jango, scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(missile);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(missile);
        scn.DSChooseCard(jango);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jango, missile));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(missile, "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        assertTrue(scn.DSDecisionAvailable("in Lost Pile instead of Used Pile?"));
        if (toLostPile) scn.DSChooseYes(); else scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("luke")));
        return scn;
    }

    @Test
    public void Sd17HomingMissileFiredByJangoFettTheAssassinIsFreeAndMayGoToLostPile() {
        var scn = jangoFires(true);
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("missile")));
    }

    @Test
    public void Sd17HomingMissileFiredByJangoFettTheAssassinMayStillGoToUsedPile() {
        var scn = jangoFires(false);
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("missile")));
    }

    @Test
    public void Sd17HomingMissileMayNotBeUsedOnceTheJetPackIsGone() {
        var scn = GetScenario();
        var missile = scn.GetDSCard("missile");
        var dengar = scn.GetDSCard("dengar");
        var pack = scn.GetDSCard("pack");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dengar);
        scn.AttachCardsTo(dengar, pack, missile);
        assertTrue(scn.IsCardActive(missile));
        scn.MoveCardsToTopOfDSLostPile(pack);
        assertFalse(scn.IsCardActive(missile));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }
}
