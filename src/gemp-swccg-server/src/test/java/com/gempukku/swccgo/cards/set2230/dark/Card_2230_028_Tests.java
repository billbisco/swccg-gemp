package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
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
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Empire's New Order (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_28. */
public class Card_2230_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("alien", "1_9");
                }},
                new HashMap<>() {{
                    put("eno", "2230_28");
                    put("emperor", "1230_19");
                    put("trooper", "1_194");
                    put("motti", "1_164");
                    put("tagge", "1_178");
                    put("tarkin", "1_179");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("bib", "6_98");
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
    public void EmpiresNewOrderStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("eno").getBlueprint();
        assertEquals("Empire's New Order", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void EmpiresNewOrderReducesEmperorDeployCostWhileAbilityIsImperial() {
        var scn = GetScenario();
        var eno = scn.GetDSCard("eno");
        var emperor = scn.GetDSCard("emperor");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(eno);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToDSHand(emperor);
        assertEquals(4, scn.GetDeployCost(emperor));
    }

    /** Empire's New Order on table with a Dark Side stormtrooper on table. */
    private VirtualTableScenario OnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("eno"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        return scn;
    }

    private void CheckLeaders(VirtualTableScenario scn, boolean bonus) {
        int change = bonus ? 1 : 0;
        scn.MoveCardsToDSHand(scn.GetDSCard("motti"), scn.GetDSCard("tagge"), scn.GetDSCard("tarkin"), scn.GetDSCard("emperor"));
        assertEquals(3 - change, scn.GetDeployCost(scn.GetDSCard("motti")));
        assertEquals(3 - change, scn.GetDeployCost(scn.GetDSCard("tagge")));
        assertEquals(4 - change, scn.GetDeployCost(scn.GetDSCard("tarkin")));
        assertEquals(5 - change, scn.GetDeployCost(scn.GetDSCard("emperor")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("motti"));
        assertEquals(5 + change, scn.GetForfeit(scn.GetDSCard("motti")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    @Test
    public void EmpiresNewOrderMakesYourAdmiralsGeneralsMoffsAndEmperorDeployMinusOneAndForfeitPlusOne() {
        CheckLeaders(OnTable(), true);
    }

    @Test
    public void EmpiresNewOrderCountsImperialStarshipsPermanentPilots() {
        var scn = OnTable();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        CheckLeaders(scn, true);
    }

    @Test
    public void EmpiresNewOrderGivesLeadersNothingWhileAnAlienProvidesAbility() {
        var scn = OnTable();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bib"));
        CheckLeaders(scn, false);
    }

    @Test
    public void EmpiresNewOrderIgnoresOpponentsAbility() {
        var scn = OnTable();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        CheckLeaders(scn, true);
    }

    @Test
    public void EmpiresNewOrderMakesAllAliensDeployPlusOneAndForfeitMinusOneEvenWithYourAliensOnTable() {
        var scn = OnTable();
        var alien = scn.GetLSCard("alien");
        var bib = scn.GetDSCard("bib");
        scn.MoveCardsToLSHand(alien);
        assertEquals(alien.getBlueprint().getDeployCost() + 1, scn.GetDeployCost(alien), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), alien, bib);
        assertEquals(alien.getBlueprint().getForfeit() - 1, scn.GetForfeit(alien), scn.epsilon);
        assertEquals(bib.getBlueprint().getForfeit() - 1, scn.GetForfeit(bib), scn.epsilon);
    }

    private VirtualTableScenario Lose(boolean opponents) {
        var scn = OnTable();
        var card = opponents ? scn.GetLSCard("alien") : scn.GetDSCard("bib");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), card);
        scn.SkipToDSTurn(Phase.CONTROL);
        var action = new TopLevelGameTextAction(scn.GetDSCard("trooper"), scn.DS, scn.GetDSCard("trooper").getCardId());
        action.appendEffect(new LoseCardFromTableEffect(action, card));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void EmpiresNewOrderMakesOpponentLoseOneForceWhenTheirAlienIsLost() {
        var scn = Lose(true);
        assertTrue(scn.AwaitingLSForceLossPayment());
        int lost = scn.GetLSLostPileCount();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void EmpiresNewOrderDoesNothingWhenYourAlienIsLost() {
        var scn = Lose(false);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("bib"));
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertFalse(scn.AwaitingDSForceLossPayment());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2230_28");
                    put("current", "1230_28");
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
    public void EmpireSNewOrderIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Deploy on table. Whenever an opponent's alien is just lost, they lose 1 Force. While all of your ability on table is provided by Imperials and Imperial starship pilots, Emperor, your admirals, generals, and moffs are deploy -1 and are forfeit +1. Aliens are deploy +1 and forfeit -1.",
                "1230_28", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }

    @Test
    public void EmpireSNewOrderAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToDSSideOfTable(version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
