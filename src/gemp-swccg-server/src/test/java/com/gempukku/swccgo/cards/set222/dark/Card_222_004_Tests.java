package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "15_14"); // Solo
                    put("wedge", "15_16"); // Wedge
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("trooper", "1_28"); // Rebel Trooper
                    put("luke", "15_18"); // Young Skywalker
                }},
                new HashMap<>() {{
                    put("krrsantan", "222_4"); // Black Krrsantan
                    put("ax", "6_180"); // Vibro-Ax
                    put("weequay", "6_131"); // Weequay Hunter, an alien warrior
                    put("fett", "15_157"); // Boba Fett
                    put("guard", "15_161"); // Emperor's Royal Guard
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlackKrrsantanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("krrsantan").getBlueprint();
        assertEquals("Black Krrsantan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void BlackKrrsantanLetsVibroAxDeployOnHimForFree() {
        var scn = GetScenario();
        var ax = scn.GetDSCard("ax");
        var krrsantan = scn.GetDSCard("krrsantan");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), krrsantan, scn.GetDSCard("weequay"));
        scn.MoveCardsToDSHand(ax);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(ax);
        scn.DSChooseCard(krrsantan);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(krrsantan, ax));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BlackKrrsantanLeavesVibroAxCostOnOtherAlien() {
        var scn = GetScenario();
        var ax = scn.GetDSCard("ax");
        var weequay = scn.GetDSCard("weequay");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("krrsantan"), weequay);
        scn.MoveCardsToDSHand(ax);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(ax);
        scn.DSChooseCard(weequay);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(weequay, ax));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void BlackKrrsantanIsPowerPlusOneOnlyWhileDefending() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var krrsantan = scn.GetDSCard("krrsantan");
        scn.StartGame();
        scn.MoveCardsToLocation(site, krrsantan, scn.GetLSCard("ben"));
        assertEquals(6, scn.GetPower(krrsantan));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(7, scn.GetPower(krrsantan));

        var attacking = GetScenario();
        attacking.StartGame();
        attacking.MoveCardsToLocation(attacking.GetDSStartingLocation(), attacking.GetDSCard("krrsantan"), attacking.GetLSCard("ben"));
        attacking.DSStartBattleAndSkipToWeaponsSegment(attacking.GetDSStartingLocation());
        assertEquals(6, attacking.GetPower(attacking.GetDSCard("krrsantan")));
    }

    /** Dark Side battles where Krrsantan is with these cards; passes until a player has to choose a character, if any. */
    private VirtualTableScenario BattleWith(String[] dark, String[] light) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("krrsantan"));
        for (String name : dark)
            scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        for (String name : light)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    private static final String[] THREE_DARK = {"fett", "guard", "stormtrooper"};
    private static final String[] FOUR_DARK = {"fett", "guard", "stormtrooper", "vader"};
    private static final String[] THREE_LIGHT = {"solo", "wedge", "ben"};
    private static final String[] FOUR_LIGHT = {"solo", "wedge", "ben", "trooper"};

    @Test
    public void BlackKrrsantanMakesOpponentWithFourCharactersReturnOne() {
        var scn = BattleWith(THREE_DARK, FOUR_LIGHT);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("solo"), scn.GetLSCard("wedge"), scn.GetLSCard("ben"), scn.GetLSCard("trooper")));
        scn.LSChooseCard(scn.GetLSCard("ben"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("ben"));
        assertFalse(scn.DSDecisionAvailable("Choose character to return"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("solo"), scn.GetDSCard("fett"));
    }

    @Test
    public void BlackKrrsantanMakesYouWithFourOtherCharactersReturnOne() {
        var scn = BattleWith(FOUR_DARK, THREE_LIGHT);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("fett"), scn.GetDSCard("guard"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("vader")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("krrsantan")));
        scn.DSChooseCard(scn.GetDSCard("guard"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("guard"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"), scn.GetDSCard("vader"));
    }

    @Test
    public void BlackKrrsantanDoesNotAffectPlayersWithThreeCharacters() {
        var scn = BattleWith(THREE_DARK, THREE_LIGHT);
        scn.SkipToDamageSegment(false);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("solo"), scn.GetLSCard("wedge"), scn.GetLSCard("ben"));
    }
}
