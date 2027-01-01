package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Overseer (Legacy Block 6.1, 1261_106 / 601_250): the Virtual Cards Master List (2013) is the latest text. */
public class Card_601_250_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("overseer", "601_250");
                    put("harc", "7_20");
                    put("ackbar", "9_6");
                    put("quarters", "5_80");
                    put("chamber", "5_78");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("tie", "1_304");
                }},
                20,
                20,
                StartingSetup.LSStartingLocation("5_76"),
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OverseerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("overseer").getBlueprint();
        
        assertEquals("Overseer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
            add(Icon.LEGACY_BLOCK_6);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OverseerCurrentTextIsTheLatestVersion() {
        var card = GetScenario().GetLSCard("overseer").getBlueprint();
        assertNull(card.getLegacyVersion());
        assertEquals("May add Harc as a pilot. During battle, adds one destiny to total power. If a Dark Jedi or Sith was just deployed to a related site, may ▼ a related location. Immune to attrition < 4 (< 6 at Bespin).", card.getGameText());
    }

    private float ImmunityToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void OverseerIsImmuneToAttritionLessThan6AtBespinAnd4Elsewhere() {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), overseer);
        scn.BoardAsPilot(overseer, scn.GetLSCard("harc"));
        assertEquals(6, ImmunityToAttritionLessThan(scn, overseer), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), overseer);
        assertEquals(4, ImmunityToAttritionLessThan(scn, overseer), scn.epsilon);
    }

    @Test
    public void OverseerMayAddOnlyHarcAsAPilot() {
        //test1: no other pilot may deploy aboard
        //test2: Harc Seff may
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        var harc = scn.GetLSCard("harc");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), overseer);
        scn.MoveCardsToLSHand(harc, scn.GetLSCard("ackbar"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("ackbar"))); //test1
        scn.LSDeployCard(harc);
        scn.LSChooseCard(overseer);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(overseer, harc)); //test2
    }

    @Test
    public void OverseerAddsOneDestinyToTotalPowerDuringBattle() {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, overseer, scn.GetDSCard("tie"));
        scn.BoardAsPilot(overseer, scn.GetLSCard("harc"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        assertEquals(5, scn.GetLSTotalPower());
        scn.PrepareLSDestiny(4);
        scn.PassWeaponsSegmentActions();
        scn.PassDestinyDrawResponses();
        assertEquals(9, scn.GetLSTotalPower());
    }

    private VirtualTableScenario DeployToSite(String character, boolean relatedSite) {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        var site = scn.GetLSCard(relatedSite ? "quarters" : "cantina");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), overseer);
        scn.BoardAsPilot(overseer, scn.GetLSCard("harc"));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(site);
        return scn;
    }

    private boolean OverseerMayRespond(VirtualTableScenario scn) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("overseer"), "Deploy related location");
    }

    private boolean PassUntilOverseerResponds(VirtualTableScenario scn) {
        for (int i = 0; i < 40 && !OverseerMayRespond(scn) && !scn.AwaitingLSDeployPhaseActions(); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return OverseerMayRespond(scn);
    }

    @Test
    public void OverseerMayDeployARelatedLocationWhenADarkJediWasJustDeployedToARelatedSite() {
        //test1: Vader to a Bespin site: a related location deploys, an unrelated one may not be chosen
        //test2: declined, nothing deploys
        //test3: not for a stormtrooper
        //test4: not for Vader at an unrelated site
        var scn = DeployToSite("vader", true);
        assertTrue(PassUntilOverseerResponds(scn));
        scn.LSUseCardAction(scn.GetLSCard("overseer"), "Deploy related location");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(scn.GetLSCard("chamber"));
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("chamber")); //test1

        scn = DeployToSite("vader", true);
        assertTrue(PassUntilOverseerResponds(scn));
        scn.LSPass();
        scn.PassAllResponses();
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("chamber").getZone()); //test2

        assertFalse(PassUntilOverseerResponds(DeployToSite("trooper", true))); //test3
        assertFalse(PassUntilOverseerResponds(DeployToSite("vader", false))); //test4
    }
}
