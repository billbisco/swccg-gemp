package com.gempukku.swccgo.cards.set1115.dark;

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

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("car", "5_88");
                }},
                new HashMap<>() {{
                    put("missile", "1115_60");
                    put("jango", "601_13");
                    put("dengar", "4_100");
                    put("pack", "6_140");
                    put("boba", "5_91");
                    put("mandal", "6_140");
                    put("greedo", "1_171");
                    put("vader", "1_168");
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
    public void StatsIconsAndKeywordsAreCorrect() {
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
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var missile = scn.GetDSCard("missile");
        var boba = scn.GetDSCard("boba");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, boba);
        scn.MoveCardsToDSHand(missile);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(missile));
        scn.DSPlayCard(missile);
        scn.DSChooseCard(boba);
        scn.PassAllResponses();
        assertEquals(boba, missile.getAttachedTo());
    }

    /** Dark initiates a battle at Marketplace with the missile's bearer against Luke or a Cloud Car. */
    private VirtualTableScenario battleWith(String bearer, boolean jetPack, int force, String... light) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(bearer));
        for (String key : light) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(key));
        }
        if (jetPack) {
            scn.AttachCardsTo(scn.GetDSCard(bearer), scn.GetDSCard("mandal"));
        }
        scn.AttachCardsTo(scn.GetDSCard(bearer), scn.GetDSCard("missile"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(force + 1);
        scn.DrainDSForcePileTo(force + 1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    private void fire(VirtualTableScenario scn, String target, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("missile"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
    }

    @Test
    public void SD17HomingMissileMakesACharacterLostIfDestinyMinusOneIsMoreThanDefenseValue() {
        var scn = battleWith("boba", false, 2, "luke");
        fire(scn, "luke", 6);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("missile")));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void SD17HomingMissileMissesACharacterIfDestinyMinusOneOnlyEqualsDefenseValue() {
        var scn = battleWith("boba", false, 2, "luke");
        fire(scn, "luke", 5);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertFalse(scn.GetLSCard("luke").isHit());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("missile")));
    }

    @Test
    public void SD17HomingMissileHitsAVehicleIfDestinyPlusTwoIsMoreThanDefenseValue() {
        //a Cloud Car, maneuver 3
        var scn = battleWith("boba", false, 2, "car");
        fire(scn, "car", 2);
        assertTrue(scn.GetLSCard("car").isHit());
        scn = battleWith("boba", false, 2, "car");
        fire(scn, "car", 1);
        assertFalse(scn.GetLSCard("car").isHit());
    }

    @Test
    public void SD17HomingMissileNeedsTwoForce() {
        var scn = battleWith("boba", false, 1, "luke");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("missile"), "Fire"));
    }

    @Test
    public void SD17HomingMissileWorksForACharacterWithAJetPack() {
        var scn = battleWith("greedo", true, 2, "luke");
        fire(scn, "luke", 6);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void SD17HomingMissileDeploysOnlyOnBobaFettJodoKastOrYourCharacterWithAJetPack() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), scn.GetDSCard("vader"), scn.GetDSCard("greedo"));
        scn.AttachCardsTo(scn.GetDSCard("greedo"), scn.GetDSCard("mandal"));
        scn.MoveCardsToDSHand(scn.GetDSCard("missile"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("missile"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("boba"), scn.GetDSCard("greedo")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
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
