package com.gempukku.swccgo.cards.set7.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_167_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("fett", "7_167");
                    put("rifle", "5_179");
                    put("tie", "1_304");
                    put("slave", "5_176");
                    put("stormtrooper", "1_194");
                    put("docking", "1_291");
                    put("kessel", "1_288");
                    put("cantina", "1_290");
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
    public void BobaFettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fett").getBlueprint();

        assertEquals("Boba Fett", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    private float Maneuver(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card);
    }

    private float Landspeed(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), card);
    }

    @Test
    public void BobaFettAddsTwoToPowerAndOneToManeuverOfWhatHePilots() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");
        var slave = scn.GetDSCard("slave");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, slave);
        float maneuver = Maneuver(scn, slave);
        scn.BoardAsPilot(slave, fett);
        assertEquals(slave.getBlueprint().getPower() + 2, scn.GetPower(slave), scn.epsilon);
        assertEquals(maneuver + 1, Maneuver(scn, slave), scn.epsilon);
    }

    @Test
    public void BobaFettDeploysAsReactForOneLessToSameSiteAsSmuggler() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, han, stormtrooper);
        scn.MoveCardsToDSHand(fett);
        scn.DSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.LSInitiateBattle(site);
        scn.DSUseCardAction(fett, "react");
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, fett);
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void BobaFettMayNotDeployAsReactWithoutGangsterOrSmuggler() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, stormtrooper);
        scn.MoveCardsToDSHand(fett);
        scn.DSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertFalse(DSOffered(scn, fett));
    }

    @Test
    public void BobaFettMakesCharacterHeHitsForfeitZero() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");
        var rifle = scn.GetDSCard("rifle");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, fett, luke, trooper);
        scn.AttachCardsTo(fett, rifle);
        scn.DSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        assertEquals(0, Forfeit(scn, luke), scn.epsilon);
        assertEquals(2, Forfeit(scn, trooper), scn.epsilon);
    }

    @Test
    public void BobaFettFliesThreeSitesAndIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), fett);
        assertEquals(3, Landspeed(scn, fett), scn.epsilon);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), fett), scn.epsilon);
    }
}
