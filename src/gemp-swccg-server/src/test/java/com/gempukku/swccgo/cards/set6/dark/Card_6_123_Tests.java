package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_123_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                    put("binoculars", "1_35");
                    put("skiff", "6_88");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("skrilling", "6_123");
                    put("vader", "1_168");
                    put("rifle", "1_312");
                    put("stormtrooper", "1_194");
                    put("disruptor", "7_319");
                    put("scavengers", "1_275");
                    put("tusken", "1_196");
                    put("tusken2", "1_196");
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
    public void SkrillingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("skrilling").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SKRILLING, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCAVENGER);
        }});
    }

    /** Dark Side wins a battle and the Rebel Trooper, carrying a blaster and a binoculars, is forfeited. */
    private void LSForfeitsArmedTrooperAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var binoculars = scn.GetLSCard("binoculars");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, vader, trooper);
        scn.AttachCardsTo(trooper, blaster, binoculars);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(trooper);
    }

    private void SkrillingIsOfferedCards(VirtualTableScenario scn) {
        var skrilling = scn.GetDSCard("skrilling");
        ContinueUntil(scn, () -> scn.DSDecisionAvailable("responses") && scn.DSCardActionAvailable(skrilling, "Steal"));
    }

    private void SkrillingIsNeverOfferedCards(VirtualTableScenario scn) {
        var skrilling = scn.GetDSCard("skrilling");
        ContinueUntil(scn, () -> {
            assertFalse(scn.DSDecisionAvailable("responses") && scn.DSCardActionAvailable(skrilling, "Steal"));
            return scn.GetCurrentDecision().getText().matches("(?s).*(Choose Force to lose|Choose Battle action).*");
        });
    }

    @Test
    public void SkrillingMayStealOneWeaponOrDeviceFromCharacterForfeitedWherePresent() {
        var scn = GetScenario();
        //test1: the weapon and the device are both offered
        //test2: the blaster is now yours, on Skrilling
        //test3: only one of them this turn
        var blaster = scn.GetLSCard("blaster");
        var binoculars = scn.GetLSCard("binoculars");
        var trooper = scn.GetLSCard("trooper");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, skrilling);
        LSForfeitsArmedTrooperAt(scn, site);
        SkrillingIsOfferedCards(scn);
        assertTrue(scn.DSCardActionAvailable(skrilling, "Blaster")); //test1
        assertTrue(scn.DSCardActionAvailable(skrilling, "Electrobinoculars"));
        scn.DSUseCardAction(skrilling, "Blaster");
        scn.DSChooseCard(blaster);
        SkrillingIsNeverOfferedCards(scn); //test3
        assertTrue(scn.IsAttachedTo(skrilling, blaster)); //test2
        assertEquals(scn.DS, blaster.getOwner());
        assertInZone(Zone.LOST_PILE, binoculars, trooper);
    }

    @Test
    public void SkrillingMayStealDevice() {
        var scn = GetScenario();
        var binoculars = scn.GetLSCard("binoculars");
        var blaster = scn.GetLSCard("blaster");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, skrilling);
        LSForfeitsArmedTrooperAt(scn, site);
        SkrillingIsOfferedCards(scn);
        scn.DSUseCardAction(skrilling, "Electrobinoculars");
        scn.DSChooseCard(binoculars);
        SkrillingIsNeverOfferedCards(scn);
        assertTrue(scn.IsAttachedTo(skrilling, binoculars));
        assertEquals(scn.DS, binoculars.getOwner());
        assertInZone(Zone.LOST_PILE, blaster);
    }

    @Test
    public void SkrillingMayDeclineToSteal() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var binoculars = scn.GetLSCard("binoculars");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, skrilling);
        LSForfeitsArmedTrooperAt(scn, site);
        SkrillingIsOfferedCards(scn);
        scn.DSPass();
        ContinueUntil(scn, () -> scn.LSDecisionAvailable("Choose Force to lose"));
        assertInZone(Zone.LOST_PILE, blaster, binoculars);
        assertEquals(scn.LS, blaster.getOwner());
    }

    @Test
    public void SkrillingCannotStealFromCharacterForfeitedAtAnotherSite() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), skrilling);
        LSForfeitsArmedTrooperAt(scn, scn.GetDSStartingLocation());
        SkrillingIsNeverOfferedCards(scn);
        assertInZone(Zone.LOST_PILE, blaster);
    }

    @Test
    public void SkrillingCannotStealFromYourOwnCharacter() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var skrilling = scn.GetDSCard("skrilling");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, skrilling, stormtrooper, luke);
        scn.AttachCardsTo(stormtrooper, rifle);
        scn.PrepareLSDestiny(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(true);
        scn.DSChooseCard(stormtrooper);
        SkrillingIsNeverOfferedCards(scn);
        assertInZone(Zone.LOST_PILE, stormtrooper, rifle);
    }

    @Test
    public void SkrillingMayStealFromCharacterLostWithoutBeingForfeited() {
        var scn = GetScenario();
        //test1: the Disruptor Pistol makes the trooper lost during the weapons segment
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var skrilling = scn.GetDSCard("skrilling");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var disruptor = scn.GetDSCard("disruptor");
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, skrilling, stormtrooper, trooper);
        scn.AttachCardsTo(trooper, blaster);
        scn.AttachCardsTo(stormtrooper, disruptor);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(disruptor);
        scn.DSChooseCard(trooper);
        SkrillingIsOfferedCards(scn);
        assertInZone(Zone.LOST_PILE, trooper); //test1
        scn.DSUseCardAction(skrilling, "Blaster");
        scn.DSChooseCard(blaster);
        SkrillingIsNeverOfferedCards(scn);
        assertTrue(scn.IsAttachedTo(skrilling, blaster));
    }

    /** Dark Side plays Tusken Scavengers with two Tusken Raiders on table and draws a 1; the Used Pile holds three cards. */
    private void DSScavenges(VirtualTableScenario scn) {
        var skiff = scn.GetLSCard("skiff");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var scavengers = scn.GetDSCard("scavengers");
        var tusken = scn.GetDSCard("tusken");
        var tusken2 = scn.GetDSCard("tusken2");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tusken, tusken2);
        scn.MoveCardsToDSHand(scavengers);
        scn.MoveCardsToTopOfLSUsedPile(skiff, blaster, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(scavengers);
        scn.PassAllResponses();
    }

    @Test
    public void SkrillingMayStealCardsFoundWithTuskenScavengers() {
        var scn = GetScenario();
        //test1: vehicles and weapons go to your Used Pile
        //test2: other cards stay
        var skiff = scn.GetLSCard("skiff");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), skrilling);
        DSScavenges(scn);
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseYes();
        ContinueUntil(scn, () -> scn.LSDecisionAvailable("Choose Control action"));
        assertInZone(Zone.USED_PILE, skiff, blaster, luke); //test1
        assertEquals(scn.DS, skiff.getOwner());
        assertEquals(scn.DS, blaster.getOwner());
        assertEquals(scn.LS, luke.getOwner()); //test2
    }

    @Test
    public void SkrillingMayDeclineToStealCardsFoundWithTuskenScavengers() {
        var scn = GetScenario();
        var skiff = scn.GetLSCard("skiff");
        var blaster = scn.GetLSCard("blaster");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), skrilling);
        DSScavenges(scn);
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSChooseNo();
        ContinueUntil(scn, () -> scn.LSDecisionAvailable("Choose Control action"));
        assertInZone(Zone.LOST_PILE, skiff, blaster);
        assertEquals(scn.LS, skiff.getOwner());
    }

    @Test
    public void SkrillingMustBeOnTableToStealWithTuskenScavengers() {
        var scn = GetScenario();
        var skiff = scn.GetLSCard("skiff");
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        DSScavenges(scn);
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        ContinueUntil(scn, () -> scn.LSDecisionAvailable("Choose Control action"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, skiff, blaster);
        assertEquals(scn.LS, skiff.getOwner());
    }

    /** Passes responses, and lets the players put cards in piles in any order, until the condition holds. */
    private void ContinueUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            var player = scn.GetDecidingPlayer();
            if (scn.GetCurrentDecision().getText().startsWith("Choose card")) {
                var selectable = scn.GetADParamAsList(player, "selectable");
                int first = selectable == null ? 0 : selectable.indexOf("true");
                scn.PlayerDecided(player, scn.GetADParamAsList(player, "cardId").get(first));
            }
            else if (scn.GetCurrentDecision().getText().startsWith("Verify Used Pile")) {
                scn.PlayerPass(player);
            }
            else {
                assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
                scn.PlayerPass(player);
            }
        }
        assertTrue(condition.getAsBoolean());
    }
}
