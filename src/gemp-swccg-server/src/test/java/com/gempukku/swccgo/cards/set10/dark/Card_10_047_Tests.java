package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("combo", "10_47");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("stormtrooper", "1_194");
                    put("rifle", "1_317");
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
    public void SniperAndDarkStrikeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("combo").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Vader swings at Luke (ability 4) and will draw 1 and 1. */
    private void VaderFiresLightsaberAtLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var combo = scn.GetDSCard("combo");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(combo);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(saber);
        scn.DSChooseCard(luke);
        scn.LSPass();
    }

    @Test
    public void SniperAndDarkStrikeAddsThreeToTotalWeaponDestinyOfYourLightsaber() {
        var scn = GetScenario();
        //test1: 1 + 1 + 3 against defense value 4
        var luke = scn.GetLSCard("luke");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        VaderFiresLightsaberAtLuke(scn);
        scn.DSPlayCard(combo, "Add 3");
        scn.PassAllResponses();
        assertTrue(luke.isHit()); //test1
        assertInZone(Zone.LOST_PILE, combo);
    }

    @Test
    public void SniperAndDarkStrikeDeclinedLeavesWeaponDestinyAlone() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        VaderFiresLightsaberAtLuke(scn);
        scn.PassAllResponses();
        assertFalse(luke.isHit());
    }

    @Test
    public void SniperAndDarkStrikeDoesNotAddToWeaponDestinyOfOtherWeapons() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var combo = scn.GetDSCard("combo");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, stormtrooper, luke);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.MoveCardsToDSHand(combo);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("Fire ");
        assertFalse(scn.DSCardPlayAvailable(combo));
    }

    @Test
    public void SniperAndDarkStrikeFiresOneOfYourWeaponsInYourControlPhaseAndHitTargetIsImmediatelyLost() {
        var scn = GetScenario();
        //test1: Light Side's weapon may not be chosen
        //test2: the target that is 'hit' is lost
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var combo = scn.GetDSCard("combo");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, stormtrooper, vader, trooper);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.AttachCardsTo(vader, saber);
        scn.AttachCardsTo(trooper, blaster);
        scn.MoveCardsToDSHand(combo);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(combo, "Fire a weapon");
        assertTrue(scn.DSHasCardChoicesAvailable(rifle, saber));
        assertFalse(scn.DSHasCardChoiceAvailable(blaster)); //test1
        scn.DSChooseCard(rifle);
        scn.PassAllResponses();
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper, combo); //test2
    }

    @Test
    public void SniperAndDarkStrikeFiresWeaponOnlyInYourControlPhase() {
        var scn = GetScenario();
        //test1: your control phase
        //test2: not your deploy phase
        //test3: not the opponent's control phase
        var trooper = scn.GetLSCard("trooper");
        var combo = scn.GetDSCard("combo");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, stormtrooper, trooper);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.MoveCardsToDSHand(combo);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(combo)); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(combo)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(combo)); //test3
    }

    /** The stormtrooper's blaster 'hits' Luke in battle; stops at Dark Side's response to the 'hit'. */
    private void StormtrooperHitsLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var combo = scn.GetDSCard("combo");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, stormtrooper, luke);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.MoveCardsToDSHand(combo);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(rifle);
        scn.DSChooseCard(luke);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
    }

    @Test
    public void SniperAndDarkStrikePlacesOpponentsJustHitCharacterInLostPileForOneForceLost() {
        var scn = GetScenario();
        //test1: Luke is lost
        //test2: Dark Side loses 1 Force
        var luke = scn.GetLSCard("luke");
        var combo = scn.GetDSCard("combo");

        scn.StartGame();
        StormtrooperHitsLuke(scn);
        int lost = scn.GetDSLostPileCount();
        scn.LSPass();
        scn.DSPlayCard(combo, "lost");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke, combo); //test1
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test2
    }
}
