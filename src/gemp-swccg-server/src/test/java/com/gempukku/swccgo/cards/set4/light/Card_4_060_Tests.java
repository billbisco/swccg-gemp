package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_060_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("levitation", "4_60");
                    put("xwing", "1_146");
                    put("tala", "9_84");
                    put("leia", "1_17");
                    put("scout", "8_10");
                }},
                new HashMap<>() {{
                    put("awwww", "4_115");
                    put("vader", "1_168");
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
    public void StarshipLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("levitation").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void StarshipLevitationUsedCancelsAwwwwCannotGetYourShipOutOnTable() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var xwing = scn.GetLSCard("xwing");
        var awwww = scn.GetDSCard("awwww");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, xwing);
        scn.AttachCardsTo(xwing, awwww);
        scn.MoveCardsToLSHand(levitation);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(levitation);
        scn.LSChooseCard(awwww);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, awwww);
        assertInZone(Zone.USED_PILE, levitation);
    }

    @Test
    public void StarshipLevitationUsedCancelsAwwwwCannotGetYourShipOutAsItIsDeployed() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var xwing = scn.GetLSCard("xwing");
        var awwww = scn.GetDSCard("awwww");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing);
        scn.MoveCardsToLSHand(levitation);
        scn.MoveCardsToDSHand(awwww);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(awwww);
        scn.DSChooseCard(xwing);
        scn.LSPlayUsedInterrupt(levitation);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, awwww);
        assertInZone(Zone.USED_PILE, levitation);
    }

    /** Plays the Lost function with an X-wing, another starship and a character in Used Pile. */
    private void PlayLostWithDestiny(VirtualTableScenario scn, int destiny) {
        var levitation = scn.GetLSCard("levitation");
        var xwing = scn.GetLSCard("xwing");
        var tala = scn.GetLSCard("tala");
        var leia = scn.GetLSCard("leia");
        var scout = scn.GetLSCard("scout");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia);
        scn.MoveCardsToLSHand(levitation);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfLSUsedPile(xwing, tala, scout);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayLostInterrupt(levitation);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void StarshipLevitationLostTakesOneStarshipFromUsedPileWhenDestinyIsLessThanHighestAbility() {
        var scn = GetScenario();
        //test1: destiny 2 against Leia's ability 3 succeeds
        //test2: only the starships there may be taken, including the one just drawn for destiny
        //test3: one starship is taken and Starship Levitation is lost
        var levitation = scn.GetLSCard("levitation");
        var xwing = scn.GetLSCard("xwing");
        var tala = scn.GetLSCard("tala");

        scn.StartGame();
        PlayLostWithDestiny(scn, 2);
        assertTrue(scn.LSHasCardChoicesAvailable(xwing, tala)); //test1, test2
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(tala);
        scn.PassAllResponses();
        assertInHand(tala); //test3
        assertInZone(Zone.USED_PILE, xwing);
        assertInZone(Zone.LOST_PILE, levitation);
    }

    @Test
    public void StarshipLevitationLostFailsWhenDestinyEqualsHighestAbility() {
        var scn = GetScenario();
        var levitation = scn.GetLSCard("levitation");
        var xwing = scn.GetLSCard("xwing");
        var tala = scn.GetLSCard("tala");

        scn.StartGame();
        PlayLostWithDestiny(scn, 3);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertInZone(Zone.USED_PILE, xwing, tala);
        assertInZone(Zone.LOST_PILE, levitation);
    }

    @Test
    public void StarshipLevitationLostUsesYourOwnHighestAbilityNotOpponents() {
        var scn = GetScenario();
        //test1: destiny 4 is below Vader's ability but not below Leia's
        var xwing = scn.GetLSCard("xwing");
        var tala = scn.GetLSCard("tala");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        PlayLostWithDestiny(scn, 4);
        assertTrue(scn.AwaitingDSControlPhaseActions()); //test1
        assertInZone(Zone.USED_PILE, xwing, tala);
    }

    @Test
    public void StarshipLevitationLostCannotBePlayedWithoutACharacterOrWithoutForce() {
        var scn = GetScenario();
        //test1: Force to use, but no character of yours on table
        //test2: a character, but no Force to use
        var levitation = scn.GetLSCard("levitation");
        var xwing = scn.GetLSCard("xwing");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLSHand(levitation);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(xwing);
        scn.LSPass();
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(levitation)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(levitation)); //test2
    }
}
