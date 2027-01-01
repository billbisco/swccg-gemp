package com.gempukku.swccgo.cards.set1114.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_021_Tests {
    private static final String TAKE = "Take Rise, My Friend into hand";

    private static final StartingSetup BringHimBeforeMe = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("bhbm", "9_151", "throne", "9_147", "insignificant", "9_127", "destiny", "9_134"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (String key : List.of("bhbm", "throne", "insignificant", "destiny")) {
            }
        }
    };

    private VirtualTableScenario GetScenario(StartingSetup darkStart) {
        return new VirtualTableScenario(
                new HashMap<>(Map.of("luke", "1_19", "han", "1_11", "cantina", "1_128")),
                new HashMap<>(Map.of("comlink", "1114_21", "rise", "9_140", "vader", "1_168", "emperor", "9_109", "trooper", "1_194",
                        "trooper2", "1_194", "alien", "1_171", "warroom", "1_287")),
                20, 20, StartingSetup.DefaultLSGroundLocation, darkStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ComlinkStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        var card = scn.GetDSCard("comlink").getBlueprint();
        assertEquals("Comlink", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Hand-held communication device. Military comlinks have scrambling and variable frequency programming for secure communication during battles or emergencies.", card.getLore());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.DEVICE)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.DEVICE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.DEPLOYS_ON_CHARACTERS)));
    }

    @Test
    public void ComlinkDeploysOnlyOnAnImperial() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        var comlink = scn.GetDSCard("comlink");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, scn.GetDSCard("trooper2"), scn.GetDSCard("alien"));
        scn.MoveCardsToDSHand(comlink);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(comlink);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("alien")));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, comlink));
    }

    /** Dark, with Comlink on the bearer, must lose Force and takes the top card of Reserve Deck first. */
    private VirtualTableScenario LoseForce(String bearer, boolean battleground, String topCard, int amount) {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        var card = scn.GetDSCard(bearer);
        // Death Star: War Room has no Light Side Force icon, so it is not a battleground.
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveCardsToLocation(battleground ? scn.GetDSStartingLocation() : scn.GetDSCard("warroom"), card);
        scn.AttachCardsTo(card, scn.GetDSCard("comlink"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(topCard));
        scn.DSExecuteAdHocEffect(card, new LoseForceEffect(new TopLevelGameTextAction(card, scn.DS, card.getCardId()), scn.DS, amount));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ComlinkMakesAnImperialLostFromReserveDeckSatisfyThreeForceLoss() {
        var scn = LoseForce("trooper", true, "trooper2", 4);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("trooper2"));
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSLostPileCount());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ComlinkLetsOneImperialSatisfyALossOfExactlyThree() {
        var scn = LoseForce("trooper", true, "trooper2", 3);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ComlinkImperialLostToALossOfOneDoesNotBreakTheGame() {
        var scn = LoseForce("trooper", true, "trooper2", 1);
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ComlinkDoesNotHelpWhenTheCardLostIsNotAnImperial() {
        var scn = LoseForce("trooper", true, "alien", 3);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("alien"));
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        // The next card is a Stormtrooper, which satisfies the other 2
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void ComlinkDoesNotHelpAwayFromABattlegroundUnlessOnEmperor() {
        var trooper = LoseForce("trooper", false, "trooper2", 3);
        assertTrue(trooper.AwaitingDSForceLossPayment());
        var emperor = LoseForce("emperor", false, "trooper2", 3);
        assertFalse(emperor.AwaitingDSForceLossPayment());
        assertEquals(1, emperor.GetDSLostPileCount());
    }

    @Test
    public void ComlinkDoesNotCountAnImperialLostFromHand() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.AttachCardsTo(trooper, scn.GetDSCard("comlink"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(trooper, new LoseForceEffect(new TopLevelGameTextAction(trooper, scn.DS, trooper.getCardId()), scn.DS, 3));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("trooper2"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("trooper2"));
        assertTrue(scn.AwaitingDSForceLossPayment());
    }

    @Test
    public void ComlinkImperialPaysThreeBattleDamage() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(site, trooper, scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.AttachCardsTo(trooper, scn.GetDSCard("comlink"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSInitiateBattle(site);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper2"));
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        int damage = scn.GetUnpaidDSBattleDamage();
        assertTrue(damage > 3);
        scn.DSPayBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(damage - 3, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void ComlinkTakesRiseMyFriendIntoHandOncePerGame() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        var comlink = scn.GetDSCard("comlink");
        var rise = scn.GetDSCard("rise");
        // Not present at a battleground: this sentence needs no condition.
        scn.MoveLocationToTable(scn.GetDSCard("warroom"));
        scn.MoveCardsToLocation(scn.GetDSCard("warroom"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), comlink);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(rise);
        scn.DSUseCardAction(comlink, TAKE);
        scn.PassAllResponses();
        scn.DSChooseCard(rise);
        scn.PassAllResponses();
        assertInHand(rise);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(comlink, TAKE));
    }

    private VirtualTableScenario DeployLukeWithObjective(boolean comlink, boolean vaderAtSite) {
        var scn = GetScenario(BringHimBeforeMe);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        if (vaderAtSite) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        if (comlink) scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("comlink"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetDSCard("bhbm"), "Deploy Luke from Reserve Deck");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void ComlinkMakesLukeDeployToVadersSiteWithYourObjective() {
        var scn = DeployLukeWithObjective(true, true);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("cantina")));
        scn.PassAllResponses();
        assertEquals(scn.GetLSStartingLocation(), scn.game().getModifiersQuerying().getLocationThatCardIsAt(scn.gameState(), scn.GetLSCard("luke")));
    }

    @Test
    public void ComlinkLeavesLukeFreeWhenVaderIsNotAtASiteOrComlinkIsNotInPlay() {
        for (boolean comlink : new boolean[]{true, false}) {
            var scn = DeployLukeWithObjective(comlink, !comlink);
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("cantina")));
        }
    }

    @Test
    public void ComlinkAlsoSatisfiesAForceLossThatMayNotBeReduced() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        var card = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), card);
        scn.AttachCardsTo(card, scn.GetDSCard("comlink"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("trooper2"));
        scn.DSExecuteAdHocEffect(card, new LoseForceEffect(new TopLevelGameTextAction(card, scn.DS, card.getCardId()), scn.DS, 3, true));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(1, scn.GetDSLostPileCount());
    }
}
