package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("talon", "1115_29");
                    put("cell", "1115_22");
                    put("cantina", "1_128");
                    put("alien", "1_4");
                    put("boba", "102_2");
                    put("yerka", "1108_25");
                    put("jedi", "10_10");
                    put("ship", "1_143");
                    put("system", "1_135");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("dsalien", "1_177");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                Outside,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TalonKarrdeStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("talon").getBlueprint();

        assertEquals("Talon Karrde", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.INFORMATION_BROKER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.ALIEN);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void TalonKarrdeAddsTwoToPowerOfWhatHePilots() {
        var scn = GetScenario();
        var ship = scn.GetLSCard("ship");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), ship);
        scn.BoardAsPilot(ship, scn.GetLSCard("talon"));
        assertEquals(5, scn.GetPower(ship));
    }

    static final StartingSetup Outside = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "1115_12");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario WithTalon(boolean objective, boolean talon) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cell"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        if (objective)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        if (talon)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("talon"));
        return scn;
    }

    private void CheckForfeitAtCell(boolean objective, int bonus) {
        var scn = WithTalon(objective, true);
        var alien = scn.GetLSCard("alien");
        var dsalien = scn.GetDSCard("dsalien");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetLSCard("cell"), alien, dsalien, trooper);
        assertEquals(3 + bonus, scn.GetForfeit(alien));
        assertEquals(3 + bonus, scn.GetForfeit(dsalien));
        assertEquals(2, scn.GetForfeit(trooper));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), alien);
        assertEquals(3, scn.GetForfeit(alien));
    }

    @Test
    public void TalonKarrdeAliensAtRebelCellSitesAreForfeitPlusTwoWithObjective() {
        CheckForfeitAtCell(true, 2);
    }

    @Test
    public void TalonKarrdeGivesNoForfeitBonusWithoutObjective() {
        CheckForfeitAtCell(false, 0);
    }

    private void DeployYerkaToCell(boolean objective, boolean allowed) {
        var scn = WithTalon(objective, true);
        var yerka = scn.GetLSCard("yerka");
        scn.MoveCardsToLSHand(yerka);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(yerka);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("cantina")));
        assertEquals(allowed, scn.LSHasCardChoiceAvailable(scn.GetLSCard("cell")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void TalonKarrdeLetsYerkaMigDeployOnRebelCellSite() {
        DeployYerkaToCell(true, true);
    }

    @Test
    public void TalonKarrdeDoesNotLetYerkaMigDeployOnRebelCellSiteWithoutObjective() {
        DeployYerkaToCell(false, false);
    }

    @Test
    public void TalonKarrdeMakesYerkaMigImmuneToAlterOnlyWithObjective() {
        var scn = WithTalon(false, true);
        var yerka = scn.GetLSCard("yerka");
        scn.AttachCardsTo(scn.GetLSCard("cantina"), yerka);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), yerka, Title.Alter));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), yerka, Title.Alter));
    }

    private void BattleWithJediOnTable(boolean talon, int power) {
        var scn = WithTalon(true, talon);
        var cantina = scn.GetLSCard("cantina");
        scn.AttachCardsTo(cantina, scn.GetLSCard("yerka"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("alien"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jedi"));
        scn.LSStartBattleAndSkipToWeaponsSegment(cantina);
        assertEquals(power, scn.GetLSTotalPower());
    }

    @Test
    public void TalonKarrdeMakesYerkaMigIgnoreJediAbility() {
        BattleWithJediOnTable(true, 6);
    }

    @Test
    public void TalonKarrdeAbsentLeavesYerkaMigStoppedByJediAbility() {
        BattleWithJediOnTable(false, 3);
    }

    private VirtualTableScenario DeployTwoAliens(boolean objective, boolean talonLeaves) {
        var scn = WithTalon(objective, true);
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(scn.GetLSCard("cantina"), scn.GetLSCard("yerka"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alien"), scn.GetLSCard("boba"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("ship"), scn.GetLSCard("jedi"), scn.GetLSCard("system"));
        if (talonLeaves)
            scn.MoveOutOfPlay(scn.GetLSCard("talon"));
        scn.LSDeployCard(scn.GetLSCard("alien"));
        scn.LSChooseCard(site);
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("yerka")));
        scn.LSUseCardAction(scn.GetLSCard("yerka"), "Retrieve");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("boba"));
        scn.LSChooseCard(site);
        return scn;
    }

    @Test
    public void TalonKarrdeLimitsYerkaMigToOneRetrievalPerTurn() {
        var scn = DeployTwoAliens(true, false);
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("yerka")));
    }

    @Test
    public void TalonKarrdeRetrievalLimitLastsAfterHeLeavesTable() {
        var scn = DeployTwoAliens(true, true);
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("yerka")));
    }

    @Test
    public void TalonKarrdeDoesNotLimitYerkaMigWithoutObjective() {
        var scn = DeployTwoAliens(false, false);
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("yerka")));
    }
}
