package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_232_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "601_232"); // A Good Blaster At Your Side
                    put("man", "1_19"); // Luke Skywalker
                    put("jedi", "15_9"); // Old Ben Kenobi
                    put("blaster", "1_153"); // Blaster Rifle
                    put("blaster2", "1_153"); // Blaster Rifle
                    put("saber", "9_90"); // Luke's Lightsaber
                    put("permanent", "109_1"); // Chewie With Blaster Rifle
                    put("artillery", "12_66"); // Rebel Artillery
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("guard", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("levitation", "5_160"); // Weapon Levitation
                    put("strong", "15_165"); // Lord Vader, Lord Of The Sith
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AGoodBlasterAtYourSideStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();
        assertEquals("A Good Blaster At Your Side", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Opponent battles this armed character; may Weapon Levitation steal the weapon? */
    private boolean MayStealWeapon(String character, String weapon, boolean effect) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (effect)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToHand(scn.GetDSCard("levitation"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetDSCard("strong"));
        scn.AttachCardsTo(scn.GetLSCard(character), scn.GetLSCard(weapon));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.LSAnyDecisionsAvailable())
            scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("levitation"));
    }

    @Test
    public void AGoodBlasterAtYourSideProtectsNonLightsaberWeaponsOfYourCharactersWithoutHighestTraining() {
        assertFalse(MayStealWeapon("man", "blaster", true));
        assertTrue(MayStealWeapon("man", "blaster", false));
        assertTrue(MayStealWeapon("jedi", "blaster", true));
        assertTrue(MayStealWeapon("man", "saber", true));
    }

    @Test
    public void AGoodBlasterAtYourSideMakesOpponentLoseOneForceForEachBattlegroundSiteControlledWithBlaster() {
        var scn = GetScenario();
        //test1: 1 Force for each battleground site with your blaster present
        //test2: once per control phase
        //test3: not without your blaster present
        var effect = scn.GetLSCard("effect");
        var market = scn.GetDSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(market, scn.GetLSCard("man"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("guard"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.AttachCardsTo(scn.GetLSCard("man"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetLSCard("guard"), scn.GetLSCard("blaster2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(effect, "Make opponent lose 2 Force"); //test3
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(effect)); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void AGoodBlasterAtYourSideForceLossNeedsControlAndBlasterThatIsNoPermanentWeapon() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var market = scn.GetDSStartingLocation();
        var cantina = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSSideOfTable(effect);
        scn.MoveCardsToLocation(market, scn.GetLSCard("permanent"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("guard"), scn.GetDSCard("strong"));
        scn.AttachCardsTo(scn.GetLSCard("guard"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(effect));
    }

    @Test
    public void AGoodBlasterAtYourSideForceLossHappensAtEndOfControlPhaseWhenNotChosen() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("man"));
        scn.AttachCardsTo(scn.GetLSCard("man"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassControlActions();
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    /** Where Rebel Artillery ends up after being played with your armed character at the Marketplace. */
    private Zone PlayArtillery(boolean effect) {
        var scn = GetScenario();
        var artillery = scn.GetLSCard("artillery");
        scn.StartGame();
        if (effect)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("effect"));
        scn.MoveCardsToHand(artillery);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("man"));
        scn.AttachCardsTo(scn.GetLSCard("man"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(artillery);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return artillery.getZone();
    }

    @Test
    public void AGoodBlasterAtYourSideMakesRebelArtilleryLostInterrupt() {
        assertEquals(Zone.TOP_OF_LOST_PILE, PlayArtillery(true));
        assertEquals(Zone.TOP_OF_USED_PILE, PlayArtillery(false));
    }
}
