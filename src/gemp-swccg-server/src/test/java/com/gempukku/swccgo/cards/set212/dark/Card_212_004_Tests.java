package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_212_004_Tests {
    protected VirtualTableScenario GetScenario(StartingSetup darkLocation) {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("slip", "212_4");
                    put("chamber", "5_166"); // Cloud City: Carbonite Chamber
                    put("casino", "7_269"); // Cloud City: Casino
                    put("tower", "200_126"); // Cloud City: Security Tower (no battleground)
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("crush", "109_9"); // Crush The Rebellion
                    put("grabber", "200_112"); // Something Special Planned For Them
                    put("arrest", "12_135"); // Imperial Arrest Order & Secret Plans
                    put("thereIsNoTry", "10_52"); // There Is No Try & Oppressive Enforcement
                    put("presence", "1_227"); // Presence Of The Force (not immune to Alter)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, darkLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DSStartingLocation("1_295")); // Tatooine: Mos Eisley (2 Dark Side Force icons)
    }

    @Test
    public void SlipSlidingAwayStatsAreCorrect() {
        /**
         * Title: Slip Sliding Away
         * Side: Dark
         * Type: Interrupt
         * Subtype: STARTING
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Cloud City, Virtual Set 12
         * Set: Virtual Set 12
         * Lore: Luke got the shaft.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("slip").getBlueprint();

        assertEquals("Slip Sliding Away", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Luke got the shaft.", card.getLore());
        assertEquals(ExpansionSet.SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_12);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario StartFrom(String location) {
        var scn = GetScenario(StartingSetup.DSStartingLocation(location));
        scn.StartGame();
        return scn;
    }

    private void PlaySlip(VirtualTableScenario scn) {
        scn.DSExpectDecision("starting interrupt");
        scn.DSChooseCard(scn.GetDSCard("slip"));
        PassUntil(scn, () -> DSMayChoose(scn, scn.GetDSCard("chamber")));
    }

    private void ChooseChamber(VirtualTableScenario scn) {
        scn.DSChooseCard(scn.GetDSCard("chamber"));
        scn.PassAllResponses();
        if (scn.GetDSCard("chamber").getZone() != Zone.LOCATIONS) {
            scn.DSChoose("Left");
            scn.PassAllResponses();
        }
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("chamber"));
    }

    @Test
    public void SlipSlidingAwayDeploysOnlyCloudCityBattlegroundSite() {
        //test1: a Cloud City site that is no battleground; test2: another battleground site
        var scn = StartFrom("1_295");
        PlaySlip(scn);
        assertTrue(DSMayChoose(scn, scn.GetDSCard("casino")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("tower"))); //test1
        assertFalse(DSMayChoose(scn, scn.GetDSCard("cantina"))); //test2
        ChooseChamber(scn);
    }

    @Test
    public void SlipSlidingAwayThenDeploysThreeFreeEffectsAlwaysImmuneToAlter() {
        //test1: an Effect that is not immune to Alter; test2: no more than three; test3: the Interrupt goes to Lost Pile
        var scn = StartFrom("1_295");
        PlaySlip(scn);
        ChooseChamber(scn);
        PassUntil(scn, () -> DSMayChoose(scn, scn.GetDSCard("crush")));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("thereIsNoTry")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("presence"))); //test1
        for (String effect : List.of("crush", "grabber", "arrest")) {
            PassUntil(scn, () -> DSMayChoose(scn, scn.GetDSCard(effect)));
            scn.DSChooseCard(scn.GetDSCard(effect));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(effect));
        }
        assertFalse(DSMayChoose(scn, scn.GetDSCard("thereIsNoTry"))); //test2
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("presence").getZone().isInPlay());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("slip")); //test3
    }

    private void DeploysNoEffectsFrom(String location) {
        var scn = StartFrom(location);
        PlaySlip(scn);
        ChooseChamber(scn);
        scn.SkipToPhase(Phase.CONTROL);
        for (String effect : List.of("crush", "grabber", "arrest", "thereIsNoTry"))
            assertFalse(scn.GetDSCard(effect).getZone() == Zone.SIDE_OF_TABLE);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("slip"));
    }

    @Test
    public void SlipSlidingAwayDeploysNoEffectsIfYourImperialSquareOnTable() {
        DeploysNoEffectsFrom("7_278"); // Coruscant: Imperial Square
    }

    @Test
    public void SlipSlidingAwayDeploysNoEffectsIfYourPalaceSiteOnTable() {
        DeploysNoEffectsFrom("6_162"); // Jabba's Palace: Audience Chamber
        DeploysNoEffectsFrom("12_172"); // Naboo: Theed Palace Courtyard
    }

    @Test
    public void SlipSlidingAwayMayNotBePlayedUnlessYourSiteHasExactlyTwoDarkSideIcons() {
        //test1: a site with one; test2: a system; test3: a site with two
        assertFalse(StartFrom("12_176").DSDecisionAvailable("starting interrupt")); //test1: Tatooine: Marketplace
        assertFalse(StartFrom("1_282").DSDecisionAvailable("starting interrupt")); //test2: Dantooine
        assertTrue(StartFrom("1_295").DSDecisionAvailable("starting interrupt")); //test3
    }

    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.DS, card);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
