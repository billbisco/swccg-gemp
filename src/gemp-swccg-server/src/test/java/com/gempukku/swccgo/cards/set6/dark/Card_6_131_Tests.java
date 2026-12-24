package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

/** Weequay Hunter */
public class Card_6_131_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rogueBantha", "2_76"); // Rogue Bantha
                }},
                new HashMap<>() {{
                    put("card", "6_131"); // Weequay Hunter
                    put("marksman", "6_132"); // Weequay Marksman
                    put("bantha", "1_307"); // Bantha
                    put("bantha2", "1_307"); // Bantha
                    put("raider1", "1_196"); // Tusken Raider
                    put("raider2", "1_196"); // Tusken Raider
                    put("greedo", "2_89"); // Greedo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WeequayHunterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Weequay Hunter", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(Species.WEEQUAY, card.getSpecies());
    }

    @Test
    public void WeequayHunterDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSDeployCard(scn.GetDSFiller(1));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    /** Weequay Hunter battles Luke at Marketplace with these other cards; a bantha is there or at Chasm Walkway. */
    private VirtualTableScenario GetBattleScenario(boolean darkInitiates, boolean banthaPresent, String... others) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        for (var other : others)
            scn.MoveCardsToLocation(site, scn.GetDSCard(other));
        scn.MoveCardsToLocation(banthaPresent ? site : scn.GetLSStartingLocation(), scn.GetDSCard("bantha"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("bantha2"));
        if (darkInitiates) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        }
        return scn;
    }

    private void Sacrifice(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("bantha2"));
    }

    @Test
    public void WeequayHunterMaySacrificeABanthaToAddTwoToPowerOfEachWeequayThere() {
        var scn = GetBattleScenario(true, true, "marksman", "greedo");
        Sacrifice(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bantha"));
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("marksman")));
        assertEquals(2, scn.GetPower(scn.GetDSCard("greedo")));
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("card")));
        scn.SkipToLSTurn();
        assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void WeequayHunterMaySacrificeInABattleInitiatedByOpponent() {
        var scn = GetBattleScenario(false, true);
        Sacrifice(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bantha"));
        assertEquals(3 + 2, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void WeequayHunterSacrificeIsOptional() {
        var scn = GetBattleScenario(true, true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.DSDecline();
        scn.PassAllResponses();
        assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bantha"));
    }

    @Test
    public void WeequayHunterMayNotSacrificeABanthaAtAnotherSite() {
        var scn = GetBattleScenario(true, false);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(3, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void WeequayHunterMayNotSacrificeOpponentsBantha() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetLSCard("rogueBantha"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void WeequayHunterMaySacrificeOnlyIfTuskenRaidersPresentDoNotOutnumberWeequay() {
        var equal = GetBattleScenario(true, true, "raider1");
        assertTrue(equal.DSCardActionAvailable(equal.GetDSCard("card")));
        var outnumbered = GetBattleScenario(true, true, "raider1", "raider2");
        assertTrue(outnumbered.AwaitingDSWeaponsSegmentActions());
    }
}
