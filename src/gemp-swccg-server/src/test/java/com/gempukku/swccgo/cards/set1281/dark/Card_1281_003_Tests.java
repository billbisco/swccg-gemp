package com.gempukku.swccgo.cards.set1281.dark;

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

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Boba Fett, Prepared Hunter (1281_3): the current (Legacy) card. */
public class Card_1281_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("boba", "1281_3");
                    put("slave", "1281_23");
                    put("dantooine", "1_282");
                    put("other", "1_301");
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

    /** Virtual Block 8.1 sheet text (2012-05-11), the latest and only published version; GEMP showed an unpublished wording. Same play. */
    @Test
    public void BobaFettPreparedHunterCurrentCardIsTheLatestText() {
        assertCurrentCard("1281_3", "Boba Fett, Prepared Hunter",
                "Adds 3 to power of anything he pilots. May be revealed from hand to take Slave I into hand from Reserve Deck; reshuffle; and deploy both simultaneously. While piloting Slave I, it is maneuver +3 and hyperspeed +1. Draws one battle destiny if unable to otherwise (if present at a site, may add a destiny to total power instead).");
    }

    @Test
    public void BobaFettPreparedHunterStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("boba").getBlueprint();

        assertEquals("Boba Fett, Prepared Hunter", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.ASSASSIN);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BobaFettPreparedHunterMakesSlaveIManeuverPlusThreeAndHyperspeedPlusOne() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var slave = scn.GetDSCard("slave");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, slave);
        scn.BoardAsPilot(slave, boba);
        assertEquals(7, scn.GetPower(slave)); //4 printed
        assertEquals(7, scn.GetManeuver(slave)); //4 printed
        assertEquals(5, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), slave), scn.epsilon); //4 printed
    }

    @Test
    public void BobaFettPreparedHunterAddsOnlyPowerToAnotherStarship() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var other = scn.GetDSCard("other");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, other);
        int power = scn.GetPower(other);
        scn.BoardAsPilot(other, boba);
        assertEquals(power + 3, scn.GetPower(other));
        assertEquals(3, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), other), scn.epsilon); //printed
    }

    @Test
    public void BobaFettPreparedHunterDrawsOneBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, boba, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void BobaFettPreparedHunterMayAddADestinyToTotalPowerInsteadOfDrawingBattleDestiny() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, boba, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        int power = scn.GetDSTotalPower();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(boba, "Add destiny to total power");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.PassWeaponsSegmentActions();
        scn.PassDestinyDrawResponses();
        assertEquals(power + 5, scn.GetDSTotalPower());
    }

    @Test
    public void BobaFettPreparedHunterCannotAddADestinyToPowerAwayFromASite() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var slave = scn.GetDSCard("slave");
        var dantooine = scn.GetDSCard("dantooine");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, slave, xwing);
        scn.BoardAsPilot(slave, boba);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dantooine);
        assertFalse(scn.DSCardActionAvailable(boba));
    }

    @Test
    public void BobaFettPreparedHunterIsRevealedFromHandToDeployWithSlaveIFromReserveDeck() {
        var scn = GetScenario();
        var boba = scn.GetDSCard("boba");
        var slave = scn.GetDSCard("slave");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSHand(boba);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(slave);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(boba, "Reveal to deploy with Slave I");
        scn.PassAllResponses();
        scn.DSChooseCard(slave);
        scn.PassAllResponses();
        assertEquals(force - 6, scn.GetDSForcePileCount()); //4 for Slave I, 4-2 for Boba Fett
        assertTrue(scn.IsAboardAsPilot(slave, boba));
    }
}
