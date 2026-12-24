package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_114_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("levitation", "6_79"); // Weapon Levitation
                    put("strong", "15_9"); // Old Ben Kenobi
                }},
                new HashMap<>() {{
                    put("effect", "200_114"); // You'll Be Dead!
                    put("man", "5_91"); // Boba Fett
                    put("jedi", "15_165"); // Lord Vader, Lord Of The Sith
                    put("blaster", "1_312"); // Blaster Rifle
                    put("blaster2", "1_312"); // Blaster Rifle
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("permanent", "108_5"); // Boba Fett With Blaster Rifle
                    put("artillery", "12_148"); // Imperial Artillery
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("guard", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YoullBeDeadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("effect").getBlueprint();
        assertEquals("You'll Be Dead!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Opponent battles this armed character; may Weapon Levitation steal the weapon? */
    private boolean MayStealWeapon(String character, String weapon, boolean effect) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (effect)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToHand(scn.GetLSCard("levitation"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(character), scn.GetLSCard("strong"));
        scn.AttachCardsTo(scn.GetDSCard(character), scn.GetDSCard(weapon));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.DSAnyDecisionsAvailable())
            scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("levitation"));
    }

    @Test
    public void YoullBeDeadProtectsNonLightsaberWeaponsOfYourCharactersWithoutHighestTraining() {
        assertFalse(MayStealWeapon("man", "blaster", true));
        assertTrue(MayStealWeapon("man", "blaster", false));
        assertTrue(MayStealWeapon("jedi", "blaster", true));
        assertTrue(MayStealWeapon("jedi", "saber", true));
    }

    @Test
    public void YoullBeDeadMakesOpponentLoseOneForceForEachBattlegroundSiteControlledWithBlaster() {
        var scn = GetScenario();
        //test1: 1 Force for each battleground site with your blaster present
        //test2: once per control phase
        //test3: not without your blaster present
        var effect = scn.GetDSCard("effect");
        var market = scn.GetDSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLocation(market, scn.GetDSCard("man"));
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("guard"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSCard("man"), scn.GetDSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("guard"), scn.GetDSCard("blaster2"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(effect, "Make opponent lose 2 Force"); //test3
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(effect)); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test2
    }

    @Test
    public void YoullBeDeadForceLossNeedsControlAndBlasterThatIsNoPermanentWeapon() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var market = scn.GetDSStartingLocation();
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToDSSideOfTable(effect);
        scn.MoveCardsToLocation(market, scn.GetDSCard("permanent"));
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("guard"), scn.GetLSCard("strong"));
        scn.AttachCardsTo(scn.GetDSCard("guard"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(effect));
    }

    @Test
    public void YoullBeDeadForceLossHappensAtEndOfControlPhaseWhenNotChosen() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("man"));
        scn.AttachCardsTo(scn.GetDSCard("man"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.PassControlActions();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    /** Where Imperial Artillery ends up after being played with your armed character at the Marketplace. */
    private Zone PlayArtillery(boolean effect) {
        var scn = GetScenario();
        var artillery = scn.GetDSCard("artillery");
        scn.StartGame();
        if (effect)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
        scn.MoveCardsToHand(artillery);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("man"));
        scn.AttachCardsTo(scn.GetDSCard("man"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(artillery);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return artillery.getZone();
    }

    @Test
    public void YoullBeDeadMakesImperialArtilleryLostInterrupt() {
        assertEquals(Zone.TOP_OF_LOST_PILE, PlayArtillery(true));
        assertEquals(Zone.TOP_OF_USED_PILE, PlayArtillery(false));
    }
}
