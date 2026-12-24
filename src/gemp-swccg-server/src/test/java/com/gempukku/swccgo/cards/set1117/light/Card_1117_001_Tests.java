package com.gempukku.swccgo.cards.set1117.light;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import java.util.ArrayList;
import java.util.HashMap;
import org.junit.Test;

public class Card_1117_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("cunning", "1117_1");
            put("luke", "1_19");
            put("obiwan", "1_21");
            put("jediLuke", "9_24");
            put("leia", "1_17");
            put("guard", "1_26");
            put("yaddle", "227_28");
            put("ordinary", "1_60");
            put("oldHologram", "9_49");
            put("falcon", "1_143");
        }}, new HashMap<>() {{
            put("kyneugh", "9_118");
            put("officer", "7_203");
            put("deathStarTrooper", "1_170");
            put("pike", "9_179");
            put("vader", "1_168");
            put("sidious", "9_109");
            put("hologram", "12_139");
            put("remembered", "7_219");
            put("alter", "1_234");
            put("system", "1_289");
            put("devastator", "1_301");
        }}, 35, 35, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AJedisCunningStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cunning").getBlueprint();
        assertEquals("A Jedi's Cunning", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("Luke's sudden reversal of fortune allowed him to turn the tables on Vader.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.EFFECT); }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AJedisCunningDeploysOnTable() {
        var scn = GetScenario();
        var cunning = scn.GetLSCard("cunning");
        scn.StartGame();
        scn.MoveCardsToLSHand(cunning);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(cunning);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, cunning);
    }

    /** Dark battles at a site with two Royal Guards who each add one battle destiny (three draws unless limited). */
    private VirtualTableScenario DarkBattlesWithThreeBattleDestiny(String defender, String condition) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cunning"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(defender), scn.GetDSCard("kyneugh"),
                scn.GetDSCard("officer"), scn.GetDSCard("deathStarTrooper"));
        scn.AttachCardsTo(scn.GetDSCard("kyneugh"), scn.GetDSCard("pike"));
        switch (condition) {
            case "sidious" -> scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sidious"));
            case "hologram" -> scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hologram"));
            case "oldHologram" -> scn.MoveCardsToLSSideOfTable(scn.GetLSCard("oldHologram"));
            default -> { }
        }
        if (defender.equals("guard")) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertEquals(3, scn.GetDSBattleDestinyCount());
        return scn;
    }

    private void DarkDrawsTotaling(VirtualTableScenario scn, int total) {
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(4);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseYes();
        while (scn.GetDSTotalDestiny() == 0) scn.PassResponses();
        assertEquals(total, scn.GetDSTotalDestiny());
    }

    @Test
    public void AJedisCunningLimitsOpponentToTwoBattleDestinyAtYourJedisSiteWhileSidiousOnTable() {
        DarkDrawsTotaling(DarkBattlesWithThreeBattleDestiny("obiwan", "sidious"), 6);
    }

    @Test
    public void AJedisCunningLimitsOpponentToTwoBattleDestinyWhileEpisodeOneHologramOnTable() {
        DarkDrawsTotaling(DarkBattlesWithThreeBattleDestiny("obiwan", "hologram"), 6);
    }

    @Test
    public void AJedisCunningIgnoresHologramWithoutEpisodeOneIcon() {
        DarkDrawsTotaling(DarkBattlesWithThreeBattleDestiny("obiwan", "oldHologram"), 7);
    }

    @Test
    public void AJedisCunningDoesNotLimitAtYourJedisSiteWithoutSidiousOrHologram() {
        DarkDrawsTotaling(DarkBattlesWithThreeBattleDestiny("obiwan", "none"), 7);
    }

    @Test
    public void AJedisCunningDoesNotLimitAtASiteWhereYourJediIsNot() {
        DarkDrawsTotaling(DarkBattlesWithThreeBattleDestiny("guard", "sidious"), 7);
    }

    @Test
    public void AJedisCunningLimitsOpponentWhereLukePresentWithoutSidiousOrHologram() {
        DarkDrawsTotaling(DarkBattlesWithThreeBattleDestiny("luke", "none"), 6);
    }

    @Test
    public void AJedisCunningDoesNotLimitYourOwnBattleDestiny() {
        var scn = DarkBattlesWithThreeBattleDestiny("luke", "none");
        assertEquals(2, scn.GetDSBattleDestinyLimit());
        assertEquals(Integer.MAX_VALUE, scn.GetLSBattleDestinyLimit());
    }

    private VirtualTableScenario ObiWanAboardFalconInBattleAtSystem(String pilot) {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cunning"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("hologram"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("falcon"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(pilot));
        scn.EnsureDSForcePile(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        return scn;
    }

    @Test
    public void AJedisCunningJediClauseDoesNotApplyAtASystem() {
        var scn = ObiWanAboardFalconInBattleAtSystem("obiwan");
        assertEquals(Integer.MAX_VALUE, scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void AJedisCunningLukeClauseNeedsLukePresentNotAboardAStarship() {
        var scn = ObiWanAboardFalconInBattleAtSystem("luke");
        assertEquals(Integer.MAX_VALUE, scn.GetDSBattleDestinyLimit());
    }

    private float ImmunityOf(VirtualTableScenario scn, String card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard(card));
    }

    /** A Day Long Remembered on Light's side of table cancels the immunity of every Rebel (Jedi Luke and Leia included). */
    private VirtualTableScenario OpponentCancelsImmunity(boolean sidiousOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cunning"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("jediLuke"), scn.GetLSCard("leia"));
        if (sidiousOnTable) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sidious"));
        assertEquals(5, ImmunityOf(scn, "jediLuke"), scn.epsilon);
        assertEquals(2, ImmunityOf(scn, "leia"), scn.epsilon);
        PhysicalCardImpl remembered = scn.GetDSCard("remembered");
        scn.MoveCardsToSideOfTable(scn.LS, remembered);
        remembered.setWhileInPlayData(new WhileInPlayData());
        return scn;
    }

    @Test
    public void AJedisCunningStopsOpponentCancelingImmunityOfYourJediOnlyWhileSidiousOnTable() {
        //test1: your Jedi keeps immunity
        //test2: your non-Jedi does not
        var scn = OpponentCancelsImmunity(true);
        assertEquals(5, ImmunityOf(scn, "jediLuke"), scn.epsilon); //test1
        assertEquals(0, ImmunityOf(scn, "leia"), scn.epsilon); //test2
    }

    @Test
    public void AJedisCunningDoesNotProtectImmunityWithoutSidiousOrHologram() {
        var scn = OpponentCancelsImmunity(false);
        assertEquals(0, ImmunityOf(scn, "jediLuke"), scn.epsilon);
    }

    @Test
    public void AJedisCunningDoesNotStopYourOwnCardCancelingImmunityOfYourJedi() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cunning"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("jediLuke"), scn.GetLSCard("leia"), scn.GetDSCard("sidious"));
        assertEquals(5, ImmunityOf(scn, "jediLuke"), scn.epsilon);
        scn.MoveCardsToLocation(site, scn.GetLSCard("yaddle"));
        assertEquals(0, ImmunityOf(scn, "jediLuke"), scn.epsilon);
    }

    @Test
    public void AJedisCunningIsImmuneToAlter() {
        var scn = GetScenario();
        var cunning = scn.GetLSCard("cunning");
        var ordinary = scn.GetLSCard("ordinary");
        var vader = scn.GetDSCard("vader");
        var alter = scn.GetDSCard("alter");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(cunning);
        scn.AttachCardsTo(scn.GetLSStartingLocation(), ordinary);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(alter, "cancel Effect");
        assertTrue(scn.DSHasCardChoiceAvailable(ordinary));
        assertFalse(scn.DSHasCardChoiceAvailable(cunning));
    }
}
