package com.gempukku.swccgo.cards.set15;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * The original 2001 Reflections Gold playtest cards that play differently from the remastered (bare) card. Expected
 * values are read from the scans (RG-C1-*.jpg on wiki.swccg.com). The other 300 originals are alias ids
 * (ReflectionsGoldOriginalFormatTests).
 */
public class ReflectionsGoldOriginalsTests {
    private static SwccgCardBlueprint card(String id) {
        return VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(id);
    }

    private static VirtualTableScenario scenario(Map<String, String> light, Map<String, String> dark) {
        return new VirtualTableScenario(new HashMap<>(light), new HashMap<>(dark));
    }

    /** The original prints everything as the bare card except what the caller checks itself. */
    private static SwccgCardBlueprint sameExcept(String bareId, String... different) {
        SwccgCardBlueprint bare = card(bareId);
        SwccgCardBlueprint original = card(bareId + "o");
        List<String> skip = List.of(different);
        assertEquals("Printed", original.getTextState().label());
        assertEquals(bareId, original.getTextState().currentId());
        assertEquals(LocalDate.of(2001, 12, 12), original.getTextState().printedOn());
        assertEquals(bare.getTitles(), original.getTitles());
        assertEquals(bare.getPersonas(), original.getPersonas());
        assertEquals(bare.getLore(), original.getLore());
        if (!skip.contains("gameText")) assertEquals(bare.getGameText(), original.getGameText());
        if (!skip.contains("destiny")) assertEquals(bare.getDestiny(), original.getDestiny());
        if (!skip.contains("credits")) assertEquals(bare.getCredits(), original.getCredits());
        if (!skip.contains("subtype")) assertEquals(bare.getCardSubtype(), original.getCardSubtype());
        if (!skip.contains("uniqueness")) assertEquals(bare.getUniqueness(), original.getUniqueness());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), bare.getIconCount(icon), original.getIconCount(icon));
        for (Keyword keyword : Keyword.values())
            assertEquals(keyword.name(), bare.hasKeyword(keyword), original.hasKeyword(keyword));
        return original;
    }

    // ---- 15_2o Anakin Skywalker

    @Test
    public void AnakinSkywalkerOriginalHasPowerThree() {
        var original = sameExcept("15_2");
        assertEquals(3f, original.getPower(), 0.001f);
        assertEquals(1f, card("15_2").getPower(), 0.001f);
        assertEquals(4f, original.getAbility(), 0.001f);
        assertEquals(3f, original.getDeployCost(), 0.001f);
        assertEquals(6f, original.getForfeit(), 0.001f);

        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(Map.of("anakin", printed ? "15_2o" : "15_2"), Map.of());
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("anakin"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(printed ? 3f : 1f, scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), site, scn.LS, false, false), 0.001f);
        }
    }

    // ---- 15_62o Armed And Dangerous & Ambush

    private static final Map<String, String> AMBUSH = Map.of("combo", "15_62o", "bare", "15_62", "han", "1_11", "gun", "1_154", "luke", "1_19");

    /** Stops where Light may answer the just-initiated battle. */
    private static void battleJustInitiated(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl response, String text) {
        scn.LSInitiateBattle(site);
        for (int i = 0; i < 24; i++) {
            if (scn.LSGetDecision() != null && scn.LSCardPlayAvailable(response, text)) return;
            if (scn.LSGetDecision() != null) scn.LSPass(); else if (scn.DSGetDecision() != null) scn.DSPass();
        }
    }

    @Test
    public void ArmedAndDangerousAndAmbushOriginalText() {
        var original = sameExcept("15_62", "gameText");
        assertEquals("During your turn, target a site where your total power is more than double opponent's total power. Unless opponent has a Dark Jedi or character weapon there, place each opponent character, vehicle and starship there (and cards on them) in owner's Used Pile. OR If a battle or duel was just initiated at a site, deploy a matching character weapon from Reserve Deck; reshuffle.", original.getGameText());
        assertEquals(card("15_62").getTitleComponents(), original.getTitleComponents());
    }

    /** May Light choose this card in the pile being searched (cards that may not be chosen are shown too)? */
    private static boolean choosable(VirtualTableScenario scn, PhysicalCardImpl card) {
        var parameters = scn.LSGetDecision().getDecisionParameters();
        int index = List.of(parameters.get("blueprintId")).indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(parameters.get("selectable")[index]);
    }

    private void ambushWeapon(boolean hanInBattle, boolean noForce) {
        var scn = scenario(AMBUSH, Map.of("vader", "1_168"));
        var combo = scn.GetLSCard("combo"); var han = scn.GetLSCard("han"); var gun = scn.GetLSCard("gun");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToHand(combo);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(hanInBattle ? site : scn.GetLSStartingLocation(), han);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(gun);
        battleJustInitiated(scn, site, combo, "Deploy matching");
        if (noForce)
            scn.MoveCardsToTopOfLSUsedPile(scn.GetLSForcePile().toArray(new PhysicalCardImpl[0]));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(combo, "from Reserve Deck");
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        if (noForce) {
            assertFalse("the weapon is not free", choosable(scn, gun));
            return;
        }
        scn.LSChooseCard(gun);
        scn.PassAllResponses();
        assertEquals(han, gun.getAttachedTo());
        // Han's Heavy Blaster Pistol: "Use 1 Force to deploy on Han"
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSLostPile().contains(combo));
    }

    @Test
    public void ArmedAndDangerousAndAmbushOriginalWeaponDeploysForItsCost() { ambushWeapon(true, false); }

    @Test
    public void ArmedAndDangerousAndAmbushOriginalWeaponCannotDeployWithoutForce() { ambushWeapon(true, true); }

    @Test
    public void ArmedAndDangerousAndAmbushOriginalWeaponMayGoOnACharacterOutsideTheBattle() { ambushWeapon(false, false); }

    @Test
    public void ArmedAndDangerousAndAmbushOriginalDoesNotDeployAWeaponFromHand() {
        var scn = scenario(AMBUSH, Map.of("vader", "1_168"));
        var combo = scn.GetLSCard("combo"); var bare = scn.GetLSCard("bare");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToHand(combo, bare, scn.GetLSCard("gun"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        battleJustInitiated(scn, site, bare, "from hand");
        assertTrue(scn.LSCardPlayAvailable(bare, "from hand"));
        assertTrue(scn.LSCardPlayAvailable(combo, "from Reserve Deck"));
        assertFalse(scn.LSCardPlayAvailable(combo, "from hand"));
    }

    // ---- 15_72o Corellian Retort & Fly Casual, 15_133o Speak With The Jedi Council & Vote Now! (Used Interrupts)

    @Test
    public void CorellianRetortAndFlyCasualOriginalIsAUsedInterrupt() {
        assertEquals(CardSubtype.USED, sameExcept("15_72", "subtype").getCardSubtype());
        assertEquals(CardSubtype.USED_OR_LOST, card("15_72").getCardSubtype());
    }

    @Test
    public void CorellianRetortAndFlyCasualOriginalAddsBattleDestinyAndGoesToUsedPile() {
        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(Map.of("combo", printed ? "15_72o" : "15_72", "han", "1_11", "luke", "1_19"), Map.of("enemy", "5_91"));
            var combo = scn.GetLSCard("combo"); var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToHand(combo);
            scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard("enemy"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            int before = scn.GetLSBattleDestinyCount();
            scn.LSPlayCard(combo, "Add one");
            scn.PassAllResponses();
            assertEquals(before + 1, scn.GetLSBattleDestinyCount());
            assertInPile(scn, combo, printed);
        }
    }

    @Test
    public void CorellianRetortAndFlyCasualOriginalTakesTantiveIVIntoHandAndGoesToUsedPile() {
        var scn = scenario(Map.of("combo", "15_72o", "tantive", "2_73", "fury", "5_36"), Map.of());
        var combo = scn.GetLSCard("combo"); var ship = scn.GetLSCard("tantive");
        scn.StartGame();
        scn.MoveCardsToHand(combo);
        scn.MoveCardsToBottomOfLSReserveDeck(ship);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(combo, "Take card");
        scn.PassAllResponses();
        // Only Fly Casual's cards: Corellian Retort's own Captive Fury / Captive Pursuit search is not on this card
        assertFalse(choosable(scn, scn.GetLSCard("fury")));
        assertTrue(choosable(scn, ship));
        scn.LSChooseCard(ship);
        scn.PassAllResponses();
        assertTrue(scn.GetLSHand().contains(ship));
        assertInPile(scn, combo, true);
    }

    @Test
    public void SpeakWithTheJediCouncilAndVoteNowOriginalIsAUsedInterrupt() {
        assertEquals(CardSubtype.USED, sameExcept("15_133", "subtype").getCardSubtype());
        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(Map.of("combo", printed ? "15_133o" : "15_133", "chamber", "12_76", "yoda", "12_35"), Map.of());
            var combo = scn.GetLSCard("combo"); var chamber = scn.GetLSCard("chamber"); var yoda = scn.GetLSCard("yoda");
            scn.StartGame();
            scn.MoveLocationToTable(chamber);
            scn.MoveCardsToHand(combo);
            scn.MoveCardsToBottomOfLSReserveDeck(yoda);
            scn.EnsureLSForcePile(9);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.LSPlayCard(combo, "Deploy a Jedi Council member");
            scn.PassAllResponses();
            scn.LSChooseCard(yoda);
            scn.PassAllResponses();
            assertEquals(chamber, yoda.getAtLocation());
            assertInPile(scn, combo, printed);
        }
    }

    private static void assertInPile(VirtualTableScenario scn, PhysicalCardImpl card, boolean used) {
        assertEquals(used, scn.GetLSUsedPile().contains(card));
        assertEquals(!used, scn.GetLSLostPile().contains(card));
    }

    // ---- 15_82o Gift Of The Mentor & Skywalkers, 15_150o Were You Looking For Me? & I Know (uniqueness)

    /** A battle where {@code first} was just played: may {@code second} be played too? */
    private static boolean secondPlayable(String first, String second) {
        var scn = scenario(Map.of("first", first, "second", second, "luke", "1_19", "leia", "1_17", "han", "1_11"), Map.of());
        var site = scn.GetLSStartingLocation();
        var one = scn.GetLSCard("first"); var two = scn.GetLSCard("second");
        scn.StartGame();
        scn.MoveCardsToHand(one, two);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.LSCardPlayAvailable(one));
        assertTrue(scn.LSCardPlayAvailable(two));
        int before = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(one, first.startsWith("15_82") ? "Add 2" : "Add two");
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetLSBattleDestinyCount());
        if (scn.LSGetDecision() == null) scn.DSPass();
        return scn.LSCardPlayAvailable(two);
    }

    @Test
    public void GiftOfTheMentorAndSkywalkersOriginalIsUnrestricted() {
        var original = sameExcept("15_82", "uniqueness");
        assertEquals(Uniqueness.UNRESTRICTED, original.getUniqueness());
        assertEquals("same titles as the bare card", card("15_82").getTitleComponents(), original.getTitleComponents());
        assertFalse(GameUtils.getCardLink("15_82o", original, null).contains("•"));
        assertTrue(secondPlayable("15_82o", "15_82o"));
        assertFalse("the remastered card is unique", secondPlayable("15_82", "15_82"));
        assertFalse("a unique copy still counts the original", secondPlayable("15_82o", "15_82"));
    }

    @Test
    public void WereYouLookingForMeAndIKnowOriginalHasOnlyIKnowUnique() {
        var original = sameExcept("15_150", "gameText");
        assertTrue(original.getGameText(), original.getGameText().contains("you may 'react' by deploy there (for free)"));
        assertEquals(card("15_150").getTitleComponents(), original.getTitleComponents());
        String link = GameUtils.getCardLink("15_150o", original, null);
        assertTrue(link, link.contains(">Were You Looking For Me? & •I Know"));
        assertFalse("I Know is unique", secondPlayable("15_150o", "15_150o"));

        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(Map.of("combo", printed ? "15_150o" : "15_150"), Map.of());
            scn.StartGame();
            var querying = scn.game().getModifiersQuerying();
            var titles = scn.GetLSCard("combo").getTitleComponents();
            assertEquals(printed ? Uniqueness.UNRESTRICTED : Uniqueness.UNIQUE,
                    querying.getComponentUniqueness(scn.gameState(), scn.GetLSCard("combo"), titles.get(0)));
            assertEquals(Uniqueness.UNIQUE,
                    querying.getComponentUniqueness(scn.gameState(), scn.GetLSCard("combo"), titles.get(1)));
        }
    }

    // ---- 15_116o Old Smoothies

    @Test
    public void OldSmoothiesOriginalHasDestinyThree() {
        var original = sameExcept("15_116", "destiny");
        assertEquals(3f, original.getDestiny(), 0.001f);
        assertEquals(3f, original.getAlternateDestiny(), 0.001f);
        assertEquals(4f, card("15_116").getDestiny(), 0.001f);

        // Drawn for battle destiny, it adds 3
        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(Map.of("smoothies", printed ? "15_116o" : "15_116", "luke", "1_19", "han", "1_11"), Map.of());
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSFiller(1));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("smoothies"));
            scn.SkipToEndOfPowerSegment(true);
            int total = 0;
            for (int i = 0; i < 12 && scn.IsActiveBattle() && total == 0; i++) {
                if (scn.LSGetDecision() != null) scn.LSPass(); else if (scn.DSGetDecision() != null) scn.DSPass();
                if (scn.IsActiveBattle()) total = scn.GetLSTotalDestiny();
            }
            assertEquals(printed ? 3 : 4, total);
        }
    }

    // ---- 15_136o Strike Blocked

    @Test
    public void StrikeBlockedOriginalCostsOneCredit() {
        assertEquals(1, sameExcept("15_136", "credits").getCredits());
        assertEquals(3, card("15_136").getCredits());

        var scn = new VirtualTableScenario(new HashMap<>(Map.of("original", "15_136o", "remastered", "15_136")), new HashMap<>(), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.gameState().setStartingCredits(1);
        scn.StartGame(false);
        scn.LSExpectDecision("Choose opening-hand cards costing at most 1 credits");
        assertArrayEquals(new String[]{"15_136o"}, scn.LSGetDecision().getDecisionParameters().get("blueprintId"));
        scn.LSDecided("temp0");
        assertEquals(Zone.HAND, scn.GetLSCard("original").getZone());
    }

    // ---- 15_162o Governer Tarkin

    @Test
    public void GovernerTarkinOriginalKeepsTheMisprintedTitleAndIsTheSameCard() {
        var original = sameExcept("15_162");
        assertEquals("Governer Tarkin", original.getDisplayTitle());
        assertEquals("Governor Tarkin", original.getTitle());
        assertEquals("Governer Tarkin [Printed]", GameUtils.getFullName(original));

        var scn = scenario(Map.of(), Map.of("printed", "15_162o", "remastered", "15_162"));
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("remastered"));
        scn.EnsureDSForcePile(9);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("remastered")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("printed"));
        scn.DSPass();
        scn.LSPass();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("remastered")));
    }

    // ---- 15_309o Star Destroyer Executor

    @Test
    public void StarDestroyerExecutorOriginalHasLandspeedAndNoHyperspeed() {
        var original = sameExcept("15_309");
        assertFalse(original.hasHyperspeedAttribute());
        assertTrue(original.hasLandspeedAttribute());
        assertEquals(2f, original.getLandspeed(), 0.001f);
        assertEquals(2f, card("15_309").getHyperspeed(), 0.001f);
        assertFalse(card("15_309").hasLandspeedAttribute());
        assertEquals(9f, original.getPower(), 0.001f);
        assertEquals(12f, original.getArmor(), 0.001f);
        assertEquals(9f, original.getDeployCost(), 0.001f);
        assertEquals(12f, original.getForfeit(), 0.001f);
        assertEquals(card("15_309").getModelTypes(), original.getModelTypes());

        for (boolean printed : new boolean[]{true, false}) {
            var scn = scenario(Map.of(), Map.of("executor", printed ? "15_309o" : "15_309", "pilot", "1_168", "droid", "1_192", "from", "1_289", "to", "1_288"));
            var executor = scn.GetDSCard("executor"); var from = scn.GetDSCard("from"); var to = scn.GetDSCard("to");
            scn.StartGame();
            scn.MoveLocationToTable(from);
            scn.MoveLocationToTable(to);
            scn.MoveCardsToLocation(from, executor);
            scn.BoardAsPilot(executor, scn.GetDSCard("pilot"));
            scn.BoardAsPassenger(executor, scn.GetDSCard("droid"));
            scn.EnsureDSForcePile(5);
            scn.SkipToDSTurn(Phase.MOVE);
            assertEquals(!printed, scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), executor) > 0);
            assertEquals(!printed, scn.DSCardActionAvailable(executor, "hyperspeed"));
        }
    }

    // ---- bare cards whose printed values were wrong

    @Test
    public void ClingingToTheEdgeIsTitledAsPrinted() {
        assertEquals("Clinging To The Edge", card("15_71").getTitle());
        assertEquals("Clinging To The Edge", card("15_71o").getTitle());
    }

    @Test
    public void PrintedCreditsMatchTheCoinsOnBothPrintings() {
        Map.of("15_78", 2, "15_90", 2, "15_98", 2, "15_102", 3, "15_135", 2, "15_284", 3, "15_292", 2, "15_299", 3, "15_307", 3)
                .forEach((id, coins) -> {
                    assertEquals(id, coins.intValue(), card(id).getCredits());
                    assertEquals(id, coins.intValue(), card(id + "o").getCredits());
                });
    }
}
