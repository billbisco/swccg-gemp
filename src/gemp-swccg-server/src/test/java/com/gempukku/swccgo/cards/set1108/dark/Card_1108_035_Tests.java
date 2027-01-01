package com.gempukku.swccgo.cards.set1108.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("levitation", "6_79");
                    put("obi", "1_21");
                    put("disarmed", "1_48");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("hermi", "1108_35");
                    put("trooper", "1_194");
                    put("dsblaster", "1_317");
                    put("mos", "1_295");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void opponentCouldSteal(VirtualTableScenario scn, PhysicalCardImpl hermiSite) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mos"));
        if (hermiSite != null) scn.MoveCardsToLocation(hermiSite, scn.GetDSCard("hermi"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("dsblaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
    }

    private void fireBlaster(VirtualTableScenario scn, int destiny) {
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("dsblaster"));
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
        scn.LSExpectDecision("Battle just initiated");
        assertFalse(scn.LSCardPlayAvailable(levitation));
    }

    @Test
    public void HermiOdleKeepsWeaponsAtRelatedSitesFromBeingStolen() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var mos = scn.GetDSCard("mos");
        opponentCouldSteal(scn, mos);
        scn.LSExpectDecision("Battle just initiated");
        assertFalse(scn.LSCardPlayAvailable(levitation));
    }

    @Test
    public void HermiOdleKeepsCharactersAtSameSiteFromBeingDisarmed() {
        var scn = GetScenario();
        var disarmed = scn.GetLSCard("disarmed");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var hermi = scn.GetDSCard("hermi");
        var trooper = scn.GetDSCard("trooper");
        var dsblaster = scn.GetDSCard("dsblaster");
        var hermiSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(hermiSite, hermi, trooper, han);
        scn.AttachCardsTo(han, blaster);
        scn.AttachCardsTo(trooper, dsblaster);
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
        var trooper = scn.GetDSCard("trooper");
        var dsblaster = scn.GetDSCard("dsblaster");
        var hermiSite = scn.GetDSStartingLocation();
        var otherSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(hermiSite, hermi);
        scn.MoveCardsToLocation(otherSite, trooper, han);
        scn.AttachCardsTo(han, blaster);
        scn.AttachCardsTo(trooper, dsblaster);
        scn.MoveCardsToLSHand(disarmed);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(disarmed));
    }

    @Test
    public void HermiOdleAddsTwoToYourBlasterDestinyDrawsAnywhere() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi);
        fireBlaster(scn, 2);
        assertTrue(han.isHit());
    }

    @Test
    public void HermiOdleDoesNotImproveYourLightsabers() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi);
        scn.MoveCardsToLocation(site, vader, han);
        scn.AttachCardsTo(vader, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(saber, "Fire");
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        assertFalse(han.isHit()); //total 3, defense value 3
    }

    @Test
    public void HermiOdleDoesNotImproveOpponentsWeapons() {
        var scn = GetScenario();
        var hermi = scn.GetDSCard("hermi");
        var trooper = scn.GetDSCard("trooper");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), hermi);
        scn.MoveCardsToLocation(site, trooper, han);
        scn.AttachCardsTo(han, blaster);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(blaster, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertFalse(trooper.isHit());
    }

    @Test
    public void WithoutHermiOdleTheSameBlasterShotMisses() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");

        scn.StartGame();
        fireBlaster(scn, 2);
        assertFalse(han.isHit());
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("disarmed", "1_48");
                    put("lsblaster", "1_152");
                    put("kabe", "1_14");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("hermi", "1108_35");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("saber", "1_314");
                    put("vader", "1_168");
                    put("destroyer", "12_104");
                    put("palace", "6_162");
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

    /** A stormtrooper with an Imperial Blaster faces Kabe at Dark Side's Tatooine site; Hermi Odle somewhere. */
    private VirtualTableScenario Armed(String hermiAt) {
        var scn = GetScenarioWithOtherCards();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("palace"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("kabe"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        if (hermiAt.equals("related")) {
            scn.MoveCardsToLocation(scn.GetDSCard("palace"), scn.GetDSCard("hermi"));
        }
        if (hermiAt.equals("unrelated")) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("hermi"));
        }
        return scn;
    }

    @Test
    public void HermiOdleDoesNotProtectWeaponsAtUnrelatedSites() {
        var scn = Armed("unrelated");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("kabe")));
    }

    private boolean DisarmedPlayable(String hermiAt) {
        var scn = Armed(hermiAt);
        scn.MoveCardsToLSHand(scn.GetLSCard("disarmed"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("lsblaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn.LSCardPlayAvailable(scn.GetLSCard("disarmed"));
    }

    @Test
    public void HermiOdleKeepsCharactersAtRelatedSitesFromBeingDisarmed() {
        assertFalse(DisarmedPlayable("related"));
        assertTrue(DisarmedPlayable("unrelated"));
    }

    /** Fires the weapon at Luke with the given destiny on each draw and reports whether he is hit. */
    private boolean Hits(String shooter, String weapon, int draws, int... destinies) {
        var scn = Armed("unrelated");
        var site = scn.GetDSStartingLocation();
        if (!shooter.equals("trooper")) {
            scn.MoveCardsToLocation(site, scn.GetDSCard(shooter));
        }
        if (weapon.equals("saber")) {
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        for (int destiny : destinies) {
            scn.PrepareDSDestiny(destiny);
        }
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassWeaponFireWithDestinyDraw(draws);
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void HermiOdleDoesNotAddToPermanentWeapons() {
        assertFalse(Hits("destroyer", "destroyer", 1, 3));
    }
}
