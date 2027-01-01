package com.gempukku.swccgo.cards.set110.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.framework.StartingSetup;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_110_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("leia", "1_17");
                    put("loves_you", "6_75");
                    put("assets", "5_23");
                    put("luke", "1_19");
                    put("artoo", "2_14");
                }},
                new HashMap<>()
                {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("cantina", "1_290");
                    put("corridor", "1_284");
                }},
                20,
                20,
                StartingSetup.ProfitObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ProfitStatsAndKeywordsAreCorrect() {
        /**
         * Front Title: You Can Either Profit By This...
         * Back Title : Or Be Destroyed
         * Side: Light
         * Type: Objective
         * Destiny: 0/7
         * Front Game Text: Deploy Tatooine: Jabba's Palace and Audience Chamber (with Han frozen there, he may not
         *             be moved when frozen). Opponent may deploy up to two aliens at Audience Chamber. While this side up,
         *             opponent may not Force Drain at Audience Chamber and you may not Force drain at Tatooine locations.
         *             You may not play Frozen Assets. Luke, C-3PO and R2-D2 are deploy -2 at Jabba's Palace sites (Master
         *             Luke deploys for free instead). Flip this card if Han is on Tatooine and not a captive. Place out of
         *             play if Tatooine is 'blown away.'
         * Back Game Text : Immediately retrieve 5 Force (or 10 if Han has power < 4) once per game. While this side up,
         *             cancels the game text of Bad Feeling Have I. Your unpiloted starfighters may deploy to exterior
         *             Tatooine locations. During your control phase, opponent loses 1 Force for each battleground location
         *             occupied by Han, Luke, Leia, Chewie, or Lando. Flip this card if Han is captured or not on table.
         *             Place out of play if Tatooine is 'blown away.'
         * Set: Enhanced Jabba's Palace
         * Rarity: PM
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("profit").getBlueprint();

        assertEquals(Title.You_Can_Either_Profit_By_This, card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getIconCount(Icon.PREMIUM));

        var back = scn.GetLSCard("profit").getOtherSideBlueprint();

        assertEquals(Title.Or_Be_Destroyed, back.getTitle());
        assertEquals(Side.LIGHT, back.getSide());
        assertEquals(7, back.getDestiny(), scn.epsilon);
        assertEquals(1, back.getIconCount(Icon.PREMIUM));
    }

    @Test
    public void ProfitFrontSideFlipsWhenHanFreedByControllingAlly() {
        var scn = GetScenario();

        var trooper = scn.GetLSFiller(1);

        // Pulled from the Profit default setup:
        var profit = scn.GetLSCard("profit");
        var chamber = scn.GetLSCard("chamber");
        var han = scn.GetLSCard("han");

        scn.StartGame();

        //Han is already there due to Profit's starting text
        scn.MoveCardsToLocation(chamber, trooper);

        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(han.isFrozen());
        assertTrue(han.isCaptive());
        assertAtLocation(chamber, han, trooper);
        assertFalse(profit.isFlipped());
        assertTrue(scn.LSActionAvailable("Release an unattended frozen captive"));

        scn.LSChooseAction("Release an unattended frozen captive");
        scn.LSChooseCard(han);

        assertFalse(han.isFrozen());
        assertFalse(han.isCaptive());
        assertAtLocation(chamber, han);
        assertTrue(profit.isFlipped());
    }

    @Test
    public void ProfitFrontSideFlipsWhenHanFreedBySomeoneWhoLovesYou() {
        var scn = GetScenario();

        var leia = scn.GetLSCard("leia");
        var loves_you = scn.GetLSCard("loves_you");
        scn.MoveCardsToHand(loves_you);

        // Pulled from the Profit default setup:
        var profit = scn.GetLSCard("profit");
        var chamber = scn.GetLSCard("chamber");
        var han = scn.GetLSCard("han");

        var stormtrooper = scn.GetDSFiller(1);

        scn.StartGame();

        //Han is already there due to Profit's starting text
        scn.MoveCardsToLocation(chamber, leia, stormtrooper);

        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(han.isFrozen());
        assertTrue(han.isCaptive());
        assertAtLocation(chamber, han, leia);
        assertFalse(profit.isFlipped());
        assertInHand(loves_you);

        //With an occupying Stormtrooper, Han can't be freed using the default method
        assertFalse(scn.LSActionAvailable("Release an unattended frozen captive"));

        assertTrue(scn.LSCardPlayAvailable(loves_you));
        scn.LSPlayCardAndPassResponses(loves_you, han);

        assertFalse(han.isFrozen());
        assertFalse(han.isCaptive());
        assertAtLocation(chamber, han);
        assertTrue(profit.isFlipped());
    }

    @Test
    public void ProfitFrontSideStopsYouFromPlayingFrozenAssets() {
        //test1: not while the front side is up
        //test2: with the back side up it may be played
        for (boolean flipped : new boolean[]{false, true}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLSHand(scn.GetLSCard("assets"));
            if (flipped) scn.MoveCardsToLocation(scn.GetLSCard("chamber"), scn.GetLSFiller(1));
            scn.SkipToLSTurn(Phase.DEPLOY);
            if (flipped) FreeHan(scn);
            assertEquals(flipped, scn.GetLSCard("profit").isFlipped());
            assertEquals(flipped, scn.LSCardPlayAvailable(scn.GetLSCard("assets"))); //test1 //test2
        }
    }

    /** The character at the site next to Han frees him during Light Side's deploy phase. */
    private void FreeHan(VirtualTableScenario scn) {
        scn.LSChooseAction("Release an unattended frozen captive");
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        scn.DSPass();
    }

    @Test
    public void ProfitFrontSideStopsForceDrains() {
        //test1: opponent at the Audience Chamber, but not at Jabba's Palace
        //test2: you at any Tatooine location, but not elsewhere
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var palace = scn.GetLSCard("palace");
        scn.StartGame();
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(palace, scn.GetDSCard("tarkin"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSForceDrainAvailable(chamber)); //test1
        assertTrue(scn.DSForceDrainAvailable(palace));

        var your = GetScenario();
        var cantina = your.GetDSCard("cantina");
        var site = your.GetDSCard("corridor");
        your.StartGame();
        your.MoveLocationToTable(cantina);
        your.MoveLocationToTable(site);
        your.MoveCardsToLocation(cantina, your.GetLSCard("leia"));
        your.MoveCardsToLocation(site, your.GetLSCard("luke"));
        your.SkipToLSTurn(Phase.CONTROL);
        assertFalse(your.LSForceDrainAvailable(cantina)); //test2
        assertTrue(your.LSForceDrainAvailable(site));
    }

    private int ForceUsedToDeploy(String character, boolean toPalace) {
        var scn = GetScenario();
        var card = scn.GetLSCard(character);
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(card, toPalace ? scn.GetLSCard("palace") : cantina);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ProfitFrontSideMakesLukeAndDroidsDeployForTwoLessAtJabbasPalaceSites() {
        //test1: Luke and R2-D2 deploy -2 to Jabba's Palace sites only
        //test2: not Leia
        assertEquals(ForceUsedToDeploy("luke", false) - 2, ForceUsedToDeploy("luke", true)); //test1
        assertEquals(ForceUsedToDeploy("artoo", false) - 2, ForceUsedToDeploy("artoo", true));
        assertEquals(ForceUsedToDeploy("leia", false), ForceUsedToDeploy("leia", true)); //test2
    }

    @Test
    public void OrBeDestroyedRetrievesTenForceOnceIfHanHasPowerLessThanFourAndMakesOpponentLoseForceForBattlegroundsOfNamedCharacters() {
        //test1: 10 Force retrieved
        //test2: in the next control phase opponent loses 1 Force for each of the two battlegrounds
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(chamber, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("leia"));
        for (int i = 2; i <= 13; i++) scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
        scn.SkipToLSTurn(Phase.DEPLOY);
        FreeHan(scn);
        assertEquals(3, scn.GetPower(scn.GetLSCard("han")));
        assertEquals(12 - 10, scn.GetLSLostPileCount()); //test1

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("profit"), "Make opponent lose 2 Force");
        scn.PassAllResponses();
        int lost = scn.GetDSLostPileCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test2
    }
}
