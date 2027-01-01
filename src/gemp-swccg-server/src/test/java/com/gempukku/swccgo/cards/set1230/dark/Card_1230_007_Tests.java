package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gunner", "1115_27");
                    put("han", "1_11");
                    put("levitation", "6_79");
                    put("obi", "1_21");
                    put("disarmed", "1_48");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("hermi", "1230_7");
                    put("alien", "1_171");
                    put("imperial", "1_194");
                    put("dsblaster", "1_317");
                    put("mos", "1_295");
                    put("saber", "1_314");
                }},
                40, 40,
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
    public void HermiOdleStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hermi").getBlueprint();

        assertEquals("Hermi Odle", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void opponentCouldSteal(VirtualTableScenario scn, PhysicalCardImpl hermiSite) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        if (hermiSite != null) scn.MoveCardsToLocation(hermiSite, scn.GetDSCard("hermi"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("alien"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("alien"), scn.GetDSCard("dsblaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
    }

    private void fireBlaster(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl shooter, int destiny) {
        scn.MoveCardsToLocation(site, shooter, scn.GetLSCard("han"));
        scn.AttachCardsTo(shooter, scn.GetDSCard("dsblaster"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("dsblaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
    }


    @Test
    public void WithoutHermiOdleOpponentMayStealAWeapon() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        opponentCouldSteal(scn, null);
        assertTrue(scn.LSCardPlayAvailable(levitation, "'Steal' character weapon"));
    }

    @Test
    public void HermiOdleKeepsWeaponsAtSameSiteFromBeingStolen() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        opponentCouldSteal(scn, scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(levitation, "'Steal' character weapon"));
    }

    @Test
    public void HermiOdleKeepsWeaponsAtRelatedSitesFromBeingStolen() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var mos = scn.GetDSCard("mos");
        opponentCouldSteal(scn, mos);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(levitation, "'Steal' character weapon"));
    }

    @Test
    public void HermiOdleKeepsCharactersAtSameSiteFromBeingDisarmed() {
        var scn = GetScenario();
        var disarmed = scn.GetLSCard("disarmed");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var dsblaster = scn.GetDSCard("dsblaster");
        var hermiSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(hermiSite, hermi, alien, han);
        scn.AttachCardsTo(han, blaster);
        scn.AttachCardsTo(alien, dsblaster);
        scn.MoveCardsToLSHand(disarmed);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(disarmed));
    }

    @Test
    public void HermiOdleDoesNotProtectCharactersAtUnrelatedSitesFromDisarmed() {
        var scn = GetScenario();
        var disarmed = scn.GetLSCard("disarmed");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var dsblaster = scn.GetDSCard("dsblaster");
        var hermiSite = scn.GetDSStartingLocation();
        var otherSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(hermiSite, hermi);
        scn.MoveCardsToLocation(otherSite, alien, han);
        scn.AttachCardsTo(han, blaster);
        scn.AttachCardsTo(alien, dsblaster);
        scn.MoveCardsToLSHand(disarmed);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(disarmed));
    }

    @Test
    public void HermiOdleAddsOneToAliensWeaponDestinyDrawsAtSameSite() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, hermi);
        fireBlaster(scn, site, alien, 3);
        assertTrue(han.isHit()); //defense value 3
    }

    @Test
    public void HermiOdleAddsOneToAliensWeaponDestinyDrawsAtRelatedSite() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var mos = scn.GetDSCard("mos");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi);
        fireBlaster(scn, mos, alien, 3);
        assertTrue(han.isHit());
    }

    @Test
    public void HermiOdleAddsNoMoreThanOneToAliensWeaponDestinyDraws() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, hermi);
        fireBlaster(scn, site, alien, 2);
        assertFalse(han.isHit());
    }

    @Test
    public void HermiOdleDoesNotImproveAliensWeaponsAtUnrelatedSites() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi);
        fireBlaster(scn, scn.GetLSStartingLocation(), alien, 3);
        assertFalse(han.isHit());
    }

    @Test
    public void HermiOdleDoesNotImproveWeaponsOfCharactersWhoAreNotAliens() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var imperial = scn.GetDSCard("imperial");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, hermi);
        fireBlaster(scn, site, imperial, 3);
        assertFalse(han.isHit());
    }

    @Test
    public void HermiOdleDoesNotKeepImperialsFromBeingDisarmed() {
        var scn = GetScenario();
        var disarmed = scn.GetLSCard("disarmed");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var hermi = scn.GetDSCard("hermi");
        var imperial = scn.GetDSCard("imperial");
        var dsblaster = scn.GetDSCard("dsblaster");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, hermi, imperial, han);
        scn.AttachCardsTo(han, blaster);
        scn.AttachCardsTo(imperial, dsblaster);
        scn.MoveCardsToLSHand(disarmed);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(disarmed));
    }

    @Test
    public void HermiOdleReducesOpponentsPermanentWeaponCharactersWhileAnAlienIsArmed() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var alien = scn.GetDSCard("alien");
        var dsblaster = scn.GetDSCard("dsblaster");
        var saber = scn.GetDSCard("saber");
        var gunner = scn.GetLSCard("gunner");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, hermi, alien, gunner, han);
        int gunnerPower = scn.GetPower(gunner);
        int hanPower = scn.GetPower(han);
        scn.AttachCardsTo(alien, saber);
        assertEquals(gunnerPower, scn.GetPower(gunner)); //a lightsaber does not count
        scn.AttachCardsTo(alien, dsblaster);
        assertEquals(gunnerPower - 1, scn.GetPower(gunner));
        assertEquals(hanPower, scn.GetPower(han));
    }
}
