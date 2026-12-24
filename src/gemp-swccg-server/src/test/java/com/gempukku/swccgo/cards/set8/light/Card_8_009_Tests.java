package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.*;

public class Card_8_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("commando", "8_9");
                    put("luke", "1_19");
                    put("yjungle", "1_137");
                    put("bunker", "8_70");
                }},
                new HashMap<>() {{
                    put("trooper", "5_95");
                    put("vader", "1_168");
                    put("haveyou", "1_248");
                    put("stormtrooper", "1_194");
                    put("forest", "8_158");
                    put("aurra", "11_52");
                    put("landing", "8_166");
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
    public void DresselianCommandoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("commando").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DRESSELIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void DresselianCommandoIsPowerPlusOneAtForestJungleOrExteriorEndorSite() {
        var scn = GetScenario();
        //test1: a forest, a jungle on Yavin 4 and an exterior Endor site that is no forest
        //test2: an interior Endor site and another planet's site
        var commando = scn.GetLSCard("commando");
        var yjungle = scn.GetLSCard("yjungle");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetDSCard("forest");
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        for (var site : new PhysicalCardImpl[]{forest, landing, yjungle, bunker}) {
            scn.MoveLocationToTable(site);
        }
        for (var site : new PhysicalCardImpl[]{forest, landing, yjungle}) {
            scn.MoveCardsToLocation(site, commando);
            assertEquals(3, scn.GetPower(commando)); //test1
        }
        for (var site : new PhysicalCardImpl[]{bunker, scn.GetDSStartingLocation()}) {
            scn.MoveCardsToLocation(site, commando);
            assertEquals(2, scn.GetPower(commando)); //test2
        }
    }

    /** Light Side starts a battle with the commando and Luke. */
    private void LSBattlesAt(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... opponents) {
        var commando = scn.GetLSCard("commando");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(site, commando, luke);
        scn.MoveCardsToLocation(site, opponents);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
    }

    private void AssertBonuses(VirtualTableScenario scn, boolean active) {
        var commando = scn.GetLSCard("commando");
        var query = scn.game().getModifiersQuerying();
        assertEquals(active ? 1 : 0, query.getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
        assertEquals(active ? 4 : 0, query.getImmunityToAttritionLessThan(scn.gameState(), commando), scn.epsilon);
    }

    @Test
    public void DresselianCommandoFightsNonUniqueAlienAtExteriorSiteWithDestinyToPowerAndImmunity() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        LSBattlesAt(scn, scn.GetDSStartingLocation(), trooper, vader);
        AssertBonuses(scn, true);
        assertEquals(1, scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void DresselianCommandoHasNoBonusAgainstUniqueAlienOrImperial() {
        var scn = GetScenario();
        var aurra = scn.GetDSCard("aurra");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        LSBattlesAt(scn, scn.GetDSStartingLocation(), aurra, stormtrooper);
        AssertBonuses(scn, false);
        assertTrue(scn.GetDSBattleDestinyLimit() > 1);
    }

    @Test
    public void DresselianCommandoHasNoBonusAtInteriorSite() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        LSBattlesAt(scn, scn.GetLSStartingLocation(), trooper);
        AssertBonuses(scn, false);
        assertTrue(scn.GetDSBattleDestinyLimit() > 1);
    }

    @Test
    public void DresselianCommandoPreventsOpponentFromDrawingMoreThanOneBattleDestiny() {
        var scn = GetScenario();
        //test1: Vader and I Have You Now would give Dark Side 3 draws, but it draws only one
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var haveyou = scn.GetDSCard("haveyou");

        scn.StartGame();
        scn.MoveCardsToDSHand(haveyou);
        LSBattlesAt(scn, scn.GetDSStartingLocation(), trooper, vader);
        scn.LSPass();
        scn.DSPlayCard(haveyou);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        PassResponsesUntil(scn, () -> scn.LSDecisionAvailable("battle destiny?"));
        scn.LSChooseNo();
        PassResponsesUntil(scn, () -> scn.DSDecisionAvailable("Do you want to draw"));
        scn.DSExpectDecision("limited to 1 draw"); //test1
    }
}
