package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Garindan (V) (Legacy Block 7.3, 1273_4 / 601_83); latest text. */
public class Card_601_083_Tests {
    private static final StartingSetup OBJECTIVE_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("blacksun", "10_29");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "3_71");
                }},
                new HashMap<>() {{
                    put("garindan", "601_83");
                    put("trooper", "1_194");
                    put("boba", "5_91");
                    put("scout", "3_156");
                    put("domination", "1220_39");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                OBJECTIVE_OUTSIDE_DECK,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GarindanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("garindan").getBlueprint();
        
        assertEquals("Garindan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.ALIEN);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void GarindanVShowsTheLatestText() {
        var card = GetScenario().GetDSCard("garindan").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertEquals("[Pilot] 1. May deploy -1 as a 'react'; shuffle any Reserve Deck. Ignores Objective deployment restrictions. Unless alone, may place Garindan in Used Pile to cancel a just drawn weapon destiny here. [Virtual Block 2] Imperial Domination ignores Garindan.", card.getGameText());
    }

    @Test
    public void GarindanVAdds1ToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout);
        int power = scn.GetPower(scout);
        scn.BoardAsPilot(scout, scn.GetDSCard("garindan"));
        assertEquals(power + 1, scn.GetPower(scout));
    }

    private void PassUntilDSMayUse(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 60 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card, text)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.DSCardActionAvailable(card, text));
    }

    private VirtualTableScenario OpponentInitiatesBattle() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("garindan"));
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(2);
        scn.LSInitiateBattle(site);
        PassUntilDSMayUse(scn, scn.GetDSCard("garindan"), "");
        return scn;
    }

    @Test
    public void GarindanVDeploysAsAReactForOneLessAndShufflesAReserveDeck() {
        //test1: 2 Force is enough and all of it is used
        //test2: a Reserve Deck of either player is chosen for the shuffle
        var scn = OpponentInitiatesBattle();
        var garindan = scn.GetDSCard("garindan");
        assertEquals(2, scn.GetDSForcePileCount());
        assertTrue(scn.DSCardPlayAvailable(garindan)); //test1
        scn.DSPlayCard(garindan);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponsesUntil("Choose card pile");
        assertEquals(0, scn.GetDSForcePileCount()); //test1
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetTopOfDSReserveDeck(), scn.GetTopOfLSReserveDeck())); //test2
        scn.DSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), garindan); //test1
        assertTrue(scn.IsParticipatingInBattle(garindan)); //test1
    }

    @Test
    public void GarindanVIgnoresDeploymentRestrictionsOfYourObjective() {
        //test1: Agents Of Black Sun keeps a stormtrooper from deploying
        //test2: but not Garindan
        var scn = GetScenario();
        var garindan = scn.GetDSCard("garindan");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.GetDSCard("blacksun").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("blacksun"));
        scn.MoveCardsToDSHand(garindan, trooper);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(trooper)); //test1
        assertTrue(scn.DSDeployAvailable(garindan)); //test2
        scn.DSDeployCard(garindan);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), garindan); //test2
    }

    private VirtualTableScenario LukeSwingsAt(String target, String... others) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var saber = scn.GetLSCard("saber");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(target));
        for (var other : others)
            scn.MoveCardsToLocation(site, scn.GetDSCard(other));
        scn.AttachCardsTo(scn.GetLSCard("luke"), saber);
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(saber);
        scn.LSChooseCard(scn.GetDSCard(target));
        return scn;
    }

    @Test
    public void GarindanVMayGoToUsedPileToCancelAWeaponDestinyHereUnlessAlone() {
        //test1: with a stormtrooper he may; the first destiny is canceled and the stormtrooper is not hit
        //test2: declined, the stormtrooper is hit
        //test3: alone he may not
        var scn = LukeSwingsAt("trooper", "garindan");
        PassUntilDSMayUse(scn, scn.GetDSCard("garindan"), "Cancel");
        scn.DSUseCardAction(scn.GetDSCard("garindan"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("garindan")); //test1
        assertFalse(scn.GetDSCard("trooper").isHit()); //test1

        scn = LukeSwingsAt("trooper", "garindan");
        PassUntilDSMayUse(scn, scn.GetDSCard("garindan"), "Cancel");
        scn.DSPass();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan")); //test2
        assertTrue(scn.GetDSCard("trooper").isHit()); //test2

        scn = LukeSwingsAt("garindan");
        for (int i = 0; i < 60 && !scn.GetDSCard("garindan").isHit(); ++i) {
            assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("garindan"), "Cancel")); //test3
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetDSCard("garindan").isHit()); //test3
    }

    private void DeployToMarketplace(VirtualTableScenario scn, String key) {
        scn.DSDeployCard(scn.GetDSCard(key));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPass();
    }

    @Test
    public void GarindanVIsIgnoredByVirtualBlock2ImperialDomination() {
        //test1: Imperial Domination stays on table when he deploys
        //test2: another alien still makes it lost
        var scn = GetScenario();
        var domination = scn.GetDSCard("domination");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(domination);
        scn.MoveCardsToDSHand(scn.GetDSCard("garindan"), scn.GetDSCard("boba"));
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        DeployToMarketplace(scn, "garindan");
        assertInZone(Zone.SIDE_OF_TABLE, domination); //test1
        DeployToMarketplace(scn, "boba");
        assertInZone(Zone.TOP_OF_LOST_PILE, domination); //test2
    }
}
