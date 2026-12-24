package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_088_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("catapult", "8_88");
                    put("ewok", "8_12");
                    put("ewok2", "8_12");
                    put("trooper", "1_28");
                    put("bunker", "8_70");
                }},
                new HashMap<>() {{
                    put("scout", "8_172");
                    put("bike", "8_169");
                    put("forest", "8_162");
                    put("clearing", "8_164");
                    put("ancient", "8_158");
                    put("elsek", "8_112");
                    put("watts", "8_104");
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
    public void EwokCatapultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("catapult").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.ARTILLERY, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.EWOK_WEAPON);
        }});
    }

    @Test
    public void EwokCatapultDeploysOnlyOnAnExteriorEndorSite() {
        var scn = GetScenario();
        var catapult = scn.GetLSCard("catapult");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLSHand(catapult);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(catapult);
        assertTrue(scn.LSHasCardChoicesNotAvailable(bunker, scn.GetDSStartingLocation()));
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(forest, catapult));
    }

    /** Dense Forest is between Forest Clearing and Ancient Forest. */
    private void ThreeForests(VirtualTableScenario scn) {
        var forest = scn.GetDSCard("forest");
        var clearing = scn.GetDSCard("clearing");
        var ancient = scn.GetDSCard("ancient");
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(forest);
        scn.MoveLocationToTable(clearing);
        assertTrue(scn.IsAdjacentTo(forest, clearing));
        assertTrue(scn.IsAdjacentTo(forest, ancient));
        assertFalse(scn.IsAdjacentTo(ancient, clearing));
    }

    /**
     * The catapult and the cards are at Dense Forest. Light Side, without any Force left, battles a walker of armor 4 and a
     * speeder bike at the given site.
     */
    private void LSBattlesWalkerAt(VirtualTableScenario scn, PhysicalCardImpl walkerSite, PhysicalCardImpl... cards) {
        var catapult = scn.GetLSCard("catapult");
        var scout = scn.GetDSCard("scout");
        var bike = scn.GetDSCard("bike");
        var forest = scn.GetDSCard("forest");
        var elsek = scn.GetDSCard("elsek");
        var watts = scn.GetDSCard("watts");
        scn.AttachCardsTo(forest, catapult);
        scn.MoveCardsToLocation(forest, cards);
        scn.MoveCardsToLocation(walkerSite, scout, bike);
        scn.BoardAsPilot(bike, elsek);
        scn.BoardAsPilot(scout, watts);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(walkerSite);
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertEquals(4, scn.GetArmor(scout));
    }

    private void LSFiresCatapultAtWalker(VirtualTableScenario scn, int destiny) {
        var catapult = scn.GetLSCard("catapult");
        var ewok = scn.GetLSCard("ewok");
        var scout = scn.GetDSCard("scout");
        var bike = scn.GetDSCard("bike");
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(catapult);
        scn.LSChooseCard(ewok);
        assertTrue(scn.LSHasCardChoiceNotAvailable(bike));
        scn.LSChooseCard(scout);
        scn.PassAllResponses();
    }

    @Test
    public void EwokCatapultCrashesVehicleWithArmorIfDestinyPlusEwoksPresentIsMoreThanArmor() {
        var scn = GetScenario();
        //test1: free, fired by an Ewok only, and not at the speeder bike, which has no armor
        //test2: 3 + 2 Ewoks is more than armor 4
        var ewok = scn.GetLSCard("ewok");
        var ewok2 = scn.GetLSCard("ewok2");
        var trooper = scn.GetLSCard("trooper");
        var scout = scn.GetDSCard("scout");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        ThreeForests(scn);
        LSBattlesWalkerAt(scn, forest, ewok, ewok2, trooper);
        LSFiresCatapultAtWalker(scn, 3); //test1
        assertTrue(scout.isCrashed()); //test2
    }

    @Test
    public void EwokCatapultDoesNotCrashVehicleIfTotalIsEqualToArmor() {
        var scn = GetScenario();
        //test1: 2 + 2 Ewoks; the trooper does not count
        var ewok = scn.GetLSCard("ewok");
        var ewok2 = scn.GetLSCard("ewok2");
        var trooper = scn.GetLSCard("trooper");
        var scout = scn.GetDSCard("scout");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        ThreeForests(scn);
        LSBattlesWalkerAt(scn, forest, ewok, ewok2, trooper);
        LSFiresCatapultAtWalker(scn, 2);
        assertFalse(scout.isCrashed()); //test1
    }

    @Test
    public void EwokCatapultMayTargetVehicleAtAdjacentSite() {
        var scn = GetScenario();
        var ewok = scn.GetLSCard("ewok");
        var ewok2 = scn.GetLSCard("ewok2");
        var trooper = scn.GetLSCard("trooper");
        var scout = scn.GetDSCard("scout");
        var clearing = scn.GetDSCard("clearing");
        scn.StartGame();
        ThreeForests(scn);
        scn.MoveCardsToLocation(clearing, trooper);
        LSBattlesWalkerAt(scn, clearing, ewok, ewok2);
        LSFiresCatapultAtWalker(scn, 3);
        assertTrue(scout.isCrashed());
    }

    @Test
    public void EwokCatapultCannotTargetVehicleTwoSitesAway() {
        var scn = GetScenario();
        //test1: the battle is at Forest Clearing, the catapult and its Ewok are at Ancient Forest
        var catapult = scn.GetLSCard("catapult");
        var ewok = scn.GetLSCard("ewok");
        var trooper = scn.GetLSCard("trooper");
        var clearing = scn.GetDSCard("clearing");
        var scout = scn.GetDSCard("scout");
        var ancient = scn.GetDSCard("ancient");
        var watts = scn.GetDSCard("watts");
        scn.StartGame();
        ThreeForests(scn);
        scn.AttachCardsTo(ancient, catapult);
        scn.MoveCardsToLocation(ancient, ewok);
        scn.MoveCardsToLocation(clearing, scout, trooper);
        scn.BoardAsPilot(scout, watts);
        scn.LSStartBattleAndSkipToWeaponsSegment(clearing);
        assertFalse(scn.LSCardActionAvailable(catapult)); //test1
    }

    @Test
    public void EwokCatapultNeedsYourEwokPresent() {
        var scn = GetScenario();
        var catapult = scn.GetLSCard("catapult");
        var trooper = scn.GetLSCard("trooper");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        ThreeForests(scn);
        LSBattlesWalkerAt(scn, forest, trooper);
        assertFalse(scn.LSCardActionAvailable(catapult));
    }
}
