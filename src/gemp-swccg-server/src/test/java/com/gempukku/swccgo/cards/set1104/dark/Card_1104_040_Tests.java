package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import com.gempukku.swccgo.logic.modifiers.CancelOpponentsForceDrainBonusesModifier;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1104_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("occupation", "1104_40");
                }},
                10, 10,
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
    public void ImperialOccupationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("occupation").getBlueprint();

        assertEquals("Imperial Occupation", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.OBJECTIVE);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario GarrisonScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("occupation", "1104_40");
                    put("garrison", "104_7");
                    put("walker", "3_157");
                    put("veers", "3_87");
                    put("ice", "3_148");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                OccupationIsTheStartingCard,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Imperial Occupation in the deck is tried as the starting card; its pregame deploys find nothing (verify the
     * Reserve Deck) and it leaves play. The tests put it on table themselves.
     */
    private static final StartingSetup OccupationIsTheStartingCard = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 20 && scn.GetCurrentDecision() != null
                    && scn.GetCurrentDecision().getText().startsWith("Verify "); i++)
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
    };

    /** Walker Garrison is played with Veers at an exterior Hoth site to take an AT-AT. */
    private void PlayWalkerGarrison(VirtualTableScenario scn, boolean flipped) {
        var occupation = scn.GetDSCard("occupation");
        var garrison = scn.GetDSCard("garrison");
        var walker = scn.GetDSCard("walker");
        scn.StartGame();
        occupation.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToDSSideOfTable(occupation);
        if (flipped)
            scn.gameState().flipCard(scn.game(), occupation, true);
        assertEquals(flipped, occupation.isFlipped());
        scn.MoveLocationToTable(scn.GetDSCard("ice"));
        scn.MoveCardsToLocation(scn.GetDSCard("ice"), scn.GetDSCard("veers"));
        scn.MoveCardsToDSHand(garrison);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToTopOfDSReserveDeck(walker);
        assertEquals(flipped ? CardSubtype.OUT_OF_PLAY : CardSubtype.LOST,
                scn.game().getModifiersQuerying().getInterruptType(scn.gameState(), garrison));
        assertEquals(flipped, scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), garrison, Title.Sense));
        assertTrue(scn.DSCardPlayAvailable(garrison, "Take an AT-AT"));
        scn.DSPlayCard(garrison, "Take an AT-AT");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose Force to lose"))
            scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(walker));
    }

    @Test
    public void ImperialControlMakesWalkerGarrisonAnOutOfPlayInterrupt() {
        // Back side: "Walker Garrison is an Out Of Play Interrupt": placed out of play when completed, not lost.
        var scn = GarrisonScenario();
        var garrison = scn.GetDSCard("garrison");
        PlayWalkerGarrison(scn, true);
        assertEquals(Zone.OUT_OF_PLAY, garrison.getZone());
    }

    @Test
    public void ImperialOccupationFrontLeavesWalkerGarrisonALostInterrupt() {
        var scn = GarrisonScenario();
        var garrison = scn.GetDSCard("garrison");
        PlayWalkerGarrison(scn, false);
        assertTrue(scn.GetDSLostPile().contains(garrison));
    }

    private static final String TAKE = "Take card into hand from Reserve Deck";
    /** Deploys the Objective, then takes each card its text names, if "decree" is wanted that too. */
    private static final StartingSetup OccupationStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("objective", "1104_40"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int step = 0; step < 12; step++) {
                if (scn.DSDecisionAvailable("On which side")) {
                    scn.DSChoose("Left");
                    continue;
                }
                var next = List.of("objective", "hoth", "ice", "generators", "decree").stream()
                        .map(scn::GetDSCard).filter(scn::DSHasCardChoiceAvailable).findFirst();
                if (next.isEmpty())
                    break;
                scn.DSChooseCard(next.get());
            }
        }
    };

    private VirtualTableScenario ObjectiveScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("momaw", "1_20");
                    put("revolution", "1_62");
                    put("ship", "1_140");
                }},
                new HashMap<>() {{
                    put("hoth", "3_143");
                    put("ice", "3_148");
                    put("generators", "1282_8");
                    put("decree", "5_120");
                    put("ridge", "3_149");
                    put("perimeter", "3_144");
                    put("walker", "3_157");
                    put("walkerV", "1104_28");
                    put("cannon", "3_158");
                    put("finder", "3_95");
                    put("squadron", "3_100");
                    put("epic", "209_45");
                    put("epicPlain", "2_142");
                    put("landing", "11_77");
                    put("baseOccupation", "7_237");
                    put("claw", "13_60");
                    put("veers", "3_87");
                    put("vader", "1_168");
                    put("barrier", "1_249");
                    put("tie", "1_304");
                    put("destroyer", "1_301");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                OccupationStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void blowAwayGenerators(VirtualTableScenario scn) {
        var source = scn.GetLSStartingLocation();
        var action = new TopLevelGameTextAction(source, scn.DS, source.getCardId());
        action.appendEffect(new BlowAwayEffect(action, scn.GetDSCard("generators")));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    private float costAt(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site,
                false, null, false, 0, null, false);
    }

    private boolean selectable(VirtualTableScenario scn, PhysicalCardImpl card) {
        int i = scn.DSGetADParamAsList("blueprintId").indexOf(card.getBlueprintId(true));
        return i >= 0 && scn.DSGetADParamAsList("selectable").get(i).equals("true");
    }

    @Test
    public void ImperialOccupationDeploysHothIcePlainsGeneratorsAndDecree() {
        var scn = ObjectiveScenario();
        scn.StartGame();
        for (String key : List.of("hoth", "ice", "generators"))
            assertEquals(Zone.LOCATIONS, scn.GetDSCard(key).getZone());
        assertTrue(scn.GetDSCard("decree").getZone().isInPlay());
        assertFalse(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void ImperialOccupationBothSidesMakeWalkersCheaperAndTheRebelCostToHothSitesTurns() {
        var scn = ObjectiveScenario();
        var walker = scn.GetDSCard("walker");
        var luke = scn.GetLSCard("luke");
        var momaw = scn.GetLSCard("momaw");
        scn.StartGame();
        var ice = scn.GetDSCard("ice");
        var city = scn.GetLSStartingLocation();
        for (boolean back : List.of(false, true)) {
            if (back)
                blowAwayGenerators(scn);
            assertEquals(walker.getBlueprint().getDeployCost() - 1, costAt(scn, walker, ice), scn.epsilon);
            assertEquals(luke.getBlueprint().getDeployCost() + (back ? 1 : -1), costAt(scn, luke, ice), scn.epsilon);
            assertEquals(luke.getBlueprint().getDeployCost(), costAt(scn, luke, city), scn.epsilon);
            assertEquals(momaw.getBlueprint().getDeployCost(), costAt(scn, momaw, ice), scn.epsilon);
        }
    }

    @Test
    public void ImperialOccupationWalkersMoveForFreeOnlyWhileFrontIsUp() {
        for (boolean back : List.of(false, true)) {
            var scn = ObjectiveScenario();
            var walker = scn.GetDSCard("walker");
            var ridge = scn.GetDSCard("ridge");
            scn.StartGame();
            scn.MoveLocationToTable(ridge);
            scn.MoveLocationToTable(scn.GetDSCard("perimeter"));
            scn.MoveCardsToLocation(ridge, walker);
            scn.BoardAsPilot(walker, scn.GetDSCard("veers"));
            if (back)
                blowAwayGenerators(scn);
            else
                scn.SkipToDSTurn(Phase.CONTROL);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(back ? 1 : 0, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), walker, ridge, scn.GetDSCard("perimeter"), false, 0), scn.epsilon);
        }
    }

    @Test
    public void ImperialOccupationKeepsColoClawFishAndRevolutionOutOfPlayOnBothSides() {
        for (boolean back : List.of(false, true)) {
            var scn = ObjectiveScenario();
            var claw = scn.GetDSCard("claw");
            var revolution = scn.GetLSCard("revolution");
            scn.StartGame();
            scn.MoveCardsToDSHand(claw, scn.GetDSCard("vader"));
            scn.MoveCardsToLSHand(revolution);
            if (back)
                blowAwayGenerators(scn);
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.EnsureDSForcePile(8);
            assertFalse(scn.DSCardPlayAvailable(claw));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(8);
            scn.LSDeployCard(revolution);
            if (scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()))
                scn.LSChooseCard(scn.GetLSStartingLocation());
            scn.PassAllResponses();
            assertTrue(scn.GetLSLostPile().contains(revolution));
            assertEquals(back, scn.GetDSCard("objective").isFlipped());
        }
    }

    @Test
    public void ImperialOccupationStopsForceLossToYouMayStartYourLandingOnlyWhileFrontIsUp() {
        for (boolean back : List.of(false, true)) {
            var scn = ObjectiveScenario();
            var walker = scn.GetDSCard("walker");
            var landing = scn.GetDSCard("landing");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(landing);
            scn.MoveCardsToLocation(scn.GetDSCard("ice"), walker);
            scn.BoardAsPilot(walker, scn.GetDSCard("veers"));
            if (back)
                blowAwayGenerators(scn);
            else
                scn.SkipToDSTurn(Phase.CONTROL);
            int before = scn.GetLSLostPileCount();
            if (scn.DSGetDecision() == null)
                scn.LSPass();
            assertTrue(scn.DSCardActionAvailable(landing));
            scn.DSUseCardAction(landing);
            scn.PassAllResponses();
            if (back)
                scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertEquals(before + (back ? 1 : 0), scn.GetLSLostPileCount());
        }
    }

    @Test
    public void ImperialOccupationTakesOneListedCardDuringControlPhase() {
        var scn = ObjectiveScenario();
        var objective = scn.GetDSCard("objective");
        var listed = List.of("walkerV", "cannon", "finder", "squadron", "epic");
        var others = List.of("walker", "epicPlain", "landing", "tie");
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        for (String key : listed)
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(key));
        for (String key : others)
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(key));
        scn.DSUseCardAction(objective, TAKE);
        scn.PassAllResponses();
        for (String key : listed)
            assertTrue(selectable(scn, scn.GetDSCard(key)));
        for (String key : others)
            assertFalse(selectable(scn, scn.GetDSCard(key)));
        scn.DSChooseCard(scn.GetDSCard("squadron"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(scn.GetDSCard("squadron")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, TAKE));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(objective, TAKE));
    }

    @Test
    public void ImperialControlCancelsRebelBaseOccupationOnlyWhileUp() {
        for (boolean back : List.of(false, true)) {
            var scn = ObjectiveScenario();
            var occupation = scn.GetDSCard("baseOccupation");
            scn.StartGame();
            if (back)
                blowAwayGenerators(scn);
            else
                scn.SkipToDSTurn(Phase.CONTROL);
            scn.AttachCardsTo(scn.GetDSCard("hoth"), occupation);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(back, scn.GetDSLostPile().contains(occupation));
        }
    }

    @Test
    public void ImperialControlAddsOneToYourTotalBattleDestinyForEachImperialAtHoth() {
        var scn = ObjectiveScenario();
        var hoth = scn.GetDSCard("hoth");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        blowAwayGenerators(scn);
        scn.MoveCardsToLocation(hoth, destroyer, scn.GetLSCard("ship"));
        scn.BoardAsPilot(destroyer, scn.GetDSCard("vader"), scn.GetDSCard("veers"));
        scn.MoveCardsToLocation(scn.GetDSCard("ice"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(hoth);
        scn.PassAllResponses();
        var mods = scn.game().getModifiersQuerying();
        assertEquals(7, mods.getTotalBattleDestiny(scn.gameState(), scn.DS, 5), scn.epsilon);
        assertEquals(5, mods.getTotalBattleDestiny(scn.gameState(), scn.LS, 5), scn.epsilon);
    }

    @Test
    public void ImperialControlProtectsForceDrainBonusesUnlessOpponentControlsAHothLocation() {
        var scn = ObjectiveScenario();
        var ice = scn.GetDSCard("ice");
        var trooper = scn.GetLSCard("trooper");
        var veers = scn.GetDSCard("veers");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        scn.MoveCardsToLocation(ice, veers);
        scn.ApplyAdHocModifier(new CancelOpponentsForceDrainBonusesModifier(trooper, Filters.any));
        var mods = scn.game().getModifiersQuerying();
        assertTrue(mods.isForceDrainModifierCanceled(scn.gameState(), ice, veers, scn.DS, scn.DS, 1));
        blowAwayGenerators(scn);
        assertFalse(mods.isForceDrainModifierCanceled(scn.gameState(), ice, veers, scn.DS, scn.DS, 1));
        scn.MoveCardsToLocation(ice, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), veers);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(mods.isForceDrainModifierCanceled(scn.gameState(), ice, veers, scn.DS, scn.DS, 1));
    }

    @Test
    public void ImperialControlTakesALostCardWhenYouDeployAnAtAtOncePerTurn() {
        for (boolean take : List.of(true, false)) {
            var scn = ObjectiveScenario();
            var objective = scn.GetDSCard("objective");
            var vader = scn.GetDSCard("vader");
            var ice = scn.GetDSCard("ice");
            String text = "Take a card into hand from Lost Pile";
            scn.StartGame();
            scn.MoveCardsToDSHand(scn.GetDSCard("walker"), scn.GetDSCard("walkerV"));
            blowAwayGenerators(scn);
            scn.MoveCardsToLocation(ice, scn.GetDSCard("veers"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.EnsureDSForcePile(20);
            scn.MoveCardsToTopOfDSLostPile(vader, scn.GetDSCard("barrier"), scn.GetDSCard("tie"));
            for (String key : List.of("walker", "walkerV")) {
                scn.DSDeployCard(scn.GetDSCard(key));
                for (int i = 0; i < 4 && scn.DSHasCardChoiceAvailable(ice); i++)
                    scn.DSChooseCard(ice);
                boolean offered = false;
                while (!scn.AwaitingLSDeployPhaseActions()) {
                    if (scn.DSGetDecision() != null && scn.DSCardActionAvailable(objective, text)) {
                        offered = true;
                        if (take) {
                            scn.DSUseCardAction(objective, text);
                            scn.PassAllResponses();
                            assertTrue(selectable(scn, vader));
                            assertFalse(selectable(scn, scn.GetDSCard("barrier")));
                            scn.DSChooseCard(vader);
                            scn.PassAllResponses();
                            continue;
                        }
                    }
                    scn.PlayerPass(scn.GetDecidingPlayer());
                }
                assertEquals(key.equals("walker") || !take, offered);
                assertEquals(take, scn.GetDSHand().contains(vader));
                scn.LSPass();
            }
        }
    }

    @Test
    public void ImperialControlDeploysOneMarkerSitePerDeployPhase() {
        var scn = ObjectiveScenario();
        var objective = scn.GetDSCard("objective");
        var ridge = scn.GetDSCard("ridge");
        String text = "Deploy a marker site";
        scn.StartGame();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(objective, text));
        scn.SkipToLSTurn();
        blowAwayGenerators(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(ridge);
        scn.DSUseCardAction(objective, text);
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(ridge))
            scn.DSChooseCard(ridge);
        if (scn.DSDecisionAvailable("On which side"))
            scn.DSChoose("Left");
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, ridge.getZone());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, text));
    }
}
