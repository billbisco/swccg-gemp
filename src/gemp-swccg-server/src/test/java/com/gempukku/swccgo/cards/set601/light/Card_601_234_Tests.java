package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_234_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("down", "601_234");
                    put("obiwan", "1_21");
                    put("lukepw", "108_3"); // Luke With Lightsaber (permanent weapon)
                    put("hansaber", "1_11");
                    put("blaster", "1_152"); // Blaster
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vaderpw", "108_6"); // Darth Vader With Lightsaber (permanent weapon)
                    put("vader", "1_168");
                    put("trevagg", "1_176"); // Feltipern Trevagg
                    put("st1", "1_194");
                    put("alterDS", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DownWithTheEmperorStatsAreCorrect() {
        /**
         * Title: Down With The Emperor!
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Special Edition, Legacy Block 4
         * Set: Legacy
         * Lore: News of Imperial defeat inspires the citizens of the galaxy. A major loss seriously undermines the Empire's ability to function.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("down").getBlueprint();

        assertEquals("Down With The Emperor!", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("News of Imperial defeat inspires the citizens of the galaxy. A major loss seriously undermines the Empire's ability to function.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        return scn;
    }

    @Test
    public void DownWithTheEmperorReducesAllImmunityToAttritionByThree() {
        //test1: yours; test2: opponent's; test3: total immunity and no immunity are not changed
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("trevagg"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        float obiwan = ImmunityOf(scn, scn.GetLSCard("obiwan"));
        float vader = ImmunityOf(scn, scn.GetDSCard("vader"));
        assertEquals(5, obiwan, scn.epsilon);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        assertEquals(2, ImmunityOf(scn, scn.GetLSCard("obiwan")), scn.epsilon); //test1
        assertEquals(Math.max(0, vader - 3), ImmunityOf(scn, scn.GetDSCard("vader")), scn.epsilon); //test2
        assertEquals(0, ImmunityOf(scn, scn.GetLSCard("trooper")), scn.epsilon); //test3
    }

    private boolean MayFire(boolean effectOnTable, String weaponUser, String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("down"));
        var site = scn.GetDSStartingLocation();
        boolean dark = weaponUser.equals("vaderpw");
        if (dark) scn.MoveCardsToLocation(site, scn.GetDSCard("vaderpw"), scn.GetLSCard("trooper"));
        else scn.MoveCardsToLocation(site, scn.GetLSCard(weaponUser), scn.GetDSCard("st1"));
        if (weapon != null) scn.AttachCardsTo(scn.GetLSCard(weaponUser), scn.GetLSCard(weapon));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PhysicalCardImpl source = dark ? scn.GetDSCard("vaderpw") : weapon != null ? scn.GetLSCard(weapon) : scn.GetLSCard(weaponUser);
        return OfferedUntil(scn, dark ? VirtualTableScenario.DS : VirtualTableScenario.LS, source, "Fire", scn::IsReachedPowerSegment);
    }

    @Test
    public void DownWithTheEmperorStopsYouFiringPermanentWeapons() {
        //test1: yours; test2: opponent's; test3: your other weapons
        assertTrue(MayFire(false, "lukepw", null));
        assertFalse(MayFire(true, "lukepw", null)); //test1
        assertTrue(MayFire(true, "vaderpw", null)); //test2
        assertTrue(MayFire(true, "hansaber", "blaster")); //test3
    }

    private int LostWhenLeavesTable(PhysicalCardImpl card, VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), card);
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        MakeLost(scn, card);
        for (int i = 0; i < 12 && !scn.AwaitingDSForceLossPayment() && scn.DescribeDecision(scn.GetDecidingPlayer()).contains("esponse"); i++) Step(scn);
        for (int i = 0; i < 5 && scn.AwaitingDSForceLossPayment(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, card);
        return scn.GetDSLostPileCount() - before - (card.getBlueprint().getSide() == Side.DARK ? 1 : 0);
    }

    @Test
    public void DownWithTheEmperorOpponentLosesForceWhenDarkJediIsLost() {
        var scn = Start();
        assertEquals(1, LostWhenLeavesTable(scn.GetDSCard("vader"), scn));
        scn = Start();
        assertEquals(0, LostWhenLeavesTable(scn.GetDSCard("trevagg"), scn));
        scn = Start();
        assertEquals(0, LostWhenLeavesTable(scn.GetLSCard("obiwan"), scn));
    }

    private boolean ForceLossAfterBattle(boolean darkLoses) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        if (darkLoses) scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("st1"));
        else scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetDSCard("trevagg"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        boolean lost = false;
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            lost |= scn.AwaitingDSForceLossPayment() && !scn.AwaitingDSBattleDamagePayment();
            Step(scn);
        }
        return lost;
    }

    @Test
    public void DownWithTheEmperorOpponentLosesForceWhenLosingBattle() {
        assertTrue(ForceLossAfterBattle(true));
        assertFalse(ForceLossAfterBattle(false));
    }

    @Test
    public void DownWithTheEmperorStaysWhenThreeForceIsUsedInYourDrawPhase() {
        var scn = Start();
        var down = scn.GetLSCard("down");
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(Offered(scn, VirtualTableScenario.LS, down, ""));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DRAW);
        int pile = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardActionAvailable(down, "Place in Used Pile"));
        scn.LSUseCardAction(down, "Use 3 Force");
        scn.PassAllResponses();
        assertEquals(pile - 3, scn.GetLSForcePileCount());
        assertInZone(Zone.SIDE_OF_TABLE, down);
        assertFalse(Offered(scn, VirtualTableScenario.LS, down, ""));
        scn.SkipToDSTurn();
        assertInZone(Zone.SIDE_OF_TABLE, down);
    }

    @Test
    public void DownWithTheEmperorMayBePlacedInUsedPileInstead() {
        var scn = Start();
        var down = scn.GetLSCard("down");
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSUseCardAction(down, "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, down);
    }

    @Test
    public void DownWithTheEmperorIsPlacedInUsedPileWhenYouCannotPay() {
        var scn = Start();
        var down = scn.GetLSCard("down");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DRAW);
        assertFalse(scn.LSCardActionAvailable(down, "Use 3 Force"));
        scn.LSPass();
        for (int i = 0; i < 6 && down.getZone() == Zone.SIDE_OF_TABLE; i++) Step(scn);
        assertInZone(Zone.USED_PILE, down);
    }

    @Test
    public void DownWithTheEmperorMustBePaidForOrPlacedAtEndOfPhase() {
        var scn = Start();
        var down = scn.GetLSCard("down");
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        for (int i = 0; i < 6 && !scn.LSChoiceAvailable("Used Pile"); i++) Step(scn);
        assertTrue(scn.LSChoiceAvailable("Use 3 Force"));
        scn.LSChoose("Use 3 Force");
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, down);
    }

    @Test
    public void DownWithTheEmperorIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alterDS"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alterDS")));
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void MakeLost(VirtualTableScenario scn, PhysicalCardImpl card) {
        String decider = scn.GetDecidingPlayer();
        scn.ExecuteAdHocEffect(decider, card, new LoseCardFromTableEffect(new TopLevelGameTextAction(card, decider, card.getCardId()), card));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
